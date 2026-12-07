package io.github.piotr_janczukowicz.gitlab.sdk.webhooks;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.groupwebhooks.GitLabGroupHook;
import io.github.piotr_janczukowicz.gitlab.sdk.Group;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class GroupWebhookFieldsTest {

    private static GroupWebhook sut(final GitLabGroupHook response) {
        return new GroupWebhook(mock(Group.class), response);
    }

    @Test
    void description_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabGroupHook response = mock(GitLabGroupHook.class);
        final String value = "sample";
        when(response.description()).thenReturn(value);
        assertThat(sut(response).description()).contains(value);
    }

    @Test
    void description_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabGroupHook response = mock(GitLabGroupHook.class);
        when(response.description()).thenReturn(null);
        assertThat(sut(response).description()).isEmpty();
    }

    @Test
    void isSslVerificationEnabled_shouldBeTrue_whenTheResponseSaysSo() {
        final GitLabGroupHook response = mock(GitLabGroupHook.class);
        when(response.enableSslVerification()).thenReturn(true);
        assertThat(sut(response).isSslVerificationEnabled()).isTrue();
    }

    @Test
    void isSslVerificationEnabled_shouldBeFalse_whenTheResponseHasNoValue() {
        final GitLabGroupHook response = mock(GitLabGroupHook.class);
        when(response.enableSslVerification()).thenReturn(null);
        assertThat(sut(response).isSslVerificationEnabled()).isFalse();
    }

    @Test
    void events_shouldReturnTheEnabledEvents_whenTheResponseHasFlagsSet() {
        final GitLabGroupHook response = mock(GitLabGroupHook.class);
        when(response.pushEvents()).thenReturn(true);
        when(response.pipelineEvents()).thenReturn(true);
        when(response.noteEvents()).thenReturn(false);
        assertThat(sut(response).events()).containsExactlyInAnyOrder(WebhookEvent.PUSH, WebhookEvent.PIPELINE);
    }

    @Test
    void events_shouldBeEmpty_whenTheResponseHasNoFlags() {
        final GitLabGroupHook response = mock(GitLabGroupHook.class);
        assertThat(sut(response).events()).isEmpty();
    }
}
