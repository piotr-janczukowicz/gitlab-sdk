package io.github.piotr_janczukowicz.gitlab.sdk.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCommit;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCommitBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabGroup;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabGroupBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMilestone;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMilestoneBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMilestoneState;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMilestoneWithStats;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMilestoneWithStatsBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabProjectIdentityBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabUserBasic;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabUserBasicBuilder;
import io.github.piotr_janczukowicz.gitlab.api.runners.GitLabCiJobBasicWithProject;
import io.github.piotr_janczukowicz.gitlab.api.runners.GitLabCiJobBasicWithProjectBuilder;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.gitlab.sdk.Group;
import io.github.piotr_janczukowicz.gitlab.sdk.Project;
import io.github.piotr_janczukowicz.gitlab.sdk.User;
import io.github.piotr_janczukowicz.gitlab.sdk.ci.Job;
import io.github.piotr_janczukowicz.gitlab.sdk.code.Commit;
import io.github.piotr_janczukowicz.gitlab.sdk.issues.Label;
import io.github.piotr_janczukowicz.gitlab.sdk.milestones.AnyMilestone;
import io.github.piotr_janczukowicz.gitlab.sdk.milestones.GroupMilestone;
import io.github.piotr_janczukowicz.gitlab.sdk.milestones.Milestone;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.lang.reflect.Constructor;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

@UnitTest
class HandlesTest {

    private final GitLab gitlab = mock(GitLab.class);
    private final GitLabSdk sdk = GitLabSdk.of(gitlab);

    private static GitLabUserBasic summary(final Long id, final String username) {
        return GitLabUserBasicBuilder.builder().id(id).username(username).build();
    }

    @Test
    void constructor_shouldThrowUnsupportedOperationException_whenCalled() throws ReflectiveOperationException {
        final Constructor<Handles> constructor = Handles.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        final Throwable thrown = catchThrowable(constructor::newInstance);

        assertThat(thrown).hasCauseInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void user_shouldReturnHandleWithIdAndUsername_whenSummaryHasBoth() {
        final GitLabUserBasic listed = summary(5L, "tanuki");

        final Optional<User> user = Handles.user(sdk, listed);

        assertSoftly(softly -> {
            softly.assertThat(user.map(User::id)).contains(5L);
            softly.assertThat(user.map(User::username)).contains("tanuki");
        });
        verifyNoInteractions(gitlab);
    }

    @Test
    void user_shouldBeEmpty_whenSummaryIsNull() {
        final Optional<User> user = Handles.user(sdk, null);

        assertThat(user).isEmpty();
    }

    @Test
    void user_shouldBeEmpty_whenSummaryHasNoId() {
        final GitLabUserBasic listed = summary(null, "tanuki");

        final Optional<User> user = Handles.user(sdk, listed);

        assertThat(user).isEmpty();
    }

    @Test
    void user_shouldBeEmpty_whenSummaryHasNoUsername() {
        final GitLabUserBasic listed = summary(5L, null);

        final Optional<User> user = Handles.user(sdk, listed);

        assertThat(user).isEmpty();
    }

    @Test
    void user_shouldBeEmpty_whenSummaryHasBlankUsername() {
        final GitLabUserBasic listed = summary(5L, " ");

        final Optional<User> user = Handles.user(sdk, listed);

        assertThat(user).isEmpty();
    }

    @Test
    void users_shouldLeaveOutIncompleteSummaries_whenListGiven() {
        final List<GitLabUserBasic> listed = Arrays.asList(summary(5L, "tanuki"), null, summary(null, "ghost"));

        final List<User> users = Handles.users(sdk, listed);

        assertThat(users).extracting(User::username).containsExactly("tanuki");
    }

    @Test
    void users_shouldBeEmpty_whenListIsNull() {
        final List<User> users = Handles.users(sdk, (List<GitLabUserBasic>) null);

        assertThat(users).isEmpty();
    }

    @Test
    void users_shouldLeaveOutIncompleteSummaries_whenStreamGiven() {
        final Stream<GitLabUserBasic> listed = Stream.of(summary(5L, "tanuki"), summary(6L, null));

        final List<User> users = Handles.users(sdk, listed).toList();

        assertThat(users).extracting(User::id).containsExactly(5L);
    }

    @Test
    void group_shouldReturnHandleWithId_whenIdIsGiven() {
        final Optional<Group> group = Handles.group(sdk, 9L);

        assertThat(group.map(Group::id)).contains("9");
        verifyNoInteractions(gitlab);
    }

    @Test
    void group_shouldBeEmpty_whenIdIsNull() {
        final Optional<Group> group = Handles.group(sdk, null);

        assertThat(group).isEmpty();
    }

    @Test
    void groups_shouldLeaveOutSummariesWithoutId_whenListGiven() {
        final List<GitLabGroup> listed = Arrays.asList(
                GitLabGroupBuilder.builder().id(9L).build(),
                null,
                GitLabGroupBuilder.builder().build());

        final List<Group> groups = Handles.groups(sdk, listed);

        assertThat(groups).extracting(Group::id).containsExactly("9");
    }

    @Test
    void milestone_shouldReturnMilestoneOfTheProject_whenRecordNamesAProject() {
        final Project project = sdk.project("my-group/demo");
        final GitLabMilestone record = GitLabMilestoneBuilder.builder()
                .id(3L)
                .iid(1L)
                .projectId(42L)
                .title("v1")
                .build();

        final Optional<AnyMilestone> milestone = Handles.milestone(project, record);

        assertThat(milestone)
                .hasValueSatisfying(found -> assertThat(found)
                        .isInstanceOfSatisfying(
                                Milestone.class,
                                loaded -> assertThat(loaded.project()).isSameAs(project)));
    }

    @Test
    void milestone_shouldReturnGroupMilestoneOfAGroupHandle_whenRecordNamesAGroup() {
        final GitLabMilestone record = GitLabMilestoneBuilder.builder()
                .id(3L)
                .iid(1L)
                .groupId(4L)
                .title("v1")
                .build();

        final Optional<AnyMilestone> milestone = Handles.milestone(sdk.project("1"), record);

        assertThat(milestone)
                .hasValueSatisfying(found -> assertThat(found)
                        .isInstanceOfSatisfying(
                                GroupMilestone.class,
                                loaded -> assertThat(loaded.group().id()).isEqualTo("4")));
        verifyNoInteractions(gitlab);
    }

    @Test
    void milestone_shouldBeEmpty_whenRecordIsNull() {
        final Optional<AnyMilestone> milestone = Handles.milestone(sdk.project("1"), null);

        assertThat(milestone).isEmpty();
    }

    @Test
    void milestone_shouldBeEmpty_whenRecordNamesNeitherProjectNorGroup() {
        final GitLabMilestone record = GitLabMilestoneBuilder.builder().id(3L).build();

        final Optional<AnyMilestone> milestone = Handles.milestone(sdk.project("1"), record);

        assertThat(milestone).isEmpty();
    }

    @Test
    void milestones_shouldCopyEveryMilestoneField_whenReleaseNamesMilestones() {
        final GitLabMilestoneWithStats listed = GitLabMilestoneWithStatsBuilder.builder()
                .id(3L)
                .iid(1L)
                .projectId(42L)
                .title("v1")
                .description("first")
                .state(GitLabMilestoneState.ACTIVE)
                .createdAt(Instant.parse("2026-01-02T03:04:05Z"))
                .updatedAt(Instant.parse("2026-01-03T03:04:05Z"))
                .dueDate(LocalDate.parse("2026-02-01"))
                .startDate(LocalDate.parse("2026-01-01"))
                .expired(true)
                .webUrl("https://gitlab.example/m/1")
                .build();

        final List<AnyMilestone> milestones = Handles.milestones(sdk.project("1"), Arrays.asList(listed, null));

        assertThat(milestones)
                .singleElement()
                .extracting(AnyMilestone::response)
                .isEqualTo(GitLabMilestoneBuilder.builder()
                        .id(3L)
                        .iid(1L)
                        .projectId(42L)
                        .title("v1")
                        .description("first")
                        .state(GitLabMilestoneState.ACTIVE)
                        .createdAt(Instant.parse("2026-01-02T03:04:05Z"))
                        .updatedAt(Instant.parse("2026-01-03T03:04:05Z"))
                        .dueDate(LocalDate.parse("2026-02-01"))
                        .startDate(LocalDate.parse("2026-01-01"))
                        .expired(true)
                        .webUrl("https://gitlab.example/m/1")
                        .build());
    }

    @Test
    void milestones_shouldBeEmpty_whenListIsNull() {
        final List<AnyMilestone> milestones = Handles.milestones(sdk.project("1"), null);

        assertThat(milestones).isEmpty();
    }

    @Test
    void commit_shouldReturnHandleOfTheProject_whenSummaryHasSha() {
        final Project project = sdk.project("1");
        final GitLabCommit summary = GitLabCommitBuilder.builder().id("c1").build();

        final Optional<Commit> commit = Handles.commit(project, summary);

        assertThat(commit)
                .hasValueSatisfying(found -> assertSoftly(softly -> {
                    softly.assertThat(found.sha()).isEqualTo("c1");
                    softly.assertThat(found.project()).isSameAs(project);
                }));
        verifyNoInteractions(gitlab);
    }

    @Test
    void commit_shouldBeEmpty_whenSummaryIsNull() {
        final Optional<Commit> commit = Handles.commit(sdk.project("1"), null);

        assertThat(commit).isEmpty();
    }

    @Test
    void commit_shouldBeEmpty_whenSummaryHasNoSha() {
        final GitLabCommit summary = GitLabCommitBuilder.builder().title("Fix").build();

        final Optional<Commit> commit = Handles.commit(sdk.project("1"), summary);

        assertThat(commit).isEmpty();
    }

    @Test
    void commit_shouldBeEmpty_whenSummaryHasBlankSha() {
        final GitLabCommit summary = GitLabCommitBuilder.builder().id(" ").build();

        final Optional<Commit> commit = Handles.commit(sdk.project("1"), summary);

        assertThat(commit).isEmpty();
    }

    @Test
    void commits_shouldLeaveOutSummariesWithoutSha_whenListGiven() {
        final List<GitLabCommit> listed = Arrays.asList(
                GitLabCommitBuilder.builder().id("c1").build(),
                null,
                GitLabCommitBuilder.builder().build());

        final List<Commit> commits = Handles.commits(sdk.project("1"), listed);

        assertThat(commits).extracting(Commit::sha).containsExactly("c1");
    }

    @Test
    void commits_shouldBeEmpty_whenListIsNull() {
        final List<Commit> commits = Handles.commits(sdk.project("1"), null);

        assertThat(commits).isEmpty();
    }

    @Test
    void labels_shouldReturnHandlesInOrder_whenNamesGiven() {
        final Project project = sdk.project("1");

        final List<Label> labels = Handles.labels(project, Arrays.asList("bug", null, " ", "scope::x"));

        assertSoftly(softly -> {
            softly.assertThat(labels).extracting(Label::name).containsExactly("bug", "scope::x");
            softly.assertThat(labels).extracting(Label::project).containsOnly(project);
        });
        verifyNoInteractions(gitlab);
    }

    @Test
    void labels_shouldBeEmpty_whenNamesAreNull() {
        final List<Label> labels = Handles.labels(sdk.project("1"), null);

        assertThat(labels).isEmpty();
    }

    @Test
    void job_shouldReturnHandleInTheNamedProject_whenSummaryHasIdAndProject() {
        final GitLabCiJobBasicWithProject summary = GitLabCiJobBasicWithProjectBuilder.builder()
                .id(4L)
                .project(GitLabProjectIdentityBuilder.builder().id(3L).build())
                .build();

        final Optional<Job> job = Handles.job(sdk, summary);

        assertThat(job)
                .hasValueSatisfying(found -> assertSoftly(softly -> {
                    softly.assertThat(found.id()).isEqualTo(4L);
                    softly.assertThat(found.project().id()).isEqualTo("3");
                }));
        verifyNoInteractions(gitlab);
    }

    @Test
    void job_shouldBeEmpty_whenSummaryIsNull() {
        final Optional<Job> job = Handles.job(sdk, null);

        assertThat(job).isEmpty();
    }

    @Test
    void job_shouldBeEmpty_whenSummaryHasNoId() {
        final GitLabCiJobBasicWithProject summary = GitLabCiJobBasicWithProjectBuilder.builder()
                .project(GitLabProjectIdentityBuilder.builder().id(3L).build())
                .build();

        final Optional<Job> job = Handles.job(sdk, summary);

        assertThat(job).isEmpty();
    }

    @Test
    void job_shouldBeEmpty_whenSummaryHasNoProject() {
        final GitLabCiJobBasicWithProject summary =
                GitLabCiJobBasicWithProjectBuilder.builder().id(4L).build();

        final Optional<Job> job = Handles.job(sdk, summary);

        assertThat(job).isEmpty();
    }

    @Test
    void job_shouldBeEmpty_whenSummaryProjectHasNoId() {
        final GitLabCiJobBasicWithProject summary = GitLabCiJobBasicWithProjectBuilder.builder()
                .id(4L)
                .project(GitLabProjectIdentityBuilder.builder().build())
                .build();

        final Optional<Job> job = Handles.job(sdk, summary);

        assertThat(job).isEmpty();
    }

    @Test
    void groups_shouldBeEmpty_whenListIsNull() {
        final List<Group> groups = Handles.groups(sdk, null);

        assertThat(groups).isEmpty();
    }
}
