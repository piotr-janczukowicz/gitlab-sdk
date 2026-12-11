package io.github.piotr_janczukowicz.gitlab.sdk.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.mock;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabAccessLevel;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCommit;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCommitBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMember;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMemberBuilder;
import io.github.piotr_janczukowicz.gitlab.api.runners.GitLabCiJobBasicWithProject;
import io.github.piotr_janczukowicz.gitlab.api.runners.GitLabCiJobBasicWithProjectBuilder;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.gitlab.sdk.Group;
import io.github.piotr_janczukowicz.gitlab.sdk.Project;
import io.github.piotr_janczukowicz.gitlab.sdk.code.CommitDraft;
import io.github.piotr_janczukowicz.gitlab.sdk.members.GroupMember;
import io.github.piotr_janczukowicz.gitlab.sdk.members.Member;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.lang.reflect.Constructor;
import org.junit.jupiter.api.Test;

@UnitTest
class InternalsTest {

    private static final GitLabMember MEMBER = GitLabMemberBuilder.builder()
            .id(7L)
            .username("ann")
            .accessLevel(GitLabAccessLevel.DEVELOPER)
            .build();

    @Test
    void gitlab_shouldReturnTheClientOfTheSdk_whenTheSdkIsCreated() {
        final GitLab gitlab = mock(GitLab.class);
        final GitLabSdk sdk = GitLabSdk.of(gitlab);

        final GitLab result = Internals.gitlab(sdk);

        assertThat(result).isSameAs(gitlab);
    }

    @Test
    void registerSdkAccess_shouldKeepTheFirstAccess_whenAnotherOneIsRegisteredLater() {
        final GitLab gitlab = mock(GitLab.class);
        final GitLab other = mock(GitLab.class);
        final GitLabSdk sdk = GitLabSdk.of(gitlab);

        Internals.registerSdkAccess(ignored -> other);

        assertThat(Internals.gitlab(sdk)).isSameAs(gitlab);
    }

    @Test
    void sdk_shouldReturnTheSdkOfTheProject_whenProjectIsGiven() {
        final GitLab gitlab = mock(GitLab.class);
        final GitLabSdk sdk = GitLabSdk.of(gitlab);
        final Project project = sdk.project("my-group/my-project");

        assertSoftly(softly -> {
            softly.assertThat(Internals.sdk(project)).isSameAs(sdk);
            softly.assertThat(Internals.gitlab(project)).isSameAs(gitlab);
        });
    }

    @Test
    void registerProjectAccess_shouldKeepTheFirstAccess_whenAnotherOneIsRegisteredLater() {
        final GitLabSdk sdk = GitLabSdk.of(mock(GitLab.class));
        final GitLabSdk other = GitLabSdk.of(mock(GitLab.class));
        final Project project = sdk.project("my-group/my-project");

        Internals.registerProjectAccess(ignored -> other);

        assertThat(Internals.sdk(project)).isSameAs(sdk);
    }

    @Test
    void sdk_shouldReturnTheSdkOfTheGroup_whenGroupIsGiven() {
        final GitLab gitlab = mock(GitLab.class);
        final GitLabSdk sdk = GitLabSdk.of(gitlab);
        final Group group = sdk.group("my-group");

        assertSoftly(softly -> {
            softly.assertThat(Internals.sdk(group)).isSameAs(sdk);
            softly.assertThat(Internals.gitlab(group)).isSameAs(gitlab);
        });
    }

    @Test
    void registerGroupAccess_shouldKeepTheFirstAccess_whenAnotherOneIsRegisteredLater() {
        final GitLabSdk sdk = GitLabSdk.of(mock(GitLab.class));
        final GitLabSdk other = GitLabSdk.of(mock(GitLab.class));
        final Group group = sdk.group("my-group");

        Internals.registerGroupAccess(ignored -> other);

        assertThat(Internals.sdk(group)).isSameAs(sdk);
    }

    @Test
    void registerInheritedMemberMarker_shouldKeepTheFirstMarker_whenAnotherOneIsRegisteredLater() {
        final Project project = GitLabSdk.of(mock(GitLab.class)).project("my-group/my-project");
        final Member member = new Member(project, MEMBER);
        final Member sentinel = new Member(project, MEMBER);

        Internals.registerInheritedMemberMarker(ignored -> sentinel);
        final Member result = Internals.markInherited(member);

        assertSoftly(softly -> {
            softly.assertThat(result).isNotSameAs(sentinel);
            softly.assertThat(result).isNotSameAs(member);
            softly.assertThat(result.response()).isSameAs(MEMBER);
        });
    }

    @Test
    void registerInheritedGroupMemberMarker_shouldKeepTheFirstMarker_whenAnotherOneIsRegisteredLater() {
        final Group group = GitLabSdk.of(mock(GitLab.class)).group("my-group");
        final GroupMember member = new GroupMember(group, MEMBER);
        final GroupMember sentinel = new GroupMember(group, MEMBER);

        Internals.registerInheritedGroupMemberMarker(ignored -> sentinel);
        final GroupMember result = Internals.markInherited(member);

        assertSoftly(softly -> {
            softly.assertThat(result).isNotSameAs(sentinel);
            softly.assertThat(result).isNotSameAs(member);
            softly.assertThat(result.response()).isSameAs(MEMBER);
        });
    }

    @Test
    void constructor_shouldThrowUnsupportedOperationException_whenCalled() throws ReflectiveOperationException {
        final Constructor<Internals> constructor = Internals.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        final Throwable thrown = catchThrowable(constructor::newInstance);

        assertThat(thrown).hasCauseInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void newCommitDraft_shouldReturnADraft_whenTheArgumentsAreValid() {
        final Project project = GitLabSdk.of(mock(GitLab.class)).project("42");

        final CommitDraft draft = Internals.newCommitDraft(project, "main", "Message");

        assertThat(draft).isNotNull();
    }

    @Test
    void newCommitDraft_shouldThrowIllegalArgumentException_whenTheBranchIsBlank() {
        final Project project = GitLabSdk.of(mock(GitLab.class)).project("42");

        final Throwable thrown = catchThrowable(() -> Internals.newCommitDraft(project, " ", "Message"));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("branch");
    }

    @Test
    void registerCommitDraftFactory_shouldKeepTheFirstFactory_whenAnotherOneIsRegisteredLater() {
        final Project project = GitLabSdk.of(mock(GitLab.class)).project("42");
        Internals.newCommitDraft(project, "main", "Message");

        Internals.registerCommitDraftFactory((owner, branch, message) -> null);

        assertThat(Internals.newCommitDraft(project, "main", "Message")).isNotNull();
    }

    @Test
    void registerUserFactory_shouldKeepTheFirstFactory_whenAnotherOneIsRegisteredLater() {
        final GitLabSdk sdk = GitLabSdk.of(mock(GitLab.class));
        Internals.userHandle(sdk, 5L, "tanuki");

        Internals.registerUserFactory((owner, id, username) -> null);

        assertThat(Internals.userHandle(sdk, 5L, "tanuki")).isNotNull();
    }

    @Test
    void registerCommitFactory_shouldKeepTheFirstFactory_whenAnotherOneIsRegisteredLater() {
        final Project project = GitLabSdk.of(mock(GitLab.class)).project("42");
        final GitLabCommit summary = GitLabCommitBuilder.builder().id("c1").build();
        Internals.commitHandle(project, summary);

        Internals.registerCommitFactory((owner, listed) -> null);

        assertThat(Internals.commitHandle(project, summary)).isNotNull();
    }

    @Test
    void registerJobFactory_shouldKeepTheFirstFactory_whenAnotherOneIsRegisteredLater() {
        final Project project = GitLabSdk.of(mock(GitLab.class)).project("42");
        final GitLabCiJobBasicWithProject summary =
                GitLabCiJobBasicWithProjectBuilder.builder().id(4L).build();
        Internals.jobHandle(project, summary);

        Internals.registerJobFactory((owner, listed) -> null);

        assertThat(Internals.jobHandle(project, summary)).isNotNull();
    }

    @Test
    void registerLabelFactory_shouldKeepTheFirstFactory_whenAnotherOneIsRegisteredLater() {
        final Project project = GitLabSdk.of(mock(GitLab.class)).project("42");
        Internals.labelHandle(project, "bug");

        Internals.registerLabelFactory((owner, name) -> null);

        assertThat(Internals.labelHandle(project, "bug")).isNotNull();
    }

    @Test
    void initialize_shouldThrowIllegalStateException_whenTheClassIsNotAccessible() throws ClassNotFoundException {
        final Class<?> hidden = Class.forName("io.github.piotr_janczukowicz.gitlab.sdk.reactions.ReactionTarget");

        final Throwable thrown = catchThrowable(() -> Internals.initialize(hidden));

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("ReactionTarget");
    }
}
