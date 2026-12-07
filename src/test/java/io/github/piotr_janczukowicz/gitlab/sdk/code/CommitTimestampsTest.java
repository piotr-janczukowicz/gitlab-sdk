package io.github.piotr_janczukowicz.gitlab.sdk.code;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCommitDetail;
import io.github.piotr_janczukowicz.gitlab.sdk.Project;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.time.Instant;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;

@UnitTest
class CommitTimestampsTest {

    private static Commit sut(final GitLabCommitDetail response) {
        when(response.id()).thenReturn("abcdef0123456789");
        return new Commit(mock(Project.class), response);
    }

    @Test
    void createdAt_shouldReturnTheInstant_whenTheResponseHasOne() {
        final GitLabCommitDetail response = mock(GitLabCommitDetail.class);
        when(response.createdAt()).thenReturn(OffsetDateTime.parse("2025-03-04T06:06:07+01:00"));
        assertThat(sut(response).createdAt()).contains(Instant.parse("2025-03-04T05:06:07Z"));
    }

    @Test
    void createdAt_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabCommitDetail response = mock(GitLabCommitDetail.class);
        when(response.createdAt()).thenReturn(null);
        assertThat(sut(response).createdAt()).isEmpty();
    }
}
