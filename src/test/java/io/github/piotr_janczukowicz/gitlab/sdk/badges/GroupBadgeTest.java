package io.github.piotr_janczukowicz.gitlab.sdk.badges;

import static io.github.piotr_janczukowicz.gitlab.sdk.badges.BadgesFixtures.IMAGE;
import static io.github.piotr_janczukowicz.gitlab.sdk.badges.BadgesFixtures.LINK;
import static io.github.piotr_janczukowicz.gitlab.sdk.badges.BadgesFixtures.badge;
import static io.github.piotr_janczukowicz.gitlab.sdk.badges.BadgesFixtures.namedBadge;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabBadge;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.util.Optional;
import org.junit.jupiter.api.Test;

@UnitTest
class GroupBadgeTest {

    private static final String ID = "my-group";

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);

    private GroupBadge sut(final GitLabBadge response) {
        return new GroupBadge(GitLabSdk.of(gitLab).group(ID), response);
    }

    @Test
    void accessors_shouldReadResponse_whenAllFieldsPresent() {
        final GroupBadge sut = sut(namedBadge(7L, "pipeline"));

        assertSoftly(softly -> {
            softly.assertThat(sut.id()).isEqualTo(7L);
            softly.assertThat(sut.name()).contains("pipeline");
            softly.assertThat(sut.linkUrl()).isEqualTo(LINK);
            softly.assertThat(sut.imageUrl()).isEqualTo(IMAGE);
            softly.assertThat(sut.renderedLinkUrl()).contains("https://example.test/pipelines/demo");
            softly.assertThat(sut.renderedImageUrl()).contains("https://example.test/rendered.svg");
            softly.assertThat(sut.group().id()).isEqualTo(ID);
        });
    }

    @Test
    void accessors_shouldBeEmpty_whenResponseLeavesOptionalsOut() {
        final GroupBadge sut = sut(badge(7L));

        assertSoftly(softly -> {
            softly.assertThat(sut.name()).isEmpty();
            softly.assertThat(sut.renderedLinkUrl()).isEmpty();
            softly.assertThat(sut.renderedImageUrl()).isEmpty();
        });
    }

    @Test
    void delete_shouldCallCoreDelete_whenCalled() throws IOException {
        sut(badge(7L)).delete();

        verify(gitLab.groupBadges()).delete(ID, 7L);
    }

    @Test
    void refresh_shouldReturnLoadedBadge_whenPresent() throws IOException {
        when(gitLab.groupBadges().get(ID, 7L)).thenReturn(Optional.of(namedBadge(7L, "fresh")));

        final GroupBadge refreshed = sut(badge(7L)).refresh();

        assertThat(refreshed.name()).contains("fresh");
    }

    @Test
    void refresh_shouldThrowIllegalStateException_whenGone() throws IOException {
        when(gitLab.groupBadges().get(ID, 7L)).thenReturn(Optional.empty());
        final GroupBadge sut = sut(badge(7L));

        final Throwable thrown = catchThrowable(sut::refresh);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("7");
    }

    @Test
    void response_shouldReturnRecord_whenCalled() {
        final GitLabBadge record = badge(7L);

        assertThat(sut(record).response()).isSameAs(record);
    }
}
