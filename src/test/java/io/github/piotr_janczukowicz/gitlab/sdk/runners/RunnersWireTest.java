package io.github.piotr_janczukowicz.gitlab.sdk.runners;

import static io.github.piotr_janczukowicz.gitlab.sdk.runners.RunnersFixtures.runner;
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
class RunnersWireTest {

    private static final String R = "/runners/9";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                get("Runner.refresh()", R, sdk -> runnerOf(sdk).refresh()),
                delete("Runner.delete()", R, sdk -> runnerOf(sdk).delete()),
                delete(
                        "Runner.disable(project)",
                        "/projects/42/runners/9",
                        sdk -> runnerOf(sdk).disable(sdk.project("42"))),
                get("Runner.managers()", R + "/managers", sdk -> runnerOf(sdk).managers()),
                get("Runner.jobs()", R + "/jobs", sdk -> runnerOf(sdk).jobs()),
                post(
                        "Runner.resetAuthenticationToken()",
                        R + "/reset_authentication_token",
                        sdk -> runnerOf(sdk).resetAuthenticationToken()),
                put(
                        "RunnerUpdate.send()",
                        R,
                        sdk -> runnerOf(sdk).update().paused(true).send()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static Runner runnerOf(final GitLabSdk sdk) {
        return new Runner(sdk, runner(9));
    }
}
