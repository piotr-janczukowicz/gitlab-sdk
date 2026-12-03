package io.github.piotr_janczukowicz.gitlab.sdk.snippets;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.projectsnippets.GitLabProjectSnippet;
import io.github.piotr_janczukowicz.gitlab.api.projectsnippets.GitLabProjectSnippetsApi;
import io.github.piotr_janczukowicz.gitlab.api.projectsnippets.GitLabProjectSnippetsCreatePayload;
import io.github.piotr_janczukowicz.gitlab.api.projectsnippets.GitLabProjectSnippetsUpdateFile;
import io.github.piotr_janczukowicz.gitlab.api.projectsnippets.GitLabProjectSnippetsUpdateFileAction;
import io.github.piotr_janczukowicz.gitlab.api.projectsnippets.GitLabProjectSnippetsUpdateFileBuilder;
import io.github.piotr_janczukowicz.gitlab.api.projectsnippets.GitLabProjectSnippetsUpdatePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.projectsnippets.GitLabProjectSnippetsUpdateVisibility;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/** The snippet calls for a project. */
final class ProjectSnippetGateway {

    private final GitLab gitLab;
    private final String id;

    ProjectSnippetGateway(final GitLab gitLab, final String id) {
        this.gitLab = gitLab;
        this.id = id;
    }

    Stream<GitLabProjectSnippet> list() throws IOException {
        return api().list(id).stream();
    }

    Optional<GitLabProjectSnippet> get(final long snippetId) throws IOException {
        return api().get(id, snippetId);
    }

    GitLabProjectSnippet create(final GitLabProjectSnippetsCreatePayload payload) throws IOException {
        return api().create(id, payload);
    }

    GitLabProjectSnippet update(final long snippetId, final SnippetValues.Changes changes) throws IOException {
        final SnippetVisibility visibility = changes.visibility();
        final List<SnippetValues.FileChange> files = changes.files();
        return api().update(
                        id,
                        snippetId,
                        GitLabProjectSnippetsUpdatePayloadBuilder.builder()
                                .title(changes.title())
                                .description(changes.description())
                                .visibility(
                                        visibility == null
                                                ? null
                                                : GitLabProjectSnippetsUpdateVisibility.of(visibility.value()))
                                .files(
                                        files.isEmpty()
                                                ? null
                                                : files.stream()
                                                        .map(ProjectSnippetGateway::file)
                                                        .toList())
                                .build());
    }

    void delete(final long snippetId) throws IOException {
        api().delete(id, snippetId);
    }

    String raw(final long snippetId) throws IOException {
        return api().getRaw(id, snippetId);
    }

    String fileRaw(final long snippetId, final String ref, final String filePath) throws IOException {
        return api().getFilesRaw(id, snippetId, ref, filePath);
    }

    private static GitLabProjectSnippetsUpdateFile file(final SnippetValues.FileChange change) {
        return GitLabProjectSnippetsUpdateFileBuilder.builder()
                .action(GitLabProjectSnippetsUpdateFileAction.of(change.action()))
                .content(change.content())
                .filePath(change.path())
                .previousPath(change.previousPath())
                .build();
    }

    private GitLabProjectSnippetsApi api() {
        return gitLab.projectSnippets();
    }
}
