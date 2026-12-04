package io.github.piotr_janczukowicz.gitlab.sdk.members;

import static io.github.piotr_janczukowicz.gitlab.sdk.members.MembersFixtures.member;
import static io.github.piotr_janczukowicz.gitlab.sdk.members.MembersFixtures.requester;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.put;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabAccessLevel;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabLdapGroupLinkBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabSamlGroupLinkBuilder;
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
class MembersWireTest {

    private static final String P = "/projects/42";
    private static final String G = "/groups/7";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                put(
                        "AccessRequest.approve(level)",
                        P + "/access_requests/9/approve",
                        sdk -> accessRequest(sdk).approve(GitLabAccessLevel.DEVELOPER)),
                delete(
                        "AccessRequest.deny()",
                        P + "/access_requests/9",
                        sdk -> accessRequest(sdk).deny()),
                put(
                        "GroupAccessRequest.approve(level)",
                        G + "/access_requests/9/approve",
                        sdk -> groupAccessRequest(sdk).approve(GitLabAccessLevel.DEVELOPER)),
                delete(
                        "GroupAccessRequest.deny()",
                        G + "/access_requests/9",
                        sdk -> groupAccessRequest(sdk).deny()),
                delete("Member.remove()", P + "/members/9", sdk -> memberOf(sdk).remove()),
                get("Member.refresh()", P + "/members/9", sdk -> memberOf(sdk).refresh()),
                put(
                        "MemberUpdate.send()",
                        P + "/members/9",
                        sdk -> memberOf(sdk)
                                .update()
                                .accessLevel(GitLabAccessLevel.MAINTAINER)
                                .send()),
                delete(
                        "GroupMember.remove()",
                        G + "/members/9",
                        sdk -> groupMember(sdk).remove()),
                get(
                        "GroupMember.refresh()",
                        G + "/members/9",
                        sdk -> groupMember(sdk).refresh()),
                put(
                        "GroupMemberUpdate.send()",
                        G + "/members/9",
                        sdk -> groupMember(sdk)
                                .update()
                                .accessLevel(GitLabAccessLevel.MAINTAINER)
                                .send()),
                delete(
                        "LdapGroupLink.delete()",
                        G + "/ldap_group_links",
                        sdk -> new LdapGroupLink(
                                        sdk.group("7"),
                                        GitLabLdapGroupLinkBuilder.builder()
                                                .provider("ldap")
                                                .cn("devs")
                                                .groupAccess(GitLabAccessLevel.DEVELOPER)
                                                .build())
                                .delete()),
                delete(
                        "SamlGroupLink.delete()",
                        G + "/saml_group_links/devs",
                        sdk -> samlLink(sdk).delete()),
                get(
                        "SamlGroupLink.refresh()",
                        G + "/saml_group_links/devs",
                        sdk -> samlLink(sdk).refresh()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static AccessRequest accessRequest(final GitLabSdk sdk) {
        return new AccessRequest(sdk.project("42"), requester(9, "jane"));
    }

    private static GroupAccessRequest groupAccessRequest(final GitLabSdk sdk) {
        return new GroupAccessRequest(sdk.group("7"), requester(9, "jane"));
    }

    private static Member memberOf(final GitLabSdk sdk) {
        return new Member(sdk.project("42"), member(9, "jane", GitLabAccessLevel.DEVELOPER));
    }

    private static GroupMember groupMember(final GitLabSdk sdk) {
        return new GroupMember(sdk.group("7"), member(9, "jane", GitLabAccessLevel.DEVELOPER));
    }

    private static SamlGroupLink samlLink(final GitLabSdk sdk) {
        return new SamlGroupLink(
                sdk.group("7"),
                GitLabSamlGroupLinkBuilder.builder()
                        .name("devs")
                        .accessLevel(GitLabAccessLevel.DEVELOPER)
                        .build());
    }
}
