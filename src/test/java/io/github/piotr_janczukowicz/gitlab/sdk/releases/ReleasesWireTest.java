package io.github.piotr_janczukowicz.gitlab.sdk.releases;

import static io.github.piotr_janczukowicz.gitlab.sdk.releases.ReleasesFixtures.link;
import static io.github.piotr_janczukowicz.gitlab.sdk.releases.ReleasesFixtures.release;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.post;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.put;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabReleaseLinkType;
import io.github.piotr_janczukowicz.gitlab.api.releaselinks.GitLabProjectReleaseLinksCreatePayloadBuilder;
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
class ReleasesWireTest {

    private static final String R = "/projects/42/releases/v1";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                post(
                        "Release.collectEvidence()",
                        R + "/evidence",
                        sdk -> releaseOf(sdk).collectEvidence()),
                get(
                        "Release.links()",
                        R + "/assets/links",
                        sdk -> releaseOf(sdk).links()),
                get(
                        "Release.link(linkId)",
                        R + "/assets/links/9",
                        sdk -> releaseOf(sdk).link(9)),
                post(
                        "Release.createLink(name, url)",
                        R + "/assets/links",
                        sdk -> releaseOf(sdk).createLink("name", "https://example.com/file")),
                post(
                        "Release.createLink(payload)",
                        R + "/assets/links",
                        sdk -> releaseOf(sdk)
                                .createLink(GitLabProjectReleaseLinksCreatePayloadBuilder.builder()
                                        .name("name")
                                        .url("https://example.com/file")
                                        .build())),
                delete("Release.delete()", R, sdk -> releaseOf(sdk).delete()),
                get("Release.refresh()", R, sdk -> releaseOf(sdk).refresh()),
                put(
                        "ReleaseUpdate.send()",
                        R,
                        sdk -> releaseOf(sdk).update().name("name").send()),
                delete(
                        "ReleaseLink.delete()",
                        R + "/assets/links/9",
                        sdk -> linkOf(sdk).delete()),
                get(
                        "ReleaseLink.refresh()",
                        R + "/assets/links/9",
                        sdk -> linkOf(sdk).refresh()),
                put(
                        "ReleaseLinkUpdate.send()",
                        R + "/assets/links/9",
                        sdk -> linkOf(sdk).update().name("name").send()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static Release releaseOf(final GitLabSdk sdk) {
        return new Release(sdk.project("42"), release("v1"));
    }

    private static ReleaseLink linkOf(final GitLabSdk sdk) {
        return new ReleaseLink(releaseOf(sdk), link(9, "name", GitLabReleaseLinkType.OTHER));
    }
}
