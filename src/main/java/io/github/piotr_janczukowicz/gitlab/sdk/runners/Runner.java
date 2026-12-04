package io.github.piotr_janczukowicz.gitlab.sdk.runners;

import static io.github.piotr_janczukowicz.gitlab.sdk.internal.Resources.requirePresent;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCiResetTokenResult;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCiRunnerManager;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabRunnerType;
import io.github.piotr_janczukowicz.gitlab.api.runners.GitLabCiJobBasicWithProject;
import io.github.piotr_janczukowicz.gitlab.api.runners.GitLabCiRunnerDetails;
import io.github.piotr_janczukowicz.gitlab.api.runners.GitLabInstanceRunnersUpdatePayload;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.gitlab.sdk.Project;
import io.github.piotr_janczukowicz.gitlab.sdk.internal.Internals;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.Stream;

/**
 * A runner, as GitLab returned it. The object is immutable: it keeps the data of the moment it was loaded, and
 * {@link #response()} gives the complete response of {@code GET /runners/{id}}. A runner that came from a project or
 * group list is loaded again, because the list holds only a summary: one extra request per item.
 *
 * <p>One class serves the instance, group and project runners, and a runner can be enabled in several projects, so
 * unlike most objects of this SDK a runner has no parent navigation: it does not offer a method that returns a project
 * or group. {@link #update()}, {@link #delete()}, {@link #managers()}, {@link #jobs()} and
 * {@link #resetAuthenticationToken()} always use the global runner id, even for a runner that came from a group list.
 * Runner registration, verification, the instance-level runner administration, runner creation through the
 * authenticated user, and the group runner get and delete are not wrapped; use the core client for them.
 */
public final class Runner {

    private final GitLabSdk sdk;
    private final GitLabCiRunnerDetails response;

    /**
     * Wraps a response. Applications normally get this object from {@link GitLabSdk#runner(long)}, a project or a
     * group; call the constructor only to wrap a response that was loaded some other way.
     *
     * @param sdk the SDK whose client the runner calls
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public Runner(final GitLabSdk sdk, final GitLabCiRunnerDetails response) {
        this.sdk = requireNonNull(sdk, "sdk");
        this.response = requireNonNull(response, "response");
    }

    /**
     * Returns the id of the runner, which addresses it in the requests.
     *
     * @return the id
     */
    public long id() {
        return requireNonNull(response.id(), "id");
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
     * Returns the name the runner reports.
     *
     * @return the name, or empty when GitLab sent none
     */
    public Optional<String> name() {
        return Optional.ofNullable(response.name());
    }

    /**
     * Returns the runner type as the client decoded it. The client maps a type it does not know to its own
     * {@code UNRECOGNIZED} constant.
     *
     * @return the runner type, or empty when GitLab sends none
     */
    public Optional<GitLabRunnerType> type() {
        return Optional.ofNullable(response.runnerType());
    }

    /**
     * Tells whether the runner is online.
     *
     * @return {@code true} if GitLab reports it as online; {@code false} also when the flag is absent
     */
    public boolean isOnline() {
        return Boolean.TRUE.equals(response.online());
    }

    /**
     * Tells whether the runner is paused.
     *
     * @return {@code true} if GitLab reports it as paused; {@code false} also when the flag is absent
     */
    public boolean isPaused() {
        return Boolean.TRUE.equals(response.paused());
    }

    /**
     * Returns the status as GitLab spells it, such as {@code online}, {@code offline}, {@code stale} or
     * {@code never_contacted}.
     *
     * @return the raw status
     */
    public String status() {
        return requireNonNull(response.status(), "status");
    }

    /**
     * Returns the tags of the runner, the response's {@code tag_list}, in the order GitLab sent them.
     *
     * @return the tags as an immutable list, empty when GitLab sent none
     */
    public List<String> tags() {
        return Optional.ofNullable(response.tagList()).map(List::copyOf).orElse(List.of());
    }

    /**
     * Returns the time the runner last contacted GitLab.
     *
     * @return the time, or empty when GitLab sent none
     */
    public Optional<Instant> contactedAt() {
        return Optional.ofNullable(response.contactedAt());
    }

    /**
     * Starts a change of the runner. Nothing is sent until {@link RunnerUpdate#send()}.
     *
     * @return the update builder
     */
    public RunnerUpdate update() {
        return new RunnerUpdate(this);
    }

    /**
     * Loads the runner again ({@code GET /runners/{id}}). This object is not changed.
     *
     * @return the runner as GitLab holds it now
     * @throws IllegalStateException if the runner is gone
     * @throws IOException if the transport fails
     */
    public Runner refresh() throws IOException {
        final long runnerId = id();
        return requirePresent(sdk.runner(runnerId), "Runner " + runnerId);
    }

    /**
     * Deletes the runner ({@code DELETE /runners/{id}}). This removes the runner everywhere, from every project and
     * group it is enabled in; to stop one project from using it, use {@link Project#disableRunner(long)}.
     *
     * @throws IOException if the transport fails
     */
    public void delete() throws IOException {
        gitLab().runners().instance().deleteById(id());
    }

    /**
     * Lists the managers of the runner ({@code GET /runners/{id}/managers}). The core's records are passed through.
     *
     * @return the managers, as an immutable list
     * @throws IOException if the transport fails
     */
    public List<GitLabCiRunnerManager> managers() throws IOException {
        return List.copyOf(gitLab().runners().instance().listManagers(id()));
    }

    /**
     * Lists the jobs the runner processed ({@code GET /runners/{id}/jobs}). The core's records are passed through.
     * Pages are fetched only as the stream is consumed; transport failures during iteration are
     * {@link java.io.UncheckedIOException}.
     *
     * @return the jobs
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<GitLabCiJobBasicWithProject> jobs() throws IOException {
        return gitLab().runners().instance().listJobs(id()).stream();
    }

    /**
     * Resets the authentication token of the runner ({@code POST /runners/{id}/reset_authentication_token}). The old
     * token stops working. The new token is a secret, so do not log it.
     *
     * @return the token as GitLab returns it
     * @throws IOException if the transport fails
     */
    public GitLabCiResetTokenResult resetAuthenticationToken() throws IOException {
        return gitLab().runners().instance().resetAuthenticationTokenById(id());
    }

    /**
     * Tells whether the runner picks up jobs without tags.
     *
     * @return {@code true} when the runner picks up jobs without tags; a missing value counts as {@code false}
     */
    public boolean runsUntagged() {
        return Boolean.TRUE.equals(response.runUntagged());
    }

    /**
     * Tells whether the runner is locked to its current projects.
     *
     * @return {@code true} when the runner is locked to its current projects; a missing value counts as {@code false}
     */
    public boolean isLocked() {
        return Boolean.TRUE.equals(response.locked());
    }

    /**
     * Returns the maximum job timeout in seconds.
     *
     * @return the maximum job timeout in seconds, or empty when the runner has none
     */
    public OptionalInt maximumTimeout() {
        return response.maximumTimeout() == null ? OptionalInt.empty() : OptionalInt.of(response.maximumTimeout());
    }

    /**
     * Returns the maintenance note.
     *
     * @return the maintenance note, or empty when the runner has none
     */
    public Optional<String> maintenanceNote() {
        return Optional.ofNullable(response.maintenanceNote());
    }

    /**
     * Returns the time the runner was created.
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
    public GitLabCiRunnerDetails response() {
        return response;
    }

    Runner apply(final GitLabInstanceRunnersUpdatePayload payload) throws IOException {
        return new Runner(sdk, gitLab().runners().instance().update(id(), payload));
    }

    private GitLab gitLab() {
        return Internals.gitLab(sdk);
    }
}
