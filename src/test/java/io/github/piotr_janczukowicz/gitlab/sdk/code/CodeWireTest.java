package io.github.piotr_janczukowicz.gitlab.sdk.code;

import static io.github.piotr_janczukowicz.gitlab.sdk.code.CodeFixtures.branch;
import static io.github.piotr_janczukowicz.gitlab.sdk.code.CodeFixtures.commit;
import static io.github.piotr_janczukowicz.gitlab.sdk.code.CodeFixtures.file;
import static io.github.piotr_janczukowicz.gitlab.sdk.code.CodeFixtures.tag;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.post;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.put;

import io.github.piotr_janczukowicz.gitlab.api.commits.GitLabProjectCommitsCreateCommentLineType;
import io.github.piotr_janczukowicz.gitlab.api.commits.GitLabProjectCommitsCreatePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.commits.GitLabProjectCommitsCreateState;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireSweep;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.io.ByteArrayOutputStream;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class CodeWireTest {

    private static final String R = "/projects/42/repository";
    private static final String B = R + "/branches/main";
    private static final String C = R + "/commits/abc123";
    private static final String F = R + "/files/README.md";
    private static final String T = R + "/tags/v1";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    @TempDir
    static Path temp;

    static Stream<WireCall> calls() {
        return Stream.of(
                put("Branch.protect()", B + "/protect", sdk -> branchOf(sdk).protect()),
                put("Branch.unprotect()", B + "/unprotect", sdk -> branchOf(sdk).unprotect()),
                delete("Branch.delete()", B, sdk -> branchOf(sdk).delete()),
                get("Branch.refresh()", B, sdk -> branchOf(sdk).refresh()),
                get("Commit.diffs()", C + "/diff", sdk -> commitOf(sdk).diffs()),
                post(
                        "Commit.cherryPick(branch)",
                        C + "/cherry_pick",
                        sdk -> commitOf(sdk).cherryPick("main")),
                post(
                        "Commit.revert(branch)",
                        C + "/revert",
                        sdk -> commitOf(sdk).revert("main")),
                get("Commit.statuses()", C + "/statuses", sdk -> commitOf(sdk).statuses()),
                get(
                        "Commit.statuses(ref, name, all)",
                        C + "/statuses",
                        sdk -> commitOf(sdk).statuses("main", "build", true)),
                post(
                        "Commit.createStatus(state)",
                        "/projects/42/statuses/abc123",
                        sdk -> commitOf(sdk).createStatus(GitLabProjectCommitsCreateState.SUCCESS)),
                post(
                        "Commit.createStatus(payload)",
                        "/projects/42/statuses/abc123",
                        sdk -> commitOf(sdk)
                                .createStatus(GitLabProjectCommitsCreatePayloadBuilder.builder()
                                        .state(GitLabProjectCommitsCreateState.of("success"))
                                        .build())),
                get("Commit.comments()", C + "/comments", sdk -> commitOf(sdk).comments()),
                post(
                        "Commit.comment(body)",
                        C + "/comments",
                        sdk -> commitOf(sdk).comment("body")),
                post(
                        "Commit.comment(body, path, line, lineType)",
                        C + "/comments",
                        sdk -> commitOf(sdk)
                                .comment("body", "a.txt", 3, GitLabProjectCommitsCreateCommentLineType.NEW)),
                get(
                        "Commit.mergeRequests()",
                        C + "/merge_requests",
                        sdk -> commitOf(sdk).mergeRequests()),
                get("Commit.refs()", C + "/refs", sdk -> commitOf(sdk).refs()),
                get("Commit.signature()", C + "/signature", sdk -> commitOf(sdk).signature()),
                post(
                        "CommitDraft.send()",
                        R + "/commits",
                        sdk -> sdk.project("42")
                                .newCommit("main", "message")
                                .createFile("a.txt", "text")
                                .send()),
                put(
                        "RepositoryFile.update(String, message)",
                        F,
                        sdk -> fileOf(sdk).update("text", "message")),
                put(
                        "RepositoryFile.update(bytes, message)",
                        F,
                        sdk -> fileOf(sdk).update(new byte[] {1}, "message")),
                delete("RepositoryFile.delete(message)", F, sdk -> fileOf(sdk).delete("message")),
                get("RepositoryFile.blame()", F + "/blame", sdk -> fileOf(sdk).blame()),
                get(
                        "RepositoryFile.blame(start, end)",
                        F + "/blame",
                        sdk -> fileOf(sdk).blame(1, 2)),
                get(
                        "RepositoryFile.download(OutputStream)",
                        F + "/raw",
                        sdk -> fileOf(sdk).download(new ByteArrayOutputStream())),
                get(
                        "RepositoryFile.download(Path)",
                        F + "/raw",
                        sdk -> fileOf(sdk).download(temp.resolve("raw-file.bin"))),
                get("Tag.commit()", R + "/commits/abc123", sdk -> tagOf(sdk).commit()),
                get(
                        "Tag.release()",
                        "/projects/42/releases/v1",
                        sdk -> tagOf(sdk).release()),
                get("Tag.signature()", T + "/signature", sdk -> tagOf(sdk).signature()),
                delete("Tag.delete()", T, sdk -> tagOf(sdk).delete()),
                get("Tag.refresh()", T, sdk -> tagOf(sdk).refresh()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static Branch branchOf(final GitLabSdk sdk) {
        return new Branch(sdk.project("42"), branch("main", false));
    }

    private static Commit commitOf(final GitLabSdk sdk) {
        return new Commit(sdk.project("42"), commit("abc123", "message"));
    }

    private static RepositoryFile fileOf(final GitLabSdk sdk) {
        return new RepositoryFile(sdk.project("42"), "main", file("README.md", new byte[] {1}));
    }

    private static Tag tagOf(final GitLabSdk sdk) {
        return new Tag(sdk.project("42"), tag("v1", "abc123"));
    }
}
