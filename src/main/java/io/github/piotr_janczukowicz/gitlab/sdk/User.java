package io.github.piotr_janczukowicz.gitlab.sdk;

import static io.github.piotr_janczukowicz.gitlab.sdk.internal.Resources.requirePresent;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNotBlank;

import io.github.piotr_janczukowicz.gitlab.api.projects.GitLabUserProjectsListFilter;
import io.github.piotr_janczukowicz.gitlab.api.users.GitLabUserAssociationsCount;
import io.github.piotr_janczukowicz.gitlab.api.users.GitLabUserProfile;
import io.github.piotr_janczukowicz.gitlab.sdk.internal.Internals;
import java.io.IOException;
import java.time.Instant;
import java.util.Optional;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

/**
 * A GitLab user. The object is immutable and is either loaded or a handle. A loaded user holds GitLab's profile, and
 * {@link #response()} gives the complete response for every field the accessors here do not cover. A handle, such as
 * the author of a snippet, holds only the id and the username: {@link #id()}, {@link #username()}, the listings and
 * {@link #find()} work on it, and {@link #createdAt()} and {@link #response()} throw {@link IllegalStateException}
 * until {@link #find()} loads the user.
 */
public final class User {

    static {
        Internals.registerUserFactory(
                (sdk, id, username) -> new User(sdk, id, requireNotBlank(username, "username"), null));
    }

    private final GitLabSdk sdk;
    private final long id;
    private final String username;
    private final @Nullable GitLabUserProfile response;

    /**
     * Wraps a response. Applications normally get this object from {@link GitLabSdk#user(long)} or
     * {@link Me#profile()}; call the constructor only to wrap a response that was loaded some other way.
     *
     * @param sdk the SDK that makes the calls
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public User(final GitLabSdk sdk, final GitLabUserProfile response) {
        this(
                sdk,
                requireNonNull(requireNonNull(response, "response").id(), "id"),
                requireNonNull(response.username(), "username"),
                response);
    }

    private User(
            final GitLabSdk sdk, final long id, final String username, final @Nullable GitLabUserProfile response) {
        this.sdk = requireNonNull(sdk, "sdk");
        this.id = id;
        this.username = username;
        this.response = response;
    }

    /**
     * Returns the numeric id.
     *
     * @return the id
     */
    public long id() {
        return id;
    }

    /**
     * Returns the username.
     *
     * @return the username
     */
    public String username() {
        return username;
    }

    /**
     * Loads the user ({@code GET /users/{id}}). This object is not changed.
     *
     * @return the loaded user, or empty when GitLab answers HTTP 404
     * @throws IOException if the transport fails
     */
    public Optional<User> find() throws IOException {
        return sdk.user(id);
    }

    /**
     * Loads the user again ({@code GET /users/{id}}), or for the first time when this is a handle. This object is not
     * changed.
     *
     * @return the loaded user
     * @throws IllegalStateException if GitLab no longer has the user
     * @throws IOException if the transport fails
     */
    public User refresh() throws IOException {
        return requirePresent(find(), "User " + id);
    }

    /**
     * Counts the groups, projects, issues and merge requests associated with the user ({@code GET
     * /users/{id}/associations_count}). Per GitLab's API description, administrators can query any user and other users
     * only themselves; the SDK does not check this, so for anyone else GitLab's refusal reaches the caller as the
     * client's exception.
     *
     * @return the counts, or empty when GitLab answers HTTP 404
     * @throws IOException if the transport fails
     */
    public Optional<GitLabUserAssociationsCount> associationsCount() throws IOException {
        return sdk.gitLab().users().getAssociationsCount(id());
    }

    /**
     * Lists the personal projects of the user ({@code GET /users/{user_id}/projects}): per GitLab's API description
     * only the projects in the user's personal namespace, not group projects, and a private profile gives an empty
     * list. Each project is loaded ({@code GET /projects/{id}}) as the stream reaches it, and one that is gone by then
     * is skipped. The filter's {@code owned}, {@code starred} and {@code membership} flags have the meaning they have
     * for {@link GitLabSdk#projects()}; GitLab's API description does not say here whether they refer to the user or to
     * the account of the client. The stream is lazy and can be used once.
     *
     * @param filter the query parameters of the client
     * @return the projects
     * @throws NullPointerException if {@code filter} is {@code null}
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<Project> projects(final GitLabUserProjectsListFilter filter) throws IOException {
        return sdk.loadProjects(
                sdk
                        .gitLab()
                        .projects()
                        .instance()
                        .list(String.valueOf(id()), requireNonNull(filter, "filter"))
                        .stream());
    }

    /**
     * Lists the projects the user starred ({@code GET /users/{user_id}/starred_projects}), loaded one by one as
     * described at {@link #projects(GitLabUserProjectsListFilter)}. The GitLab documentation page for this call was not
     * read, so its default order is not stated here. The stream is lazy and can be used once.
     *
     * @return the projects
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<Project> starredProjects() throws IOException {
        return sdk.loadProjects(
                sdk.gitLab().projects().instance().listUsersStarredProjects(String.valueOf(id())).stream());
    }

    /**
     * Returns the time the user was created.
     *
     * @return the creation time, or empty when GitLab gives none
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public Optional<Instant> createdAt() {
        return Optional.ofNullable(response().createdAt());
    }

    /**
     * Returns the complete response.
     *
     * @return the response record
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public GitLabUserProfile response() {
        if (response == null) {
            throw new IllegalStateException("User " + username + " is not loaded; call find()");
        }
        return response;
    }
}
