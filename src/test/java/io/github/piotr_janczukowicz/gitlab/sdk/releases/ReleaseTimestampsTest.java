package io.github.piotr_janczukowicz.gitlab.sdk.releases;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabRelease;
import io.github.piotr_janczukowicz.gitlab.sdk.Project;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.time.Instant;
import org.junit.jupiter.api.Test;

@UnitTest
class ReleaseTimestampsTest {

    private static final Instant SAMPLE_INSTANT = Instant.parse("2025-03-04T05:06:07Z");

    private static Release sut(final GitLabRelease response) {
        return new Release(mock(Project.class), response);
    }

    @Test
    void createdAt_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabRelease response = mock(GitLabRelease.class);
        final Instant value = SAMPLE_INSTANT;
        when(response.createdAt()).thenReturn(value);
        assertThat(sut(response).createdAt()).contains(value);
    }

    @Test
    void createdAt_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabRelease response = mock(GitLabRelease.class);
        when(response.createdAt()).thenReturn(null);
        assertThat(sut(response).createdAt()).isEmpty();
    }
}
