package io.github.piotr_janczukowicz.gitlab.sdk;

import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.post;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.put;

import io.github.piotr_janczukowicz.gitlab.api.accesstokens.GitLabAccessTokenScope;
import io.github.piotr_janczukowicz.gitlab.api.accesstokens.GitLabProjectAccessTokensListFilter;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabAccessLevel;
import io.github.piotr_janczukowicz.gitlab.api.deployments.GitLabDeploymentWriteStatus;
import io.github.piotr_janczukowicz.gitlab.api.deployments.GitLabProjectDeploymentsListFilter;
import io.github.piotr_janczukowicz.gitlab.api.deploytokens.GitLabDeployTokenScope;
import io.github.piotr_janczukowicz.gitlab.api.environments.GitLabProjectEnvironmentsCreatePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.environments.GitLabProjectEnvironmentsListFilter;
import io.github.piotr_janczukowicz.gitlab.api.packages.GitLabProjectPackagesListFilter;
import io.github.piotr_janczukowicz.gitlab.api.pipelineschedules.GitLabProjectPipelineSchedulesCreatePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.projectlevelvariables.GitLabProjectLevelVariablesCreatePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.projectmilestones.GitLabProjectMilestonesCreatePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.projectmilestones.GitLabProjectMilestonesListFilter;
import io.github.piotr_janczukowicz.gitlab.api.projectpushrules.GitLabProjectPushRulesCreatePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.projectwebhooks.GitLabProjectWebhooksCreatePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.remotemirrors.GitLabProjectRemoteMirrorsCreatePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.runners.GitLabProjectRunnersListFilter;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireSweep;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class ProjectSettingsWireTest {

    private static final String P = "/projects/42";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    @TempDir
    static Path temp;

    static Stream<WireCall> calls() {
        return Stream.of(
                get("Project.webhooks()", P + "/hooks", sdk -> project(sdk).webhooks()),
                get(
                        "Project.webhook(hookId)",
                        P + "/hooks/9",
                        sdk -> project(sdk).webhook(9)),
                post(
                        "Project.createWebhook(url)",
                        P + "/hooks",
                        sdk -> project(sdk).createWebhook("https://example.com/hook")),
                post(
                        "Project.createWebhook(payload)",
                        P + "/hooks",
                        sdk -> project(sdk)
                                .createWebhook(GitLabProjectWebhooksCreatePayloadBuilder.builder()
                                        .url("https://example.com/hook")
                                        .build())),
                get(
                        "Project.deployKeys()",
                        P + "/deploy_keys",
                        sdk -> project(sdk).deployKeys()),
                get(
                        "Project.deployKey(keyId)",
                        P + "/deploy_keys/9",
                        sdk -> project(sdk).deployKey(9)),
                post(
                        "Project.addDeployKey(title, key)",
                        P + "/deploy_keys",
                        sdk -> project(sdk).addDeployKey("title", "ssh-ed25519 AAAA")),
                post(
                        "Project.addDeployKey(title, key, canPush)",
                        P + "/deploy_keys",
                        sdk -> project(sdk).addDeployKey("title", "ssh-ed25519 AAAA", true)),
                post(
                        "Project.enableDeployKey(keyId)",
                        P + "/deploy_keys/9/enable",
                        sdk -> project(sdk).enableDeployKey(9)),
                get(
                        "Project.deployTokens()",
                        P + "/deploy_tokens",
                        sdk -> project(sdk).deployTokens()),
                get(
                        "Project.deployToken(tokenId)",
                        P + "/deploy_tokens/9",
                        sdk -> project(sdk).deployToken(9)),
                post(
                        "Project.createDeployToken(name, scopes)",
                        P + "/deploy_tokens",
                        sdk -> project(sdk).createDeployToken("name", List.of(GitLabDeployTokenScope.READ_REPOSITORY))),
                get(
                        "Project.milestones()",
                        P + "/milestones",
                        sdk -> project(sdk).milestones()),
                get(
                        "Project.milestones(filter)",
                        P + "/milestones",
                        sdk -> project(sdk).milestones(GitLabProjectMilestonesListFilter.empty())),
                get(
                        "Project.milestone(milestoneId)",
                        P + "/milestones/9",
                        sdk -> project(sdk).milestone(9)),
                post(
                        "Project.createMilestone(title)",
                        P + "/milestones",
                        sdk -> project(sdk).createMilestone("title")),
                post(
                        "Project.createMilestone(payload)",
                        P + "/milestones",
                        sdk -> project(sdk)
                                .createMilestone(GitLabProjectMilestonesCreatePayloadBuilder.builder()
                                        .title("title")
                                        .build())),
                get("Project.variables()", P + "/variables", sdk -> project(sdk).variables()),
                get(
                        "Project.variable(key)",
                        P + "/variables/KEY",
                        sdk -> project(sdk).variable("KEY")),
                get(
                        "Project.variable(key, environmentScope)",
                        P + "/variables/KEY",
                        sdk -> project(sdk).variable("KEY", "production")),
                post(
                        "Project.createVariable(key, value)",
                        P + "/variables",
                        sdk -> project(sdk).createVariable("KEY", "value")),
                post(
                        "Project.createVariable(payload)",
                        P + "/variables",
                        sdk -> project(sdk)
                                .createVariable(GitLabProjectLevelVariablesCreatePayloadBuilder.builder()
                                        .key("KEY")
                                        .value("value")
                                        .build())),
                get(
                        "Project.environments()",
                        P + "/environments",
                        sdk -> project(sdk).environments()),
                get(
                        "Project.environments(filter)",
                        P + "/environments",
                        sdk -> project(sdk).environments(GitLabProjectEnvironmentsListFilter.empty())),
                get(
                        "Project.environment(environmentId)",
                        P + "/environments/9",
                        sdk -> project(sdk).environment(9)),
                post(
                        "Project.createEnvironment(name)",
                        P + "/environments",
                        sdk -> project(sdk).createEnvironment("production")),
                post(
                        "Project.createEnvironment(payload)",
                        P + "/environments",
                        sdk -> project(sdk)
                                .createEnvironment(GitLabProjectEnvironmentsCreatePayloadBuilder.builder()
                                        .name("production")
                                        .build())),
                get(
                        "Project.deployments()",
                        P + "/deployments",
                        sdk -> project(sdk).deployments()),
                get(
                        "Project.deployments(filter)",
                        P + "/deployments",
                        sdk -> project(sdk).deployments(GitLabProjectDeploymentsListFilter.empty())),
                get(
                        "Project.deployment(deploymentId)",
                        P + "/deployments/9",
                        sdk -> project(sdk).deployment(9)),
                post(
                        "Project.createDeployment(environment, sha, ref, status)",
                        P + "/deployments",
                        sdk -> project(sdk)
                                .createDeployment("production", "abc123", "main", GitLabDeploymentWriteStatus.RUNNING)),
                get(
                        "Project.pipelineSchedules()",
                        P + "/pipeline_schedules",
                        sdk -> project(sdk).pipelineSchedules()),
                get(
                        "Project.pipelineSchedule(scheduleId)",
                        P + "/pipeline_schedules/9",
                        sdk -> project(sdk).pipelineSchedule(9)),
                post(
                        "Project.createPipelineSchedule(description, ref, cron)",
                        P + "/pipeline_schedules",
                        sdk -> project(sdk).createPipelineSchedule("nightly", "main", "0 1 * * *")),
                post(
                        "Project.createPipelineSchedule(payload)",
                        P + "/pipeline_schedules",
                        sdk -> project(sdk)
                                .createPipelineSchedule(GitLabProjectPipelineSchedulesCreatePayloadBuilder.builder()
                                        .description("nightly")
                                        .ref("main")
                                        .cron("0 1 * * *")
                                        .build())),
                get(
                        "Project.pipelineTriggers()",
                        P + "/triggers",
                        sdk -> project(sdk).pipelineTriggers()),
                get(
                        "Project.pipelineTrigger(triggerId)",
                        P + "/triggers/9",
                        sdk -> project(sdk).pipelineTrigger(9)),
                post(
                        "Project.createPipelineTrigger(description)",
                        P + "/triggers",
                        sdk -> project(sdk).createPipelineTrigger("description")),
                post(
                        "Project.createPipelineTrigger(description, expiresAt)",
                        P + "/triggers",
                        sdk -> project(sdk)
                                .createPipelineTrigger("description", Instant.parse("2030-01-01T00:00:00Z"))),
                get("Project.runners()", P + "/runners", sdk -> project(sdk).runners()),
                get(
                        "Project.runners(filter)",
                        P + "/runners",
                        sdk -> project(sdk).runners(GitLabProjectRunnersListFilter.empty())),
                post(
                        "Project.enableRunner(runnerId)",
                        P + "/runners",
                        sdk -> project(sdk).enableRunner(9)),
                delete(
                        "Project.disableRunner(runnerId)",
                        P + "/runners/9",
                        sdk -> project(sdk).disableRunner(9)),
                post(
                        "Project.resetRunnerRegistrationToken()",
                        P + "/runners/reset_registration_token",
                        sdk -> project(sdk).resetRunnerRegistrationToken()),
                get("Project.packages()", P + "/packages", sdk -> project(sdk).packages()),
                get(
                        "Project.packages(filter)",
                        P + "/packages",
                        sdk -> project(sdk).packages(GitLabProjectPackagesListFilter.empty())),
                get(
                        "Project.projectPackage(packageId)",
                        P + "/packages/9",
                        sdk -> project(sdk).projectPackage(9)),
                get(
                        "Project.registryRepositories()",
                        P + "/registry/repositories",
                        sdk -> project(sdk).registryRepositories()),
                get(
                        "Project.registryRepositories(withTags)",
                        P + "/registry/repositories",
                        sdk -> project(sdk).registryRepositories(true)),
                get("Project.badges()", P + "/badges", sdk -> project(sdk).badges()),
                get(
                        "Project.badge(badgeId)",
                        P + "/badges/9",
                        sdk -> project(sdk).badge(9)),
                post(
                        "Project.createBadge(linkUrl, imageUrl)",
                        P + "/badges",
                        sdk -> project(sdk).createBadge("https://example.com/l", "https://example.com/i.svg")),
                post(
                        "Project.createBadge(linkUrl, imageUrl, name)",
                        P + "/badges",
                        sdk -> project(sdk).createBadge("https://example.com/l", "https://example.com/i.svg", "name")),
                get(
                        "Project.previewBadge(linkUrl, imageUrl)",
                        P + "/badges/render",
                        sdk -> project(sdk).previewBadge("https://example.com/l", "https://example.com/i.svg")),
                get("Project.pushRules()", P + "/push_rule", sdk -> project(sdk).pushRules()),
                post(
                        "Project.createPushRules(payload)",
                        P + "/push_rule",
                        sdk -> project(sdk)
                                .createPushRules(GitLabProjectPushRulesCreatePayloadBuilder.builder()
                                        .denyDeleteTag(true)
                                        .build())),
                get(
                        "Project.accessTokens()",
                        P + "/access_tokens",
                        sdk -> project(sdk).accessTokens()),
                get(
                        "Project.accessTokens(filter)",
                        P + "/access_tokens",
                        sdk -> project(sdk).accessTokens(GitLabProjectAccessTokensListFilter.empty())),
                get(
                        "Project.accessToken(tokenId)",
                        P + "/access_tokens/9",
                        sdk -> project(sdk).accessToken(9)),
                post(
                        "Project.createAccessToken(name, scopes, expiresAt, level)",
                        P + "/access_tokens",
                        sdk -> project(sdk)
                                .createAccessToken(
                                        "name",
                                        List.of(GitLabAccessTokenScope.API),
                                        LocalDate.parse("2030-01-01"),
                                        GitLabAccessLevel.DEVELOPER)),
                get(
                        "Project.remoteMirrors()",
                        P + "/remote_mirrors",
                        sdk -> project(sdk).remoteMirrors()),
                get(
                        "Project.remoteMirror(mirrorId)",
                        P + "/remote_mirrors/9",
                        sdk -> project(sdk).remoteMirror(9)),
                post(
                        "Project.createRemoteMirror(url)",
                        P + "/remote_mirrors",
                        sdk -> project(sdk).createRemoteMirror("https://example.com/repo.git")),
                post(
                        "Project.createRemoteMirror(payload)",
                        P + "/remote_mirrors",
                        sdk -> project(sdk)
                                .createRemoteMirror(GitLabProjectRemoteMirrorsCreatePayloadBuilder.builder()
                                        .url("https://example.com/repo.git")
                                        .build())),
                get(
                        "Project.pullMirror()",
                        P + "/mirror/pull",
                        sdk -> project(sdk).pullMirror()),
                put(
                        "Project.updatePullMirror(url)",
                        P + "/mirror/pull",
                        sdk -> project(sdk).updatePullMirror("https://example.com/repo.git")),
                get(
                        "Project.approvalRules()",
                        P + "/approval_rules",
                        sdk -> project(sdk).approvalRules()),
                get(
                        "Project.approvalRule(ruleId)",
                        P + "/approval_rules/9",
                        sdk -> project(sdk).approvalRule(9)),
                post(
                        "Project.createApprovalRule(name, approvalsRequired)",
                        P + "/approval_rules",
                        sdk -> project(sdk).createApprovalRule("rule", 1)),
                post(
                        "Project.createApprovalRule(name, approvalsRequired, userIds, groupIds, usernames)",
                        P + "/approval_rules",
                        sdk -> project(sdk).createApprovalRule("rule", 1, List.of(1L), List.of(2L), List.of("jane"))),
                get(
                        "Project.approvalConfiguration()",
                        P + "/approvals",
                        sdk -> project(sdk).approvalConfiguration()),
                get(
                        "Project.downloadAvatar(OutputStream)",
                        P + "/avatar",
                        sdk -> project(sdk).downloadAvatar(new ByteArrayOutputStream())),
                get(
                        "Project.downloadAvatar(Path)",
                        P + "/avatar",
                        sdk -> project(sdk).downloadAvatar(temp.resolve("avatar.png"))),
                post(
                        "Project.uploadFile(file)",
                        P + "/uploads",
                        sdk -> project(sdk).uploadFile(Files.writeString(temp.resolve("upload.txt"), "content"))));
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
