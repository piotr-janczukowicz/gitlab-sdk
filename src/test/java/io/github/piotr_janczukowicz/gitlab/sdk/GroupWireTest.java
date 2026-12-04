package io.github.piotr_janczukowicz.gitlab.sdk;

import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.post;

import io.github.piotr_janczukowicz.gitlab.api.accesstokens.GitLabAccessTokenScope;
import io.github.piotr_janczukowicz.gitlab.api.accesstokens.GitLabGroupAccessTokensListFilter;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabAccessLevel;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabProtectedRefAccessLevel;
import io.github.piotr_janczukowicz.gitlab.api.deploytokens.GitLabDeployTokenScope;
import io.github.piotr_janczukowicz.gitlab.api.grouplabels.GitLabGroupLabelsListFilter;
import io.github.piotr_janczukowicz.gitlab.api.grouplevelvariables.GitLabGroupLevelVariablesCreatePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.groupmilestones.GitLabGroupMilestonesCreatePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.groupmilestones.GitLabGroupMilestonesListFilter;
import io.github.piotr_janczukowicz.gitlab.api.grouppushrules.GitLabGroupPushRulesCreatePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.groups.GitLabGroupListPackagesFilter;
import io.github.piotr_janczukowicz.gitlab.api.groups.GitLabGroupListRunnersFilter;
import io.github.piotr_janczukowicz.gitlab.api.groupwebhooks.GitLabGroupWebhooksCreatePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.api.issues.GitLabGroupIssuesListFilter;
import io.github.piotr_janczukowicz.gitlab.api.mergerequests.GitLabGroupMergeRequestsListFilter;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireSweep;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.io.ByteArrayOutputStream;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class GroupWireTest {

    private static final String G = "/groups/7";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    @TempDir
    static Path temp;

    static Stream<WireCall> calls() {
        return Stream.of(
                get("Group.find()", G, sdk -> group(sdk).find()),
                get("Group.refresh()", G, sdk -> group(sdk).refresh()),
                post("Group.archive()", G + "/archive", sdk -> group(sdk).archive()),
                post("Group.unarchive()", G + "/unarchive", sdk -> group(sdk).unarchive()),
                delete("Group.delete()", G, sdk -> group(sdk).delete()),
                post(
                        "Group.transfer(newParentGroupId)",
                        G + "/transfer",
                        sdk -> new Group(sdk, "7", ProjectsFixtures.loadedGroup(7, "g")).transfer(3)),
                post(
                        "Group.share(groupId, level)",
                        G + "/share",
                        sdk -> group(sdk).share(9, GitLabAccessLevel.DEVELOPER)),
                delete(
                        "Group.unshare(groupId)",
                        G + "/share/9",
                        sdk -> group(sdk).unshare(9)),
                get("Group.members()", G + "/members", sdk -> group(sdk).members()),
                get("Group.allMembers()", G + "/members/all", sdk -> group(sdk).allMembers()),
                get("Group.member(userId)", G + "/members/9", sdk -> group(sdk).member(9)),
                post(
                        "Group.addMember(userId, level)",
                        G + "/members",
                        sdk -> group(sdk).addMember(9, GitLabAccessLevel.DEVELOPER)),
                post(
                        "Group.addMember(username, level)",
                        G + "/members",
                        sdk -> group(sdk).addMember("jane", GitLabAccessLevel.DEVELOPER)),
                post(
                        "Group.requestAccess()",
                        G + "/access_requests",
                        sdk -> group(sdk).requestAccess()),
                get(
                        "Group.accessRequests()",
                        G + "/access_requests",
                        sdk -> group(sdk).accessRequests()),
                get("Group.projects()", G + "/projects", sdk -> group(sdk).projects()),
                get("Group.subgroups()", G + "/subgroups", sdk -> group(sdk).subgroups()),
                get(
                        "Group.descendantGroups()",
                        G + "/descendant_groups",
                        sdk -> group(sdk).descendantGroups()),
                get(
                        "Group.invitingGroups()",
                        G + "/groups/shared",
                        sdk -> group(sdk).invitingGroups()),
                get(
                        "Group.invitedGroups()",
                        G + "/invited_groups",
                        sdk -> group(sdk).invitedGroups()),
                get("Group.webhooks()", G + "/hooks", sdk -> group(sdk).webhooks()),
                get("Group.webhook(hookId)", G + "/hooks/9", sdk -> group(sdk).webhook(9)),
                post(
                        "Group.createWebhook(url)",
                        G + "/hooks",
                        sdk -> group(sdk).createWebhook("https://example.com/hook")),
                post(
                        "Group.createWebhook(payload)",
                        G + "/hooks",
                        sdk -> group(sdk)
                                .createWebhook(GitLabGroupWebhooksCreatePayloadBuilder.builder()
                                        .url("https://example.com/hook")
                                        .build())),
                get(
                        "Group.deployTokens()",
                        G + "/deploy_tokens",
                        sdk -> group(sdk).deployTokens()),
                get(
                        "Group.deployToken(tokenId)",
                        G + "/deploy_tokens/9",
                        sdk -> group(sdk).deployToken(9)),
                post(
                        "Group.createDeployToken(name, scopes)",
                        G + "/deploy_tokens",
                        sdk -> group(sdk).createDeployToken("name", List.of(GitLabDeployTokenScope.READ_REPOSITORY))),
                get(
                        "Group.protectedBranches()",
                        G + "/protected_branches",
                        sdk -> group(sdk).protectedBranches()),
                get(
                        "Group.protectedBranch(name)",
                        G + "/protected_branches/main",
                        sdk -> group(sdk).protectedBranch("main")),
                post(
                        "Group.protectBranch(name)",
                        G + "/protected_branches",
                        sdk -> group(sdk).protectBranch("main")),
                post(
                        "Group.protectBranch(name, push, merge)",
                        G + "/protected_branches",
                        sdk -> group(sdk)
                                .protectBranch(
                                        "main",
                                        GitLabProtectedRefAccessLevel.MAINTAINER,
                                        GitLabProtectedRefAccessLevel.DEVELOPER)),
                get("Group.milestones()", G + "/milestones", sdk -> group(sdk).milestones()),
                get(
                        "Group.milestones(filter)",
                        G + "/milestones",
                        sdk -> group(sdk).milestones(GitLabGroupMilestonesListFilter.empty())),
                get(
                        "Group.milestone(milestoneId)",
                        G + "/milestones/9",
                        sdk -> group(sdk).milestone(9)),
                post(
                        "Group.createMilestone(title)",
                        G + "/milestones",
                        sdk -> group(sdk).createMilestone("title")),
                post(
                        "Group.createMilestone(payload)",
                        G + "/milestones",
                        sdk -> group(sdk)
                                .createMilestone(GitLabGroupMilestonesCreatePayloadBuilder.builder()
                                        .title("title")
                                        .build())),
                get("Group.labels()", G + "/labels", sdk -> group(sdk).labels()),
                get(
                        "Group.labels(filter)",
                        G + "/labels",
                        sdk -> group(sdk).labels(GitLabGroupLabelsListFilter.empty())),
                get("Group.label(name)", G + "/labels/bug", sdk -> group(sdk).label("bug")),
                post(
                        "Group.createLabel(name, color)",
                        G + "/labels",
                        sdk -> group(sdk).createLabel("bug", "#ff0000")),
                get("Group.variables()", G + "/variables", sdk -> group(sdk).variables()),
                get(
                        "Group.variable(key)",
                        G + "/variables/KEY",
                        sdk -> group(sdk).variable("KEY")),
                post(
                        "Group.createVariable(key, value)",
                        G + "/variables",
                        sdk -> group(sdk).createVariable("KEY", "value")),
                post(
                        "Group.createVariable(payload)",
                        G + "/variables",
                        sdk -> group(sdk)
                                .createVariable(GitLabGroupLevelVariablesCreatePayloadBuilder.builder()
                                        .key("KEY")
                                        .value("value")
                                        .build())),
                get("Group.runners()", G + "/runners", sdk -> group(sdk).runners()),
                get(
                        "Group.runners(filter)",
                        G + "/runners",
                        sdk -> group(sdk).runners(GitLabGroupListRunnersFilter.empty())),
                post(
                        "Group.resetRunnerRegistrationToken()",
                        G + "/runners/reset_registration_token",
                        sdk -> group(sdk).resetRunnerRegistrationToken()),
                get("Group.packages()", G + "/packages", sdk -> group(sdk).packages()),
                get(
                        "Group.packages(filter)",
                        G + "/packages",
                        sdk -> group(sdk).packages(GitLabGroupListPackagesFilter.empty())),
                get(
                        "Group.registryRepositories()",
                        G + "/registry/repositories",
                        sdk -> group(sdk).registryRepositories()),
                get("Group.issues()", G + "/issues", sdk -> group(sdk).issues()),
                get(
                        "Group.issues(filter)",
                        G + "/issues",
                        sdk -> group(sdk).issues(GitLabGroupIssuesListFilter.empty())),
                get(
                        "Group.mergeRequests()",
                        G + "/merge_requests",
                        sdk -> group(sdk).mergeRequests()),
                get(
                        "Group.mergeRequests(filter)",
                        G + "/merge_requests",
                        sdk -> group(sdk).mergeRequests(GitLabGroupMergeRequestsListFilter.empty())),
                get("Group.badges()", G + "/badges", sdk -> group(sdk).badges()),
                get("Group.badge(badgeId)", G + "/badges/9", sdk -> group(sdk).badge(9)),
                post(
                        "Group.createBadge(linkUrl, imageUrl)",
                        G + "/badges",
                        sdk -> group(sdk).createBadge("https://example.com/l", "https://example.com/i.svg")),
                post(
                        "Group.createBadge(linkUrl, imageUrl, name)",
                        G + "/badges",
                        sdk -> group(sdk).createBadge("https://example.com/l", "https://example.com/i.svg", "name")),
                get(
                        "Group.previewBadge(linkUrl, imageUrl)",
                        G + "/badges/render",
                        sdk -> group(sdk).previewBadge("https://example.com/l", "https://example.com/i.svg")),
                get("Group.pushRules()", G + "/push_rule", sdk -> group(sdk).pushRules()),
                post(
                        "Group.createPushRules(payload)",
                        G + "/push_rule",
                        sdk -> group(sdk)
                                .createPushRules(GitLabGroupPushRulesCreatePayloadBuilder.builder()
                                        .denyDeleteTag(true)
                                        .build())),
                get(
                        "Group.accessTokens()",
                        G + "/access_tokens",
                        sdk -> group(sdk).accessTokens()),
                get(
                        "Group.accessTokens(filter)",
                        G + "/access_tokens",
                        sdk -> group(sdk).accessTokens(GitLabGroupAccessTokensListFilter.empty())),
                get(
                        "Group.accessToken(tokenId)",
                        G + "/access_tokens/9",
                        sdk -> group(sdk).accessToken(9)),
                post(
                        "Group.createAccessToken(name, scopes, expiresAt, level)",
                        G + "/access_tokens",
                        sdk -> group(sdk)
                                .createAccessToken(
                                        "name",
                                        List.of(GitLabAccessTokenScope.API),
                                        LocalDate.parse("2030-01-01"),
                                        GitLabAccessLevel.DEVELOPER)),
                get(
                        "Group.approvalRules()",
                        G + "/approval_rules",
                        sdk -> group(sdk).approvalRules()),
                post(
                        "Group.createApprovalRule(name, approvalsRequired)",
                        G + "/approval_rules",
                        sdk -> group(sdk).createApprovalRule("rule", 1)),
                post(
                        "Group.createApprovalRule(name, approvalsRequired, userIds, groupIds)",
                        G + "/approval_rules",
                        sdk -> group(sdk).createApprovalRule("rule", 1, List.of(1L), List.of(2L))),
                get(
                        "Group.downloadAvatar(OutputStream)",
                        G + "/avatar",
                        sdk -> group(sdk).downloadAvatar(new ByteArrayOutputStream())),
                get(
                        "Group.downloadAvatar(Path)",
                        G + "/avatar",
                        sdk -> group(sdk).downloadAvatar(temp.resolve("avatar.png"))),
                get(
                        "Group.ldapLinks()",
                        G + "/ldap_group_links",
                        sdk -> group(sdk).ldapLinks()),
                post(
                        "Group.addLdapLink(provider, cn, level)",
                        G + "/ldap_group_links",
                        sdk -> group(sdk).addLdapLink("ldap", "devs", GitLabAccessLevel.DEVELOPER)),
                post(
                        "Group.addLdapFilterLink(provider, filter, level)",
                        G + "/ldap_group_links",
                        sdk -> group(sdk).addLdapFilterLink("ldap", "(cn=devs)", GitLabAccessLevel.DEVELOPER)),
                delete(
                        "Group.deleteLdapLink(provider, cn)",
                        G + "/ldap_group_links",
                        sdk -> group(sdk).deleteLdapLink("ldap", "devs")),
                delete(
                        "Group.deleteLdapFilterLink(provider, filter)",
                        G + "/ldap_group_links",
                        sdk -> group(sdk).deleteLdapFilterLink("ldap", "(cn=devs)")),
                get(
                        "Group.samlLinks()",
                        G + "/saml_group_links",
                        sdk -> group(sdk).samlLinks()),
                get(
                        "Group.samlLink(name)",
                        G + "/saml_group_links/devs",
                        sdk -> group(sdk).samlLink("devs")),
                get(
                        "Group.samlLink(name, provider)",
                        G + "/saml_group_links/devs",
                        sdk -> group(sdk).samlLink("devs", "saml")),
                post(
                        "Group.addSamlLink(name, level)",
                        G + "/saml_group_links",
                        sdk -> group(sdk).addSamlLink("devs", GitLabAccessLevel.DEVELOPER)),
                post(
                        "Group.addSamlLink(name, level, provider)",
                        G + "/saml_group_links",
                        sdk -> group(sdk).addSamlLink("devs", GitLabAccessLevel.DEVELOPER, "saml")),
                delete(
                        "Group.deleteSamlLink(name)",
                        G + "/saml_group_links/devs",
                        sdk -> group(sdk).deleteSamlLink("devs")),
                delete(
                        "Group.deleteSamlLink(name, provider)",
                        G + "/saml_group_links/devs",
                        sdk -> group(sdk).deleteSamlLink("devs", "saml")));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static Group group(final GitLabSdk sdk) {
        return sdk.group("7");
    }
}
