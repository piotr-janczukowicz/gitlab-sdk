package io.github.piotr_janczukowicz.gitlab.sdk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabVisibility;
import io.github.piotr_janczukowicz.gitlab.api.groups.GitLabGroupDetail;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class GroupFieldsTest {

    private static Group sut(final GitLabGroupDetail response) {
        return new Group(mock(GitLabSdk.class), "sample", response);
    }

    @Test
    void name_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabGroupDetail response = mock(GitLabGroupDetail.class);
        final String value = "sample";
        when(response.name()).thenReturn(value);
        assertThat(sut(response).name()).contains(value);
    }

    @Test
    void name_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabGroupDetail response = mock(GitLabGroupDetail.class);
        when(response.name()).thenReturn(null);
        assertThat(sut(response).name()).isEmpty();
    }

    @Test
    void path_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabGroupDetail response = mock(GitLabGroupDetail.class);
        final String value = "sample";
        when(response.path()).thenReturn(value);
        assertThat(sut(response).path()).contains(value);
    }

    @Test
    void path_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabGroupDetail response = mock(GitLabGroupDetail.class);
        when(response.path()).thenReturn(null);
        assertThat(sut(response).path()).isEmpty();
    }

    @Test
    void description_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabGroupDetail response = mock(GitLabGroupDetail.class);
        final String value = "sample";
        when(response.description()).thenReturn(value);
        assertThat(sut(response).description()).contains(value);
    }

    @Test
    void description_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabGroupDetail response = mock(GitLabGroupDetail.class);
        when(response.description()).thenReturn(null);
        assertThat(sut(response).description()).isEmpty();
    }

    @Test
    void visibility_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabGroupDetail response = mock(GitLabGroupDetail.class);
        final GitLabVisibility value = GitLabVisibility.PRIVATE;
        when(response.visibility()).thenReturn(value);
        assertThat(sut(response).visibility()).contains(value);
    }

    @Test
    void visibility_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabGroupDetail response = mock(GitLabGroupDetail.class);
        when(response.visibility()).thenReturn(null);
        assertThat(sut(response).visibility()).isEmpty();
    }

    @Test
    void parentId_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabGroupDetail response = mock(GitLabGroupDetail.class);
        when(response.parentId()).thenReturn(3L);
        assertThat(sut(response).parentId()).hasValue(3L);
    }

    @Test
    void parentId_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabGroupDetail response = mock(GitLabGroupDetail.class);
        when(response.parentId()).thenReturn(null);
        assertThat(sut(response).parentId()).isEmpty();
    }

    @Test
    void name_shouldThrowIllegalStateException_whenGroupIsAHandle() {
        final Group handle = GitLabSdk.of(mock(GitLab.class)).group("42");

        final Throwable thrown = catchThrowable(handle::name);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("Group 42");
    }
}
