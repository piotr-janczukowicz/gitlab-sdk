package io.github.piotr_janczukowicz.gitlab.sdk;

import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.post;

import io.github.piotr_janczukowicz.gitlab.api.commits.GitLabProjectCommitsListFilter;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabProtectedRefAccessLevel;
import io.github.piotr_janczukowicz.gitlab.api.releases.GitLabProjectReleasesCreatePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.releases.GitLabProjectReleasesListFilter;
import io.github.piotr_janczukowicz.gitlab.api.repositories.GitLabProjectRepositoriesGetChangelogFilter;
import io.github.piotr_janczukowicz.gitlab.api.tags.GitLabProjectTagsListFilter;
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
class ProjectRepositoryWireTest {

    private static final String P = "/projects/42";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    @TempDir
    static Path temp;

    static Stream<WireCall> calls() {
        return Stream.of(
                get(
                        "Project.downloadArtifacts(ref, jobName, Path)",
                        P + "/jobs/artifacts/main/download",
                        sdk -> project(sdk).downloadArtifacts("main", "build", temp.resolve("artifacts-path.zip"))),
                get(
                        "Project.downloadArtifacts(ref, jobName, OutputStream)",
                        P + "/jobs/artifacts/main/download",
                        sdk -> project(sdk).downloadArtifacts("main", "build", new ByteArrayOutputStream())),
                get(
                        "Project.downloadFile(path, ref, OutputStream)",
                        P + "/repository/files/README.md/raw",
                        sdk -> project(sdk).downloadFile("README.md", "main", new ByteArrayOutputStream())),
                get(
                        "Project.downloadFile(path, ref, Path)",
                        P + "/repository/files/README.md/raw",
                        sdk -> project(sdk).downloadFile("README.md", "main", temp.resolve("raw-path.bin"))),
                get(
                        "Project.file(path, ref)",
                        P + "/repository/files/README.md",
                        sdk -> project(sdk).file("README.md", "main")),
                post(
                        "Project.createFile(path, String, message, branch)",
                        P + "/repository/files/README.md",
                        sdk -> project(sdk).createFile("README.md", "text", "message", "main")),
                post(
                        "Project.createFile(path, bytes, message, branch)",
                        P + "/repository/files/README.md",
                        sdk -> project(sdk).createFile("README.md", new byte[] {1, 2}, "message", "main")),
                get(
                        "Project.branches()",
                        P + "/repository/branches",
                        sdk -> project(sdk).branches()),
                get(
                        "Project.branch(name)",
                        P + "/repository/branches/main",
                        sdk -> project(sdk).branch("main")),
                post(
                        "Project.createBranch(name, ref)",
                        P + "/repository/branches",
                        sdk -> project(sdk).createBranch("feature", "main")),
                get(
                        "Project.commits()",
                        P + "/repository/commits",
                        sdk -> project(sdk).commits()),
                get(
                        "Project.commits(filter)",
                        P + "/repository/commits",
                        sdk -> project(sdk).commits(GitLabProjectCommitsListFilter.empty())),
                get(
                        "Project.commit(sha)",
                        P + "/repository/commits/abc123",
                        sdk -> project(sdk).commit("abc123")),
                get(
                        "Project.tree()",
                        P + "/repository/tree",
                        sdk -> project(sdk).tree()),
                get(
                        "Project.tree(path, ref, recursive)",
                        P + "/repository/tree",
                        sdk -> project(sdk).tree("src", "main", true)),
                get(
                        "Project.compare(from, to, straight)",
                        P + "/repository/compare",
                        sdk -> project(sdk).compare("main", "feature", false)),
                get(
                        "Project.contributors()",
                        P + "/repository/contributors",
                        sdk -> project(sdk).contributors()),
                get(
                        "Project.mergeBase(refs)",
                        P + "/repository/merge_base",
                        sdk -> project(sdk).mergeBase("main", "feature")),
                delete(
                        "Project.deleteMergedBranches()",
                        P + "/repository/merged_branches",
                        sdk -> project(sdk).deleteMergedBranches()),
                get(
                        "Project.changelog(version)",
                        P + "/repository/changelog",
                        sdk -> project(sdk).changelog("1.0.0")),
                get(
                        "Project.changelog(filter)",
                        P + "/repository/changelog",
                        sdk -> project(sdk).changelog(GitLabProjectRepositoriesGetChangelogFilter.of("1.0.0"))),
                get(
                        "Project.protectedBranches()",
                        P + "/protected_branches",
                        sdk -> project(sdk).protectedBranches()),
                get(
                        "Project.protectedBranch(name)",
                        P + "/protected_branches/main",
                        sdk -> project(sdk).protectedBranch("main")),
                post(
                        "Project.protectBranch(name)",
                        P + "/protected_branches",
                        sdk -> project(sdk).protectBranch("main")),
                post(
                        "Project.protectBranch(name, push, merge)",
                        P + "/protected_branches",
                        sdk -> project(sdk)
                                .protectBranch(
                                        "main",
                                        GitLabProtectedRefAccessLevel.MAINTAINER,
                                        GitLabProtectedRefAccessLevel.DEVELOPER)),
                get(
                        "Project.protectedTags()",
                        P + "/protected_tags",
                        sdk -> project(sdk).protectedTags()),
                get(
                        "Project.protectedTag(name)",
                        P + "/protected_tags/v1",
                        sdk -> project(sdk).protectedTag("v1")),
                post(
                        "Project.protectTag(name, create)",
                        P + "/protected_tags",
                        sdk -> project(sdk).protectTag("v1", GitLabProtectedRefAccessLevel.MAINTAINER)),
                get(
                        "Project.tags()",
                        P + "/repository/tags",
                        sdk -> project(sdk).tags()),
                get(
                        "Project.tags(filter)",
                        P + "/repository/tags",
                        sdk -> project(sdk).tags(GitLabProjectTagsListFilter.empty())),
                get(
                        "Project.tag(name)",
                        P + "/repository/tags/v1",
                        sdk -> project(sdk).tag("v1")),
                post(
                        "Project.createTag(name, ref)",
                        P + "/repository/tags",
                        sdk -> project(sdk).createTag("v1", "main")),
                post(
                        "Project.createTag(name, ref, message)",
                        P + "/repository/tags",
                        sdk -> project(sdk).createTag("v1", "main", "message")),
                get("Project.releases()", P + "/releases", sdk -> project(sdk).releases()),
                get(
                        "Project.releases(filter)",
                        P + "/releases",
                        sdk -> project(sdk).releases(GitLabProjectReleasesListFilter.empty())),
                get(
                        "Project.release(tagName)",
                        P + "/releases/v1",
                        sdk -> project(sdk).release("v1")),
                post(
                        "Project.createRelease(tagName)",
                        P + "/releases",
                        sdk -> project(sdk).createRelease("v1")),
                post(
                        "Project.createRelease(tagName, ref)",
                        P + "/releases",
                        sdk -> project(sdk).createRelease("v1", "main")),
                post(
                        "Project.createRelease(payload)",
                        P + "/releases",
                        sdk -> project(sdk)
                                .createRelease(GitLabProjectReleasesCreatePayloadBuilder.builder()
                                        .tagName("v1")
                                        .build())));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static Project project(final GitLabSdk sdk) {
        return sdk.project("42");
    }
}
