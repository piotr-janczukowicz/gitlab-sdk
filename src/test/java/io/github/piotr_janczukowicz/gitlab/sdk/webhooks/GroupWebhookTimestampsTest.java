package io.github.piotr_janczukowicz.gitlab.sdk.webhooks;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.groupwebhooks.GitLabGroupHook;
import io.github.piotr_janczukowicz.gitlab.sdk.Group;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.time.Instant;
import org.junit.jupiter.api.Test;

@UnitTest
class GroupWebhookTimestampsTest {

    private static final Instant SAMPLE_INSTANT = Instant.parse("2025-03-04T05:06:07Z");

    private static GroupWebhook sut(final GitLabGroupHook response) {
        return new GroupWebhook(mock(Group.class), response);
    }

    @Test
    void createdAt_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabGroupHook response = mock(GitLabGroupHook.class);
        final Instant value = SAMPLE_INSTANT;
        when(response.createdAt()).thenReturn(value);
        assertThat(sut(response).createdAt()).contains(value);
    }

    @Test
    void createdAt_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabGroupHook response = mock(GitLabGroupHook.class);
        when(response.createdAt()).thenReturn(null);
        assertThat(sut(response).createdAt()).isEmpty();
    }
}
