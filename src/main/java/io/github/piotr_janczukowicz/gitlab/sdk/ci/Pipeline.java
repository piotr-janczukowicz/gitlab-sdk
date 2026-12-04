package io.github.piotr_janczukowicz.gitlab.sdk.ci;

import static io.github.piotr_janczukowicz.gitlab.sdk.internal.Resources.requirePresent;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCiVariable;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabPipelineStatus;
import io.github.piotr_janczukowicz.gitlab.api.pipelines.GitLabCiBridge;
import io.github.piotr_janczukowicz.gitlab.api.pipelines.GitLabCiPipelineWithMetadata;
import io.github.piotr_janczukowicz.gitlab.api.pipelines.GitLabTestReportSummaryEntity;
import io.github.piotr_janczukowicz.gitlab.sdk.Project;
import io.github.piotr_janczukowicz.gitlab.sdk.internal.Internals;
import java.io.IOException;
import java.time.Instant;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * A pipeline of a {@link Project}, as GitLab returned it. The object is immutable: it keeps the data of the moment it
 * was loaded, and {@link #response()} gives the complete response for every field the accessors here do not cover.
 * GitLab lists, creates, retries and cancels a pipeline with smaller records, so every pipeline is loaded with
 * {@code GET /projects/{id}/pipelines/{pipeline_id}} and all of them have the same shape.
 */
public final class Pipeline {

    private final Project project;
    private final GitLabCiPipelineWithMetadata response;

    /**
     * Wraps a response. Applications normally get this object from the object that owns it; call the constructor only
     * to wrap a response that was loaded some other way.
     *
     * @param project the project the object belongs to
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public Pipeline(final Project project, final GitLabCiPipelineWithMetadata response) {
        this.project = requireNonNull(project, "project");
        this.response = requireNonNull(response, "response");
    }

    /**
     * Returns the project the pipeline belongs to.
     *
     * @return the project
     */
    public Project project() {
        return project;
    }

    /**
     * Returns the pipeline id, unique within the GitLab instance.
     *
     * @return the id
     */
    public long id() {
        return requireNonNull(response.id(), "id");
    }

    /**
     * Returns the pipeline status as the client decoded it. The client maps a status it does not know to its own
     * {@code UNRECOGNIZED} constant.
     *
     * @return the status
     */
    public GitLabPipelineStatus status() {
        return requireNonNull(response.status(), "status");
    }

    /**
     * Returns the branch or tag the pipeline ran for.
     *
     * @return the ref, or empty when GitLab does not return one
     */
    public Optional<String> ref() {
        return Optional.ofNullable(response.ref());
    }

    /**
     * Returns the commit the pipeline ran for.
     *
     * @return the commit SHA, or empty when GitLab does not return one
     */
    public Optional<String> sha() {
        return Optional.ofNullable(response.sha());
    }

    /**
     * Returns the address of the pipeline in the GitLab web interface.
     *
     * @return the URL, or empty when GitLab does not return one
     */
    public Optional<String> webUrl() {
        return Optional.ofNullable(response.webUrl());
    }

    /**
     * Retries the failed jobs of the pipeline ({@code POST /projects/{id}/pipelines/{pipeline_id}/retry}) and loads the
     * pipeline again ({@code GET /projects/{id}/pipelines/{pipeline_id}}). This object is not changed.
     *
     * @return the pipeline as GitLab holds it afterwards
     * @throws IllegalStateException if GitLab no longer has the pipeline
     * @throws IOException if the transport fails
     */
    public Pipeline retry() throws IOException {
        gitLab().pipelines().retry(project.id(), id());
        return refresh();
    }

    /**
     * Cancels the running jobs of the pipeline ({@code POST /projects/{id}/pipelines/{pipeline_id}/cancel}) and loads
     * the pipeline again ({@code GET /projects/{id}/pipelines/{pipeline_id}}). This object is not changed.
     *
     * @return the pipeline as GitLab holds it afterwards
     * @throws IllegalStateException if GitLab no longer has the pipeline
     * @throws IOException if the transport fails
     */
    public Pipeline cancel() throws IOException {
        gitLab().pipelines().cancel(project.id(), id());
        return refresh();
    }

    /**
     * Lists the jobs of the pipeline ({@code GET /projects/{id}/pipelines/{pipeline_id}/jobs}). Pages are fetched only
     * as the stream is consumed; transport failures during iteration are {@link java.io.UncheckedIOException}.
     *
     * @return the jobs
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<Job> jobs() throws IOException {
        return gitLab().jobs().project().listPipelinesJobs(project.id(), id()).stream()
                .map(listed -> new Job(project, listed));
    }

    /**
     * Lists the trigger jobs of the pipeline, the jobs that start downstream pipelines ({@code GET
     * /projects/{id}/pipelines/{pipeline_id}/trigger_jobs}). Per GitLab's API description the older "bridges" operation
     * ({@code GET .../bridges}) is deprecated, so the SDK offers this one. Pages are fetched only as the stream is
     * consumed; transport failures during iteration are {@link java.io.UncheckedIOException}. The entries are the
     * core's records.
     *
     * @return the trigger jobs
     * @throws IOException if the first page cannot be loaded
     */
    public Stream<GitLabCiBridge> triggerJobs() throws IOException {
        return gitLab().pipelines().listTriggerJobs(project.id(), id()).stream();
    }

    /**
     * Lists the variables the pipeline was started with ({@code GET /projects/{id}/pipelines/{pipeline_id}/variables}).
     * The request is sent when this method is called; GitLab answers with one list, not pages. The values can be
     * secret: do not log them. The core's records print the value as {@code <redacted>}. What the core does for an
     * unauthorized call or an HTTP 404, and which permission GitLab requires, is not verified here.
     *
     * @return the variables, as the core's records
     * @throws IOException if the transport fails
     */
    public Stream<GitLabCiVariable> variables() throws IOException {
        return gitLab().pipelines().listVariables(project.id(), id()).stream();
    }

    /**
     * Loads the test report summary of the pipeline ({@code GET
     * /projects/{id}/pipelines/{pipeline_id}/test_report_summary}). The answer is the core's record; its totals are a
     * generic map, as the core types them.
     *
     * @return the summary, or empty when the core reports no summary (HTTP 404 per the core)
     * @throws IOException if the transport fails
     */
    public Optional<GitLabTestReportSummaryEntity> testReportSummary() throws IOException {
        return gitLab().pipelines().getTestReportSummary(project.id(), id());
    }

    /**
     * Deletes the pipeline ({@code DELETE /projects/{id}/pipelines/{pipeline_id}}).
     *
     * @throws IOException if the transport fails
     */
    public void delete() throws IOException {
        gitLab().pipelines().delete(project.id(), id());
    }

    /**
     * Loads the pipeline again ({@code GET /projects/{id}/pipelines/{pipeline_id}}). This object is not changed.
     *
     * @return the pipeline as GitLab holds it now
     * @throws IllegalStateException if GitLab no longer has the pipeline
     * @throws IOException if the transport fails
     */
    public Pipeline refresh() throws IOException {
        return requirePresent(project.pipeline(id()), "Pipeline " + id());
    }

    /**
     * Returns the time the pipeline was created.
     *
     * @return the creation time, or empty when GitLab gives none
     */
    public Optional<Instant> createdAt() {
        return Optional.ofNullable(response.createdAt());
    }

    /**
     * Returns the time the pipeline was last updated.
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
    public GitLabCiPipelineWithMetadata response() {
        return response;
    }

    private GitLab gitLab() {
        return Internals.gitLab(project);
    }
}
