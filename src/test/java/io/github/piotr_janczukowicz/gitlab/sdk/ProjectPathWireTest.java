package io.github.piotr_janczukowicz.gitlab.sdk;

import static io.github.piotr_janczukowicz.http.HttpMethod.GET;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import io.github.piotr_janczukowicz.gitlab.client.GitLabClient;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.StubServerFixtures;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

@IntegrationTest
class ProjectPathWireTest {

    private static final String BRANCHES = StubServerFixtures.API_ROOT + "/projects/42/repository/branches";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    @Test
    void branch_shouldThrowIllegalArgumentExceptionAndSendNoRequest_whenTheNameIsADotSegment() throws Exception {
        final Throwable thrown;
        try (GitLabClient client = StubServerFixtures.client(HTTP)) {
            thrown = catchThrowable(() -> GitLabSdk.of(client).project("42").branch(".."));
        }

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
        HTTP.verifyRequested(GET, BRANCHES + "/..", 0);
        HTTP.verifyRequested(GET, BRANCHES, 0);
    }
}
