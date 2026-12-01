package io.github.piotr_janczukowicz.gitlab.sdk.snippets;

import static io.github.piotr_janczukowicz.gitlab.sdk.snippets.SnippetsFixtures.personalSnippet;
import static io.github.piotr_janczukowicz.gitlab.sdk.snippets.SnippetsFixtures.projectSnippet;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.post;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.put;

import io.github.piotr_janczukowicz.gitlab.api.codesnippets.GitLabCodeSnippetsCreatePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.codesnippets.GitLabCodeSnippetsCreateVisibility;
import io.github.piotr_janczukowicz.gitlab.api.projectsnippets.GitLabProjectProjectSnippetsCreatePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.projectsnippets.GitLabProjectProjectSnippetsCreateVisibility;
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
class SnippetsWireTest {

    private static final String PS = "/snippets/9";
    private static final String S = "/projects/42/snippets/9";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                get("PersonalSnippets.all()", "/snippets", sdk -> sdk.snippets().all()),
                get("PersonalSnippets.find(id)", PS, sdk -> sdk.snippets().find(9)),
                post(
                        "PersonalSnippets.create(title, visibility, filePath, content)",
                        "/snippets",
                        sdk -> sdk.snippets().create("title", SnippetVisibility.PRIVATE, "a.rb", "puts 1")),
                post(
                        "PersonalSnippets.create(payload)",
                        "/snippets",
                        sdk -> sdk.snippets()
                                .create(GitLabCodeSnippetsCreatePayloadBuilder.builder()
                                        .title("title")
                                        .visibility(GitLabCodeSnippetsCreateVisibility.of("private"))
                                        .content("puts 1")
                                        .fileName("a.rb")
                                        .build())),
                get(
                        "PersonalSnippet.fetchContent()",
                        PS + "/raw",
                        sdk -> personalOf(sdk).fetchContent()),
                get(
                        "PersonalSnippet.fetchFileContent(path, ref)",
                        PS + "/files/main/a.rb/raw",
                        sdk -> personalOf(sdk).fetchFileContent("a.rb", "main")),
                get("PersonalSnippet.refresh()", PS, sdk -> personalOf(sdk).refresh()),
                delete("PersonalSnippet.delete()", PS, sdk -> personalOf(sdk).delete()),
                put(
                        "PersonalSnippetUpdate.send()",
                        PS,
                        sdk -> personalOf(sdk).update().title("title").send()),
                get(
                        "ProjectSnippets.all()",
                        "/projects/42/snippets",
                        sdk -> sdk.project("42").snippets().all()),
                get(
                        "ProjectSnippets.find(id)",
                        S,
                        sdk -> sdk.project("42").snippets().find(9)),
                post(
                        "ProjectSnippets.create(title, visibility, filePath, content)",
                        "/projects/42/snippets",
                        sdk -> sdk.project("42")
                                .snippets()
                                .create("title", SnippetVisibility.PRIVATE, "a.rb", "puts 1")),
                post(
                        "ProjectSnippets.create(payload)",
                        "/projects/42/snippets",
                        sdk -> sdk.project("42")
                                .snippets()
                                .create(GitLabProjectProjectSnippetsCreatePayloadBuilder.builder()
                                        .title("title")
                                        .visibility(GitLabProjectProjectSnippetsCreateVisibility.of("private"))
                                        .content("puts 1")
                                        .fileName("a.rb")
                                        .build())),
                get("Snippet.fetchContent()", S + "/raw", sdk -> projectOf(sdk).fetchContent()),
                get(
                        "Snippet.fetchFileContent(path, ref)",
                        S + "/files/main/a.rb/raw",
                        sdk -> projectOf(sdk).fetchFileContent("a.rb", "main")),
                get("Snippet.refresh()", S, sdk -> projectOf(sdk).refresh()),
                delete("Snippet.delete()", S, sdk -> projectOf(sdk).delete()),
                put(
                        "SnippetUpdate.send()",
                        S,
                        sdk -> projectOf(sdk).update().title("title").send()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static PersonalSnippet personalOf(final GitLabSdk sdk) {
        return new PersonalSnippet(sdk.snippets(), personalSnippet(9));
    }

    private static Snippet projectOf(final GitLabSdk sdk) {
        return new Snippet(sdk.project("42").snippets(), projectSnippet(9));
    }
}
