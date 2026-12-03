package io.github.piotr_janczukowicz.gitlab.sdk.account;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabEmail;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabEmailBuilder;
import io.github.piotr_janczukowicz.gitlab.api.useremailaddresses.GitLabUserEmailAddressesApi;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;

@UnitTest
class EmailTest {

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);
    private final GitLabSdk sdk = GitLabSdk.of(gitLab);

    @Test
    void delete_shouldCallDeleteWithTheEmailId_whenCalled() throws IOException {
        final Email sut = new Email(sdk, GitLabEmailBuilder.builder().id(5L).build());

        sut.delete();

        verify(gitLab.userEmailAddresses()).delete(5L);
    }

    @Test
    void delete_shouldPropagateTheCoreException_whenTheCoreFails() throws IOException {
        final GitLabUserEmailAddressesApi api = gitLab.userEmailAddresses();
        doThrow(new IOException("gone")).when(api).delete(5L);
        final Email sut = new Email(sdk, GitLabEmailBuilder.builder().id(5L).build());

        final Throwable thrown = catchThrowable(sut::delete);

        assertThat(thrown).isInstanceOf(IOException.class).hasMessage("gone");
    }

    @Test
    void accessors_shouldReadTheResponse_whenCalled() {
        final Instant confirmed = Instant.parse("2026-01-01T00:00:00Z");
        final GitLabEmail response = GitLabEmailBuilder.builder()
                .id(5L)
                .email("a@example.com")
                .confirmedAt(confirmed)
                .build();

        final Email sut = new Email(sdk, response);

        assertSoftly(softly -> {
            softly.assertThat(sut.id()).isEqualTo(5L);
            softly.assertThat(sut.address()).isEqualTo("a@example.com");
            softly.assertThat(sut.confirmedAt()).contains(confirmed);
            softly.assertThat(sut.response()).isSameAs(response);
        });
    }

    @Test
    void confirmedAt_shouldBeEmpty_whenUnconfirmed() {
        final Email sut = new Email(sdk, GitLabEmailBuilder.builder().id(5L).build());

        assertThat(sut.confirmedAt()).isEmpty();
    }

    @Test
    void constructor_shouldThrowNullPointerException_whenAnArgumentIsNull() {
        final GitLabEmail response = GitLabEmailBuilder.builder().id(5L).build();

        assertSoftly(softly -> {
            softly.assertThat(catchThrowable(() -> new Email(null, response))).isInstanceOf(NullPointerException.class);
            softly.assertThat(catchThrowable(() -> new Email(sdk, null))).isInstanceOf(NullPointerException.class);
        });
    }

    @Test
    void refresh_shouldReturnNewObject_whenKeyStillExists() throws IOException {
        final GitLabEmail reloaded = GitLabEmailBuilder.builder().id(5L).build();
        when(gitLab.userEmailAddresses().get(5L)).thenReturn(Optional.of(reloaded));
        final Email sut = new Email(sdk, GitLabEmailBuilder.builder().id(5L).build());

        final Email result = sut.refresh();

        assertSoftly(softly -> {
            softly.assertThat(result).isNotSameAs(sut);
            softly.assertThat(result.response()).isSameAs(reloaded);
        });
    }

    @Test
    void refresh_shouldThrowIllegalStateException_whenGone() throws IOException {
        when(gitLab.userEmailAddresses().get(5L)).thenReturn(Optional.empty());
        final Email sut = new Email(sdk, GitLabEmailBuilder.builder().id(5L).build());

        final Throwable thrown = catchThrowable(sut::refresh);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("Email address 5 is gone");
    }
}
