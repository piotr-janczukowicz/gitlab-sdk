package io.github.piotr_janczukowicz.gitlab.sdk.members;

import static io.github.piotr_janczukowicz.gitlab.sdk.members.MembersFixtures.member;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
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
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabAccessLevel;
import io.github.piotr_janczukowicz.gitlab.api.members.GitLabGroupMembersUpdatePayload;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.json.OptionalNull;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@UnitTest
class GroupMemberUpdateTest {

    private static final String GROUP_ID = "my-group";
    private static final Instant START_OF_DAY = Instant.parse("2027-03-01T00:00:00Z");
    private static final LocalDate DATE = LocalDate.of(2027, 3, 1);

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);
    private final GitLabSdk sdk = GitLabSdk.of(gitLab);
    private final GroupMember groupMember =
            new GroupMember(sdk.group(GROUP_ID), member(5L, "ann", GitLabAccessLevel.DEVELOPER));

    @Test
    void send_shouldThrowIllegalStateException_whenNothingSet() {
        final GroupMemberUpdate update = groupMember.update();

        final Throwable thrown = catchThrowable(update::send);

        assertThat(thrown).isInstanceOf(IllegalStateException.class);
        verifyNoInteractions(gitLab);
    }

    @Test
    void send_shouldSendOnlySetFields_whenGroupMemberLevelAndExpiryAreSet() throws IOException {
        when(gitLab.members().group().update(eq(GROUP_ID), eq(5L), any(GitLabGroupMembersUpdatePayload.class)))
                .thenReturn(member(5L, "ann", GitLabAccessLevel.REPORTER));

        final GroupMember result = groupMember
                .update()
                .accessLevel(GitLabAccessLevel.REPORTER)
                .expiresAt(LocalDate.of(2027, 3, 1))
                .send();

        final ArgumentCaptor<GitLabGroupMembersUpdatePayload> payload =
                ArgumentCaptor.forClass(GitLabGroupMembersUpdatePayload.class);
        verify(gitLab.members().group()).update(eq(GROUP_ID), eq(5L), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().accessLevel()).isEqualTo(GitLabAccessLevel.REPORTER);
            softly.assertThat(payload.getValue().expiresAt()).isEqualTo(OptionalNull.of(START_OF_DAY));
            softly.assertThat(payload.getValue().memberRoleId()).isNull();
            softly.assertThat(result.accessLevel()).isEqualTo(GitLabAccessLevel.REPORTER);
        });
        verify(gitLab.members().group(), never()).get(any(String.class), any(Long.class));
    }

    private GitLabGroupMembersUpdatePayload sendGroup(final java.util.function.UnaryOperator<GroupMemberUpdate> change)
            throws IOException {
        when(gitLab.members().group().update(eq(GROUP_ID), eq(5L), any(GitLabGroupMembersUpdatePayload.class)))
                .thenReturn(member(5L, "ann", GitLabAccessLevel.DEVELOPER));
        change.apply(groupMember.update()).send();
        final ArgumentCaptor<GitLabGroupMembersUpdatePayload> payload =
                ArgumentCaptor.forClass(GitLabGroupMembersUpdatePayload.class);
        verify(gitLab.members().group()).update(eq(GROUP_ID), eq(5L), payload.capture());
        return payload.getValue();
    }

    @Test
    void clearExpiresAt_shouldSendJsonNull_whenCalled() throws IOException {
        final GitLabGroupMembersUpdatePayload payload = sendGroup(GroupMemberUpdate::clearExpiresAt);

        assertThat(payload.expiresAt()).isEqualTo(OptionalNull.ofNull());
    }

    @Test
    void expiresAt_shouldSendValue_whenDateIsSet() throws IOException {
        final GitLabGroupMembersUpdatePayload group = sendGroup(u -> u.expiresAt(DATE));

        assertThat(group.expiresAt()).isEqualTo(OptionalNull.of(START_OF_DAY));
    }

    @Test
    void send_shouldNotSendExpiry_whenOnlyAccessLevelIsSet() throws IOException {
        final GitLabGroupMembersUpdatePayload payload = sendGroup(u -> u.accessLevel(GitLabAccessLevel.REPORTER));

        assertThat(payload.expiresAt()).isNull();
    }

    @Test
    void accessLevel_shouldThrowNullPointerException_whenLevelIsNull() {
        final GroupMemberUpdate update = groupMember.update();

        final Throwable thrown = catchThrowable(() -> update.accessLevel(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class).hasMessageContaining("level");
    }

    @Test
    void send_shouldKeepTheCurrentLevel_whenOnlyTheExpiryIsSet() throws IOException {
        final GitLabGroupMembersUpdatePayload payload = sendGroup(u -> u.expiresAt(DATE));

        assertThat(payload.accessLevel()).isEqualTo(GitLabAccessLevel.DEVELOPER);
    }

    @Test
    void clearExpiresAt_shouldMarkTheUpdate_whenItIsTheOnlyCall() throws IOException {
        final GitLabGroupMembersUpdatePayload payload = sendGroup(GroupMemberUpdate::clearExpiresAt);

        assertThat(payload.accessLevel()).isEqualTo(GitLabAccessLevel.DEVELOPER);
    }

    @Test
    void expiresAt_shouldWin_whenCalledAfterClearExpiresAt() throws IOException {
        final GitLabGroupMembersUpdatePayload payload =
                sendGroup(u -> u.clearExpiresAt().expiresAt(DATE));

        assertThat(payload.expiresAt()).isEqualTo(OptionalNull.of(START_OF_DAY));
    }

    @Test
    void clearExpiresAt_shouldWin_whenCalledAfterExpiresAt() throws IOException {
        final GitLabGroupMembersUpdatePayload payload =
                sendGroup(u -> u.expiresAt(DATE).clearExpiresAt());

        assertThat(payload.expiresAt()).isEqualTo(OptionalNull.ofNull());
    }
}
