package io.github.piotr_janczukowicz.gitlab.sdk.mergerequests;

import static io.github.piotr_janczukowicz.gitlab.sdk.mergerequests.MergeRequestsFixtures.draftNote;
import static io.github.piotr_janczukowicz.gitlab.sdk.mergerequests.MergeRequestsFixtures.mergeRequest;
import static io.github.piotr_janczukowicz.gitlab.sdk.mergerequests.MergeRequestsFixtures.note;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.post;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.put;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMergeRequestState;
import io.github.piotr_janczukowicz.gitlab.api.discussions.GitLabProjectDiscussionsCreateRequestsDiscussionsPayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.draftnotes.GitLabProjectDraftNotesBulkPublishPayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.draftnotes.GitLabProjectDraftNotesCreatePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.mergerequestapprovals.GitLabProjectMergeRequestApprovalsCreateMergeRequestsApprovalRulePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.mergerequests.GitLabProjectMergeRequestsApprovePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.mergerequests.GitLabProjectMergeRequestsListDiffsFilter;
import io.github.piotr_janczukowicz.gitlab.api.mergerequests.GitLabProjectMergeRequestsMergePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.mergerequests.GitLabProjectMergeRequestsRebasePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireSweep;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.time.Duration;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class MergeRequestWireTest {

    private static final String M = "/projects/42/merge_requests/7";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                put("MergeRequest.close()", M, sdk -> mergeRequestOf(sdk).close()),
                put("MergeRequest.reopen()", M, sdk -> mergeRequestOf(sdk).reopen()),
                put(
                        "MergeRequest.merge()",
                        M + "/merge",
                        sdk -> mergeRequestOf(sdk).merge()),
                put(
                        "MergeRequest.merge(options)",
                        M + "/merge",
                        sdk -> mergeRequestOf(sdk)
                                .merge(GitLabProjectMergeRequestsMergePayloadBuilder.builder()
                                        .build())),
                post(
                        "MergeRequest.approve()",
                        M + "/approve",
                        sdk -> mergeRequestOf(sdk).approve()),
                post(
                        "MergeRequest.approve(options)",
                        M + "/approve",
                        sdk -> mergeRequestOf(sdk)
                                .approve(GitLabProjectMergeRequestsApprovePayloadBuilder.builder()
                                        .build())),
                post(
                        "MergeRequest.unapprove()",
                        M + "/unapprove",
                        sdk -> mergeRequestOf(sdk).unapprove()),
                get(
                        "MergeRequest.approvals()",
                        M + "/approvals",
                        sdk -> mergeRequestOf(sdk).approvals()),
                post(
                        "MergeRequest.comment(body)",
                        M + "/notes",
                        sdk -> mergeRequestOf(sdk).comment("body")),
                get(
                        "MergeRequest.notes()",
                        M + "/notes",
                        sdk -> mergeRequestOf(sdk).notes()),
                get(
                        "MergeRequest.discussions()",
                        M + "/discussions",
                        sdk -> mergeRequestOf(sdk).discussions()),
                get(
                        "MergeRequest.discussion(id)",
                        M + "/discussions/abc",
                        sdk -> mergeRequestOf(sdk).discussion("abc")),
                post(
                        "MergeRequest.startDiscussion(body)",
                        M + "/discussions",
                        sdk -> mergeRequestOf(sdk).startDiscussion("body")),
                post(
                        "MergeRequest.startDiscussion(payload)",
                        M + "/discussions",
                        sdk -> mergeRequestOf(sdk)
                                .startDiscussion(
                                        GitLabProjectDiscussionsCreateRequestsDiscussionsPayloadBuilder.builder()
                                                .body("body")
                                                .build())),
                get(
                        "MergeRequest.draftNotes()",
                        M + "/draft_notes",
                        sdk -> mergeRequestOf(sdk).draftNotes()),
                get(
                        "MergeRequest.draftNote(id)",
                        M + "/draft_notes/9",
                        sdk -> mergeRequestOf(sdk).draftNote(9)),
                post(
                        "MergeRequest.createDraftNote(note)",
                        M + "/draft_notes",
                        sdk -> mergeRequestOf(sdk).createDraftNote("note")),
                post(
                        "MergeRequest.createDraftNote(payload)",
                        M + "/draft_notes",
                        sdk -> mergeRequestOf(sdk)
                                .createDraftNote(GitLabProjectDraftNotesCreatePayloadBuilder.builder()
                                        .note("note")
                                        .build())),
                post(
                        "MergeRequest.publishDraftNotes()",
                        M + "/draft_notes/bulk_publish",
                        sdk -> mergeRequestOf(sdk).publishDraftNotes()),
                post(
                        "MergeRequest.publishDraftNotes(payload)",
                        M + "/draft_notes/bulk_publish",
                        sdk -> mergeRequestOf(sdk)
                                .publishDraftNotes(GitLabProjectDraftNotesBulkPublishPayloadBuilder.builder()
                                        .build())),
                get(
                        "MergeRequest.reactions()",
                        M + "/award_emoji",
                        sdk -> mergeRequestOf(sdk).reactions()),
                post(
                        "MergeRequest.react(name)",
                        M + "/award_emoji",
                        sdk -> mergeRequestOf(sdk).react("thumbsup")),
                get(
                        "MergeRequest.pipelines()",
                        M + "/pipelines",
                        sdk -> mergeRequestOf(sdk).pipelines()),
                get(
                        "MergeRequest.commits()",
                        M + "/commits",
                        sdk -> mergeRequestOf(sdk).commits()),
                post(
                        "MergeRequest.cancelAutoMerge()",
                        M + "/cancel_auto_merge",
                        sdk -> mergeRequestOf(sdk).cancelAutoMerge()),
                put(
                        "MergeRequest.rebase()",
                        M + "/rebase",
                        sdk -> mergeRequestOf(sdk).rebase()),
                put(
                        "MergeRequest.rebase(options)",
                        M + "/rebase",
                        sdk -> mergeRequestOf(sdk)
                                .rebase(GitLabProjectMergeRequestsRebasePayloadBuilder.builder()
                                        .build())),
                post(
                        "MergeRequest.createPipeline()",
                        M + "/pipelines",
                        sdk -> mergeRequestOf(sdk).createPipeline()),
                get(
                        "MergeRequest.diffs()",
                        M + "/diffs",
                        sdk -> mergeRequestOf(sdk).diffs()),
                get(
                        "MergeRequest.diffs(filter)",
                        M + "/diffs",
                        sdk -> mergeRequestOf(sdk).diffs(GitLabProjectMergeRequestsListDiffsFilter.empty())),
                get(
                        "MergeRequest.diffVersions()",
                        M + "/versions",
                        sdk -> mergeRequestOf(sdk).diffVersions()),
                get(
                        "MergeRequest.diffVersion(versionId)",
                        M + "/versions/9",
                        sdk -> mergeRequestOf(sdk).diffVersion(9)),
                get(
                        "MergeRequest.participants()",
                        M + "/participants",
                        sdk -> mergeRequestOf(sdk).participants()),
                get(
                        "MergeRequest.closesIssues()",
                        M + "/closes_issues",
                        sdk -> mergeRequestOf(sdk).closesIssues()),
                get(
                        "MergeRequest.approvalState()",
                        M + "/approval_state",
                        sdk -> mergeRequestOf(sdk).approvalState()),
                get(
                        "MergeRequest.approvalRules()",
                        M + "/approval_rules",
                        sdk -> mergeRequestOf(sdk).approvalRules()),
                get(
                        "MergeRequest.approvalRule(id)",
                        M + "/approval_rules/9",
                        sdk -> mergeRequestOf(sdk).approvalRule(9)),
                post(
                        "MergeRequest.createApprovalRule(name, approvalsRequired)",
                        M + "/approval_rules",
                        sdk -> mergeRequestOf(sdk).createApprovalRule("rule", 1)),
                post(
                        "MergeRequest.createApprovalRule(name, approvalsRequired, userIds, groupIds)",
                        M + "/approval_rules",
                        sdk -> mergeRequestOf(sdk).createApprovalRule("rule", 1, List.of(1L), List.of(2L))),
                post(
                        "MergeRequest.createApprovalRule(payload)",
                        M + "/approval_rules",
                        sdk -> mergeRequestOf(sdk)
                                .createApprovalRule(
                                        GitLabProjectMergeRequestApprovalsCreateMergeRequestsApprovalRulePayloadBuilder
                                                .builder()
                                                .name("rule")
                                                .approvalsRequired(1)
                                                .build())),
                get(
                        "MergeRequest.timeStats()",
                        M + "/time_stats",
                        sdk -> mergeRequestOf(sdk).timeStats()),
                post(
                        "MergeRequest.estimateTime(estimate)",
                        M + "/time_estimate",
                        sdk -> mergeRequestOf(sdk).estimateTime(Duration.ofHours(2))),
                post(
                        "MergeRequest.resetEstimate()",
                        M + "/reset_time_estimate",
                        sdk -> mergeRequestOf(sdk).resetEstimate()),
                post(
                        "MergeRequest.addSpentTime(spent)",
                        M + "/add_spent_time",
                        sdk -> mergeRequestOf(sdk).addSpentTime(Duration.ofHours(1))),
                post(
                        "MergeRequest.resetSpentTime()",
                        M + "/reset_spent_time",
                        sdk -> mergeRequestOf(sdk).resetSpentTime()),
                delete("MergeRequest.delete()", M, sdk -> mergeRequestOf(sdk).delete()),
                get("MergeRequest.refresh()", M, sdk -> mergeRequestOf(sdk).refresh()),
                put(
                        "MergeRequestUpdate.send()",
                        M,
                        sdk -> mergeRequestOf(sdk).update().title("title").send()),
                put(
                        "MergeRequestNote.update(body)",
                        M + "/notes/5",
                        sdk -> noteOf(sdk).update("body")),
                get(
                        "MergeRequestNote.reactions()",
                        M + "/notes/5/award_emoji",
                        sdk -> noteOf(sdk).reactions()),
                post(
                        "MergeRequestNote.react(name)",
                        M + "/notes/5/award_emoji",
                        sdk -> noteOf(sdk).react("thumbsup")),
                delete(
                        "MergeRequestNote.delete()",
                        M + "/notes/5",
                        sdk -> noteOf(sdk).delete()),
                get(
                        "MergeRequestNote.refresh()",
                        M + "/notes/5",
                        sdk -> noteOf(sdk).refresh()),
                put(
                        "DraftNote.publish()",
                        M + "/draft_notes/9/publish",
                        sdk -> draftNoteOf(sdk).publish()),
                delete(
                        "DraftNote.delete()",
                        M + "/draft_notes/9",
                        sdk -> draftNoteOf(sdk).delete()),
                get(
                        "DraftNote.refresh()",
                        M + "/draft_notes/9",
                        sdk -> draftNoteOf(sdk).refresh()),
                put(
                        "DraftNoteUpdate.send()",
                        M + "/draft_notes/9",
                        sdk -> draftNoteOf(sdk).update().note("note").send()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static MergeRequest mergeRequestOf(final GitLabSdk sdk) {
        return new MergeRequest(sdk.project("42"), mergeRequest(7, "title", GitLabMergeRequestState.OPENED));
    }

    private static MergeRequestNote noteOf(final GitLabSdk sdk) {
        return new MergeRequestNote(mergeRequestOf(sdk), note(5, "body"));
    }

    private static DraftNote draftNoteOf(final GitLabSdk sdk) {
        return new DraftNote(mergeRequestOf(sdk), draftNote(9, "note"));
    }
}
