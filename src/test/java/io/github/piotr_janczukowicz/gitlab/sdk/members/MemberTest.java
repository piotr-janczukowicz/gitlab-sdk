package io.github.piotr_janczukowicz.gitlab.sdk.members;

import static io.github.piotr_janczukowicz.gitlab.sdk.members.MembersFixtures.member;
import static io.github.piotr_janczukowicz.gitlab.sdk.members.MembersFixtures.memberExpiring;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabAccessLevel;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMember;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

@UnitTest
class MemberTest {

    private static final String ID = "my-group/demo";

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);

    private Member sut(final GitLabMember response) {
        return new Member(GitLabSdk.of(gitLab).project(ID), response);
    }

    @Test
    void accessors_shouldReadResponse_whenLevelIsKnown() {
        final Member sut = sut(member(5L, "ann", GitLabAccessLevel.MAINTAINER));

        assertSoftly(softly -> {
            softly.assertThat(sut.userId()).isEqualTo(5L);
            softly.assertThat(sut.username()).isEqualTo("ann");
            softly.assertThat(sut.accessLevel()).isEqualTo(GitLabAccessLevel.MAINTAINER);
            softly.assertThat(sut.project().id()).isEqualTo(ID);
        });
    }

    @Test
    void expiresAt_shouldBeEmpty_whenAbsent() {
        assertThat(sut(member(5L, "ann", GitLabAccessLevel.DEVELOPER)).expiresAt())
                .isEmpty();
    }

    @Test
    void expiresAt_shouldParseDate_whenPresent() {
        assertThat(sut(memberExpiring(5L, "ann", LocalDate.of(2027, 3, 1))).expiresAt())
                .contains(LocalDate.of(2027, 3, 1));
    }

    @Test
    void remove_shouldCallDelete_whenCalled() throws IOException {
        sut(member(5L, "ann", GitLabAccessLevel.DEVELOPER)).remove();

        verify(gitLab.members().project()).delete(ID, 5L);
    }

    @Test
    void refresh_shouldReturnLoadedMember_whenPresent() throws IOException {
        when(gitLab.members().project().get(ID, 5L))
                .thenReturn(Optional.of(member(5L, "ann", GitLabAccessLevel.OWNER)));

        final Member refreshed =
                sut(member(5L, "ann", GitLabAccessLevel.DEVELOPER)).refresh();

        assertThat(refreshed.accessLevel()).isEqualTo(GitLabAccessLevel.OWNER);
    }

    @Test
    void refresh_shouldThrowIllegalStateException_whenGone() throws IOException {
        when(gitLab.members().project().get(ID, 5L)).thenReturn(Optional.empty());
        final Member sut = sut(member(5L, "ann", GitLabAccessLevel.DEVELOPER));

        final Throwable thrown = catchThrowable(sut::refresh);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("5");
    }

    @Test
    void refresh_shouldUseGetAll_whenMemberCameFromAllMembers() throws IOException {
        when(gitLab.members().project().listAll(ID).stream())
                .thenReturn(Stream.of(member(5L, "ann", GitLabAccessLevel.DEVELOPER)));
        when(gitLab.members().project().getAll(ID, 5L))
                .thenReturn(Optional.of(member(5L, "ann", GitLabAccessLevel.OWNER)));
        final Member sut =
                GitLabSdk.of(gitLab).project(ID).allMembers().findFirst().orElseThrow();

        final Member refreshed = sut.refresh();

        assertThat(refreshed.accessLevel()).isEqualTo(GitLabAccessLevel.OWNER);
        verify(gitLab.members().project(), never()).get(any(String.class), any(Long.class));
    }

    @Test
    void refresh_shouldKeepUsingGetAll_whenRefreshedMemberCameFromAllMembers() throws IOException {
        when(gitLab.members().project().listAll(ID).stream())
                .thenReturn(Stream.of(member(5L, "ann", GitLabAccessLevel.DEVELOPER)));
        when(gitLab.members().project().getAll(ID, 5L))
                .thenReturn(Optional.of(member(5L, "ann", GitLabAccessLevel.OWNER)));
        final Member sut =
                GitLabSdk.of(gitLab).project(ID).allMembers().findFirst().orElseThrow();

        sut.refresh().refresh();

        verify(gitLab.members().project(), times(2)).getAll(ID, 5L);
        verify(gitLab.members().project(), never()).get(any(String.class), any(Long.class));
    }

    @Test
    void refresh_shouldUseGet_whenMemberIsDirect() throws IOException {
        when(gitLab.members().project().get(ID, 5L))
                .thenReturn(Optional.of(member(5L, "ann", GitLabAccessLevel.OWNER)));

        sut(member(5L, "ann", GitLabAccessLevel.DEVELOPER)).refresh();

        verify(gitLab.members().project()).get(ID, 5L);
        verify(gitLab.members().project(), never()).getAll(any(String.class), any(Long.class));
    }

    @Test
    void refresh_shouldThrowIllegalStateException_whenInheritedMemberIsGone() throws IOException {
        when(gitLab.members().project().listAll(ID).stream())
                .thenReturn(Stream.of(member(5L, "ann", GitLabAccessLevel.DEVELOPER)));
        when(gitLab.members().project().getAll(ID, 5L)).thenReturn(Optional.empty());
        final Member sut =
                GitLabSdk.of(gitLab).project(ID).allMembers().findFirst().orElseThrow();

        final Throwable thrown = catchThrowable(sut::refresh);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("5");
    }

    @Test
    void response_shouldReturnRecord_whenCalled() {
        final GitLabMember record = member(5L, "ann", GitLabAccessLevel.DEVELOPER);

        assertThat(sut(record).response()).isSameAs(record);
    }
}
