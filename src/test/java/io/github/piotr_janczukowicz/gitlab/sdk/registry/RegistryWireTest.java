package io.github.piotr_janczukowicz.gitlab.sdk.registry;

import static io.github.piotr_janczukowicz.gitlab.sdk.registry.RegistryFixtures.details;
import static io.github.piotr_janczukowicz.gitlab.sdk.registry.RegistryFixtures.repository;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;

import io.github.piotr_janczukowicz.gitlab.api.containerregistry.GitLabProjectContainerRegistryDeleteTagFilterBuilder;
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
class RegistryWireTest {

    private static final String R = "/projects/42/registry/repositories/9";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                get(
                        "RegistryRepository.refresh()",
                        "/registry/repositories/9",
                        sdk -> repositoryOf(sdk).refresh()),
                get(
                        "RegistryRepository.tags()",
                        R + "/tags",
                        sdk -> repositoryOf(sdk).tags()),
                get(
                        "RegistryRepository.tag(name)",
                        R + "/tags/latest",
                        sdk -> repositoryOf(sdk).tag("latest")),
                delete(
                        "RegistryRepository.delete()",
                        R,
                        sdk -> repositoryOf(sdk).delete()),
                delete(
                        "RegistryRepository.deleteTags(filter)",
                        R + "/tags",
                        sdk -> repositoryOf(sdk)
                                .deleteTags(GitLabProjectContainerRegistryDeleteTagFilterBuilder.builder()
                                        .nameRegexDelete(".*")
                                        .build())),
                get(
                        "RegistryTag.refresh()",
                        R + "/tags/latest",
                        sdk -> tagOf(sdk).refresh()),
                delete(
                        "RegistryTag.delete()",
                        R + "/tags/latest",
                        sdk -> tagOf(sdk).delete()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static RegistryRepository repositoryOf(final GitLabSdk sdk) {
        return new RegistryRepository(sdk.project("42"), repository(9));
    }

    private static RegistryTag tagOf(final GitLabSdk sdk) {
        return new RegistryTag(repositoryOf(sdk), details("latest"));
    }
}
