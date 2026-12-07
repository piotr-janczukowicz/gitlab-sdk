package io.github.piotr_janczukowicz.gitlab.sdk.badges;

import static io.github.piotr_janczukowicz.gitlab.sdk.badges.BadgesFixtures.badge;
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
class BadgesWireTest {

    private static final String B = "/projects/42/badges/9";
    private static final String GB = "/groups/7/badges/9";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                delete("Badge.delete()", B, sdk -> badgeOf(sdk).delete()),
                get("Badge.refresh()", B, sdk -> badgeOf(sdk).refresh()),
                put(
                        "BadgeUpdate.send()",
                        B,
                        sdk -> badgeOf(sdk).update().name("name").send()),
                delete("GroupBadge.delete()", GB, sdk -> groupBadge(sdk).delete()),
                get("GroupBadge.refresh()", GB, sdk -> groupBadge(sdk).refresh()),
                put(
                        "GroupBadgeUpdate.send()",
                        GB,
                        sdk -> groupBadge(sdk).update().name("name").send()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static Badge badgeOf(final GitLabSdk sdk) {
        return new Badge(sdk.project("42"), badge(9));
    }

    private static GroupBadge groupBadge(final GitLabSdk sdk) {
        return new GroupBadge(sdk.group("7"), badge(9));
    }
}
