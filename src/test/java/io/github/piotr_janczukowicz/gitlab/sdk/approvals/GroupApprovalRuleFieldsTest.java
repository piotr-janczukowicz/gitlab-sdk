package io.github.piotr_janczukowicz.gitlab.sdk.approvals;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabGroup;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabUserBasic;
import io.github.piotr_janczukowicz.gitlab.api.groups.GitLabGroupApprovalRule;
import io.github.piotr_janczukowicz.gitlab.sdk.Group;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class GroupApprovalRuleFieldsTest {

    private static GroupApprovalRule sut(final GitLabGroupApprovalRule response) {
        return new GroupApprovalRule(mock(Group.class), response);
    }

    @Test
    void users_shouldReturnTheValues_whenTheResponseHasThem() {
        final GitLabGroupApprovalRule response = mock(GitLabGroupApprovalRule.class);
        final List<GitLabUserBasic> value = List.of(mock(GitLabUserBasic.class));
        when(response.users()).thenReturn(value);
        assertThat(sut(response).users()).isEqualTo(value);
    }

    @Test
    void users_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabGroupApprovalRule response = mock(GitLabGroupApprovalRule.class);
        when(response.users()).thenReturn(null);
        assertThat(sut(response).users()).isEmpty();
    }

    @Test
    void groups_shouldReturnTheValues_whenTheResponseHasThem() {
        final GitLabGroupApprovalRule response = mock(GitLabGroupApprovalRule.class);
        final List<GitLabGroup> value = List.of(mock(GitLabGroup.class));
        when(response.groups()).thenReturn(value);
        assertThat(sut(response).groups()).isEqualTo(value);
    }

    @Test
    void groups_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabGroupApprovalRule response = mock(GitLabGroupApprovalRule.class);
        when(response.groups()).thenReturn(null);
        assertThat(sut(response).groups()).isEmpty();
    }
}
