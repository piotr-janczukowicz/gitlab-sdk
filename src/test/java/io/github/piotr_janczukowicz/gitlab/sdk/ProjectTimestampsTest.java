package io.github.piotr_janczukowicz.gitlab.sdk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.projects.GitLabProjectWithAccessAndCatalog;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.time.Instant;
import org.junit.jupiter.api.Test;

@UnitTest
class ProjectTimestampsTest {

    private static final Instant SAMPLE_INSTANT = Instant.parse("2025-03-04T05:06:07Z");

    private static Project sut(final GitLabProjectWithAccessAndCatalog response) {
        return new Project(mock(GitLabSdk.class), "sample", response);
    }

    @Test
    void createdAt_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabProjectWithAccessAndCatalog response = mock(GitLabProjectWithAccessAndCatalog.class);
        final Instant value = SAMPLE_INSTANT;
        when(response.createdAt()).thenReturn(value);
        assertThat(sut(response).createdAt()).contains(value);
    }

    @Test
    void createdAt_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabProjectWithAccessAndCatalog response = mock(GitLabProjectWithAccessAndCatalog.class);
        when(response.createdAt()).thenReturn(null);
        assertThat(sut(response).createdAt()).isEmpty();
    }

    @Test
    void updatedAt_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabProjectWithAccessAndCatalog response = mock(GitLabProjectWithAccessAndCatalog.class);
        final Instant value = SAMPLE_INSTANT;
        when(response.updatedAt()).thenReturn(value);
        assertThat(sut(response).updatedAt()).contains(value);
    }

    @Test
    void updatedAt_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabProjectWithAccessAndCatalog response = mock(GitLabProjectWithAccessAndCatalog.class);
        when(response.updatedAt()).thenReturn(null);
        assertThat(sut(response).updatedAt()).isEmpty();
    }

    @Test
    void createdAt_shouldThrowIllegalStateException_whenProjectIsAHandle() {
        final Project handle = GitLabSdk.of(mock(GitLab.class)).project("42");

        final Throwable thrown = catchThrowable(handle::createdAt);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("Project 42");
    }
}
