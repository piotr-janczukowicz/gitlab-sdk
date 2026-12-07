package io.github.piotr_janczukowicz.gitlab.sdk.snippets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.projectsnippets.GitLabProjectSnippet;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.time.Instant;
import org.junit.jupiter.api.Test;

@UnitTest
class SnippetTimestampsTest {

    private static final Instant SAMPLE_INSTANT = Instant.parse("2025-03-04T05:06:07Z");

    private static Snippet sut(final GitLabProjectSnippet response) {
        return new Snippet(mock(ProjectSnippets.class), response);
    }

    @Test
    void createdAt_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabProjectSnippet response = mock(GitLabProjectSnippet.class);
        final Instant value = SAMPLE_INSTANT;
        when(response.createdAt()).thenReturn(value);
        assertThat(sut(response).createdAt()).contains(value);
    }

    @Test
    void createdAt_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabProjectSnippet response = mock(GitLabProjectSnippet.class);
        when(response.createdAt()).thenReturn(null);
        assertThat(sut(response).createdAt()).isEmpty();
    }

    @Test
    void updatedAt_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabProjectSnippet response = mock(GitLabProjectSnippet.class);
        final Instant value = SAMPLE_INSTANT;
        when(response.updatedAt()).thenReturn(value);
        assertThat(sut(response).updatedAt()).contains(value);
    }

    @Test
    void updatedAt_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabProjectSnippet response = mock(GitLabProjectSnippet.class);
        when(response.updatedAt()).thenReturn(null);
        assertThat(sut(response).updatedAt()).isEmpty();
    }
}
