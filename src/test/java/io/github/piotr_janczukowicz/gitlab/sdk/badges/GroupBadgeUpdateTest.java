package io.github.piotr_janczukowicz.gitlab.sdk.badges;

import static io.github.piotr_janczukowicz.gitlab.sdk.badges.BadgesFixtures.badge;
import static io.github.piotr_janczukowicz.gitlab.sdk.badges.BadgesFixtures.namedBadge;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabBadge;
import io.github.piotr_janczukowicz.gitlab.api.groupbadges.GitLabGroupBadgesUpdatePayload;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@UnitTest
class GroupBadgeUpdateTest {

    private static final String ID = "my-group";

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);

    private GroupBadge sut(final GitLabBadge response) {
        return new GroupBadge(GitLabSdk.of(gitLab).group(ID), response);
    }

    private GitLabGroupBadgesUpdatePayload sentUpdate() throws IOException {
        final ArgumentCaptor<GitLabGroupBadgesUpdatePayload> payload =
                ArgumentCaptor.forClass(GitLabGroupBadgesUpdatePayload.class);
        verify(gitLab.groupBadges()).update(eq(ID), eq(7L), payload.capture());
        return payload.getValue();
    }

    @Test
    void send_shouldSendOnlySetFields_whenNameIsSet() throws IOException {
        when(gitLab.groupBadges().update(eq(ID), eq(7L), any(GitLabGroupBadgesUpdatePayload.class)))
                .thenReturn(namedBadge(7L, "renamed"));

        final GroupBadge result = sut(badge(7L)).update().name("renamed").send();

        final GitLabGroupBadgesUpdatePayload payload = sentUpdate();
        assertSoftly(softly -> {
            softly.assertThat(payload.name()).isEqualTo("renamed");
            softly.assertThat(payload.linkUrl()).isNull();
            softly.assertThat(payload.imageUrl()).isNull();
            softly.assertThat(result.name()).contains("renamed");
        });
    }

    @Test
    void send_shouldSendLinkAndImage_whenBothAreSet() throws IOException {
        when(gitLab.groupBadges().update(eq(ID), eq(7L), any(GitLabGroupBadgesUpdatePayload.class)))
                .thenReturn(badge(7L));

        sut(badge(7L))
                .update()
                .linkUrl("https://new.test/l")
                .imageUrl("https://new.test/i.svg")
                .send();

        final GitLabGroupBadgesUpdatePayload payload = sentUpdate();
        assertSoftly(softly -> {
            softly.assertThat(payload.linkUrl()).isEqualTo("https://new.test/l");
            softly.assertThat(payload.imageUrl()).isEqualTo("https://new.test/i.svg");
            softly.assertThat(payload.name()).isNull();
        });
    }

    @Test
    void send_shouldThrowIllegalStateException_whenNothingSet() {
        final GroupBadgeUpdate update = sut(badge(7L)).update();

        final Throwable thrown = catchThrowable(update::send);

        assertThat(thrown).isInstanceOf(IllegalStateException.class);
        verifyNoInteractions(gitLab);
    }

    @Test
    void setters_shouldThrowIllegalArgumentException_whenValueIsBlank() {
        final GroupBadgeUpdate update = sut(badge(7L)).update();

        final Throwable blankLink = catchThrowable(() -> update.linkUrl(" "));
        final Throwable blankImage = catchThrowable(() -> update.imageUrl(" "));
        final Throwable blankName = catchThrowable(() -> update.name(" "));

        assertSoftly(softly -> {
            softly.assertThat(blankLink).isInstanceOf(IllegalArgumentException.class);
            softly.assertThat(blankImage).isInstanceOf(IllegalArgumentException.class);
            softly.assertThat(blankName).isInstanceOf(IllegalArgumentException.class);
        });
    }

    @Test
    void setters_shouldThrowNullPointerException_whenValueIsNull() {
        final GroupBadgeUpdate update = sut(badge(7L)).update();

        final Throwable thrown = catchThrowable(() -> update.name(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }
}
