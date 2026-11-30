package io.github.piotr_janczukowicz.gitlab.sdk.dependencies;

import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;

import io.github.piotr_janczukowicz.gitlab.api.dependencies.GitLabProjectDependenciesListPackageManager;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireSweep;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class DependenciesWireTest {

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                get(
                        "Dependencies.all()",
                        "/projects/42/dependencies",
                        sdk -> sdk.project("42").dependencies().all()),
                get(
                        "Dependencies.all(first, more)",
                        "/projects/42/dependencies",
                        sdk -> sdk.project("42")
                                .dependencies()
                                .all(GitLabProjectDependenciesListPackageManager.fromWire("npm"))));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }
}
