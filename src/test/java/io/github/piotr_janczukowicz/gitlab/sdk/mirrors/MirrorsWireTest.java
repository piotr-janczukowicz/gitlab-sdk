package io.github.piotr_janczukowicz.gitlab.sdk.mirrors;

import static io.github.piotr_janczukowicz.gitlab.sdk.mirrors.MirrorsFixtures.pull;
import static io.github.piotr_janczukowicz.gitlab.sdk.mirrors.MirrorsFixtures.remote;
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
class MirrorsWireTest {

    private static final String R = "/projects/42/remote_mirrors/9";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                get(
                        "PullMirror.refresh()",
                        "/projects/42/mirror/pull",
                        sdk -> pullMirror(sdk).refresh()),
                put(
                        "PullMirrorUpdate.send()",
                        "/projects/42/mirror/pull",
                        sdk -> pullMirror(sdk).update().enabled(true).send()),
                post(
                        "RemoteMirror.sync()",
                        R + "/sync",
                        sdk -> remoteMirror(sdk).sync()),
                delete("RemoteMirror.delete()", R, sdk -> remoteMirror(sdk).delete()),
                get("RemoteMirror.refresh()", R, sdk -> remoteMirror(sdk).refresh()),
                put(
                        "RemoteMirrorUpdate.send()",
                        R,
                        sdk -> remoteMirror(sdk).update().enabled(true).send()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static PullMirror pullMirror(final GitLabSdk sdk) {
        return new PullMirror(sdk.project("42"), pull(9));
    }

    private static RemoteMirror remoteMirror(final GitLabSdk sdk) {
        return new RemoteMirror(sdk.project("42"), remote(9));
    }
}
