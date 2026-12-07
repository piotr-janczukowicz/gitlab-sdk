package io.github.piotr_janczukowicz.gitlab.sdk.pushrules;

import static io.github.piotr_janczukowicz.gitlab.sdk.pushrules.PushRulesFixtures.groupRule;
import static io.github.piotr_janczukowicz.gitlab.sdk.pushrules.PushRulesFixtures.rule;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;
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
class PushRulesWireTest {

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                delete(
                        "PushRules.delete()",
                        "/projects/42/push_rule",
                        sdk -> pushRules(sdk).delete()),
                get(
                        "PushRules.refresh()",
                        "/projects/42/push_rule",
                        sdk -> pushRules(sdk).refresh()),
                put(
                        "PushRulesUpdate.send()",
                        "/projects/42/push_rule",
                        sdk -> pushRules(sdk).update().denyDeleteTag(true).send()),
                delete(
                        "GroupPushRules.delete()",
                        "/groups/7/push_rule",
                        sdk -> groupPushRules(sdk).delete()),
                get(
                        "GroupPushRules.refresh()",
                        "/groups/7/push_rule",
                        sdk -> groupPushRules(sdk).refresh()),
                put(
                        "GroupPushRulesUpdate.send()",
                        "/groups/7/push_rule",
                        sdk -> groupPushRules(sdk).update().denyDeleteTag(true).send()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static PushRules pushRules(final GitLabSdk sdk) {
        return new PushRules(sdk.project("42"), rule(9));
    }

    private static GroupPushRules groupPushRules(final GitLabSdk sdk) {
        return new GroupPushRules(sdk.group("7"), groupRule(9));
    }
}
