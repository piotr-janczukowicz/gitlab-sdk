package io.github.piotr_janczukowicz.gitlab.sdk;

import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.post;

import io.github.piotr_janczukowicz.gitlab.api.groups.GitLabGroupGroupsListFilter;
import io.github.piotr_janczukowicz.gitlab.api.issues.GitLabInstanceIssuesListFilter;
import io.github.piotr_janczukowicz.gitlab.api.mergerequests.GitLabInstanceMergeRequestsListFilter;
import io.github.piotr_janczukowicz.gitlab.api.projects.GitLabInstanceProjectsListFilter;
import io.github.piotr_janczukowicz.gitlab.api.projects.GitLabProjectProjectsListFilter;
import io.github.piotr_janczukowicz.gitlab.api.users.GitLabUsersListFilter;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireSweep;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.time.Instant;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class GitLabSdkWireTest {

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                get("GitLabSdk.user(id)", "/users/9", sdk -> sdk.user(9)),
                get("GitLabSdk.runner(id)", "/runners/9", sdk -> sdk.runner(9)),
                get("GitLabSdk.issues()", "/issues", sdk -> sdk.issues()),
                get("GitLabSdk.issues(filter)", "/issues", sdk -> sdk.issues(GitLabInstanceIssuesListFilter.empty())),
                get("GitLabSdk.mergeRequests()", "/merge_requests", sdk -> sdk.mergeRequests()),
                get(
                        "GitLabSdk.mergeRequests(filter)",
                        "/merge_requests",
                        sdk -> sdk.mergeRequests(GitLabInstanceMergeRequestsListFilter.empty())),
                get("GitLabSdk.projects()", "/projects", sdk -> sdk.projects()),
                get(
                        "GitLabSdk.projects(filter)",
                        "/projects",
                        sdk -> sdk.projects(GitLabProjectProjectsListFilter.empty())),
                get(
                        "User.projects(filter)",
                        "/users/9/projects",
                        sdk -> new User(sdk, ProjectsFixtures.profile(9L, "tanuki"))
                                .projects(GitLabInstanceProjectsListFilter.empty())),
                get(
                        "User.starredProjects()",
                        "/users/9/starred_projects",
                        sdk -> new User(sdk, ProjectsFixtures.profile(9L, "tanuki")).starredProjects()),
                get("GitLabSdk.groups()", "/groups", sdk -> sdk.groups()),
                get("GitLabSdk.groups(filter)", "/groups", sdk -> sdk.groups(GitLabGroupGroupsListFilter.empty())),
                get("GitLabSdk.users()", "/users", sdk -> sdk.users()),
                get("GitLabSdk.users(filter)", "/users", sdk -> sdk.users(GitLabUsersListFilter.empty())),
                get("GitLabSdk.userByUsername(username)", "/users", sdk -> sdk.userByUsername("jane")),
                get("Me.profile()", "/user", sdk -> sdk.me().profile()),
                get("Me.sshKeys()", "/user/keys", sdk -> sdk.me().sshKeys()),
                post(
                        "Me.addSshKey(title, key, expiresAt)",
                        "/user/keys",
                        sdk -> sdk.me().addSshKey("title", "ssh-ed25519 AAAA", Instant.parse("2030-01-01T00:00:00Z"))),
                get("Me.emails()", "/user/emails", sdk -> sdk.me().emails()),
                post("Me.addEmail(email)", "/user/emails", sdk -> sdk.me().addEmail("jane@example.com")),
                get("Me.gpgKeys()", "/user/gpg_keys", sdk -> sdk.me().gpgKeys()),
                post(
                        "Me.addGpgKey(key)",
                        "/user/gpg_keys",
                        sdk -> sdk.me().addGpgKey("-----BEGIN PGP PUBLIC KEY BLOCK-----")));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }
}
