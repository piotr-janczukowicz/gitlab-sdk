package io.github.piotr_janczukowicz.gitlab.sdk.code;

import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNotBlank;

import io.github.piotr_janczukowicz.gitlab.api.commits.GitLabProjectCommitsCreateCommitsPayload;
import io.github.piotr_janczukowicz.gitlab.api.commits.GitLabProjectCommitsCreateCommitsPayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCommitDetail;
import io.github.piotr_janczukowicz.gitlab.sdk.Project;
import io.github.piotr_janczukowicz.gitlab.sdk.internal.Internals;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Collects the file changes of a commit and creates the commit in one request when {@link #send()} is called
 * ({@code POST /projects/{id}/repository/commits}, the changes sent as the {@code actions} list of a JSON body in the
 * order they were added). Adding a change makes no request.
 */
public final class CommitDraft {

    static {
        Internals.registerCommitDraftFactory(CommitDraft::new);
    }

    private final Project project;
    private final String branch;
    private final String message;
    private final List<CommitAction> actions = new ArrayList<>();

    /**
     * Starts a commit. Applications normally call {@link Project#newCommit(String, String)}.
     *
     * @param project the project to commit to
     * @param branch the branch to commit to
     * @param message the commit message
     * @throws NullPointerException if an argument is {@code null}
     * @throws IllegalArgumentException if {@code branch} or {@code message} is blank
     */
    CommitDraft(final Project project, final String branch, final String message) {
        this.project = requireNonNull(project, "project");
        this.branch = requireNotBlank(branch, "branch");
        this.message = requireNotBlank(message, "message");
    }

    /**
     * Adds a new file with text content, sent as it is.
     *
     * @param path the path of the file within the repository
     * @param content the content; may be empty
     * @return this draft
     * @throws NullPointerException if an argument is {@code null}
     * @throws IllegalArgumentException if {@code path} is blank, has a {@code .} or {@code ..} segment or has an empty
     *     segment
     */
    public CommitDraft createFile(final String path, final String content) {
        actions.add(CommitAction.create(path, content));
        return this;
    }

    /**
     * Adds a new file with binary content, sent Base64-encoded with {@code encoding=base64}.
     *
     * @param path the path of the file within the repository
     * @param content the content; may be empty
     * @return this draft
     * @throws NullPointerException if an argument is {@code null}
     * @throws IllegalArgumentException if {@code path} is blank, has a {@code .} or {@code ..} segment or has an empty
     *     segment
     */
    public CommitDraft createFile(final String path, final byte[] content) {
        actions.add(CommitAction.create(path, content));
        return this;
    }

    /**
     * Replaces the content of an existing file with text, sent as it is.
     *
     * @param path the path of the file within the repository
     * @param content the new content; may be empty
     * @return this draft
     * @throws NullPointerException if an argument is {@code null}
     * @throws IllegalArgumentException if {@code path} is blank, has a {@code .} or {@code ..} segment or has an empty
     *     segment
     */
    public CommitDraft updateFile(final String path, final String content) {
        actions.add(CommitAction.update(path, content));
        return this;
    }

    /**
     * Replaces the content of an existing file with binary content, sent Base64-encoded with {@code encoding=base64}.
     *
     * @param path the path of the file within the repository
     * @param content the new content; may be empty
     * @return this draft
     * @throws NullPointerException if an argument is {@code null}
     * @throws IllegalArgumentException if {@code path} is blank, has a {@code .} or {@code ..} segment or has an empty
     *     segment
     */
    public CommitDraft updateFile(final String path, final byte[] content) {
        actions.add(CommitAction.update(path, content));
        return this;
    }

    /**
     * Deletes a file.
     *
     * @param path the path of the file within the repository
     * @return this draft
     * @throws NullPointerException if {@code path} is {@code null}
     * @throws IllegalArgumentException if {@code path} is blank, has a {@code .} or {@code ..} segment or has an empty
     *     segment
     */
    public CommitDraft deleteFile(final String path) {
        actions.add(CommitAction.delete(path));
        return this;
    }

    /**
     * Moves (renames) a file without changing its content.
     *
     * @param previousPath the current path of the file
     * @param path the new path of the file
     * @return this draft
     * @throws NullPointerException if an argument is {@code null}
     * @throws IllegalArgumentException if a path is blank, has a {@code .} or {@code ..} segment or has an empty
     *     segment
     */
    public CommitDraft moveFile(final String previousPath, final String path) {
        actions.add(CommitAction.move(previousPath, path));
        return this;
    }

    /**
     * Creates the commit ({@code POST /projects/{id}/repository/commits}). The draft is not changed, so each call of
     * {@code send()} creates a new commit from the same actions.
     *
     * @return the new commit, as GitLab returned it for the creation
     * @throws IllegalStateException if no change was added (no request is made), or GitLab answers without the id of
     *     the commit
     * @throws IOException if the transport fails
     */
    public Commit send() throws IOException {
        if (actions.isEmpty()) {
            throw new IllegalStateException("A commit needs at least one file change");
        }
        final GitLabProjectCommitsCreateCommitsPayload payload =
                GitLabProjectCommitsCreateCommitsPayloadBuilder.builder()
                        .branch(branch)
                        .commitMessage(message)
                        .actions(actions.stream().map(CommitAction::payload).toList())
                        .build();
        final GitLabCommitDetail created = Internals.gitlab(project).commits().createCommits(project.id(), payload);
        if (created.id() == null) {
            throw new IllegalStateException("GitLab answered without the id of the new commit");
        }
        return new Commit(project, created);
    }
}
