package io.github.piotr_janczukowicz.gitlab.sdk.approvals;

import static io.github.piotr_janczukowicz.gitlab.sdk.approvals.RuleFixtures.fullGroupRule;
import static io.github.piotr_janczukowicz.gitlab.sdk.approvals.RuleFixtures.groupRule;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.groups.GitLabGroupApprovalRule;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class GroupApprovalRuleTest {

    private static final String ID = "my-group";

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);

    private GroupApprovalRule sut(final GitLabGroupApprovalRule response) {
        return new GroupApprovalRule(GitLabSdk.of(gitLab).group(ID), response);
    }

    @Test
    void accessors_shouldReadResponse_whenAllFieldsPresent() {
        final GroupApprovalRule sut = sut(fullGroupRule(3L));

        assertSoftly(softly -> {
            softly.assertThat(sut.id()).isEqualTo(3L);
            softly.assertThat(sut.group().id()).isEqualTo(ID);
            softly.assertThat(sut.name()).contains("security");
            softly.assertThat(sut.ruleType()).contains("regular");
            softly.assertThat(sut.approvalsRequired()).hasValue(2);
            softly.assertThat(sut.containsHiddenGroups()).isTrue();
            softly.assertThat(sut.appliesToAllProtectedBranches()).isTrue();
            softly.assertThat(sut.reportType()).contains("code_coverage");
        });
    }

    @Test
    void accessors_shouldBeEmptyOrFalse_whenResponseLeavesFieldsOut() {
        final GroupApprovalRule sut = sut(groupRule(3L));

        assertSoftly(softly -> {
            softly.assertThat(sut.name()).isEmpty();
            softly.assertThat(sut.ruleType()).isEmpty();
            softly.assertThat(sut.approvalsRequired()).isEmpty();
            softly.assertThat(sut.containsHiddenGroups()).isFalse();
            softly.assertThat(sut.appliesToAllProtectedBranches()).isFalse();
            softly.assertThat(sut.reportType()).isEmpty();
        });
    }

    @Test
    void response_shouldReturnRecord_whenCalled() {
        final GitLabGroupApprovalRule record = groupRule(3L);

        assertThat(sut(record).response()).isSameAs(record);
    }
}
