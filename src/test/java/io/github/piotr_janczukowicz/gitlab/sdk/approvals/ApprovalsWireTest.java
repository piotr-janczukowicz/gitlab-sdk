package io.github.piotr_janczukowicz.gitlab.sdk.approvals;

import static io.github.piotr_janczukowicz.gitlab.sdk.approvals.RuleFixtures.groupRule;
import static io.github.piotr_janczukowicz.gitlab.sdk.approvals.RuleFixtures.projectRule;
import static io.github.piotr_janczukowicz.gitlab.sdk.approvals.RuleFixtures.settings;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.post;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.put;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMergeRequestBuilder;
import io.github.piotr_janczukowicz.gitlab.api.mergerequestapprovals.GitLabMergeRequestApprovalRuleBuilder;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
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
class ApprovalsWireTest {

    private static final String PR = "/projects/42/approval_rules/9";
    private static final String MR = "/projects/42/merge_requests/7/approval_rules/9";
    private static final String GR = "/groups/7/approval_rules/9";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                get(
                        "ApprovalConfiguration.refresh()",
                        "/projects/42/approvals",
                        sdk -> configuration(sdk).refresh()),
                post(
                        "ApprovalConfigurationUpdate.send()",
                        "/projects/42/approvals",
                        sdk -> configuration(sdk)
                                .update()
                                .resetApprovalsOnPush(true)
                                .send()),
                delete(
                        "ProjectApprovalRule.delete()",
                        PR,
                        sdk -> projectRuleOf(sdk).delete()),
                get(
                        "ProjectApprovalRule.refresh()",
                        PR,
                        sdk -> projectRuleOf(sdk).refresh()),
                put(
                        "ProjectApprovalRuleUpdate.send()",
                        PR,
                        sdk -> projectRuleOf(sdk).update().name("rule").send()),
                delete(
                        "MergeRequestApprovalRule.delete()",
                        MR,
                        sdk -> mergeRequestRule(sdk).delete()),
                get(
                        "MergeRequestApprovalRule.refresh()",
                        MR,
                        sdk -> mergeRequestRule(sdk).refresh()),
                put(
                        "MergeRequestApprovalRuleUpdate.send()",
                        MR,
                        sdk -> mergeRequestRule(sdk).update().name("rule").send()),
                put(
                        "GroupApprovalRuleUpdate.send()",
                        GR,
                        sdk -> new GroupApprovalRule(sdk.group("7"), groupRule(9))
                                .update()
                                .name("rule")
                                .send()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static ApprovalConfiguration configuration(final GitLabSdk sdk) {
        return new ApprovalConfiguration(sdk.project("42"), settings());
    }

    private static ProjectApprovalRule projectRuleOf(final GitLabSdk sdk) {
        return new ProjectApprovalRule(sdk.project("42"), projectRule(9));
    }

    private static MergeRequestApprovalRule mergeRequestRule(final GitLabSdk sdk) {
        final MergeRequest mergeRequest = new MergeRequest(
                sdk.project("42"), GitLabMergeRequestBuilder.builder().iid(7L).build());
        return new MergeRequestApprovalRule(
                mergeRequest,
                GitLabMergeRequestApprovalRuleBuilder.builder()
                        .id(9L)
                        .name("rule")
                        .approvalsRequired(1)
                        .build());
    }
}
