package io.github.piotr_janczukowicz.gitlab.sdk.ci;

import static io.github.piotr_janczukowicz.gitlab.sdk.ci.CiFixtures.job;
import static io.github.piotr_janczukowicz.gitlab.sdk.ci.CiFixtures.pipeline;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCiJob;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCiJobBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCiPipelineBasicBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabJobStatus;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabPipelineStatus;
import io.github.piotr_janczukowicz.gitlab.api.runners.GitLabCiJobBasicWithProject;
import io.github.piotr_janczukowicz.gitlab.api.runners.GitLabCiJobBasicWithProjectBuilder;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.gitlab.sdk.Project;
import io.github.piotr_janczukowicz.gitlab.sdk.internal.Internals;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;

@UnitTest
class JobHandleTest {

    private static final String ID = "my-group/my-project";
    private static final long JOB_ID = 4L;

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);
    private final Project project = GitLabSdk.of(gitLab).project(ID);
    private final GitLabCiJobBasicWithProject summary = GitLabCiJobBasicWithProjectBuilder.builder()
            .id(JOB_ID)
            .name("build")
            .status(GitLabJobStatus.SUCCESS)
            .stage("test")
            .createdAt(Instant.parse("2026-01-02T03:04:05Z"))
            .pipeline(GitLabCiPipelineBasicBuilder.builder().id(9L).build())
            .build();

    @Test
    void accessors_shouldReturnSummaryValues_whenJobIsAHandle() {
        final Job handle = Internals.jobHandle(project, summary);

        final long id = handle.id();

        assertSoftly(softly -> {
            softly.assertThat(id).isEqualTo(JOB_ID);
            softly.assertThat(handle.project()).isSameAs(project);
            softly.assertThat(handle.name()).isEqualTo("build");
            softly.assertThat(handle.status()).isEqualTo(GitLabJobStatus.SUCCESS);
            softly.assertThat(handle.stage()).contains("test");
            softly.assertThat(handle.createdAt()).contains(Instant.parse("2026-01-02T03:04:05Z"));
        });
    }

    @Test
    void response_shouldThrowIllegalStateException_whenJobIsAHandle() {
        final Job handle = Internals.jobHandle(project, summary);

        final Throwable thrown = catchThrowable(handle::response);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessage("Job 4 is not loaded; call find()");
    }

    @Test
    void pipeline_shouldLoadBySummaryPipelineId_whenJobIsAHandle() throws IOException {
        when(gitLab.pipelines().get(ID, 9L)).thenReturn(Optional.of(pipeline(9L, GitLabPipelineStatus.SUCCESS)));
        final Job handle = Internals.jobHandle(project, summary);

        final Optional<Pipeline> found = handle.pipeline();

        assertThat(found.map(Pipeline::id)).contains(9L);
    }

    @Test
    void find_shouldReturnLoadedJob_whenGitLabHasIt() throws IOException {
        final GitLabCiJob loaded = job(JOB_ID, "build", GitLabJobStatus.SUCCESS);
        when(gitLab.jobs().project().get(ID, JOB_ID)).thenReturn(Optional.of(loaded));
        final Job handle = Internals.jobHandle(project, summary);

        final Optional<Job> found = handle.find();

        assertThat(found.map(Job::response)).containsSame(loaded);
    }

    @Test
    void find_shouldReturnEmpty_whenGitLabAnswers404() throws IOException {
        when(gitLab.jobs().project().get(ID, JOB_ID)).thenReturn(Optional.empty());
        final Job handle = Internals.jobHandle(project, summary);

        final Optional<Job> found = handle.find();

        assertThat(found).isEmpty();
    }

    @Test
    void refresh_shouldLoad_whenJobIsAHandle() throws IOException {
        final GitLabCiJob loaded = job(JOB_ID, "build", GitLabJobStatus.SUCCESS);
        when(gitLab.jobs().project().get(ID, JOB_ID)).thenReturn(Optional.of(loaded));
        final Job handle = Internals.jobHandle(project, summary);

        final Job refreshed = handle.refresh();

        assertThat(refreshed.response()).isSameAs(loaded);
    }

    @Test
    void jobHandle_shouldMakeNoRequest_whenBuilt() {
        final GitLab client = mock(GitLab.class);
        final Project quiet = GitLabSdk.of(client).project(ID);

        final Job handle = Internals.jobHandle(quiet, summary);

        assertThat(handle.id()).isEqualTo(JOB_ID);
        verifyNoInteractions(client);
    }

    @Test
    void name_shouldThrowIllegalStateException_whenHandleSummaryHasNoName() {
        final GitLabCiJobBasicWithProject withoutName =
                GitLabCiJobBasicWithProjectBuilder.builder().id(JOB_ID).build();
        final Job handle = Internals.jobHandle(project, withoutName);

        final Throwable thrown = catchThrowable(handle::name);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessage("Job 4 is not loaded; call find()");
    }

    @Test
    void status_shouldThrowIllegalStateException_whenHandleSummaryHasNoStatus() {
        final GitLabCiJobBasicWithProject withoutStatus =
                GitLabCiJobBasicWithProjectBuilder.builder().id(JOB_ID).build();
        final Job handle = Internals.jobHandle(project, withoutStatus);

        final Throwable thrown = catchThrowable(handle::status);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessage("Job 4 is not loaded; call find()");
    }

    @Test
    void name_shouldThrowNullPointerException_whenLoadedJobHasNoName() {
        final GitLabCiJob withoutName = GitLabCiJobBuilder.builder()
                .id(JOB_ID)
                .status(GitLabJobStatus.SUCCESS)
                .build();
        final Job loaded = new Job(project, withoutName);

        final Throwable thrown = catchThrowable(loaded::name);

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("name");
    }

    @Test
    void status_shouldThrowNullPointerException_whenLoadedJobHasNoStatus() {
        final GitLabCiJob withoutStatus =
                GitLabCiJobBuilder.builder().id(JOB_ID).name("build").build();
        final Job loaded = new Job(project, withoutStatus);

        final Throwable thrown = catchThrowable(loaded::status);

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("status");
    }

    @Test
    void jobHandle_shouldThrowNullPointerException_whenSummaryHasNoId() {
        final GitLabCiJobBasicWithProject withoutId =
                GitLabCiJobBasicWithProjectBuilder.builder().name("build").build();

        final Throwable thrown = catchThrowable(() -> Internals.jobHandle(project, withoutId));

        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }
}
