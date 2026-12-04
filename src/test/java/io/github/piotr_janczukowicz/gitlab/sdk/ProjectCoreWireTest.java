package io.github.piotr_janczukowicz.gitlab.sdk;

import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.post;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.put;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabAccessLevel;
import io.github.piotr_janczukowicz.gitlab.api.events.GitLabProjectEventsListFilter;
import io.github.piotr_janczukowicz.gitlab.api.issues.GitLabProjectIssuesCreatePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.issues.GitLabProjectIssuesListFilter;
import io.github.piotr_janczukowicz.gitlab.api.jobs.GitLabProjectJobsListJobsFilter;
import io.github.piotr_janczukowicz.gitlab.api.labels.GitLabProjectLabelsListFilter;
import io.github.piotr_janczukowicz.gitlab.api.mergerequests.GitLabProjectMergeRequestsCreatePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.mergerequests.GitLabProjectMergeRequestsListFilter;
import io.github.piotr_janczukowicz.gitlab.api.pipelines.GitLabProjectPipelinesCreatePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.pipelines.GitLabProjectPipelinesListProjectFilter;
import io.github.piotr_janczukowicz.gitlab.api.projects.GitLabProjectHousekeepingTask;
import io.github.piotr_janczukowicz.gitlab.api.projecttemplates.GitLabTemplateType;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireSweep;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class ProjectCoreWireTest {

    private static final String P = "/projects/42";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                get("Project.find()", P, sdk -> project(sdk).find()),
                get("Project.refresh()", P, sdk -> project(sdk).refresh()),
                post("Project.archive()", P + "/archive", sdk -> project(sdk).archive()),
                post(
                        "Project.unarchive()",
                        P + "/unarchive",
                        sdk -> project(sdk).unarchive()),
                delete("Project.delete()", P, sdk -> project(sdk).delete()),
                put(
                        "Project.transfer(namespace)",
                        P + "/transfer",
                        sdk -> project(sdk).transfer("ns")),
                post(
                        "Project.fork(namespacePath)",
                        P + "/fork",
                        sdk -> project(sdk).fork("ns")),
                get("Project.forks()", P + "/forks", sdk -> project(sdk).forks()),
                delete(
                        "Project.removeForkRelationship()",
                        P + "/fork",
                        sdk -> project(sdk).removeForkRelationship()),
                post(
                        "Project.share(groupId, level)",
                        P + "/share",
                        sdk -> project(sdk).share(9, GitLabAccessLevel.DEVELOPER)),
                delete(
                        "Project.unshare(groupId)",
                        P + "/share/9",
                        sdk -> project(sdk).unshare(9)),
                get(
                        "Project.invitedGroups()",
                        P + "/invited_groups",
                        sdk -> project(sdk).invitedGroups()),
                get("Project.users()", P + "/users", sdk -> project(sdk).users()),
                get(
                        "Project.ancestorGroups()",
                        P + "/groups",
                        sdk -> project(sdk).ancestorGroups()),
                get("Project.events()", P + "/events", sdk -> project(sdk).events()),
                get(
                        "Project.events(filter)",
                        P + "/events",
                        sdk -> project(sdk).events(GitLabProjectEventsListFilter.empty())),
                post("Project.star()", P + "/star", sdk -> project(sdk).star()),
                post("Project.unstar()", P + "/unstar", sdk -> project(sdk).unstar()),
                get("Project.languages()", P + "/languages", sdk -> project(sdk).languages()),
                post(
                        "Project.startHousekeeping()",
                        P + "/housekeeping",
                        sdk -> project(sdk).startHousekeeping()),
                post(
                        "Project.startHousekeeping(task)",
                        P + "/housekeeping",
                        sdk -> project(sdk).startHousekeeping(GitLabProjectHousekeepingTask.of("prune"))),
                get(
                        "Project.templates(type)",
                        P + "/templates/issues",
                        sdk -> project(sdk).templates(GitLabTemplateType.ISSUES)),
                get(
                        "Project.template(type, name)",
                        P + "/templates/licenses/mit",
                        sdk -> project(sdk).template(GitLabTemplateType.LICENSES, "mit")),
                get("Project.members()", P + "/members", sdk -> project(sdk).members()),
                get(
                        "Project.allMembers()",
                        P + "/members/all",
                        sdk -> project(sdk).allMembers()),
                get(
                        "Project.member(userId)",
                        P + "/members/9",
                        sdk -> project(sdk).member(9)),
                post(
                        "Project.addMember(userId, level)",
                        P + "/members",
                        sdk -> project(sdk).addMember(9, GitLabAccessLevel.DEVELOPER)),
                post(
                        "Project.addMember(username, level)",
                        P + "/members",
                        sdk -> project(sdk).addMember("jane", GitLabAccessLevel.DEVELOPER)),
                post(
                        "Project.requestAccess()",
                        P + "/access_requests",
                        sdk -> project(sdk).requestAccess()),
                get(
                        "Project.accessRequests()",
                        P + "/access_requests",
                        sdk -> project(sdk).accessRequests()),
                get("Project.issues()", P + "/issues", sdk -> project(sdk).issues()),
                get(
                        "Project.issues(filter)",
                        P + "/issues",
                        sdk -> project(sdk).issues(GitLabProjectIssuesListFilter.empty())),
                get("Project.issue(iid)", P + "/issues/7", sdk -> project(sdk).issue(7)),
                post(
                        "Project.createIssue(title)",
                        P + "/issues",
                        sdk -> project(sdk).createIssue("title")),
                post(
                        "Project.createIssue(payload)",
                        P + "/issues",
                        sdk -> project(sdk)
                                .createIssue(GitLabProjectIssuesCreatePayloadBuilder.builder()
                                        .title("title")
                                        .build())),
                get("Project.labels()", P + "/labels", sdk -> project(sdk).labels()),
                get(
                        "Project.labels(filter)",
                        P + "/labels",
                        sdk -> project(sdk).labels(GitLabProjectLabelsListFilter.empty())),
                get(
                        "Project.label(name)",
                        P + "/labels/bug",
                        sdk -> project(sdk).label("bug")),
                post(
                        "Project.createLabel(name, color)",
                        P + "/labels",
                        sdk -> project(sdk).createLabel("bug", "#ff0000")),
                get(
                        "Project.mergeRequests()",
                        P + "/merge_requests",
                        sdk -> project(sdk).mergeRequests()),
                get(
                        "Project.mergeRequests(filter)",
                        P + "/merge_requests",
                        sdk -> project(sdk).mergeRequests(GitLabProjectMergeRequestsListFilter.empty())),
                get(
                        "Project.mergeRequest(iid)",
                        P + "/merge_requests/7",
                        sdk -> project(sdk).mergeRequest(7)),
                post(
                        "Project.createMergeRequest(payload)",
                        P + "/merge_requests",
                        sdk -> project(sdk)
                                .createMergeRequest(GitLabProjectMergeRequestsCreatePayloadBuilder.builder()
                                        .sourceBranch("feature")
                                        .targetBranch("main")
                                        .title("title")
                                        .build())),
                get("Project.pipelines()", P + "/pipelines", sdk -> project(sdk).pipelines()),
                get(
                        "Project.pipelines(filter)",
                        P + "/pipelines",
                        sdk -> project(sdk).pipelines(GitLabProjectPipelinesListProjectFilter.empty())),
                get(
                        "Project.pipeline(pipelineId)",
                        P + "/pipelines/5",
                        sdk -> project(sdk).pipeline(5)),
                post(
                        "Project.createPipeline(ref)",
                        P + "/pipeline",
                        sdk -> project(sdk).createPipeline("main")),
                post(
                        "Project.createPipeline(payload)",
                        P + "/pipeline",
                        sdk -> project(sdk)
                                .createPipeline(GitLabProjectPipelinesCreatePayloadBuilder.builder()
                                        .ref("main")
                                        .build())),
                post(
                        "Project.triggerPipeline(token, ref)",
                        P + "/ref/main/trigger/pipeline",
                        sdk -> project(sdk).triggerPipeline("token", "main")),
                post(
                        "Project.triggerPipeline(token, ref, variables)",
                        P + "/ref/main/trigger/pipeline",
                        sdk -> project(sdk).triggerPipeline("token", "main", Map.of("A", "b"))),
                get("Project.jobs()", P + "/jobs", sdk -> project(sdk).jobs()),
                get(
                        "Project.jobs(filter)",
                        P + "/jobs",
                        sdk -> project(sdk).jobs(GitLabProjectJobsListJobsFilter.empty())),
                get("Project.job(jobId)", P + "/jobs/5", sdk -> project(sdk).job(5)));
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
