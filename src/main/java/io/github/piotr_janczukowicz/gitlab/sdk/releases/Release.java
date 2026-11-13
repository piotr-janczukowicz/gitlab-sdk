package io.github.piotr_janczukowicz.gitlab.sdk.releases;

import static io.github.piotr_janczukowicz.gitlab.sdk.internal.Resources.requirePresent;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNotBlank;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabRelease;
import io.github.piotr_janczukowicz.gitlab.api.releaselinks.GitLabProjectReleaseLinksCreatePayload;
import io.github.piotr_janczukowicz.gitlab.api.releaselinks.GitLabProjectReleaseLinksCreatePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.releases.GitLabProjectReleasesUpdatePayload;
import io.github.piotr_janczukowicz.gitlab.sdk.Project;
import io.github.piotr_janczukowicz.gitlab.sdk.internal.Handles;
import io.github.piotr_janczukowicz.gitlab.sdk.internal.Internals;
import io.github.piotr_janczukowicz.gitlab.sdk.milestones.AnyMilestone;
import io.github.piotr_janczukowicz.gitlab.sdk.milestones.GroupMilestone;
import io.github.piotr_janczukowicz.gitlab.sdk.milestones.Milestone;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * A release of a {@link Project}, as GitLab returned it. A release is addressed by the name of its tag, which may
 * contain slashes such as {@code v1.0/rc}; the client encodes it. The object is immutable: it keeps the data of the
 * moment it was loaded, and {@link #response()} gives the complete response for every field the accessors here do not
 * cover, such as the milestones, the assets and the evidences.
 */
public final class Release {

    private final Project project;
    private final GitLabRelease response;

    /**
     * Wraps a response. Applications normally get this object from the object that owns it; call the constructor only
     * to wrap a response that was loaded some other way.
     *
     * @param project the project the object belongs to
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public Release(final Project project, final GitLabRelease response) {
        this.project = requireNonNull(project, "project");
        this.response = requireNonNull(response, "response");
    }

    /**
     * Returns the project the release belongs to.
     *
     * @return the project
     */
    public Project project() {
        return project;
    }

    /**
     * Returns the name of the tag the release is made for, which may contain slashes.
     *
     * @return the tag name
     */
    public String tagName() {
        return requireNonNull(response.tagName(), "tagName");
    }

    /**
     * Returns the name of the release.
     *
     * @return the name, or empty when GitLab sent none
     */
    public Optional<String> name() {
        return Optional.ofNullable(response.name());
    }

    /**
     * Returns the description (the release notes).
     *
     * @return the description, or empty when GitLab sent none
     */
    public Optional<String> description() {
        return Optional.ofNullable(response.description());
    }

    /**
     * Returns the time the release is or was published.
     *
     * @return the time, or empty when GitLab sent none
     */
    public Optional<Instant> releasedAt() {
        return Optional.ofNullable(response.releasedAt());
    }

    /**
     * Tells whether the release is an upcoming one: its release time lies in the future.
     *
     * @return {@code true} if GitLab reports the release as upcoming; {@code false} also when the flag is absent
     */
    public boolean isUpcoming() {
        return Boolean.TRUE.equals(response.upcomingRelease());
    }

    /**
     * Starts a change of the name, description, release time or milestones. Nothing is sent until
     * {@link ReleaseUpdate#send()}.
     *
     * @return the update builder
     */
    public ReleaseUpdate update() {
        return new ReleaseUpdate(this);
    }

    /**
     * Asks GitLab to collect new evidence for the release ({@code POST /projects/{id}/releases/{tag_name}/evidence}).
     * GitLab answers with the release.
     *
     * @return the release as GitLab returned it; this object is not changed
     * @throws IOException if the transport fails
     */
    public Release collectEvidence() throws IOException {
        return new Release(project, gitLab().releases().evidence(project.id(), tagName()));
    }

    /**
     * Lists the links of the release ({@code GET /projects/{id}/releases/{tag_name}/assets/links}). The stream is lazy
     * and can be used once.
     *
     * @return the links
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<ReleaseLink> links() throws IOException {
        return gitLab().releaseLinks().list(project.id(), tagName()).stream()
                .map(listed -> new ReleaseLink(this, listed));
    }

    /**
     * Loads a link of the release ({@code GET /projects/{id}/releases/{tag_name}/assets/links/{link_id}}).
     *
     * @param linkId the id of the link
     * @return the link, or empty when GitLab answers HTTP 404
     * @throws IOException if the transport fails
     */
    public Optional<ReleaseLink> link(final long linkId) throws IOException {
        return gitLab().releaseLinks()
                .get(project.id(), tagName(), linkId)
                .map(loaded -> new ReleaseLink(this, loaded));
    }

    /**
     * Adds a link to the release ({@code POST /projects/{id}/releases/{tag_name}/assets/links}). GitLab gives the link
     * its default type; change it with {@link ReleaseLink#update()}.
     *
     * @param name the name of the link
     * @param url the URL of the link
     * @return the new link
     * @throws NullPointerException if an argument is {@code null}
     * @throws IllegalArgumentException if an argument is blank
     * @throws IOException if the transport fails
     */
    public ReleaseLink createLink(final String name, final String url) throws IOException {
        return createLink(GitLabProjectReleaseLinksCreatePayloadBuilder.builder()
                .name(requireNotBlank(name, "name"))
                .url(requireNotBlank(url, "url"))
                .build());
    }

    /**
     * Adds a link to the release from the client's payload ({@code POST
     * /projects/{id}/releases/{tag_name}/assets/links}), for the fields the SDK does not wrap, such as the type, the
     * direct asset path and the file path.
     *
     * @param payload the request body
     * @return the new link
     * @throws NullPointerException if {@code payload} is {@code null}
     * @throws IOException if the transport fails
     */
    public ReleaseLink createLink(final GitLabProjectReleaseLinksCreatePayload payload) throws IOException {
        return new ReleaseLink(
                this, gitLab().releaseLinks().create(project.id(), tagName(), requireNonNull(payload, "payload")));
    }

    /**
     * Deletes the release ({@code DELETE /projects/{id}/releases/{tag_name}}). The tag stays.
     *
     * @throws IOException if the transport fails
     */
    public void delete() throws IOException {
        gitLab().releases().delete(project.id(), tagName());
    }

    /**
     * Loads the release again ({@code GET /projects/{id}/releases/{tag_name}}). This object is not changed.
     *
     * @return the release as GitLab holds it now
     * @throws IllegalStateException if GitLab no longer has the release
     * @throws IOException if the transport fails
     */
    public Release refresh() throws IOException {
        return requirePresent(project.release(tagName()), "Release " + tagName());
    }

    /**
     * Returns the milestones the release belongs to: a {@link Milestone} of the project, or a {@link GroupMilestone}
     * whose group is a handle. GitLab sends every field of each milestone with the release, so each milestone is loaded
     * and no request is made; the issue counts it adds stay in {@link #response()}.
     *
     * @return an unmodifiable list of the milestones the release belongs to, empty when there are none
     */
    public List<AnyMilestone> milestones() {
        return Handles.milestones(project, response.milestones());
    }

    /**
     * Returns the time the release was created.
     *
     * @return the creation time, or empty when GitLab gives none
     */
    public Optional<Instant> createdAt() {
        return Optional.ofNullable(response.createdAt());
    }

    /**
     * Returns the complete response this object was built from.
     *
     * @return the response record
     */
    public GitLabRelease response() {
        return response;
    }

    Release apply(final GitLabProjectReleasesUpdatePayload payload) throws IOException {
        return new Release(project, gitLab().releases().update(project.id(), tagName(), payload));
    }

    private GitLab gitLab() {
        return Internals.gitlab(project);
    }
}
