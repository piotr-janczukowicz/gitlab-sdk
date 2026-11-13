package io.github.piotr_janczukowicz.gitlab.sdk.deploy;

import static io.github.piotr_janczukowicz.gitlab.sdk.deploy.DeployFixtures.key;
import static io.github.piotr_janczukowicz.gitlab.sdk.deploy.DeployFixtures.token;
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
class DeployWireTest {

    private static final String K = "/projects/42/deploy_keys/9";
    private static final String T = "/projects/42/deploy_tokens/9";
    private static final String GT = "/groups/7/deploy_tokens/9";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                delete("DeployKey.delete()", K, sdk -> keyOf(sdk).delete()),
                get("DeployKey.refresh()", K, sdk -> keyOf(sdk).refresh()),
                put(
                        "DeployKeyUpdate.send()",
                        K,
                        sdk -> keyOf(sdk).update().title("title").send()),
                delete("DeployToken.delete()", T, sdk -> tokenOf(sdk).delete()),
                get("DeployToken.refresh()", T, sdk -> tokenOf(sdk).refresh()),
                delete("GroupDeployToken.delete()", GT, sdk -> groupToken(sdk).delete()),
                get("GroupDeployToken.refresh()", GT, sdk -> groupToken(sdk).refresh()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static DeployKey keyOf(final GitLabSdk sdk) {
        return new DeployKey(sdk.project("42"), key(9, "title"));
    }

    private static DeployToken tokenOf(final GitLabSdk sdk) {
        return new DeployToken(sdk.project("42"), token(9, "name"));
    }

    private static GroupDeployToken groupToken(final GitLabSdk sdk) {
        return new GroupDeployToken(sdk.group("7"), token(9, "name"));
    }
}
