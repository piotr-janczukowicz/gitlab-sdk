package io.github.piotr_janczukowicz.gitlab.sdk.snippets;

import static io.github.piotr_janczukowicz.gitlab.sdk.snippets.SnippetsFixtures.personalSnippet;
import static io.github.piotr_janczukowicz.gitlab.sdk.snippets.SnippetsFixtures.projectSnippet;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.StubServerFixtures.API_ROOT;
import static io.github.piotr_janczukowicz.http.HttpHeaderNames.CONTENT_TYPE;

import io.github.piotr_janczukowicz.gitlab.api.codesnippets.GitLabCodeSnippetsCreateFileBuilder;
import io.github.piotr_janczukowicz.gitlab.api.codesnippets.GitLabCodeSnippetsCreatePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.codesnippets.GitLabCodeSnippetsCreateVisibility;
import io.github.piotr_janczukowicz.gitlab.api.projectsnippets.GitLabProjectSnippetsCreateFileBuilder;
import io.github.piotr_janczukowicz.gitlab.api.projectsnippets.GitLabProjectSnippetsCreatePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.projectsnippets.GitLabProjectSnippetsCreateVisibility;
import io.github.piotr_janczukowicz.gitlab.client.GitLabClient;
import io.github.piotr_janczukowicz.gitlab.json.GitLabJsonCodecs;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.StubServerFixtures;
import io.github.piotr_janczukowicz.http.HttpMethod;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.test.http.StubHttpServer.StubResponse;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

@IntegrationTest
class SnippetsCreateBodyTest {

    private static final String PROJECT_SNIPPETS = API_ROOT + "/projects/42/snippets";
    private static final String PERSONAL_SNIPPETS = API_ROOT + "/snippets";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    @Test
    void create_shouldSendFilesWithoutFileName_whenProjectSnippetHasOneFile() throws Exception {
        HTTP.stub(HttpMethod.POST, PROJECT_SNIPPETS, json(projectSnippet(1)));

        try (GitLabClient client = StubServerFixtures.client(HTTP)) {
            GitLabSdk.of(client).project("42").snippets().create("t", SnippetVisibility.PRIVATE, "dir/a.rb", "puts 1");
        }

        HTTP.verifyBody(
                HttpMethod.POST,
                PROJECT_SNIPPETS,
                "{\"title\":\"t\",\"visibility\":\"private\",\"files\":[{\"file_path\":\"dir/a.rb\",\"content\":\"puts 1\"}]}");
    }

    @Test
    void create_shouldSendFilesWithoutFileName_whenProjectSnippetHasSeveralFiles() throws Exception {
        HTTP.stub(HttpMethod.POST, PROJECT_SNIPPETS, json(projectSnippet(1)));

        try (GitLabClient client = StubServerFixtures.client(HTTP)) {
            GitLabSdk.of(client)
                    .project("42")
                    .snippets()
                    .create(GitLabProjectSnippetsCreatePayloadBuilder.builder()
                            .title("t")
                            .visibility(GitLabProjectSnippetsCreateVisibility.PRIVATE)
                            .files(List.of(
                                    GitLabProjectSnippetsCreateFileBuilder.builder()
                                            .filePath("a.txt")
                                            .content("a")
                                            .build(),
                                    GitLabProjectSnippetsCreateFileBuilder.builder()
                                            .filePath("b.txt")
                                            .content("b")
                                            .build()))
                            .build());
        }

        HTTP.verifyBody(
                HttpMethod.POST,
                PROJECT_SNIPPETS,
                "{\"title\":\"t\",\"visibility\":\"private\",\"files\":[{\"file_path\":\"a.txt\",\"content\":\"a\"},{\"file_path\":\"b.txt\",\"content\":\"b\"}]}");
    }

    @Test
    void create_shouldSendFilesWithoutFileName_whenPersonalSnippetHasOneFile() throws Exception {
        HTTP.stub(HttpMethod.POST, PERSONAL_SNIPPETS, json(personalSnippet(1)));

        try (GitLabClient client = StubServerFixtures.client(HTTP)) {
            GitLabSdk.of(client).snippets().create("t", SnippetVisibility.PRIVATE, "dir/a.rb", "puts 1");
        }

        HTTP.verifyBody(
                HttpMethod.POST,
                PERSONAL_SNIPPETS,
                "{\"title\":\"t\",\"visibility\":\"private\",\"files\":[{\"file_path\":\"dir/a.rb\",\"content\":\"puts 1\"}]}");
    }

    @Test
    void create_shouldSendFilesWithoutFileName_whenPersonalSnippetHasSeveralFiles() throws Exception {
        HTTP.stub(HttpMethod.POST, PERSONAL_SNIPPETS, json(personalSnippet(1)));

        try (GitLabClient client = StubServerFixtures.client(HTTP)) {
            GitLabSdk.of(client)
                    .snippets()
                    .create(GitLabCodeSnippetsCreatePayloadBuilder.builder()
                            .title("t")
                            .visibility(GitLabCodeSnippetsCreateVisibility.PRIVATE)
                            .files(List.of(
                                    GitLabCodeSnippetsCreateFileBuilder.builder()
                                            .filePath("a.txt")
                                            .content("a")
                                            .build(),
                                    GitLabCodeSnippetsCreateFileBuilder.builder()
                                            .filePath("b.txt")
                                            .content("b")
                                            .build()))
                            .build());
        }

        HTTP.verifyBody(
                HttpMethod.POST,
                PERSONAL_SNIPPETS,
                "{\"title\":\"t\",\"visibility\":\"private\",\"files\":[{\"file_path\":\"a.txt\",\"content\":\"a\"},{\"file_path\":\"b.txt\",\"content\":\"b\"}]}");
    }

    private static StubResponse json(final Object value) {
        return StubHttpServer.status(200)
                .header(CONTENT_TYPE, "application/json")
                .body(GitLabJsonCodecs.defaults().encode(value));
    }
}
