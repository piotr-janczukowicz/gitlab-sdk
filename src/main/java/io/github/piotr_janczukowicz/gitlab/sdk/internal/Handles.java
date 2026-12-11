package io.github.piotr_janczukowicz.gitlab.sdk.internal;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCommit;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabGroup;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMilestone;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMilestoneBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMilestoneWithStats;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabProjectIdentity;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabUserBasic;
import io.github.piotr_janczukowicz.gitlab.api.runners.GitLabCiJobBasicWithProject;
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
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

/**
 * Turns the user, group, commit, job and milestone records, and the label names, that GitLab embeds in its responses
 * into objects of the SDK. No request is made. A summary becomes a handle that holds the identity fields its class
 * reads and loads the rest when asked; a milestone carries all its fields and becomes a loaded milestone. A record that
 * lacks what the object needs is left out.
 */
public final class Handles {

    private Handles() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Returns a handle of the user a summary names.
     *
     * @param sdk the SDK the handle calls through
     * @param summary the summary, or {@code null} when GitLab sent none
     * @return the handle, or empty when the summary is {@code null} or has no id or no username
     */
    public static Optional<User> user(final GitLabSdk sdk, final @Nullable GitLabUserBasic summary) {
        if (summary == null
                || summary.id() == null
                || summary.username() == null
                || summary.username().isBlank()) {
            return Optional.empty();
        }
        return Optional.of(Internals.userHandle(sdk, summary.id(), summary.username()));
    }

    /**
     * Returns handles of the users a list of summaries names, in order.
     *
     * @param sdk the SDK the handles call through
     * @param summaries the summaries, or {@code null} when GitLab sent none
     * @return an unmodifiable list without the summaries {@link #user(GitLabSdk, GitLabUserBasic)} leaves out
     */
    public static List<User> users(final GitLabSdk sdk, final @Nullable List<GitLabUserBasic> summaries) {
        return summaries == null ? List.of() : users(sdk, summaries.stream()).toList();
    }

    /**
     * Returns handles of the users a stream of summaries names, in order. The stream is lazy.
     *
     * @param sdk the SDK the handles call through
     * @param summaries the summaries
     * @return the handles, without the summaries {@link #user(GitLabSdk, GitLabUserBasic)} leaves out
     */
    public static Stream<User> users(final GitLabSdk sdk, final Stream<GitLabUserBasic> summaries) {
        return summaries.flatMap(summary -> user(sdk, summary).stream());
    }

    /**
     * Returns a handle of the group with a numeric id.
     *
     * @param sdk the SDK the handle calls through
     * @param id the id, or {@code null} when GitLab sent none
     * @return the handle, or empty when {@code id} is {@code null}
     */
    public static Optional<Group> group(final GitLabSdk sdk, final @Nullable Long id) {
        return Optional.ofNullable(id).map(present -> sdk.group(String.valueOf(present)));
    }

    /**
     * Returns handles of the groups a list of summaries names, in order.
     *
     * @param sdk the SDK the handles call through
     * @param summaries the summaries, or {@code null} when GitLab sent none
     * @return an unmodifiable list without the summaries that are {@code null} or have no id
     */
    public static List<Group> groups(final GitLabSdk sdk, final @Nullable List<GitLabGroup> summaries) {
        return summaries == null
                ? List.of()
                : summaries.stream()
                        .filter(Objects::nonNull)
                        .flatMap(summary -> group(sdk, summary.id()).stream())
                        .toList();
    }

    /**
     * Returns a handle of the commit a summary names, in {@code project}.
     *
     * @param project the project the commit belongs to
     * @param summary the summary, or {@code null} when GitLab sent none
     * @return the handle, or empty when the summary is {@code null} or has no SHA
     */
    public static Optional<Commit> commit(final Project project, final @Nullable GitLabCommit summary) {
        if (summary == null || summary.id() == null || summary.id().isBlank()) {
            return Optional.empty();
        }
        return Optional.of(Internals.commitHandle(project, summary));
    }

    /**
     * Returns handles of the commits a list of summaries names, in order, in {@code project}.
     *
     * @param project the project the commits belong to
     * @param summaries the summaries, or {@code null} when GitLab sent none
     * @return an unmodifiable list without the summaries {@link #commit(Project, GitLabCommit)} leaves out
     */
    public static List<Commit> commits(final Project project, final @Nullable List<GitLabCommit> summaries) {
        return summaries == null
                ? List.of()
                : summaries.stream()
                        .flatMap(summary -> commit(project, summary).stream())
                        .toList();
    }

    /**
     * Returns handles of the labels a list of names gives, in order, in {@code project}.
     *
     * @param project the project the labels are looked up in
     * @param names the label names, or {@code null} when GitLab sent none
     * @return an unmodifiable list without the names that are {@code null} or blank
     */
    public static List<Label> labels(final Project project, final @Nullable List<String> names) {
        return names == null
                ? List.of()
                : names.stream()
                        .filter(name -> name != null && !name.isBlank())
                        .map(name -> Internals.labelHandle(project, name))
                        .toList();
    }

    /**
     * Returns a handle of the job a summary names, in a handle of the project the summary names.
     *
     * @param sdk the SDK the handles call through
     * @param summary the summary, or {@code null} when GitLab sent none
     * @return the handle, or empty when the summary is {@code null}, has no id or names no project id
     */
    public static Optional<Job> job(final GitLabSdk sdk, final @Nullable GitLabCiJobBasicWithProject summary) {
        if (summary == null || summary.id() == null) {
            return Optional.empty();
        }
        final GitLabProjectIdentity project = summary.project();
        if (project == null || project.id() == null) {
            return Optional.empty();
        }
        return Optional.of(Internals.jobHandle(sdk.project(String.valueOf(project.id())), summary));
    }

    /**
     * Returns the milestone a response names: a {@link Milestone} of {@code project} when the record names a project, a
     * {@link GroupMilestone} of a handle of the named group when it names a group. A project milestone named in a
     * response of a project belongs to that project.
     *
     * @param project the project whose response names the milestone
     * @param milestone the milestone, or {@code null} when GitLab sent none
     * @return the milestone, or empty when the record is {@code null} or names neither a project nor a group
     */
    public static Optional<AnyMilestone> milestone(final Project project, final @Nullable GitLabMilestone milestone) {
        if (milestone == null) {
            return Optional.empty();
        }
        if (milestone.projectId() != null) {
            return Optional.of(new Milestone(project, milestone));
        }
        return group(Internals.sdk(project), milestone.groupId()).map(group -> new GroupMilestone(group, milestone));
    }

    /**
     * Returns the milestones a release names, as {@link #milestone(Project, GitLabMilestone)} does for one. The release
     * record carries every field of a milestone plus issue counts; the counts stay in the release's response.
     *
     * @param project the project of the release
     * @param milestones the milestones, or {@code null} when GitLab sent none
     * @return an unmodifiable list without the records that are {@code null} or name neither a project nor a group
     */
    public static List<AnyMilestone> milestones(
            final Project project, final @Nullable List<GitLabMilestoneWithStats> milestones) {
        return milestones == null
                ? List.of()
                : milestones.stream()
                        .filter(Objects::nonNull)
                        .flatMap(listed -> milestone(project, copy(listed)).stream())
                        .toList();
    }

    private static GitLabMilestone copy(final GitLabMilestoneWithStats listed) {
        return GitLabMilestoneBuilder.builder()
                .id(listed.id())
                .iid(listed.iid())
                .projectId(listed.projectId())
                .groupId(listed.groupId())
                .title(listed.title())
                .description(listed.description())
                .state(listed.state())
                .createdAt(listed.createdAt())
                .updatedAt(listed.updatedAt())
                .dueDate(listed.dueDate())
                .startDate(listed.startDate())
                .expired(listed.expired())
                .webUrl(listed.webUrl())
                .build();
    }
}
