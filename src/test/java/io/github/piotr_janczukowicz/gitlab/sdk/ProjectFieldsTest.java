package io.github.piotr_janczukowicz.gitlab.sdk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabNamespaceBasic;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabVisibility;
import io.github.piotr_janczukowicz.gitlab.api.projects.GitLabProjectWithAccessAndCatalog;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class ProjectFieldsTest {

    private static Project sut(final GitLabProjectWithAccessAndCatalog response) {
        return new Project(mock(GitLabSdk.class), "sample", response);
    }

    @Test
    void name_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabProjectWithAccessAndCatalog response = mock(GitLabProjectWithAccessAndCatalog.class);
        final String value = "sample";
        when(response.name()).thenReturn(value);
        assertThat(sut(response).name()).contains(value);
    }

    @Test
    void name_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabProjectWithAccessAndCatalog response = mock(GitLabProjectWithAccessAndCatalog.class);
        when(response.name()).thenReturn(null);
        assertThat(sut(response).name()).isEmpty();
    }

    @Test
    void path_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabProjectWithAccessAndCatalog response = mock(GitLabProjectWithAccessAndCatalog.class);
        final String value = "sample";
        when(response.path()).thenReturn(value);
        assertThat(sut(response).path()).contains(value);
    }

    @Test
    void path_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabProjectWithAccessAndCatalog response = mock(GitLabProjectWithAccessAndCatalog.class);
        when(response.path()).thenReturn(null);
        assertThat(sut(response).path()).isEmpty();
    }

    @Test
    void description_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabProjectWithAccessAndCatalog response = mock(GitLabProjectWithAccessAndCatalog.class);
        final String value = "sample";
        when(response.description()).thenReturn(value);
        assertThat(sut(response).description()).contains(value);
    }

    @Test
    void description_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabProjectWithAccessAndCatalog response = mock(GitLabProjectWithAccessAndCatalog.class);
        when(response.description()).thenReturn(null);
        assertThat(sut(response).description()).isEmpty();
    }

    @Test
    void defaultBranch_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabProjectWithAccessAndCatalog response = mock(GitLabProjectWithAccessAndCatalog.class);
        final String value = "sample";
        when(response.defaultBranch()).thenReturn(value);
        assertThat(sut(response).defaultBranch()).contains(value);
    }

    @Test
    void defaultBranch_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabProjectWithAccessAndCatalog response = mock(GitLabProjectWithAccessAndCatalog.class);
        when(response.defaultBranch()).thenReturn(null);
        assertThat(sut(response).defaultBranch()).isEmpty();
    }

    @Test
    void visibility_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabProjectWithAccessAndCatalog response = mock(GitLabProjectWithAccessAndCatalog.class);
        final GitLabVisibility value = GitLabVisibility.PRIVATE;
        when(response.visibility()).thenReturn(value);
        assertThat(sut(response).visibility()).contains(value);
    }

    @Test
    void visibility_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabProjectWithAccessAndCatalog response = mock(GitLabProjectWithAccessAndCatalog.class);
        when(response.visibility()).thenReturn(null);
        assertThat(sut(response).visibility()).isEmpty();
    }

    @Test
    void namespace_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabProjectWithAccessAndCatalog response = mock(GitLabProjectWithAccessAndCatalog.class);
        final GitLabNamespaceBasic value = mock(GitLabNamespaceBasic.class);
        when(response.namespace()).thenReturn(value);
        assertThat(sut(response).namespace()).contains(value);
    }

    @Test
    void namespace_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabProjectWithAccessAndCatalog response = mock(GitLabProjectWithAccessAndCatalog.class);
        when(response.namespace()).thenReturn(null);
        assertThat(sut(response).namespace()).isEmpty();
    }

    @Test
    void name_shouldThrowIllegalStateException_whenProjectIsAHandle() {
        final Project handle = GitLabSdk.of(mock(GitLab.class)).project("42");

        final Throwable thrown = catchThrowable(handle::name);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("Project 42");
    }
}
