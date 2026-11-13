package io.github.piotr_janczukowicz.gitlab.sdk.milestones;

import static io.github.piotr_janczukowicz.gitlab.sdk.milestones.MilestonesFixtures.milestone;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.post;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.put;

import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireSweep;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class MilestonesWireTest {

    private static final String M = "/projects/42/milestones/9";
    private static final String GM = "/groups/7/milestones/9";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                put("Milestone.close()", M, sdk -> milestoneOf(sdk).close()),
                put("Milestone.reopen()", M, sdk -> milestoneOf(sdk).reopen()),
                post(
                        "Milestone.promote()",
                        M + "/promote",
                        sdk -> milestoneOf(sdk).promote()),
                get("Milestone.issues()", M + "/issues", sdk -> milestoneOf(sdk).issues()),
                get(
                        "Milestone.mergeRequests()",
                        M + "/merge_requests",
                        sdk -> milestoneOf(sdk).mergeRequests()),
                delete("Milestone.delete()", M, sdk -> milestoneOf(sdk).delete()),
                get("Milestone.refresh()", M, sdk -> milestoneOf(sdk).refresh()),
                put(
                        "MilestoneUpdate.send()",
                        M,
                        sdk -> milestoneOf(sdk).update().title("title").send()),
                put("GroupMilestone.close()", GM, sdk -> groupMilestone(sdk).close()),
                put("GroupMilestone.reopen()", GM, sdk -> groupMilestone(sdk).reopen()),
                get(
                        "GroupMilestone.issues()",
                        GM + "/issues",
                        sdk -> groupMilestone(sdk).issues()),
                get(
                        "GroupMilestone.mergeRequests()",
                        GM + "/merge_requests",
                        sdk -> groupMilestone(sdk).mergeRequests()),
                delete("GroupMilestone.delete()", GM, sdk -> groupMilestone(sdk).delete()),
                get("GroupMilestone.refresh()", GM, sdk -> groupMilestone(sdk).refresh()),
                put(
                        "GroupMilestoneUpdate.send()",
                        GM,
                        sdk -> groupMilestone(sdk).update().title("title").send()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static Milestone milestoneOf(final GitLabSdk sdk) {
        return new Milestone(sdk.project("42"), milestone(9, "title"));
    }

    private static GroupMilestone groupMilestone(final GitLabSdk sdk) {
        return new GroupMilestone(sdk.group("7"), milestone(9, "title"));
    }
}
