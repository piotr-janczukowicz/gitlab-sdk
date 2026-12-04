package io.github.piotr_janczukowicz.gitlab.sdk;

import static io.github.piotr_janczukowicz.gitlab.sdk.wire.StubServerFixtures.API_ROOT;
import static io.github.piotr_janczukowicz.http.HttpHeaderNames.CONTENT_TYPE;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabGroupLabelBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabIssueState;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabNamespaceBasicBuilder;
import io.github.piotr_janczukowicz.gitlab.api.issues.GitLabIssueBuilder;
import io.github.piotr_janczukowicz.gitlab.api.labels.GitLabProjectLabelBuilder;
import io.github.piotr_janczukowicz.gitlab.api.projects.GitLabProjectWithAccessAndCatalogBuilder;
import io.github.piotr_janczukowicz.gitlab.client.GitLabClient;
import io.github.piotr_janczukowicz.gitlab.json.GitLabJsonCodecs;
import io.github.piotr_janczukowicz.gitlab.sdk.issues.Issue;
import io.github.piotr_janczukowicz.gitlab.sdk.issues.Label;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.StubServerFixtures;
import io.github.piotr_janczukowicz.http.HttpMethod;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.test.http.StubHttpServer.StubResponse;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

@IntegrationTest
class WireFlowTest {

    private static final String PROJECT = API_ROOT + "/projects/42";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    @Test
    void promote_shouldPromoteTheLabelOfTheProjectGroup_whenTheProjectBelongsToAGroup() throws Exception {
        HTTP.stub(HttpMethod.GET, PROJECT, json(projectInGroup()));
        HTTP.stub(
                HttpMethod.GET,
                PROJECT + "/labels/bug",
                json(GitLabProjectLabelBuilder.builder()
                        .name("bug")
                        .color("#ff0000")
                        .build()));
        HTTP.stub(
                HttpMethod.PUT,
                PROJECT + "/labels/bug/promote",
                json(GitLabGroupLabelBuilder.builder()
                        .name("bug")
                        .color("#ff0000")
                        .build()));

        try (GitLabClient client = StubServerFixtures.client(HTTP)) {
            final Label label = GitLabSdk.of(client).project("42").label("bug").orElseThrow();

            label.promote();
        }

        HTTP.verifyRequested(HttpMethod.PUT, PROJECT + "/labels/bug/promote");
    }

    @Test
    void archive_shouldPostThenFetchTheProject_whenTheProjectIsArchived() throws Exception {
        HTTP.stub(HttpMethod.POST, PROJECT + "/archive", json(projectInGroup()));
        HTTP.stub(HttpMethod.GET, PROJECT, json(projectInGroup()));

        try (GitLabClient client = StubServerFixtures.client(HTTP)) {
            final Project archived = GitLabSdk.of(client).project("42").archive();

            assertThat(archived.response()).isNotNull();
        }

        HTTP.verifyRequested(HttpMethod.POST, PROJECT + "/archive");
        HTTP.verifyRequested(HttpMethod.GET, PROJECT);
    }

    @Test
    void send_shouldSendZeroMilestone_whenClearMilestoneIsRequested() throws Exception {
        final String path = PROJECT + "/issues/7";
        HTTP.stub(
                HttpMethod.GET,
                path,
                json(GitLabIssueBuilder.builder()
                        .iid(7L)
                        .title("t")
                        .state(GitLabIssueState.OPENED)
                        .build()));
        HTTP.stub(
                HttpMethod.PUT,
                path,
                json(GitLabIssueBuilder.builder()
                        .iid(7L)
                        .title("t")
                        .state(GitLabIssueState.OPENED)
                        .build()));

        try (GitLabClient client = StubServerFixtures.client(HTTP)) {
            final Issue issue = GitLabSdk.of(client).project("42").issue(7).orElseThrow();

            issue.update().clearMilestone().send();
        }

        HTTP.verifyBody(HttpMethod.PUT, path, "{\"milestone_id\":0}");
    }

    @Test
    void send_shouldSendEmptyDescription_whenClearDescriptionIsRequested() throws Exception {
        final String path = PROJECT + "/issues/7";
        HTTP.stub(
                HttpMethod.GET,
                path,
                json(GitLabIssueBuilder.builder()
                        .iid(7L)
                        .title("t")
                        .state(GitLabIssueState.OPENED)
                        .build()));
        HTTP.stub(
                HttpMethod.PUT,
                path,
                json(GitLabIssueBuilder.builder()
                        .iid(7L)
                        .title("t")
                        .state(GitLabIssueState.OPENED)
                        .build()));

        try (GitLabClient client = StubServerFixtures.client(HTTP)) {
            final Issue issue = GitLabSdk.of(client).project("42").issue(7).orElseThrow();

            issue.update().clearDescription().send();
        }

        HTTP.verifyBody(HttpMethod.PUT, path, "{\"description\":\"\"}");
    }

    private static StubResponse json(final Object value) {
        return StubHttpServer.status(200)
                .header(CONTENT_TYPE, "application/json")
                .body(GitLabJsonCodecs.defaults().encode(value));
    }

    private static Object projectInGroup() {
        return GitLabProjectWithAccessAndCatalogBuilder.builder()
                .id(42L)
                .path("project")
                .namespace(GitLabNamespaceBasicBuilder.builder()
                        .kind("group")
                        .id(7L)
                        .fullPath("group")
                        .build())
                .build();
    }
}
