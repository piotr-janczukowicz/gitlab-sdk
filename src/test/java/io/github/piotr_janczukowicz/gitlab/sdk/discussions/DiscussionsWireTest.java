package io.github.piotr_janczukowicz.gitlab.sdk.discussions;

import static io.github.piotr_janczukowicz.gitlab.sdk.discussions.DiscussionsFixtures.discussion;
import static io.github.piotr_janczukowicz.gitlab.sdk.discussions.DiscussionsFixtures.issue;
import static io.github.piotr_janczukowicz.gitlab.sdk.discussions.DiscussionsFixtures.mergeRequest;
import static io.github.piotr_janczukowicz.gitlab.sdk.discussions.DiscussionsFixtures.note;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.post;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.put;

import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.gitlab.sdk.issues.Issue;
import io.github.piotr_janczukowicz.gitlab.sdk.mergerequests.MergeRequest;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireSweep;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class DiscussionsWireTest {

    private static final String ID = "/projects/42/issues/7/discussions/abc";
    private static final String MD = "/projects/42/merge_requests/7/discussions/abc";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                post(
                        "IssueDiscussion.reply(body)",
                        ID + "/notes",
                        sdk -> issueDiscussion(sdk).reply("body")),
                put("IssueDiscussion.resolve()", ID, sdk -> issueDiscussion(sdk).resolve()),
                put(
                        "IssueDiscussion.unresolve()",
                        ID,
                        sdk -> issueDiscussion(sdk).unresolve()),
                get("IssueDiscussion.refresh()", ID, sdk -> issueDiscussion(sdk).refresh()),
                post(
                        "MergeRequestDiscussion.reply(body)",
                        MD + "/notes",
                        sdk -> mergeRequestDiscussion(sdk).reply("body")),
                put(
                        "MergeRequestDiscussion.resolve()",
                        MD,
                        sdk -> mergeRequestDiscussion(sdk).resolve()),
                put(
                        "MergeRequestDiscussion.unresolve()",
                        MD,
                        sdk -> mergeRequestDiscussion(sdk).unresolve()),
                get(
                        "MergeRequestDiscussion.refresh()",
                        MD,
                        sdk -> mergeRequestDiscussion(sdk).refresh()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static IssueDiscussion issueDiscussion(final GitLabSdk sdk) {
        return new IssueDiscussion(new Issue(sdk.project("42"), issue(7)), discussion("abc", note(1, "a")));
    }

    private static MergeRequestDiscussion mergeRequestDiscussion(final GitLabSdk sdk) {
        return new MergeRequestDiscussion(
                new MergeRequest(sdk.project("42"), mergeRequest(7)), discussion("abc", note(1, "a")));
    }
}
