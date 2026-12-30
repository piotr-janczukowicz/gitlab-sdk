package io.github.piotr_janczukowicz.gitlab.sdk.wire;

import io.github.piotr_janczukowicz.gitlab.client.GitLabAuthenticationProviders;
import io.github.piotr_janczukowicz.gitlab.client.GitLabClient;
import io.github.piotr_janczukowicz.gitlab.client.GitLabClientConfiguration;
import io.github.piotr_janczukowicz.gitlab.client.GitLabClients;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;

public final class StubServerFixtures {

    public static final String API_ROOT = "/api/v4";

    private StubServerFixtures() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static GitLabClient client(final StubHttpServer server) {
        final GitLabClientConfiguration configuration = GitLabClientConfiguration.builder()
                .settings(settings -> settings.baseUri(server.baseUri()).allowInsecureHttp(true))
                .build();
        return GitLabClients.create(
                GitLabAuthenticationProviders.personalToken("token-for-a-test"), "gitlab-sdk-test/1.0", configuration);
    }
}
