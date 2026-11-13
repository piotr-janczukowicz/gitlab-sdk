package io.github.piotr_janczukowicz.gitlab.sdk.webhooks;

import static io.github.piotr_janczukowicz.gitlab.sdk.webhooks.WebhooksFixtures.allFlags;
import static io.github.piotr_janczukowicz.gitlab.sdk.webhooks.WebhooksFixtures.flags;
import static io.github.piotr_janczukowicz.gitlab.sdk.webhooks.WebhooksFixtures.groupHook;
import static io.github.piotr_janczukowicz.gitlab.sdk.webhooks.WebhooksFixtures.groupHookNamed;
import static io.github.piotr_janczukowicz.gitlab.sdk.webhooks.WebhooksFixtures.sent;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.Assertions.entry;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.groupwebhooks.GitLabGroupWebhooksUpdatePayload;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.util.EnumSet;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;

@UnitTest
class GroupWebhookUpdateTest {

    private static final String GROUP_ID = "my-group";
    private static final String URL = "https://h.example";

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);
    private final GitLabSdk sdk = GitLabSdk.of(gitLab);
    private final GroupWebhook groupHook = new GroupWebhook(sdk.group(GROUP_ID), groupHook(7L, URL));

    private GitLabGroupWebhooksUpdatePayload groupPayload() throws IOException {
        final ArgumentCaptor<GitLabGroupWebhooksUpdatePayload> payload =
                ArgumentCaptor.forClass(GitLabGroupWebhooksUpdatePayload.class);
        verify(gitLab.groupWebhooks()).update(eq(GROUP_ID), eq(7L), payload.capture());
        return payload.getValue();
    }

    private void stubGroupUpdate() throws IOException {
        when(gitLab.groupWebhooks().update(eq(GROUP_ID), eq(7L), any(GitLabGroupWebhooksUpdatePayload.class)))
                .thenReturn(groupHook(7L, URL));
    }

    @Test
    void send_shouldThrowIllegalStateException_whenNothingSet() {
        final GroupWebhookUpdate update = groupHook.update();

        final Throwable thrown = catchThrowable(update::send);

        assertThat(thrown).isInstanceOf(IllegalStateException.class);
        verifyNoInteractions(gitLab);
    }

    @Test
    void send_shouldSendOnlySetFields_whenGroupWebhookFieldsAreSet() throws IOException {
        when(gitLab.groupWebhooks().update(eq(GROUP_ID), eq(7L), any(GitLabGroupWebhooksUpdatePayload.class)))
                .thenReturn(groupHookNamed(7L, "https://new.example", "ci"));

        final GroupWebhook result = groupHook
                .update()
                .url("https://new.example")
                .name("ci")
                .description("d")
                .token("s3cret")
                .enableSslVerification(true)
                .send();

        final GitLabGroupWebhooksUpdatePayload payload = groupPayload();
        assertSoftly(softly -> {
            softly.assertThat(payload.url()).isEqualTo("https://new.example");
            softly.assertThat(payload.name()).isEqualTo("ci");
            softly.assertThat(payload.description()).isEqualTo("d");
            softly.assertThat(payload.token()).isEqualTo("s3cret");
            softly.assertThat(payload.enableSslVerification()).isTrue();
            softly.assertThat(sent(payload)).isEmpty();
            softly.assertThat(result.name()).contains("ci");
        });
        verify(gitLab.groupWebhooks(), never()).get(any(String.class), any(Long.class));
    }

    @ParameterizedTest
    @EnumSource(WebhookEvent.class)
    void events_shouldSendEveryFlag_whenReplacingWithOneEvent(final WebhookEvent event) throws IOException {
        stubGroupUpdate();

        groupHook.update().events(List.of(event)).send();

        assertThat(flags(groupPayload())).isEqualTo(allFlags(EnumSet.of(event)));
    }

    @Test
    void events_shouldSwitchEveryEventOff_whenCollectionIsEmpty() throws IOException {
        stubGroupUpdate();

        groupHook.update().events(List.of()).send();

        assertThat(flags(groupPayload())).isEqualTo(allFlags(EnumSet.noneOf(WebhookEvent.class)));
    }

    @Test
    void events_shouldThrowNullPointerException_whenNull() {
        final GroupWebhookUpdate update = groupHook.update();

        final Throwable thrown = catchThrowable(() -> update.events(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }

    @ParameterizedTest
    @EnumSource(WebhookEvent.class)
    void addEvents_shouldSendOnlyNamedFlagsTrue_whenOneEventGiven(final WebhookEvent event) throws IOException {
        stubGroupUpdate();

        groupHook.update().addEvents(event).send();

        assertThat(flags(groupPayload())).containsExactly(entry(event, true));
    }

    @ParameterizedTest
    @EnumSource(WebhookEvent.class)
    void removeEvents_shouldSendOnlyNamedFlagsFalse_whenOneEventGiven(final WebhookEvent event) throws IOException {
        stubGroupUpdate();

        groupHook.update().removeEvents(event).send();

        assertThat(flags(groupPayload())).containsExactly(entry(event, false));
    }

    @Test
    void addEvents_shouldThrowIllegalArgumentException_whenEmpty() {
        final GroupWebhookUpdate update = groupHook.update();

        final Throwable thrown = catchThrowable(update::addEvents);

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void removeEvents_shouldThrowNullPointerException_whenNull() {
        final GroupWebhookUpdate update = groupHook.update();

        final Throwable thrown = catchThrowable(() -> update.removeEvents((WebhookEvent[]) null));

        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }

    @Test
    void url_shouldThrowIllegalArgumentException_whenBlank() {
        final GroupWebhookUpdate update = groupHook.update();

        final Throwable thrown = catchThrowable(() -> update.url(" "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void name_shouldThrowIllegalArgumentException_whenBlank() {
        final GroupWebhookUpdate update = groupHook.update();

        final Throwable thrown = catchThrowable(() -> update.name(" "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void url_shouldThrowNullPointerException_whenNull() {
        final GroupWebhookUpdate update = groupHook.update();

        final Throwable thrown = catchThrowable(() -> update.url(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("url");
    }

    @Test
    void name_shouldThrowNullPointerException_whenNull() {
        final GroupWebhookUpdate update = groupHook.update();

        final Throwable thrown = catchThrowable(() -> update.name(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("name");
    }

    @Test
    void description_shouldThrowNullPointerException_whenNull() {
        final GroupWebhookUpdate update = groupHook.update();

        final Throwable thrown = catchThrowable(() -> update.description(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("description");
    }

    @Test
    void token_shouldThrowNullPointerException_whenNull() {
        final GroupWebhookUpdate update = groupHook.update();

        final Throwable thrown = catchThrowable(() -> update.token(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("token");
    }

    @Test
    void addEvents_shouldThrowNullPointerException_whenAnEventIsNull() {
        final GroupWebhookUpdate update = groupHook.update();

        final Throwable thrown = catchThrowable(() -> update.addEvents(WebhookEvent.PUSH, null));

        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }

    @Test
    void removeEvents_shouldThrowIllegalArgumentException_whenEmpty() {
        final GroupWebhookUpdate update = groupHook.update();

        final Throwable thrown = catchThrowable(update::removeEvents);

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }
}
