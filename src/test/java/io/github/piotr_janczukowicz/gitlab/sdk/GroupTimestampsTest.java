package io.github.piotr_janczukowicz.gitlab.sdk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.groups.GitLabGroupDetail;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.time.Instant;
import org.junit.jupiter.api.Test;

@UnitTest
class GroupTimestampsTest {

    private static final Instant SAMPLE_INSTANT = Instant.parse("2025-03-04T05:06:07Z");

    private static Group sut(final GitLabGroupDetail response) {
        return new Group(mock(GitLabSdk.class), "sample", response);
    }

    @Test
    void createdAt_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabGroupDetail response = mock(GitLabGroupDetail.class);
        final Instant value = SAMPLE_INSTANT;
        when(response.createdAt()).thenReturn(value);
        assertThat(sut(response).createdAt()).contains(value);
    }

    @Test
    void createdAt_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabGroupDetail response = mock(GitLabGroupDetail.class);
        when(response.createdAt()).thenReturn(null);
        assertThat(sut(response).createdAt()).isEmpty();
    }

    @Test
    void createdAt_shouldThrowIllegalStateException_whenGroupIsAHandle() {
        final Group handle = GitLabSdk.of(mock(GitLab.class)).group("42");

        final Throwable thrown = catchThrowable(handle::createdAt);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("Group 42");
    }
}
