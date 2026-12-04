package io.github.piotr_janczukowicz.gitlab.sdk.environments;

import static io.github.piotr_janczukowicz.gitlab.sdk.environments.EnvironmentsFixtures.deployment;
import static io.github.piotr_janczukowicz.gitlab.sdk.environments.EnvironmentsFixtures.environment;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.post;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.put;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabDeploymentStatus;
import io.github.piotr_janczukowicz.gitlab.api.deployments.GitLabDeploymentWriteStatus;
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
class EnvironmentsWireTest {

    private static final String D = "/projects/42/deployments/9";
    private static final String E = "/projects/42/environments/9";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                put(
                        "Deployment.updateStatus(status)",
                        D,
                        sdk -> deploymentOf(sdk).updateStatus(GitLabDeploymentWriteStatus.SUCCESS)),
                post(
                        "Deployment.approve(comment)",
                        D + "/approval",
                        sdk -> deploymentOf(sdk).approve("ok")),
                post(
                        "Deployment.reject(comment)",
                        D + "/approval",
                        sdk -> deploymentOf(sdk).reject("no")),
                get(
                        "Deployment.mergeRequests()",
                        D + "/merge_requests",
                        sdk -> deploymentOf(sdk).mergeRequests()),
                delete("Deployment.delete()", D, sdk -> deploymentOf(sdk).delete()),
                get("Deployment.refresh()", D, sdk -> deploymentOf(sdk).refresh()),
                post(
                        "Environment.stop()",
                        E + "/stop",
                        sdk -> environmentOf(sdk).stop()),
                post(
                        "Environment.stop(force)",
                        E + "/stop",
                        sdk -> environmentOf(sdk).stop(true)),
                delete("Environment.delete()", E, sdk -> environmentOf(sdk).delete()),
                get(
                        "Environment.deployments()",
                        "/projects/42/deployments",
                        sdk -> environmentOf(sdk).deployments()),
                get("Environment.refresh()", E, sdk -> environmentOf(sdk).refresh()),
                put(
                        "EnvironmentUpdate.send()",
                        E,
                        sdk -> environmentOf(sdk)
                                .update()
                                .description("description")
                                .send()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static Deployment deploymentOf(final GitLabSdk sdk) {
        return new Deployment(sdk.project("42"), deployment(9, GitLabDeploymentStatus.RUNNING));
    }

    private static Environment environmentOf(final GitLabSdk sdk) {
        return new Environment(sdk.project("42"), environment(9, "production", null));
    }
}
