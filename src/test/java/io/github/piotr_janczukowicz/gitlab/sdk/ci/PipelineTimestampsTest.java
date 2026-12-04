package io.github.piotr_janczukowicz.gitlab.sdk.ci;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.pipelines.GitLabCiPipelineWithMetadata;
import io.github.piotr_janczukowicz.gitlab.sdk.Project;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.time.Instant;
import org.junit.jupiter.api.Test;

@UnitTest
class PipelineTimestampsTest {

    private static final Instant SAMPLE_INSTANT = Instant.parse("2025-03-04T05:06:07Z");

    private static Pipeline sut(final GitLabCiPipelineWithMetadata response) {
        return new Pipeline(mock(Project.class), response);
    }

    @Test
    void createdAt_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabCiPipelineWithMetadata response = mock(GitLabCiPipelineWithMetadata.class);
        final Instant value = SAMPLE_INSTANT;
        when(response.createdAt()).thenReturn(value);
        assertThat(sut(response).createdAt()).contains(value);
    }

    @Test
    void createdAt_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabCiPipelineWithMetadata response = mock(GitLabCiPipelineWithMetadata.class);
        when(response.createdAt()).thenReturn(null);
        assertThat(sut(response).createdAt()).isEmpty();
    }

    @Test
    void updatedAt_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabCiPipelineWithMetadata response = mock(GitLabCiPipelineWithMetadata.class);
        final Instant value = SAMPLE_INSTANT;
        when(response.updatedAt()).thenReturn(value);
        assertThat(sut(response).updatedAt()).contains(value);
    }

    @Test
    void updatedAt_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabCiPipelineWithMetadata response = mock(GitLabCiPipelineWithMetadata.class);
        when(response.updatedAt()).thenReturn(null);
        assertThat(sut(response).updatedAt()).isEmpty();
    }
}
