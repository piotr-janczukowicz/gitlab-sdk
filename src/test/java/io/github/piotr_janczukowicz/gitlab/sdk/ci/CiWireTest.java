package io.github.piotr_janczukowicz.gitlab.sdk.ci;

import static io.github.piotr_janczukowicz.gitlab.sdk.ci.CiFixtures.job;
import static io.github.piotr_janczukowicz.gitlab.sdk.ci.CiFixtures.jobOfPipeline;
import static io.github.piotr_janczukowicz.gitlab.sdk.ci.CiFixtures.pipeline;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.post;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabJobStatus;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabPipelineStatus;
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
class CiWireTest {

    private static final String J = "/projects/42/jobs/5";
    private static final String PL = "/projects/42/pipelines/5";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    @TempDir
    static Path temp;

    static Stream<WireCall> calls() {
        return Stream.of(
                get(
                        "Job.pipeline()",
                        "/projects/42/pipelines/3",
                        sdk -> new Job(sdk.project("42"), jobOfPipeline(5, 3)).pipeline()),
                post("Job.retry()", J + "/retry", sdk -> jobOf(sdk).retry()),
                post("Job.cancel()", J + "/cancel", sdk -> jobOf(sdk).cancel()),
                post("Job.play()", J + "/play", sdk -> jobOf(sdk).play()),
                post("Job.erase()", J + "/erase", sdk -> jobOf(sdk).erase()),
                get(
                        "Job.downloadArtifacts(Path)",
                        J + "/artifacts",
                        sdk -> jobOf(sdk).downloadArtifacts(temp.resolve("job-artifacts.zip"))),
                get(
                        "Job.downloadArtifacts(OutputStream)",
                        J + "/artifacts",
                        sdk -> jobOf(sdk).downloadArtifacts(new ByteArrayOutputStream())),
                get(
                        "Job.artifactTree()",
                        J + "/artifacts/tree",
                        sdk -> jobOf(sdk).artifactTree()),
                get(
                        "Job.artifactTree(path, recursive)",
                        J + "/artifacts/tree",
                        sdk -> jobOf(sdk).artifactTree("dir", true)),
                post(
                        "Job.keepArtifacts()",
                        J + "/artifacts/keep",
                        sdk -> jobOf(sdk).keepArtifacts()),
                delete(
                        "Job.deleteArtifacts()",
                        J + "/artifacts",
                        sdk -> jobOf(sdk).deleteArtifacts()),
                get("Job.refresh()", J, sdk -> jobOf(sdk).refresh()),
                post("Pipeline.retry()", PL + "/retry", sdk -> pipelineOf(sdk).retry()),
                post("Pipeline.cancel()", PL + "/cancel", sdk -> pipelineOf(sdk).cancel()),
                get("Pipeline.jobs()", PL + "/jobs", sdk -> pipelineOf(sdk).jobs()),
                get(
                        "Pipeline.triggerJobs()",
                        PL + "/trigger_jobs",
                        sdk -> pipelineOf(sdk).triggerJobs()),
                get(
                        "Pipeline.variables()",
                        PL + "/variables",
                        sdk -> pipelineOf(sdk).variables()),
                get(
                        "Pipeline.testReportSummary()",
                        PL + "/test_report_summary",
                        sdk -> pipelineOf(sdk).testReportSummary()),
                delete("Pipeline.delete()", PL, sdk -> pipelineOf(sdk).delete()),
                get("Pipeline.refresh()", PL, sdk -> pipelineOf(sdk).refresh()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static Job jobOf(final GitLabSdk sdk) {
        return new Job(sdk.project("42"), job(5, "build", GitLabJobStatus.SUCCESS));
    }

    private static Pipeline pipelineOf(final GitLabSdk sdk) {
        return new Pipeline(sdk.project("42"), pipeline(5, GitLabPipelineStatus.SUCCESS));
    }
}
