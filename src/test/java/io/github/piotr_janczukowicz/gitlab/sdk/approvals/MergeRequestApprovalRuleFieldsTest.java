package io.github.piotr_janczukowicz.gitlab.sdk.approvals;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabGroup;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabUserBasic;
import io.github.piotr_janczukowicz.gitlab.api.mergerequestapprovals.GitLabMergeRequestApprovalRule;
import io.github.piotr_janczukowicz.gitlab.sdk.mergerequests.MergeRequest;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class MergeRequestApprovalRuleFieldsTest {

    private static MergeRequestApprovalRule sut(final GitLabMergeRequestApprovalRule response) {
        return new MergeRequestApprovalRule(mock(MergeRequest.class), response);
    }

    @Test
    void users_shouldReturnTheValues_whenTheResponseHasThem() {
        final GitLabMergeRequestApprovalRule response = mock(GitLabMergeRequestApprovalRule.class);
        final List<GitLabUserBasic> value = List.of(mock(GitLabUserBasic.class));
        when(response.users()).thenReturn(value);
        assertThat(sut(response).users()).isEqualTo(value);
    }

    @Test
    void users_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabMergeRequestApprovalRule response = mock(GitLabMergeRequestApprovalRule.class);
        when(response.users()).thenReturn(null);
        assertThat(sut(response).users()).isEmpty();
    }

    @Test
    void groups_shouldReturnTheValues_whenTheResponseHasThem() {
        final GitLabMergeRequestApprovalRule response = mock(GitLabMergeRequestApprovalRule.class);
        final List<GitLabGroup> value = List.of(mock(GitLabGroup.class));
        when(response.groups()).thenReturn(value);
        assertThat(sut(response).groups()).isEqualTo(value);
    }

    @Test
    void groups_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabMergeRequestApprovalRule response = mock(GitLabMergeRequestApprovalRule.class);
        when(response.groups()).thenReturn(null);
        assertThat(sut(response).groups()).isEmpty();
    }

    @Test
    void containsHiddenGroups_shouldBeTrue_whenTheResponseSaysSo() {
        final GitLabMergeRequestApprovalRule response = mock(GitLabMergeRequestApprovalRule.class);
        when(response.containsHiddenGroups()).thenReturn(true);
        assertThat(sut(response).containsHiddenGroups()).isTrue();
    }

    @Test
    void containsHiddenGroups_shouldBeFalse_whenTheResponseHasNoValue() {
        final GitLabMergeRequestApprovalRule response = mock(GitLabMergeRequestApprovalRule.class);
        when(response.containsHiddenGroups()).thenReturn(null);
        assertThat(sut(response).containsHiddenGroups()).isFalse();
    }
}
