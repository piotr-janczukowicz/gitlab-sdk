package io.github.piotr_janczukowicz.gitlab.sdk.tokens;

import static io.github.piotr_janczukowicz.gitlab.sdk.tokens.TokensFixtures.token;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.post;

import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireSweep;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.time.LocalDate;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class TokensWireTest {

    private static final String T = "/projects/42/access_tokens/9";
    private static final String GT = "/groups/7/access_tokens/9";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                post("AccessToken.rotate()", T + "/rotate", sdk -> tokenOf(sdk).rotate()),
                post(
                        "AccessToken.rotate(expiresAt)",
                        T + "/rotate",
                        sdk -> tokenOf(sdk).rotate(LocalDate.parse("2030-01-01"))),
                delete("AccessToken.revoke()", T, sdk -> tokenOf(sdk).revoke()),
                get("AccessToken.refresh()", T, sdk -> tokenOf(sdk).refresh()),
                post(
                        "GroupAccessToken.rotate()",
                        GT + "/rotate",
                        sdk -> groupToken(sdk).rotate()),
                post(
                        "GroupAccessToken.rotate(expiresAt)",
                        GT + "/rotate",
                        sdk -> groupToken(sdk).rotate(LocalDate.parse("2030-01-01"))),
                delete("GroupAccessToken.revoke()", GT, sdk -> groupToken(sdk).revoke()),
                get("GroupAccessToken.refresh()", GT, sdk -> groupToken(sdk).refresh()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static AccessToken tokenOf(final GitLabSdk sdk) {
        return new AccessToken(sdk.project("42"), token(9, "name"));
    }

    private static GroupAccessToken groupToken(final GitLabSdk sdk) {
        return new GroupAccessToken(sdk.group("7"), token(9, "name"));
    }
}
