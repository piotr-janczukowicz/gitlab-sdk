package io.github.piotr_janczukowicz.gitlab.sdk.approvals;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabGroup;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabGroupBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMergeRequestBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabUserBasic;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabUserBasicBuilder;
import io.github.piotr_janczukowicz.gitlab.api.mergerequestapprovals.GitLabMergeRequestApprovalRule;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.gitlab.sdk.Group;
import io.github.piotr_janczukowicz.gitlab.sdk.User;
import io.github.piotr_janczukowicz.gitlab.sdk.mergerequests.MergeRequest;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class MergeRequestApprovalRuleFieldsTest {

    private static MergeRequestApprovalRule sut(final GitLabMergeRequestApprovalRule response) {
        return new MergeRequestApprovalRule(
                new MergeRequest(
                        GitLabSdk.of(mock(GitLab.class)).project("1"),
                        GitLabMergeRequestBuilder.builder().iid(1L).build()),
                response);
    }

    @Test
    void users_shouldReturnTheValues_whenTheResponseHasThem() {
        final GitLabMergeRequestApprovalRule response = mock(GitLabMergeRequestApprovalRule.class);
        final List<GitLabUserBasic> value = List.of(
                GitLabUserBasicBuilder.builder().id(5L).username("tanuki").build());
        when(response.users()).thenReturn(value);
        assertThat(sut(response).users()).extracting(User::username).containsExactly("tanuki");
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
        final List<GitLabGroup> value =
                List.of(GitLabGroupBuilder.builder().id(9L).build());
        when(response.groups()).thenReturn(value);
        assertThat(sut(response).groups()).extracting(Group::id).containsExactly("9");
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
