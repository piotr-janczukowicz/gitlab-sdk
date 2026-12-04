package io.github.piotr_janczukowicz.gitlab.sdk.mergerequests;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMergeRequest;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMilestone;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabUserBasic;
import io.github.piotr_janczukowicz.gitlab.sdk.Project;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class MergeRequestFieldsTest {

    private static MergeRequest sut(final GitLabMergeRequest response) {
        return new MergeRequest(mock(Project.class), response);
    }

    @Test
    void assignees_shouldReturnTheValues_whenTheResponseHasThem() {
        final GitLabMergeRequest response = mock(GitLabMergeRequest.class);
        final List<GitLabUserBasic> value = List.of(mock(GitLabUserBasic.class));
        when(response.assignees()).thenReturn(value);
        assertThat(sut(response).assignees()).isEqualTo(value);
    }

    @Test
    void assignees_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabMergeRequest response = mock(GitLabMergeRequest.class);
        when(response.assignees()).thenReturn(null);
        assertThat(sut(response).assignees()).isEmpty();
    }

    @Test
    void reviewers_shouldReturnTheValues_whenTheResponseHasThem() {
        final GitLabMergeRequest response = mock(GitLabMergeRequest.class);
        final List<GitLabUserBasic> value = List.of(mock(GitLabUserBasic.class));
        when(response.reviewers()).thenReturn(value);
        assertThat(sut(response).reviewers()).isEqualTo(value);
    }

    @Test
    void reviewers_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabMergeRequest response = mock(GitLabMergeRequest.class);
        when(response.reviewers()).thenReturn(null);
        assertThat(sut(response).reviewers()).isEmpty();
    }

    @Test
    void milestone_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabMergeRequest response = mock(GitLabMergeRequest.class);
        final GitLabMilestone value = mock(GitLabMilestone.class);
        when(response.milestone()).thenReturn(value);
        assertThat(sut(response).milestone()).contains(value);
    }

    @Test
    void milestone_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabMergeRequest response = mock(GitLabMergeRequest.class);
        when(response.milestone()).thenReturn(null);
        assertThat(sut(response).milestone()).isEmpty();
    }

    @Test
    void isSquash_shouldBeTrue_whenTheResponseSaysSo() {
        final GitLabMergeRequest response = mock(GitLabMergeRequest.class);
        when(response.squash()).thenReturn(true);
        assertThat(sut(response).isSquash()).isTrue();
    }

    @Test
    void isSquash_shouldBeFalse_whenTheResponseHasNoValue() {
        final GitLabMergeRequest response = mock(GitLabMergeRequest.class);
        when(response.squash()).thenReturn(null);
        assertThat(sut(response).isSquash()).isFalse();
    }

    @Test
    void removesSourceBranchOnMerge_shouldBeTrue_whenTheResponseSaysSo() {
        final GitLabMergeRequest response = mock(GitLabMergeRequest.class);
        when(response.forceRemoveSourceBranch()).thenReturn(true);
        assertThat(sut(response).removesSourceBranchOnMerge()).isTrue();
    }

    @Test
    void removesSourceBranchOnMerge_shouldBeFalse_whenTheResponseHasNoValue() {
        final GitLabMergeRequest response = mock(GitLabMergeRequest.class);
        when(response.forceRemoveSourceBranch()).thenReturn(null);
        assertThat(sut(response).removesSourceBranchOnMerge()).isFalse();
    }

    @Test
    void isDiscussionLocked_shouldBeTrue_whenTheResponseSaysSo() {
        final GitLabMergeRequest response = mock(GitLabMergeRequest.class);
        when(response.discussionLocked()).thenReturn(true);
        assertThat(sut(response).isDiscussionLocked()).isTrue();
    }

    @Test
    void isDiscussionLocked_shouldBeFalse_whenTheResponseHasNoValue() {
        final GitLabMergeRequest response = mock(GitLabMergeRequest.class);
        when(response.discussionLocked()).thenReturn(null);
        assertThat(sut(response).isDiscussionLocked()).isFalse();
    }

    @Test
    void allowsCollaboration_shouldBeTrue_whenTheResponseSaysSo() {
        final GitLabMergeRequest response = mock(GitLabMergeRequest.class);
        when(response.allowCollaboration()).thenReturn(true);
        assertThat(sut(response).allowsCollaboration()).isTrue();
    }

    @Test
    void allowsCollaboration_shouldBeFalse_whenTheResponseHasNoValue() {
        final GitLabMergeRequest response = mock(GitLabMergeRequest.class);
        when(response.allowCollaboration()).thenReturn(null);
        assertThat(sut(response).allowsCollaboration()).isFalse();
    }
}
