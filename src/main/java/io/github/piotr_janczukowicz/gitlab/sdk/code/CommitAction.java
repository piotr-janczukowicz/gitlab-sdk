package io.github.piotr_janczukowicz.gitlab.sdk.code;

import static io.github.piotr_janczukowicz.util.ValidationUtils.requireFilePath;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.gitlab.api.commits.GitLabProjectCommitsCreateCommitsAction;
import io.github.piotr_janczukowicz.gitlab.api.commits.GitLabProjectCommitsCreateCommitsActionAction;
import io.github.piotr_janczukowicz.gitlab.api.commits.GitLabProjectCommitsCreateCommitsActionEncoding;
import io.github.piotr_janczukowicz.util.EncodingUtils;
import org.jspecify.annotations.Nullable;

/**
 * One file change of a multi-file commit, an entry of the {@code actions} list of the commit request. Binary content is
 * sent Base64-encoded with {@code encoding=base64}, text as it is, as for {@link RepositoryFile}.
 */
final class CommitAction {

    private static final String PATH = "path";
    private static final String CONTENT = "content";

    private final GitLabProjectCommitsCreateCommitsAction payload;

    private CommitAction(final GitLabProjectCommitsCreateCommitsAction payload) {
        this.payload = payload;
    }

    static CommitAction create(final String path, final String content) {
        return text(GitLabProjectCommitsCreateCommitsActionAction.CREATE, path, content);
    }

    static CommitAction create(final String path, final byte[] content) {
        return binary(GitLabProjectCommitsCreateCommitsActionAction.CREATE, path, content);
    }

    static CommitAction update(final String path, final String content) {
        return text(GitLabProjectCommitsCreateCommitsActionAction.UPDATE, path, content);
    }

    static CommitAction update(final String path, final byte[] content) {
        return binary(GitLabProjectCommitsCreateCommitsActionAction.UPDATE, path, content);
    }

    static CommitAction delete(final String path) {
        return of(GitLabProjectCommitsCreateCommitsActionAction.DELETE, requireFilePath(path, PATH), null, null, null);
    }

    static CommitAction move(final String previousPath, final String path) {
        final String target = requireFilePath(path, PATH);
        return of(
                GitLabProjectCommitsCreateCommitsActionAction.MOVE,
                target,
                null,
                null,
                requireFilePath(previousPath, "previousPath"));
    }

    GitLabProjectCommitsCreateCommitsAction payload() {
        return payload;
    }

    private static CommitAction text(
            final GitLabProjectCommitsCreateCommitsActionAction action, final String path, final String content) {
        final String target = requireFilePath(path, PATH);
        return of(action, target, requireNonNull(content, CONTENT), null, null);
    }

    private static CommitAction binary(
            final GitLabProjectCommitsCreateCommitsActionAction action, final String path, final byte[] content) {
        final String target = requireFilePath(path, PATH);
        final String encoded = EncodingUtils.encodeBase64(requireNonNull(content, CONTENT));
        return of(action, target, encoded, GitLabProjectCommitsCreateCommitsActionEncoding.BASE64, null);
    }

    private static CommitAction of(
            final GitLabProjectCommitsCreateCommitsActionAction action,
            final String path,
            final @Nullable String content,
            final @Nullable GitLabProjectCommitsCreateCommitsActionEncoding encoding,
            final @Nullable String previousPath) {
        return new CommitAction(
                new GitLabProjectCommitsCreateCommitsAction(action, path, content, encoding, null, null, previousPath));
    }
}
