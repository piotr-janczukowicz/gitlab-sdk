package io.github.piotr_janczukowicz.gitlab.sdk.issues;

import static io.github.piotr_janczukowicz.gitlab.sdk.issues.IssuesFixtures.groupLabel;
import static io.github.piotr_janczukowicz.gitlab.sdk.issues.IssuesFixtures.issue;
import static io.github.piotr_janczukowicz.gitlab.sdk.issues.IssuesFixtures.issueLink;
import static io.github.piotr_janczukowicz.gitlab.sdk.issues.IssuesFixtures.label;
import static io.github.piotr_janczukowicz.gitlab.sdk.issues.IssuesFixtures.note;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.post;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.put;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabIssueState;
import io.github.piotr_janczukowicz.gitlab.api.issuelinks.GitLabIssueLinkType;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireSweep;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.time.Duration;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class IssuesWireTest {

    private static final String I = "/projects/42/issues/7";
    private static final String L = "/projects/42/labels/bug";
    private static final String GL = "/groups/7/labels/bug";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                put("Issue.close()", I, sdk -> issueOf(sdk).close()),
                put("Issue.reopen()", I, sdk -> issueOf(sdk).reopen()),
                post("Issue.comment(body)", I + "/notes", sdk -> issueOf(sdk).comment("body")),
                get("Issue.notes()", I + "/notes", sdk -> issueOf(sdk).notes()),
                get(
                        "Issue.discussions()",
                        I + "/discussions",
                        sdk -> issueOf(sdk).discussions()),
                get(
                        "Issue.discussion(id)",
                        I + "/discussions/abc",
                        sdk -> issueOf(sdk).discussion("abc")),
                post(
                        "Issue.startDiscussion(body)",
                        I + "/discussions",
                        sdk -> issueOf(sdk).startDiscussion("body")),
                get("Issue.reactions()", I + "/award_emoji", sdk -> issueOf(sdk).reactions()),
                post(
                        "Issue.react(name)",
                        I + "/award_emoji",
                        sdk -> issueOf(sdk).react("thumbsup")),
                get("Issue.timeStats()", I + "/time_stats", sdk -> issueOf(sdk).timeStats()),
                post(
                        "Issue.estimateTime(estimate)",
                        I + "/time_estimate",
                        sdk -> issueOf(sdk).estimateTime(Duration.ofHours(2))),
                post(
                        "Issue.resetEstimate()",
                        I + "/reset_time_estimate",
                        sdk -> issueOf(sdk).resetEstimate()),
                post(
                        "Issue.addSpentTime(spent)",
                        I + "/add_spent_time",
                        sdk -> issueOf(sdk).addSpentTime(Duration.ofHours(1))),
                post(
                        "Issue.resetSpentTime()",
                        I + "/reset_spent_time",
                        sdk -> issueOf(sdk).resetSpentTime()),
                get("Issue.links()", I + "/links", sdk -> issueOf(sdk).links()),
                get("Issue.link(linkId)", I + "/links/9", sdk -> issueOf(sdk).link(9)),
                post(
                        "Issue.linkTo(target, type)",
                        I + "/links",
                        sdk -> issueOf(sdk)
                                .linkTo(
                                        new Issue(sdk.project("42"), issue(8, "t", GitLabIssueState.OPENED)),
                                        GitLabIssueLinkType.RELATES_TO)),
                get(
                        "Issue.participants()",
                        I + "/participants",
                        sdk -> issueOf(sdk).participants()),
                get(
                        "Issue.closedByMergeRequests()",
                        I + "/closed_by",
                        sdk -> issueOf(sdk).closedByMergeRequests()),
                get(
                        "Issue.relatedMergeRequests()",
                        I + "/related_merge_requests",
                        sdk -> issueOf(sdk).relatedMergeRequests()),
                post(
                        "Issue.move(targetProjectId)",
                        I + "/move",
                        sdk -> issueOf(sdk).move(43)),
                delete("Issue.delete()", I, sdk -> issueOf(sdk).delete()),
                get("Issue.refresh()", I, sdk -> issueOf(sdk).refresh()),
                put(
                        "IssueUpdate.send()",
                        I,
                        sdk -> issueOf(sdk).update().title("title").send()),
                delete(
                        "IssueLink.delete()",
                        I + "/links/9",
                        sdk -> new IssueLink(issueOf(sdk), issueLink(9, GitLabIssueLinkType.RELATES_TO)).delete()),
                put("Note.update(body)", I + "/notes/5", sdk -> noteOf(sdk).update("body")),
                get(
                        "Note.reactions()",
                        I + "/notes/5/award_emoji",
                        sdk -> noteOf(sdk).reactions()),
                post(
                        "Note.react(name)",
                        I + "/notes/5/award_emoji",
                        sdk -> noteOf(sdk).react("thumbsup")),
                delete("Note.delete()", I + "/notes/5", sdk -> noteOf(sdk).delete()),
                get("Note.refresh()", I + "/notes/5", sdk -> noteOf(sdk).refresh()),
                delete("Label.delete()", L, sdk -> labelOf(sdk).delete()),
                get("Label.refresh()", L, sdk -> labelOf(sdk).refresh()),
                put(
                        "LabelUpdate.send()",
                        L,
                        sdk -> labelOf(sdk).update().color("#00ff00").send()),
                post(
                        "GroupLabel.subscribe()",
                        GL + "/subscribe",
                        sdk -> groupLabelOf(sdk).subscribe()),
                post(
                        "GroupLabel.unsubscribe()",
                        GL + "/unsubscribe",
                        sdk -> groupLabelOf(sdk).unsubscribe()),
                delete("GroupLabel.delete()", GL, sdk -> groupLabelOf(sdk).delete()),
                get("GroupLabel.refresh()", GL, sdk -> groupLabelOf(sdk).refresh()),
                put(
                        "GroupLabelUpdate.send()",
                        GL,
                        sdk -> groupLabelOf(sdk).update().color("#00ff00").send()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static Issue issueOf(final GitLabSdk sdk) {
        return new Issue(sdk.project("42"), issue(7, "title", GitLabIssueState.OPENED));
    }

    private static Note noteOf(final GitLabSdk sdk) {
        return new Note(issueOf(sdk), note(5, "body"));
    }

    private static Label labelOf(final GitLabSdk sdk) {
        return new Label(sdk.project("42"), label("bug", "#ff0000"));
    }

    private static GroupLabel groupLabelOf(final GitLabSdk sdk) {
        return new GroupLabel(sdk.group("7"), groupLabel("bug", "#ff0000"));
    }
}
