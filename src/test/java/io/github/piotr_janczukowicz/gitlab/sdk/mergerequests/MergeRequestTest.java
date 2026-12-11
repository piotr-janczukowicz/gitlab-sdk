package io.github.piotr_janczukowicz.gitlab.sdk.mergerequests;

import static io.github.piotr_janczukowicz.gitlab.sdk.mergerequests.MergeRequestsFixtures.approvals;
import static io.github.piotr_janczukowicz.gitlab.sdk.mergerequests.MergeRequestsFixtures.mergeRequest;
import static io.github.piotr_janczukowicz.gitlab.sdk.mergerequests.MergeRequestsFixtures.note;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCiPipelineBasicBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCommitBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCommitDetailBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMergeRequest;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMergeRequestBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMergeRequestState;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabPipelineStatus;
import io.github.piotr_janczukowicz.gitlab.api.mergerequests.GitLabProjectMergeRequestsApprovePayload;
import io.github.piotr_janczukowicz.gitlab.api.mergerequests.GitLabProjectMergeRequestsApprovePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.mergerequests.GitLabProjectMergeRequestsGetFilter;
import io.github.piotr_janczukowicz.gitlab.api.mergerequests.GitLabProjectMergeRequestsMergePayload;
import io.github.piotr_janczukowicz.gitlab.api.mergerequests.GitLabProjectMergeRequestsMergePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.mergerequests.GitLabProjectMergeRequestsUpdatePayload;
import io.github.piotr_janczukowicz.gitlab.api.mergerequests.GitLabProjectMergeRequestsUpdateStateEvent;
import io.github.piotr_janczukowicz.gitlab.api.notes.GitLabProjectNotesCreateRequestsNotesPayload;
import io.github.piotr_janczukowicz.gitlab.api.pipelines.GitLabCiPipelineWithMetadataBuilder;
import io.github.piotr_janczukowicz.gitlab.client.exception.GitLabApiException;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.gitlab.sdk.Project;
import io.github.piotr_janczukowicz.gitlab.sdk.ci.Pipeline;
import io.github.piotr_janczukowicz.gitlab.sdk.code.Commit;
import io.github.piotr_janczukowicz.gitlab.sdk.issues.Label;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@UnitTest
class MergeRequestTest {

    private static final String ID = "my-group/my-project";
    private static final long IID = 7L;

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);
    private final Project project = GitLabSdk.of(gitLab).project(ID);
    private final GitLabMergeRequest response = mergeRequest(IID, "Fix", GitLabMergeRequestState.OPENED);
    private final MergeRequest sut = new MergeRequest(project, response);

    @Test
    void accessors_shouldReturnResponseValues_whenMergeRequestIsLoaded() {
        assertSoftly(softly -> {
            softly.assertThat(sut.iid()).isEqualTo(IID);
            softly.assertThat(sut.title()).isEqualTo("Fix");
            softly.assertThat(sut.state()).isEqualTo(GitLabMergeRequestState.OPENED);
            softly.assertThat(sut.project()).isSameAs(project);
            softly.assertThat(sut.response()).isSameAs(response);
            softly.assertThat(sut.description()).isEmpty();
            softly.assertThat(sut.targetBranch()).isEmpty();
            softly.assertThat(sut.sourceBranch()).isEmpty();
            softly.assertThat(sut.labels()).isEmpty();
        });
    }

    @Test
    void labels_shouldReturnHandlesOfTheProject_whenTheResponseHasNames() {
        final List<String> names = new ArrayList<>(Arrays.asList("bug", null, " ", "scope::x"));
        final MergeRequest labelled = new MergeRequest(
                project,
                GitLabMergeRequestBuilder.builder(response).labels(names).build());

        final List<Label> labels = labelled.labels();
        names.add("later");

        assertSoftly(softly -> {
            softly.assertThat(labels).extracting(Label::name).containsExactly("bug", "scope::x");
            softly.assertThat(labels).extracting(Label::project).containsOnly(project);
            softly.assertThatThrownBy(labels::clear).isInstanceOf(UnsupportedOperationException.class);
        });
        verifyNoInteractions(gitLab);
    }

    @Test
    void labels_shouldBeEmpty_whenTheResponseHasNoLabelList() {
        final MergeRequest unlabelled = new MergeRequest(
                project,
                GitLabMergeRequestBuilder.builder(response).labels(null).build());

        assertThat(unlabelled.labels()).isEmpty();
    }

    @Test
    void state_shouldReturnClientState_whenGitLabReturnsIt() {
        final List<GitLabMergeRequestState> states = Arrays.stream(GitLabMergeRequestState.values())
                .map(value -> new MergeRequest(project, mergeRequest(IID, "Fix", value)).state())
                .toList();

        assertThat(states).containsExactly(GitLabMergeRequestState.values());
    }

    @Test
    void close_shouldSendStateEventCloseAndReturnNewMergeRequest_whenCalled() throws IOException {
        final GitLabMergeRequest closed = mergeRequest(IID, "Fix", GitLabMergeRequestState.CLOSED);
        when(gitLab.mergeRequests()
                        .project()
                        .update(eq(ID), eq(IID), any(GitLabProjectMergeRequestsUpdatePayload.class)))
                .thenReturn(closed);

        final MergeRequest result = sut.close();

        final ArgumentCaptor<GitLabProjectMergeRequestsUpdatePayload> payload =
                ArgumentCaptor.forClass(GitLabProjectMergeRequestsUpdatePayload.class);
        verify(gitLab.mergeRequests().project()).update(eq(ID), eq(IID), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().stateEvent())
                    .isEqualTo(GitLabProjectMergeRequestsUpdateStateEvent.CLOSE);
            softly.assertThat(result).isNotSameAs(sut);
            softly.assertThat(result.response()).isSameAs(closed);
            softly.assertThat(sut.response()).isSameAs(response);
        });
    }

    @Test
    void reopen_shouldSendStateEventReopen_whenCalled() throws IOException {
        when(gitLab.mergeRequests()
                        .project()
                        .update(eq(ID), eq(IID), any(GitLabProjectMergeRequestsUpdatePayload.class)))
                .thenReturn(mergeRequest(IID, "Fix", GitLabMergeRequestState.OPENED));

        sut.reopen();

        final ArgumentCaptor<GitLabProjectMergeRequestsUpdatePayload> payload =
                ArgumentCaptor.forClass(GitLabProjectMergeRequestsUpdatePayload.class);
        verify(gitLab.mergeRequests().project()).update(eq(ID), eq(IID), payload.capture());
        assertThat(payload.getValue().stateEvent()).isEqualTo(GitLabProjectMergeRequestsUpdateStateEvent.REOPEN);
    }

    @Test
    void merge_shouldReturnMergedRequest_whenCalled() throws IOException {
        final GitLabMergeRequest merged = mergeRequest(IID, "Fix", GitLabMergeRequestState.MERGED);
        when(gitLab.mergeRequests().project().merge(eq(ID), eq(IID), any(GitLabProjectMergeRequestsMergePayload.class)))
                .thenReturn(merged);

        final MergeRequest result = sut.merge();

        assertSoftly(softly -> {
            softly.assertThat(result.state()).isEqualTo(GitLabMergeRequestState.MERGED);
            softly.assertThat(result.response()).isSameAs(merged);
            softly.assertThat(sut.state()).isEqualTo(GitLabMergeRequestState.OPENED);
        });
    }

    @Test
    void merge_shouldSendPayload_whenGivenOptions() throws IOException {
        final GitLabMergeRequest merged = mergeRequest(IID, "Fix", GitLabMergeRequestState.MERGED);
        final GitLabProjectMergeRequestsMergePayload options = GitLabProjectMergeRequestsMergePayloadBuilder.builder()
                .squash(true)
                .squashCommitMessage("Squashed")
                .build();
        when(gitLab.mergeRequests().project().merge(ID, IID, options)).thenReturn(merged);

        final MergeRequest result = sut.merge(options);

        final ArgumentCaptor<GitLabProjectMergeRequestsMergePayload> payload =
                ArgumentCaptor.forClass(GitLabProjectMergeRequestsMergePayload.class);
        verify(gitLab.mergeRequests().project()).merge(eq(ID), eq(IID), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().squash()).isTrue();
            softly.assertThat(payload.getValue().squashCommitMessage()).isEqualTo("Squashed");
            softly.assertThat(result.response()).isSameAs(merged);
        });
    }

    @Test
    void merge_shouldThrowNullPointerException_whenPayloadIsNull() {
        final Throwable thrown = catchThrowable(() -> sut.merge(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }

    @Test
    void merge_shouldSendEmptyPayload_whenCalledWithoutArguments() throws IOException {
        when(gitLab.mergeRequests().project().merge(eq(ID), eq(IID), any(GitLabProjectMergeRequestsMergePayload.class)))
                .thenReturn(mergeRequest(IID, "Fix", GitLabMergeRequestState.MERGED));

        sut.merge();

        verify(gitLab.mergeRequests().project())
                .merge(
                        ID,
                        IID,
                        GitLabProjectMergeRequestsMergePayloadBuilder.builder().build());
    }

    @Test
    void merge_shouldPassCoreException_whenNotMergeable() throws IOException {
        final GitLabApiException refused = mock(GitLabApiException.class);
        when(gitLab.mergeRequests().project().merge(eq(ID), eq(IID), any(GitLabProjectMergeRequestsMergePayload.class)))
                .thenThrow(refused);

        final Throwable thrown = catchThrowable(sut::merge);

        assertThat(thrown).isSameAs(refused);
    }

    @Test
    void approve_shouldReturnApprovals_whenCalled() throws IOException {
        when(gitLab.mergeRequests()
                        .project()
                        .approve(eq(ID), eq(IID), any(GitLabProjectMergeRequestsApprovePayload.class)))
                .thenReturn(approvals(true, 0));

        final Approvals result = sut.approve();

        assertSoftly(softly -> {
            softly.assertThat(result.isApproved()).isTrue();
            softly.assertThat(result.mergeRequest()).isSameAs(sut);
        });
    }

    @Test
    void approve_shouldSendShaAndPublishReview_whenGivenOptions() throws IOException {
        final GitLabProjectMergeRequestsApprovePayload options =
                GitLabProjectMergeRequestsApprovePayloadBuilder.builder()
                        .sha("abc123")
                        .publishReview(true)
                        .build();
        when(gitLab.mergeRequests().project().approve(ID, IID, options)).thenReturn(approvals(true, 0));

        final Approvals result = sut.approve(options);

        final ArgumentCaptor<GitLabProjectMergeRequestsApprovePayload> payload =
                ArgumentCaptor.forClass(GitLabProjectMergeRequestsApprovePayload.class);
        verify(gitLab.mergeRequests().project()).approve(eq(ID), eq(IID), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().sha()).isEqualTo("abc123");
            softly.assertThat(payload.getValue().publishReview()).isTrue();
            softly.assertThat(result.mergeRequest()).isSameAs(sut);
        });
    }

    @Test
    void approve_shouldThrowNullPointerException_whenPayloadIsNull() {
        final Throwable thrown = catchThrowable(() -> sut.approve(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }

    @Test
    void approve_shouldSendEmptyPayload_whenCalledWithoutArguments() throws IOException {
        when(gitLab.mergeRequests()
                        .project()
                        .approve(eq(ID), eq(IID), any(GitLabProjectMergeRequestsApprovePayload.class)))
                .thenReturn(approvals(true, 0));

        sut.approve();

        verify(gitLab.mergeRequests().project())
                .approve(
                        ID,
                        IID,
                        GitLabProjectMergeRequestsApprovePayloadBuilder.builder()
                                .build());
    }

    @Test
    void unapprove_shouldReturnApprovals_whenCalled() throws IOException {
        when(gitLab.mergeRequests().project().unapprove(ID, IID)).thenReturn(approvals(false, 1));

        final Approvals result = sut.unapprove();

        assertSoftly(softly -> {
            softly.assertThat(result.isApproved()).isFalse();
            softly.assertThat(result.approvalsLeft()).hasValue(1);
        });
    }

    @Test
    void approvals_shouldReturnApprovals_whenGitLabHasThem() throws IOException {
        when(gitLab.mergeRequestApprovals().getRequestsApprovals(ID, IID)).thenReturn(Optional.of(approvals(false, 2)));

        final Optional<Approvals> result = sut.approvals();

        assertThat(result).hasValueSatisfying(a -> assertThat(a.approvalsLeft()).hasValue(2));
    }

    @Test
    void approvals_shouldReturnEmpty_whenGitLabAnswers404() throws IOException {
        when(gitLab.mergeRequestApprovals().getRequestsApprovals(ID, IID)).thenReturn(Optional.empty());

        final Optional<Approvals> result = sut.approvals();

        assertThat(result).isEmpty();
    }

    @Test
    void comment_shouldCreateNoteOnIid_whenBodyIsGiven() throws IOException {
        when(gitLab.notes()
                        .project()
                        .createRequestsNotes(eq(ID), eq(IID), any(GitLabProjectNotesCreateRequestsNotesPayload.class)))
                .thenReturn(note(5L, "Thanks"));

        final MergeRequestNote created = sut.comment("Thanks");

        final ArgumentCaptor<GitLabProjectNotesCreateRequestsNotesPayload> payload =
                ArgumentCaptor.forClass(GitLabProjectNotesCreateRequestsNotesPayload.class);
        verify(gitLab.notes().project()).createRequestsNotes(eq(ID), eq(IID), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().body()).isEqualTo("Thanks");
            softly.assertThat(created.id()).isEqualTo(5L);
            softly.assertThat(created.mergeRequest()).isSameAs(sut);
        });
    }

    @Test
    void comment_shouldThrowIllegalArgumentException_whenBodyIsBlank() {
        final Throwable thrown = catchThrowable(() -> sut.comment(" "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void notes_shouldMapEachNoteToItsMergeRequest_whenListed() throws IOException {
        when(gitLab.notes().project().listRequestsNotes(ID, IID).stream())
                .thenReturn(Stream.of(note(1L, "a"), note(2L, "b")));

        final List<MergeRequestNote> notes = sut.notes().toList();

        assertThat(notes)
                .hasSize(2)
                .allSatisfy(n -> assertThat(n.mergeRequest()).isSameAs(sut));
    }

    @Test
    void notes_shouldBeLazy_whenOnlyOneIsTaken() throws IOException {
        final AtomicInteger consumed = new AtomicInteger();
        when(gitLab.notes().project().listRequestsNotes(ID, IID).stream())
                .thenReturn(Stream.of(1L, 2L, 3L).map(id -> {
                    consumed.incrementAndGet();
                    return note(id, "n");
                }));

        final Stream<MergeRequestNote> notes = sut.notes();

        assertThat(consumed).hasValue(0);
        assertThat(notes.limit(1).toList()).hasSize(1);
        assertThat(consumed).hasValue(1);
    }

    @Test
    void notes_shouldReturnEmptyStream_whenMergeRequestHasNoNotes() throws IOException {
        when(gitLab.notes().project().listRequestsNotes(ID, IID).stream()).thenReturn(Stream.empty());

        final List<MergeRequestNote> notes = sut.notes().toList();

        assertThat(notes).isEmpty();
    }

    @Test
    void delete_shouldCallCore_whenCalled() throws IOException {
        sut.delete();

        verify(gitLab.mergeRequests().project()).delete(ID, IID);
    }

    @Test
    void refresh_shouldReturnNewMergeRequest_whenGitLabHasIt() throws IOException {
        final GitLabMergeRequest reloaded = mergeRequest(IID, "Renamed", GitLabMergeRequestState.OPENED);
        when(gitLab.mergeRequests().project().get(eq(ID), eq(IID), any())).thenReturn(Optional.of(reloaded));

        final MergeRequest refreshed = sut.refresh();

        assertSoftly(softly -> {
            softly.assertThat(refreshed).isNotSameAs(sut);
            softly.assertThat(refreshed.response()).isSameAs(reloaded);
        });
    }

    @Test
    void refresh_shouldAskForTheRebaseState_whenCalled() throws IOException {
        when(gitLab.mergeRequests().project().get(eq(ID), eq(IID), any()))
                .thenReturn(Optional.of(mergeRequest(IID, "Renamed", GitLabMergeRequestState.OPENED)));
        final ArgumentCaptor<GitLabProjectMergeRequestsGetFilter> filter =
                ArgumentCaptor.forClass(GitLabProjectMergeRequestsGetFilter.class);

        sut.refresh();

        verify(gitLab.mergeRequests().project()).get(eq(ID), eq(IID), filter.capture());
        assertThat(filter.getValue().includeRebaseInProgress()).isTrue();
    }

    @Test
    void refresh_shouldThrowIllegalStateException_whenGone() throws IOException {
        when(gitLab.mergeRequests().project().get(eq(ID), eq(IID), any())).thenReturn(Optional.empty());

        final Throwable thrown = catchThrowable(sut::refresh);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("Merge request 7 is gone");
    }

    @Test
    void pipelines_shouldLoadEachPipeline_whenGitLabListsBasicRecords() throws IOException {
        when(gitLab.mergeRequests().project().listPipelines(ID, IID))
                .thenReturn(List.of(
                        GitLabCiPipelineBasicBuilder.builder().id(1L).build(),
                        GitLabCiPipelineBasicBuilder.builder().id(2L).build(),
                        GitLabCiPipelineBasicBuilder.builder().id(3L).build()));
        when(gitLab.pipelines().get(ID, 1L))
                .thenReturn(Optional.of(GitLabCiPipelineWithMetadataBuilder.builder()
                        .id(1L)
                        .status(GitLabPipelineStatus.SUCCESS)
                        .build()));
        when(gitLab.pipelines().get(ID, 2L)).thenReturn(Optional.empty());
        when(gitLab.pipelines().get(ID, 3L))
                .thenReturn(Optional.of(GitLabCiPipelineWithMetadataBuilder.builder()
                        .id(3L)
                        .status(GitLabPipelineStatus.FAILED)
                        .build()));

        final List<Pipeline> result = sut.pipelines().toList();

        assertThat(result).extracting(Pipeline::id).containsExactly(1L, 3L);
    }

    @Test
    void pipelines_shouldLoadPipelineThroughItsOwnProject_whenItRanInAFork() throws IOException {
        when(gitLab.mergeRequests().project().listPipelines(ID, IID))
                .thenReturn(List.of(GitLabCiPipelineBasicBuilder.builder()
                        .id(4L)
                        .projectId(99L)
                        .build()));
        when(gitLab.pipelines().get("99", 4L))
                .thenReturn(Optional.of(GitLabCiPipelineWithMetadataBuilder.builder()
                        .id(4L)
                        .projectId(99L)
                        .status(GitLabPipelineStatus.SUCCESS)
                        .build()));

        final List<Pipeline> result = sut.pipelines().toList();

        assertThat(result)
                .singleElement()
                .satisfies(pipeline -> assertSoftly(softly -> {
                    softly.assertThat(pipeline.id()).isEqualTo(4L);
                    softly.assertThat(pipeline.project().id()).isEqualTo("99");
                }));
        verify(gitLab.pipelines(), never()).get(ID, 4L);
    }

    @Test
    void pipelines_shouldKeepTheProjectOfTheMergeRequest_whenPipelineRanInTheTargetProject() throws IOException {
        final MergeRequest inProject42 = new MergeRequest(
                project,
                GitLabMergeRequestBuilder.builder(response).projectId(42L).build());
        when(gitLab.mergeRequests().project().listPipelines(ID, IID))
                .thenReturn(List.of(GitLabCiPipelineBasicBuilder.builder()
                        .id(1L)
                        .projectId(42L)
                        .build()));
        when(gitLab.pipelines().get(ID, 1L))
                .thenReturn(Optional.of(GitLabCiPipelineWithMetadataBuilder.builder()
                        .id(1L)
                        .status(GitLabPipelineStatus.SUCCESS)
                        .build()));

        final List<Pipeline> result = inProject42.pipelines().toList();

        assertThat(result)
                .singleElement()
                .satisfies(pipeline -> assertThat(pipeline.project()).isSameAs(project));
        verify(gitLab.pipelines(), never()).get("42", 1L);
    }

    @Test
    void pipelines_shouldKeepTheProjectOfTheMergeRequest_whenPipelineRanInTheTargetProjectById() throws IOException {
        final MergeRequest targeting42 = new MergeRequest(
                project,
                GitLabMergeRequestBuilder.builder(response).targetProjectId(42L).build());
        when(gitLab.mergeRequests().project().listPipelines(ID, IID))
                .thenReturn(List.of(GitLabCiPipelineBasicBuilder.builder()
                        .id(1L)
                        .projectId(42L)
                        .build()));
        when(gitLab.pipelines().get(ID, 1L))
                .thenReturn(Optional.of(GitLabCiPipelineWithMetadataBuilder.builder()
                        .id(1L)
                        .status(GitLabPipelineStatus.SUCCESS)
                        .build()));

        final List<Pipeline> result = targeting42.pipelines().toList();

        assertThat(result)
                .singleElement()
                .satisfies(pipeline -> assertThat(pipeline.project()).isSameAs(project));
    }

    @Test
    void pipelines_shouldKeepTheProjectOfTheMergeRequest_whenItIsAddressedByTheSameNumericId() throws IOException {
        final Project numeric = GitLabSdk.of(gitLab).project("42");
        final MergeRequest inNumeric = new MergeRequest(numeric, response);
        when(gitLab.mergeRequests().project().listPipelines("42", IID))
                .thenReturn(List.of(GitLabCiPipelineBasicBuilder.builder()
                        .id(1L)
                        .projectId(42L)
                        .build()));
        when(gitLab.pipelines().get("42", 1L))
                .thenReturn(Optional.of(GitLabCiPipelineWithMetadataBuilder.builder()
                        .id(1L)
                        .status(GitLabPipelineStatus.SUCCESS)
                        .build()));

        final List<Pipeline> result = inNumeric.pipelines().toList();

        assertThat(result)
                .singleElement()
                .satisfies(pipeline -> assertThat(pipeline.project()).isSameAs(numeric));
    }

    @Test
    void pipelines_shouldLoadLazily_whenStreamIsLimited() throws IOException {
        when(gitLab.mergeRequests().project().listPipelines(ID, IID))
                .thenReturn(List.of(
                        GitLabCiPipelineBasicBuilder.builder().id(1L).build(),
                        GitLabCiPipelineBasicBuilder.builder().id(2L).build()));
        when(gitLab.pipelines().get(ID, 1L))
                .thenReturn(Optional.of(GitLabCiPipelineWithMetadataBuilder.builder()
                        .id(1L)
                        .status(GitLabPipelineStatus.SUCCESS)
                        .build()));

        final List<Pipeline> result = sut.pipelines().limit(1).toList();

        assertThat(result).extracting(Pipeline::id).containsExactly(1L);
        verify(gitLab.pipelines(), never()).get(ID, 2L);
    }

    @Test
    void pipelines_shouldReturnEmptyStream_whenMergeRequestHasNoPipelines() throws IOException {
        when(gitLab.mergeRequests().project().listPipelines(ID, IID)).thenReturn(List.of());

        final List<Pipeline> result = sut.pipelines().toList();

        assertThat(result).isEmpty();
    }

    @Test
    void commits_shouldLoadEachCommitAndSkipGoneOnes_whenListReturnsSmallerRecords() throws IOException {
        when(gitLab.mergeRequests().project().listCommits(ID, IID).stream())
                .thenReturn(Stream.of(
                        GitLabCommitBuilder.builder().id("aaa111").build(),
                        GitLabCommitBuilder.builder().id("bbb222").build()));
        when(gitLab.commits().get(ID, "aaa111")).thenReturn(Optional.empty());
        when(gitLab.commits().get(ID, "bbb222"))
                .thenReturn(Optional.of(
                        GitLabCommitDetailBuilder.builder().id("bbb222").build()));

        final List<Commit> result = sut.commits().toList();

        assertThat(result).extracting(Commit::sha).containsExactly("bbb222");
    }

    @Test
    void commits_shouldReturnEmptyStream_whenMergeRequestHasNoCommits() throws IOException {
        when(gitLab.mergeRequests().project().listCommits(ID, IID).stream()).thenReturn(Stream.empty());

        final List<Commit> result = sut.commits().toList();

        assertThat(result).isEmpty();
    }
}
