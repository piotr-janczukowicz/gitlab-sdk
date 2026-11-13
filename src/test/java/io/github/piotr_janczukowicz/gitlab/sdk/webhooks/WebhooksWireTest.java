package io.github.piotr_janczukowicz.gitlab.sdk.webhooks;

import static io.github.piotr_janczukowicz.gitlab.sdk.webhooks.WebhooksFixtures.groupHook;
import static io.github.piotr_janczukowicz.gitlab.sdk.webhooks.WebhooksFixtures.hook;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.post;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.put;

import io.github.piotr_janczukowicz.gitlab.api.groupwebhooks.GitLabGroupWebhooksCreateTestTrigger;
import io.github.piotr_janczukowicz.gitlab.api.projectwebhooks.GitLabProjectWebhooksCreateTestTrigger;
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
class WebhooksWireTest {

    private static final String H = "/projects/42/hooks/9";
    private static final String GH = "/groups/7/hooks/9";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                post(
                        "Webhook.test(event)",
                        H + "/test/push_events",
                        sdk -> hookOf(sdk).test(GitLabProjectWebhooksCreateTestTrigger.PUSH_EVENTS)),
                delete("Webhook.delete()", H, sdk -> hookOf(sdk).delete()),
                get("Webhook.refresh()", H, sdk -> hookOf(sdk).refresh()),
                put(
                        "WebhookUpdate.send()",
                        H,
                        sdk -> hookOf(sdk).update().name("name").send()),
                post(
                        "GroupWebhook.test(event)",
                        GH + "/test/push_events",
                        sdk -> groupHookOf(sdk).test(GitLabGroupWebhooksCreateTestTrigger.PUSH_EVENTS)),
                delete("GroupWebhook.delete()", GH, sdk -> groupHookOf(sdk).delete()),
                get("GroupWebhook.refresh()", GH, sdk -> groupHookOf(sdk).refresh()),
                put(
                        "GroupWebhookUpdate.send()",
                        GH,
                        sdk -> groupHookOf(sdk).update().name("name").send()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static Webhook hookOf(final GitLabSdk sdk) {
        return new Webhook(sdk.project("42"), hook(9, "https://example.com/hook"));
    }

    private static GroupWebhook groupHookOf(final GitLabSdk sdk) {
        return new GroupWebhook(sdk.group("7"), groupHook(9, "https://example.com/hook"));
    }
}
