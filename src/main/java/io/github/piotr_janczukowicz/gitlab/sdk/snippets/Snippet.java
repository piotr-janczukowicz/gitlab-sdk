package io.github.piotr_janczukowicz.gitlab.sdk.snippets;

import static io.github.piotr_janczukowicz.gitlab.sdk.internal.Resources.requirePresent;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNotBlank;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabVisibility;
import io.github.piotr_janczukowicz.gitlab.api.projectsnippets.GitLabProjectSnippet;
import io.github.piotr_janczukowicz.gitlab.sdk.Project;
import io.github.piotr_janczukowicz.gitlab.sdk.User;
import io.github.piotr_janczukowicz.gitlab.sdk.internal.Handles;
import io.github.piotr_janczukowicz.gitlab.sdk.internal.Internals;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * A project snippet, as GitLab returned it. The object is immutable: it keeps the data of the moment it was loaded, and
 * {@link #response()} gives the complete response. {@link #project()} returns the project it belongs to. Its
 * {@code toString()} is the default one, so it never prints the content or the description.
 */
public final class Snippet {

    private final ProjectSnippets snippets;
    private final GitLabProjectSnippet response;

    /**
     * Wraps a response. Applications normally get this object from {@link ProjectSnippets}; call the constructor only
     * to wrap a response that was loaded some other way.
     *
     * @param snippets the snippets of the project the snippet belongs to
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public Snippet(final ProjectSnippets snippets, final GitLabProjectSnippet response) {
        this.snippets = requireNonNull(snippets, "snippets");
        this.response = requireNonNull(response, "response");
    }

    /**
     * Returns the id.
     *
     * @return the id
     */
    public long id() {
        return requireNonNull(response.id(), "id");
    }

    /**
     * Returns the title.
     *
     * @return the title
     */
    public String title() {
        return requireNonNull(response.title(), SnippetValues.TITLE);
    }

    /**
     * Returns the description.
     *
     * @return the description, or empty when GitLab sent none
     */
    public Optional<String> description() {
        return Optional.ofNullable(response.description());
    }

    /**
     * Returns the visibility as the client decoded it. The client maps a visibility it does not know to its own
     * {@code UNRECOGNIZED} constant.
     *
     * @return the visibility, or empty when GitLab sends none
     */
    public Optional<GitLabVisibility> visibility() {
        return Optional.ofNullable(response.visibility());
    }

    /**
     * Returns the author, as a handle: {@link User#id()} and {@link User#username()} work at once, and
     * {@link User#find()} loads the author's profile. No request is made.
     *
     * @return the author, or empty when GitLab does not name one by id and username
     */
    public Optional<User> author() {
        return Handles.user(Internals.sdk(snippets.project()), response.author());
    }

    /**
     * Returns the URL of the snippet in the GitLab web interface.
     *
     * @return the URL, or empty when GitLab sent none
     */
    public Optional<String> webUrl() {
        return Optional.ofNullable(response.webUrl());
    }

    /**
     * Returns the files of the snippet, from its {@code files}. A legacy single-file response without {@code files}
     * gives an empty list (its {@code file_name} stays in {@link #response()}); an entry without a path is skipped.
     *
     * @return the files, immutable
     */
    public List<SnippetFile> files() {
        return SnippetValues.files(response.files());
    }

    /**
     * Reads the content of the snippet as text ({@code GET /projects/{id}/snippets/{snippet_id}/raw}). Binary content
     * comes back decoded as UTF-8. A snippet that is gone is the client's {@code GitLabNotFoundException}, not an empty
     * result. For a snippet with several files GitLab is expected to return the content of one file only (which one is
     * not checked): read each file with {@link #files()} and {@link #fetchFileContent(String, String)}.
     *
     * @return the content
     * @throws IOException if the transport fails
     */
    public String fetchContent() throws IOException {
        return snippets.gateway().raw(id());
    }

    /**
     * Reads the content of one file of the snippet as text ({@code GET
     * /projects/{id}/snippets/{snippet_id}/files/{ref}/{file_path}/raw}). The ref and the path are passed to the client
     * unchanged, not URL-encoded: {@code dir/add.rb} stays as it is. Binary content comes back decoded as UTF-8. A
     * missing file or ref is the client's {@code GitLabNotFoundException}, not an empty result.
     *
     * @param path the path of the file
     * @param ref any branch, tag or commit of the snippet repository; usually the default branch, which
     *     {@link SnippetFile#rawUrl()} shows (as in {@code .../-/snippets/1/raw/main/add.rb})
     * @return the content of the file
     * @throws NullPointerException if an argument is {@code null}
     * @throws IllegalArgumentException if an argument is blank
     * @throws IOException if the transport fails
     */
    public String fetchFileContent(final String path, final String ref) throws IOException {
        final String checkedPath = requireNotBlank(path, "path");
        return snippets.gateway().fileRaw(id(), requireNotBlank(ref, "ref"), checkedPath);
    }

    /**
     * Returns the snippets of the project this snippet was listed from, without a request.
     *
     * @return the snippets handle
     */
    public ProjectSnippets snippets() {
        return snippets;
    }

    /**
     * Returns the project the snippet belongs to, without a request.
     *
     * @return the project
     */
    public Project project() {
        return snippets.project();
    }

    /**
     * Loads the snippet again by its id ({@code GET /projects/{id}/snippets/{snippet_id}}). This object is not changed.
     *
     * @return the snippet as GitLab holds it now
     * @throws IllegalStateException if the snippet is gone
     * @throws IOException if the transport fails
     */
    public Snippet refresh() throws IOException {
        final long id = id();
        return requirePresent(snippets.find(id), "Snippet " + id);
    }

    /**
     * Starts a change of the snippet. Nothing is sent until {@link SnippetUpdate#send()}.
     *
     * @return the update builder
     */
    public SnippetUpdate update() {
        return new SnippetUpdate(this);
    }

    /**
     * Deletes the snippet ({@code DELETE /projects/{id}/snippets/{snippet_id}}).
     *
     * @throws IOException if the transport fails
     */
    public void delete() throws IOException {
        snippets.gateway().delete(id());
    }

    /**
     * Returns the time the snippet was created.
     *
     * @return the creation time, or empty when GitLab gives none
     */
    public Optional<Instant> createdAt() {
        return Optional.ofNullable(response.createdAt());
    }

    /**
     * Returns the time the snippet was last updated.
     *
     * @return the time of the last update, or empty when GitLab gives none
     */
    public Optional<Instant> updatedAt() {
        return Optional.ofNullable(response.updatedAt());
    }

    /**
     * Returns the complete response this object was built from.
     *
     * @return the response record
     */
    public GitLabProjectSnippet response() {
        return response;
    }

    Snippet apply(final SnippetValues.Changes changes) throws IOException {
        return new Snippet(snippets, snippets.gateway().update(id(), changes));
    }
}
