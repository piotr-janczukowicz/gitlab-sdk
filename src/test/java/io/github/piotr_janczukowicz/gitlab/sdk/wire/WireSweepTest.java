package io.github.piotr_janczukowicz.gitlab.sdk.wire;

import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.http.HttpHeaderNames.CONTENT_TYPE;
import static io.github.piotr_janczukowicz.http.HttpMethod.GET;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

@IntegrationTest
class WireSweepTest {

    private static final String PATH = "/users/9";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    @Test
    void run_shouldPass_whenTheServerAnswersNotFound() {
        final WireCall call = get("lookup", PATH, sdk -> sdk.user(9));

        final Throwable thrown = catchThrowable(() -> WireSweep.run(HTTP, call));

        assertThat(thrown).isNull();
    }

    @Test
    void run_shouldPass_whenTheActionEndsWithAStateExceptionWithoutCause() {
        final WireCall call = get("gone", PATH, sdk -> {
            sdk.user(9);
            throw new IllegalStateException("gone");
        });

        final Throwable thrown = catchThrowable(() -> WireSweep.run(HTTP, call));

        assertThat(thrown).isNull();
    }

    @Test
    void run_shouldFail_whenTheAnswerCannotBeDecoded() {
        HTTP.stub(
                GET,
                StubServerFixtures.API_ROOT + PATH,
                StubHttpServer.status(200)
                        .header(CONTENT_TYPE, "application/json")
                        .body("<not json>".getBytes()));
        final WireCall call = get("lookup", PATH, sdk -> sdk.user(9));

        final Throwable thrown = catchThrowable(() -> WireSweep.run(HTTP, call));

        assertThat(thrown).isInstanceOf(AssertionError.class).hasMessageContaining("failed after sending the request");
    }

    @Test
    void run_shouldFail_whenTheActionEndsWithAStateExceptionWithACause() {
        final WireCall call = get("wrapped", PATH, sdk -> {
            sdk.user(9);
            throw new IllegalStateException("wrapped", new RuntimeException("cause"));
        });

        final Throwable thrown = catchThrowable(() -> WireSweep.run(HTTP, call));

        assertThat(thrown).isInstanceOf(AssertionError.class).hasMessageContaining("failed after sending the request");
    }

    @Test
    void run_shouldFail_whenTheActionEndsWithAnUnexpectedException() {
        final WireCall call = get("unexpected", PATH, sdk -> {
            sdk.user(9);
            throw new UnsupportedOperationException("unexpected");
        });

        final Throwable thrown = catchThrowable(() -> WireSweep.run(HTTP, call));

        assertThat(thrown).isInstanceOf(AssertionError.class).hasMessageContaining("failed after sending the request");
    }

    @Test
    void run_shouldFail_whenTheRequestWasNotSent() {
        final WireCall call = get("silent", PATH, sdk -> {});

        final Throwable thrown = catchThrowable(() -> WireSweep.run(HTTP, call));

        assertThat(thrown).isInstanceOf(AssertionError.class).hasMessageContaining("did not send");
    }

    @Test
    void run_shouldFail_whenTheActionSendsAnotherRequest() {
        final WireCall call = get("elsewhere", "/users/10", sdk -> sdk.user(9));

        final Throwable thrown = catchThrowable(() -> WireSweep.run(HTTP, call));

        assertThat(thrown).isInstanceOf(AssertionError.class).hasMessageContaining("did not send");
    }
}
