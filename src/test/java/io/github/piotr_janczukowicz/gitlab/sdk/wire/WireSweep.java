package io.github.piotr_janczukowicz.gitlab.sdk.wire;

import io.github.piotr_janczukowicz.gitlab.client.GitLabClient;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;

public final class WireSweep {

    private WireSweep() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static void run(final StubHttpServer server, final WireCall call) throws Exception {
        Exception failure = null;
        try (GitLabClient client = StubServerFixtures.client(server)) {
            call.action().run(GitLabSdk.of(client));
        } catch (final Exception e) {
            failure = e;
        }
        if (failure instanceof IllegalArgumentException || failure instanceof NullPointerException) {
            throw failure;
        }
        try {
            server.verifyRequested(call.method(), StubServerFixtures.API_ROOT + call.path());
        } catch (final AssertionError missing) {
            if (failure == null) {
                throw missing;
            }
            failure.addSuppressed(missing);
            throw failure;
        }
    }
}
