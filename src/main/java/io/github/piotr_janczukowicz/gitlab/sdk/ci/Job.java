package io.github.piotr_janczukowicz.gitlab.sdk.ci;

import static io.github.piotr_janczukowicz.gitlab.sdk.internal.Resources.requirePresent;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNotBlank;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCiJob;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCiPipelineBasic;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabJobStatus;
import io.github.piotr_janczukowicz.gitlab.api.jobs.GitLabProjectJobsCancelPayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.jobs.GitLabProjectJobsPlayPayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.jobs.GitLabProjectJobsRetryPayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.jobsartifacts.GitLabCiJobArtifactEntry;
import io.github.piotr_janczukowicz.gitlab.api.jobsartifacts.GitLabProjectJobsArtifactsListTreeFilterBuilder;
import io.github.piotr_janczukowicz.gitlab.sdk.Project;
import io.github.piotr_janczukowicz.gitlab.sdk.internal.Internals;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Optional;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

/**
 * A job of a {@link Project}. The object is immutable and is either loaded or a handle; it keeps the data of the moment
 * it was built. A loaded job holds GitLab's full job, and {@link #response()} gives the complete response for every
 * field the accessors here do not cover. A handle, such as a job a runner lists, holds the summary GitLab listed it
 * with: the accessors, the actions and {@link #find()} work on it, and {@link #response()} throws
 * {@link IllegalStateException} until {@link #find()} loads the job.
 */
public final class Job {

    static {
        Internals.registerJobFactory((project, summary) -> new Job(
                project,
                requireNonNull(summary.id(), "id"),
                summary.name(),
                summary.status(),
                summary.stage(),
                summary.pipeline(),
                summary.createdAt(),
                null));
    }

    private final Project project;
    private final long id;
    private final @Nullable String name;
    private final @Nullable GitLabJobStatus status;
    private final @Nullable String stage;
    private final @Nullable GitLabCiPipelineBasic pipeline;
    private final @Nullable Instant createdAt;
    private final @Nullable GitLabCiJob response;

    /**
     * Wraps a response. Applications normally get this object from the object that owns it; call the constructor only
     * to wrap a response that was loaded some other way.
     *
     * @param project the project the object belongs to
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public Job(final Project project, final GitLabCiJob response) {
        this(
                project,
                requireNonNull(requireNonNull(response, "response").id(), "id"),
                response.name(),
                response.status(),
                response.stage(),
                response.pipeline(),
                response.createdAt(),
                response);
    }

    private Job(
            final Project project,
            final long id,
            final @Nullable String name,
            final @Nullable GitLabJobStatus status,
            final @Nullable String stage,
            final @Nullable GitLabCiPipelineBasic pipeline,
            final @Nullable Instant createdAt,
            final @Nullable GitLabCiJob response) {
        this.project = requireNonNull(project, "project");
        this.id = id;
        this.name = name;
        this.status = status;
        this.stage = stage;
        this.pipeline = pipeline;
        this.createdAt = createdAt;
        this.response = response;
    }

    /**
     * Returns the project the job belongs to.
     *
     * @return the project
     */
    public Project project() {
        return project;
    }

    /**
     * Returns the job id, unique within the GitLab instance.
     *
     * @return the id
     */
    public long id() {
        return id;
    }

    /**
     * Returns the job name.
     *
     * @return the name
     * @throws IllegalStateException if this is a handle whose summary had no name and that was not loaded with
     *     {@link #find()}
     */
    public String name() {
        return requireHeld(name, "name");
    }

    /**
     * Returns the job status as the client decoded it. The client maps a status it does not know to its own
     * {@code UNRECOGNIZED} constant.
     *
     * @return the status
     * @throws IllegalStateException if this is a handle whose summary had no status and that was not loaded with
     *     {@link #find()}
     */
    public GitLabJobStatus status() {
        return requireHeld(status, "status");
    }

    /**
     * Returns the stage the job belongs to.
     *
     * @return the stage, or empty when GitLab does not return one
     */
    public Optional<String> stage() {
        return Optional.ofNullable(stage);
    }

    /**
     * Loads the pipeline the job belongs to ({@code GET /projects/{id}/pipelines/{pipeline_id}}), by the pipeline id in
     * the job's response.
     *
     * @return the pipeline, or empty when the job response names none or GitLab answers HTTP 404
     * @throws IOException if the transport fails
     */
    public Optional<Pipeline> pipeline() throws IOException {
        if (pipeline == null || pipeline.id() == null) {
            return Optional.empty();
        }
        return project.pipeline(pipeline.id());
    }

    /**
     * Retries the job ({@code POST /projects/{id}/jobs/{job_id}/retry}). This object is not changed.
     *
     * @return the new job GitLab started
     * @throws IOException if the transport fails
     */
    public Job retry() throws IOException {
        return new Job(
                project,
                gitLab().jobs()
                        .project()
                        .retry(
                                project.id(),
                                id(),
                                GitLabProjectJobsRetryPayloadBuilder.builder().build()));
    }

    /**
     * Cancels the job ({@code POST /projects/{id}/jobs/{job_id}/cancel}). This object is not changed.
     *
     * @return the job as GitLab returned it after the change
     * @throws IOException if the transport fails
     */
    public Job cancel() throws IOException {
        return new Job(
                project,
                gitLab().jobs()
                        .project()
                        .cancel(
                                project.id(),
                                id(),
                                GitLabProjectJobsCancelPayloadBuilder.builder().build()));
    }

    /**
     * Starts a manual job ({@code POST /projects/{id}/jobs/{job_id}/play}) and loads it again ({@code GET
     * /projects/{id}/jobs/{job_id}}), because GitLab answers the play with a smaller record. This object is not
     * changed.
     *
     * @return the job as GitLab holds it afterwards
     * @throws IllegalStateException if GitLab no longer has the job
     * @throws IOException if the transport fails
     */
    public Job play() throws IOException {
        gitLab().jobs()
                .project()
                .play(
                        project.id(),
                        id(),
                        GitLabProjectJobsPlayPayloadBuilder.builder().build());
        return refresh();
    }

    /**
     * Erases the job's artifacts and trace ({@code POST /projects/{id}/jobs/{job_id}/erase}). This object is not
     * changed.
     *
     * @return the job as GitLab returned it after the change
     * @throws IOException if the transport fails
     */
    public Job erase() throws IOException {
        return new Job(project, gitLab().jobs().project().erase(project.id(), id()));
    }

    /**
     * Downloads the artifacts archive of the job into a file ({@code GET /projects/{id}/jobs/{job_id}/artifacts}). The
     * file is moved onto {@code target} only when the download is complete, so {@code target} never holds a partial
     * download; an existing file is replaced and the directory of {@code target} must exist.
     *
     * @param target the file to write
     * @return {@code target}
     * @throws NullPointerException if {@code target} is {@code null}
     * @throws IllegalArgumentException if {@code target} has no parent directory
     * @throws IOException if the transport fails or the file cannot be written
     */
    public Path downloadArtifacts(final Path target) throws IOException {
        return gitLab().jobsArtifacts().get(project.id(), id(), requireNonNull(target, "target"));
    }

    /**
     * Downloads the artifacts archive of the job into a stream ({@code GET /projects/{id}/jobs/{job_id}/artifacts}).
     * The stream is not closed and may hold a partial body when the transfer fails.
     *
     * @param out the stream to write to
     * @return the number of bytes written
     * @throws NullPointerException if {@code out} is {@code null}
     * @throws IOException if the transport fails or the stream cannot be written
     */
    public long downloadArtifacts(final OutputStream out) throws IOException {
        return gitLab().jobsArtifacts().get(project.id(), id(), requireNonNull(out, "out"));
    }

    /**
     * Lists the root of the artifacts of the job ({@code GET /projects/{id}/jobs/{job_id}/artifacts/tree}). The client
     * fetches the first page eagerly when this method is called, so a failure of that request is thrown here; later
     * pages are fetched as the stream is consumed. The entries are the client's records, and no filter is sent. The
     * stream is lazy and can be used once.
     *
     * @return the entries
     * @throws IOException if the transport fails
     */
    public Stream<GitLabCiJobArtifactEntry> artifactTree() throws IOException {
        return gitLab().jobsArtifacts().listTree(project.id(), id()).stream();
    }

    /**
     * Lists a directory of the artifacts of the job ({@code GET
     * /projects/{id}/jobs/{job_id}/artifacts/tree?path=...&recursive=...}). The client fetches the first page eagerly
     * when this method is called, so a failure of that request is thrown here; later pages are fetched as the stream is
     * consumed. Use {@link #artifactTree()} for the root. The stream is lazy and can be used once.
     *
     * @param path the directory within the artifacts; not blank
     * @param isRecursive whether to list nested directories too
     * @return the entries
     * @throws IllegalArgumentException if {@code path} is blank
     * @throws IOException if the transport fails
     */
    public Stream<GitLabCiJobArtifactEntry> artifactTree(final String path, final boolean isRecursive)
            throws IOException {
        requireNotBlank(path, "path");
        return gitLab()
                .jobsArtifacts()
                .listTree(
                        project.id(),
                        id(),
                        GitLabProjectJobsArtifactsListTreeFilterBuilder.builder()
                                .path(path)
                                .recursive(isRecursive)
                                .build())
                .stream();
    }

    /**
     * Keeps the artifacts of the job, which otherwise expire ({@code POST
     * /projects/{id}/jobs/{job_id}/artifacts/keep}). This object is not changed.
     *
     * @return the job as GitLab returned it after the change
     * @throws IOException if the transport fails
     */
    public Job keepArtifacts() throws IOException {
        return new Job(project, gitLab().jobsArtifacts().keep(project.id(), id()));
    }

    /**
     * Deletes the artifacts of the job ({@code DELETE /projects/{id}/jobs/{job_id}/artifacts}). The job and its trace
     * stay; see {@link #erase()} to remove those too.
     *
     * @throws IOException if the transport fails
     */
    public void deleteArtifacts() throws IOException {
        gitLab().jobsArtifacts().delete(project.id(), id());
    }

    /**
     * Loads the job ({@code GET /projects/{id}/jobs/{job_id}}). This object is not changed.
     *
     * @return the loaded job, or empty when GitLab answers HTTP 404
     * @throws IOException if the transport fails
     */
    public Optional<Job> find() throws IOException {
        return project.job(id);
    }

    /**
     * Loads the job again ({@code GET /projects/{id}/jobs/{job_id}}), or for the first time when this is a handle. This
     * object is not changed.
     *
     * @return the job as GitLab holds it now
     * @throws IllegalStateException if GitLab no longer has the job
     * @throws IOException if the transport fails
     */
    public Job refresh() throws IOException {
        return requirePresent(find(), "Job " + id);
    }

    /**
     * Returns the time the job was created.
     *
     * @return the creation time, or empty when GitLab gives none
     */
    public Optional<Instant> createdAt() {
        return Optional.ofNullable(createdAt);
    }

    /**
     * Returns the complete response this object was built from.
     *
     * @return the response record
     * @throws IllegalStateException if this is a handle that was not loaded with {@link #find()}
     */
    public GitLabCiJob response() {
        if (response == null) {
            throw notLoaded();
        }
        return response;
    }

    private GitLab gitLab() {
        return Internals.gitlab(project);
    }

    private <T> T requireHeld(final @Nullable T value, final String field) {
        if (value == null && response == null) {
            throw notLoaded();
        }
        return requireNonNull(value, field);
    }

    private IllegalStateException notLoaded() {
        return new IllegalStateException("Job " + id + " is not loaded; call find()");
    }
}
