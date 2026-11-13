package io.github.piotr_janczukowicz.gitlab.sdk.approvals;

import static io.github.piotr_janczukowicz.gitlab.sdk.approvals.RuleFixtures.fullProjectRule;
import static io.github.piotr_janczukowicz.gitlab.sdk.approvals.RuleFixtures.projectRule;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.projects.GitLabProjectApprovalRule;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.util.Optional;
import org.junit.jupiter.api.Test;

@UnitTest
class ProjectApprovalRuleTest {

    private static final String ID = "my-group/demo";

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);

    private ProjectApprovalRule sut(final GitLabProjectApprovalRule response) {
        return new ProjectApprovalRule(GitLabSdk.of(gitLab).project(ID), response);
    }

    @Test
    void accessors_shouldReadResponse_whenAllFieldsPresent() {
        final ProjectApprovalRule sut = sut(fullProjectRule(3L));

        assertSoftly(softly -> {
            softly.assertThat(sut.id()).isEqualTo(3L);
            softly.assertThat(sut.project().id()).isEqualTo(ID);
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
        final ProjectApprovalRule sut = sut(projectRule(3L));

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
    void delete_shouldCallCoreDelete_whenCalled() throws IOException {
        sut(projectRule(3L)).delete();

        verify(gitLab.projects().project()).deleteApprovalRule(ID, 3L);
    }

    @Test
    void refresh_shouldReturnLoadedRule_whenPresent() throws IOException {
        when(gitLab.projects().project().getApprovalRule(ID, 3L)).thenReturn(Optional.of(fullProjectRule(3L)));

        final ProjectApprovalRule refreshed = sut(projectRule(3L)).refresh();

        assertThat(refreshed.name()).contains("security");
    }

    @Test
    void refresh_shouldThrowIllegalStateException_whenGone() throws IOException {
        when(gitLab.projects().project().getApprovalRule(ID, 3L)).thenReturn(Optional.empty());
        final ProjectApprovalRule sut = sut(projectRule(3L));

        final Throwable thrown = catchThrowable(sut::refresh);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("3");
    }

    @Test
    void response_shouldReturnRecord_whenCalled() {
        final GitLabProjectApprovalRule record = projectRule(3L);

        assertThat(sut(record).response()).isSameAs(record);
    }
}
