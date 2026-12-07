package io.github.piotr_janczukowicz.gitlab.sdk.wikis;

import static io.github.piotr_janczukowicz.gitlab.sdk.wikis.WikisFixtures.page;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.post;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.put;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabWikiFormat;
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
class WikisWireTest {

    private static final String P = "/projects/42/wikis";
    private static final String G = "/groups/7/wikis";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                get(
                        "Wiki.all() of a project",
                        P,
                        sdk -> sdk.project("42").wiki().all()),
                get(
                        "Wiki.find(slug) of a project",
                        P + "/home",
                        sdk -> sdk.project("42").wiki().find("home")),
                post(
                        "Wiki.create(title, content) of a project",
                        P,
                        sdk -> sdk.project("42").wiki().create("title", "content")),
                post(
                        "Wiki.create(title, content, format) of a project",
                        P,
                        sdk -> sdk.project("42").wiki().create("title", "content", GitLabWikiFormat.MARKDOWN)),
                post(
                        "Wiki.uploadAttachment(fileName, content) of a project",
                        P + "/attachments",
                        sdk -> sdk.project("42").wiki().uploadAttachment("a.png", new byte[] {1})),
                post(
                        "Wiki.uploadAttachment(fileName, content, branch) of a project",
                        P + "/attachments",
                        sdk -> sdk.project("42").wiki().uploadAttachment("a.png", new byte[] {1}, "main")),
                get(
                        "WikiPage.refresh() of a project",
                        P + "/home",
                        sdk -> projectPage(sdk).refresh()),
                delete(
                        "WikiPage.delete() of a project",
                        P + "/home",
                        sdk -> projectPage(sdk).delete()),
                put(
                        "WikiPageUpdate.send() of a project",
                        P + "/home",
                        sdk -> projectPage(sdk).update().title("title").send()),
                get("Wiki.all() of a group", G, sdk -> sdk.group("7").wiki().all()),
                get(
                        "Wiki.find(slug) of a group",
                        G + "/home",
                        sdk -> sdk.group("7").wiki().find("home")),
                post(
                        "Wiki.create(title, content) of a group",
                        G,
                        sdk -> sdk.group("7").wiki().create("title", "content")),
                post(
                        "Wiki.create(title, content, format) of a group",
                        G,
                        sdk -> sdk.group("7").wiki().create("title", "content", GitLabWikiFormat.MARKDOWN)),
                post(
                        "Wiki.uploadAttachment(fileName, content) of a group",
                        G + "/attachments",
                        sdk -> sdk.group("7").wiki().uploadAttachment("a.png", new byte[] {1})),
                post(
                        "Wiki.uploadAttachment(fileName, content, branch) of a group",
                        G + "/attachments",
                        sdk -> sdk.group("7").wiki().uploadAttachment("a.png", new byte[] {1}, "main")),
                get(
                        "WikiPage.refresh() of a group",
                        G + "/home",
                        sdk -> groupPage(sdk).refresh()),
                delete(
                        "WikiPage.delete() of a group",
                        G + "/home",
                        sdk -> groupPage(sdk).delete()),
                put(
                        "WikiPageUpdate.send() of a group",
                        G + "/home",
                        sdk -> groupPage(sdk).update().title("title").send()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static WikiPage projectPage(final GitLabSdk sdk) {
        return new WikiPage(sdk.project("42").wiki(), page("home"));
    }

    private static WikiPage groupPage(final GitLabSdk sdk) {
        return new WikiPage(sdk.group("7").wiki(), page("home"));
    }
}
