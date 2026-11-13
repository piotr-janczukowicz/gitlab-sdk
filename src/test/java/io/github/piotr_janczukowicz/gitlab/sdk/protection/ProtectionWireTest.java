package io.github.piotr_janczukowicz.gitlab.sdk.protection;

import static io.github.piotr_janczukowicz.gitlab.sdk.protection.ProtectionFixtures.branch;
import static io.github.piotr_janczukowicz.gitlab.sdk.protection.ProtectionFixtures.groupBranch;
import static io.github.piotr_janczukowicz.gitlab.sdk.protection.ProtectionFixtures.tag;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.patch;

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
class ProtectionWireTest {

    private static final String B = "/projects/42/protected_branches/main";
    private static final String GB = "/groups/7/protected_branches/main";
    private static final String T = "/projects/42/protected_tags/v1";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    static Stream<WireCall> calls() {
        return Stream.of(
                patch(
                        "ProtectedBranch.allowForcePush(allow)",
                        B,
                        sdk -> branchOf(sdk).allowForcePush(true)),
                patch(
                        "ProtectedBranch.requireCodeOwnerApproval(required)",
                        B,
                        sdk -> branchOf(sdk).requireCodeOwnerApproval(true)),
                delete("ProtectedBranch.unprotect()", B, sdk -> branchOf(sdk).unprotect()),
                get("ProtectedBranch.refresh()", B, sdk -> branchOf(sdk).refresh()),
                patch(
                        "GroupProtectedBranch.allowForcePush(allow)",
                        GB,
                        sdk -> groupBranchOf(sdk).allowForcePush(true)),
                patch(
                        "GroupProtectedBranch.requireCodeOwnerApproval(required)",
                        GB,
                        sdk -> groupBranchOf(sdk).requireCodeOwnerApproval(true)),
                delete(
                        "GroupProtectedBranch.unprotect()",
                        GB,
                        sdk -> groupBranchOf(sdk).unprotect()),
                get(
                        "GroupProtectedBranch.refresh()",
                        GB,
                        sdk -> groupBranchOf(sdk).refresh()),
                delete("ProtectedTag.unprotect()", T, sdk -> tagOf(sdk).unprotect()),
                get("ProtectedTag.refresh()", T, sdk -> tagOf(sdk).refresh()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static ProtectedBranch branchOf(final GitLabSdk sdk) {
        return new ProtectedBranch(sdk.project("42"), branch("main"));
    }

    private static GroupProtectedBranch groupBranchOf(final GitLabSdk sdk) {
        return new GroupProtectedBranch(sdk.group("7"), groupBranch("main"));
    }

    private static ProtectedTag tagOf(final GitLabSdk sdk) {
        return new ProtectedTag(sdk.project("42"), tag("v1"));
    }
}
