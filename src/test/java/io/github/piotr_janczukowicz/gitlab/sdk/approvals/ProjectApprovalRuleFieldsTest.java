package io.github.piotr_janczukowicz.gitlab.sdk.approvals;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabGroup;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabGroupBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabProtectedBranch;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabUserBasic;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabUserBasicBuilder;
import io.github.piotr_janczukowicz.gitlab.api.projects.GitLabProjectApprovalRule;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.gitlab.sdk.Group;
import io.github.piotr_janczukowicz.gitlab.sdk.User;
import io.github.piotr_janczukowicz.gitlab.sdk.protection.ProtectedBranch;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class ProjectApprovalRuleFieldsTest {

    private static ProjectApprovalRule sut(final GitLabProjectApprovalRule response) {
        return new ProjectApprovalRule(GitLabSdk.of(mock(GitLab.class)).project("1"), response);
    }

    @Test
    void users_shouldReturnTheValues_whenTheResponseHasThem() {
        final GitLabProjectApprovalRule response = mock(GitLabProjectApprovalRule.class);
        final List<GitLabUserBasic> value = List.of(
                GitLabUserBasicBuilder.builder().id(5L).username("tanuki").build());
        when(response.users()).thenReturn(value);
        assertThat(sut(response).users()).extracting(User::username).containsExactly("tanuki");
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
        final List<GitLabGroup> value =
                List.of(GitLabGroupBuilder.builder().id(9L).build());
        when(response.groups()).thenReturn(value);
        assertThat(sut(response).groups()).extracting(Group::id).containsExactly("9");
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
