package io.github.piotr_janczukowicz.gitlab.sdk.code;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.commits.GitLabCommitStatus;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.time.Instant;
import org.junit.jupiter.api.Test;

@UnitTest
class CommitStatusTimestampsTest {

    private static final Instant SAMPLE_INSTANT = Instant.parse("2025-03-04T05:06:07Z");

    private static CommitStatus sut(final GitLabCommitStatus response) {
        return new CommitStatus(mock(Commit.class), response);
    }

    @Test
    void createdAt_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabCommitStatus response = mock(GitLabCommitStatus.class);
        final Instant value = SAMPLE_INSTANT;
        when(response.createdAt()).thenReturn(value);
        assertThat(sut(response).createdAt()).contains(value);
    }

    @Test
    void createdAt_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabCommitStatus response = mock(GitLabCommitStatus.class);
        when(response.createdAt()).thenReturn(null);
        assertThat(sut(response).createdAt()).isEmpty();
    }
}
