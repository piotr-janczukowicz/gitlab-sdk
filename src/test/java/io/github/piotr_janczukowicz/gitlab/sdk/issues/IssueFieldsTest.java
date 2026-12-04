package io.github.piotr_janczukowicz.gitlab.sdk.issues;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMilestone;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabUserBasic;
import io.github.piotr_janczukowicz.gitlab.api.issues.GitLabIssue;
import io.github.piotr_janczukowicz.gitlab.sdk.Project;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

@UnitTest
class IssueFieldsTest {

    private static Issue sut(final GitLabIssue response) {
        return new Issue(mock(Project.class), response);
    }

    @Test
    void assignees_shouldReturnTheValues_whenTheResponseHasThem() {
        final GitLabIssue response = mock(GitLabIssue.class);
        final List<GitLabUserBasic> value = List.of(mock(GitLabUserBasic.class));
        when(response.assignees()).thenReturn(value);
        assertThat(sut(response).assignees()).isEqualTo(value);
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
        final GitLabMilestone value = mock(GitLabMilestone.class);
        when(response.milestone()).thenReturn(value);
        assertThat(sut(response).milestone()).contains(value);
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
