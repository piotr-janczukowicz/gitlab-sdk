package io.github.piotr_janczukowicz.gitlab.sdk.issues;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMilestone;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMilestoneBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabUserBasic;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabUserBasicBuilder;
import io.github.piotr_janczukowicz.gitlab.api.issues.GitLabIssue;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.gitlab.sdk.User;
import io.github.piotr_janczukowicz.gitlab.sdk.milestones.AnyMilestone;
import io.github.piotr_janczukowicz.gitlab.sdk.milestones.Milestone;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class IssueFieldsTest {

    private static Issue sut(final GitLabIssue response) {
        return new Issue(GitLabSdk.of(mock(GitLab.class)).project("1"), response);
    }

    @Test
    void assignees_shouldReturnTheValues_whenTheResponseHasThem() {
        final GitLabIssue response = mock(GitLabIssue.class);
        final List<GitLabUserBasic> value = List.of(
                GitLabUserBasicBuilder.builder().id(5L).username("tanuki").build());
        when(response.assignees()).thenReturn(value);
        assertThat(sut(response).assignees()).extracting(User::username).containsExactly("tanuki");
    }

    @Test
    void assignees_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabIssue response = mock(GitLabIssue.class);
        when(response.assignees()).thenReturn(null);
        assertThat(sut(response).assignees()).isEmpty();
    }

    @Test
    void isConfidential_shouldBeTrue_whenTheResponseSaysSo() {
        final GitLabIssue response = mock(GitLabIssue.class);
        when(response.confidential()).thenReturn(true);
        assertThat(sut(response).isConfidential()).isTrue();
    }

    @Test
    void isConfidential_shouldBeFalse_whenTheResponseHasNoValue() {
        final GitLabIssue response = mock(GitLabIssue.class);
        when(response.confidential()).thenReturn(null);
        assertThat(sut(response).isConfidential()).isFalse();
    }

    @Test
    void milestone_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabIssue response = mock(GitLabIssue.class);
        final GitLabMilestone value = GitLabMilestoneBuilder.builder()
                .id(3L)
                .iid(1L)
                .projectId(1L)
                .title("v1")
                .build();
        when(response.milestone()).thenReturn(value);
        assertThat(sut(response).milestone())
                .hasValueSatisfying(milestone -> assertThat(milestone)
                        .isInstanceOf(Milestone.class)
                        .extracting(AnyMilestone::response)
                        .isSameAs(value));
    }

    @Test
    void milestone_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabIssue response = mock(GitLabIssue.class);
        when(response.milestone()).thenReturn(null);
        assertThat(sut(response).milestone()).isEmpty();
    }

    @Test
    void dueDate_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabIssue response = mock(GitLabIssue.class);
        final LocalDate value = LocalDate.of(2025, 3, 4);
        when(response.dueDate()).thenReturn(value);
        assertThat(sut(response).dueDate()).contains(value);
    }

    @Test
    void dueDate_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabIssue response = mock(GitLabIssue.class);
        when(response.dueDate()).thenReturn(null);
        assertThat(sut(response).dueDate()).isEmpty();
    }
}
