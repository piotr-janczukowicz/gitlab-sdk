package io.github.piotr_janczukowicz.gitlab.sdk.approvals;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabGroup;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabProtectedBranch;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabUserBasic;
import io.github.piotr_janczukowicz.gitlab.api.projects.GitLabProjectApprovalRule;
import io.github.piotr_janczukowicz.gitlab.sdk.Project;
import io.github.piotr_janczukowicz.gitlab.sdk.protection.ProtectedBranch;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class ProjectApprovalRuleFieldsTest {

    private static ProjectApprovalRule sut(final GitLabProjectApprovalRule response) {
        return new ProjectApprovalRule(mock(Project.class), response);
    }

    @Test
    void users_shouldReturnTheValues_whenTheResponseHasThem() {
        final GitLabProjectApprovalRule response = mock(GitLabProjectApprovalRule.class);
        final List<GitLabUserBasic> value = List.of(mock(GitLabUserBasic.class));
        when(response.users()).thenReturn(value);
        assertThat(sut(response).users()).isEqualTo(value);
    }

    @Test
    void users_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabProjectApprovalRule response = mock(GitLabProjectApprovalRule.class);
        when(response.users()).thenReturn(null);
        assertThat(sut(response).users()).isEmpty();
    }

    @Test
    void groups_shouldReturnTheValues_whenTheResponseHasThem() {
        final GitLabProjectApprovalRule response = mock(GitLabProjectApprovalRule.class);
        final List<GitLabGroup> value = List.of(mock(GitLabGroup.class));
        when(response.groups()).thenReturn(value);
        assertThat(sut(response).groups()).isEqualTo(value);
    }

    @Test
    void groups_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabProjectApprovalRule response = mock(GitLabProjectApprovalRule.class);
        when(response.groups()).thenReturn(null);
        assertThat(sut(response).groups()).isEmpty();
    }

    @Test
    void protectedBranches_shouldReturnTheBranches_whenTheResponseHasThem() {
        final GitLabProjectApprovalRule response = mock(GitLabProjectApprovalRule.class);
        final GitLabProtectedBranch branch = mock(GitLabProtectedBranch.class);
        when(response.protectedBranches()).thenReturn(List.of(branch));
        assertThat(sut(response).protectedBranches())
                .singleElement()
                .extracting(ProtectedBranch::response)
                .isSameAs(branch);
    }

    @Test
    void protectedBranches_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabProjectApprovalRule response = mock(GitLabProjectApprovalRule.class);
        when(response.protectedBranches()).thenReturn(null);
        assertThat(sut(response).protectedBranches()).isEmpty();
    }
}
