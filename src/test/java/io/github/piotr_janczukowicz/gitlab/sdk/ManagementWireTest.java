package io.github.piotr_janczukowicz.gitlab.sdk;

import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.post;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.put;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabEmailBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabSSHKeyBuilder;
import io.github.piotr_janczukowicz.gitlab.api.keys.GitLabGpgKeyBuilder;
import io.github.piotr_janczukowicz.gitlab.sdk.account.Email;
import io.github.piotr_janczukowicz.gitlab.sdk.account.GpgKey;
import io.github.piotr_janczukowicz.gitlab.sdk.account.SshKey;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireSweep;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class ManagementWireTest {

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                post(
                        "ProjectDraft.send()",
                        "/projects",
                        sdk -> sdk.createProject("name")
                                .description("description")
                                .send()),
                put(
                        "ProjectUpdate.send()",
                        "/projects/42",
                        sdk -> sdk.project("42")
                                .update()
                                .description("description")
                                .send()),
                post(
                        "GroupDraft.send()",
                        "/groups",
                        sdk -> sdk.createGroup("name", "path")
                                .description("description")
                                .send()),
                put(
                        "GroupUpdate.send()",
                        "/groups/7",
                        sdk -> sdk.group("7")
                                .update()
                                .description("description")
                                .send()),
                get("User.refresh()", "/users/9", sdk -> user(sdk).refresh()),
                get(
                        "User.associationsCount()",
                        "/users/9/associations_count",
                        sdk -> user(sdk).associationsCount()),
                delete(
                        "Email.delete()",
                        "/user/emails/9",
                        sdk -> new Email(
                                        sdk,
                                        GitLabEmailBuilder.builder()
                                                .id(9L)
                                                .email("jane@example.com")
                                                .build())
                                .delete()),
                delete(
                        "GpgKey.delete()",
                        "/user/gpg_keys/9",
                        sdk -> new GpgKey(
                                        sdk,
                                        GitLabGpgKeyBuilder.builder()
                                                .id(9L)
                                                .key("key")
                                                .build())
                                .delete()),
                delete(
                        "SshKey.delete()",
                        "/user/keys/9",
                        sdk -> new SshKey(
                                        sdk,
                                        GitLabSSHKeyBuilder.builder()
                                                .id(9L)
                                                .title("title")
                                                .key("key")
                                                .build())
                                .delete()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static User user(final GitLabSdk sdk) {
        return new User(sdk, ProjectsFixtures.profile(9, "jane"));
    }
}
