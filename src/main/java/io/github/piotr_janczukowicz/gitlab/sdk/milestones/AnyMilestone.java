package io.github.piotr_janczukowicz.gitlab.sdk.milestones;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMilestone;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMilestoneState;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

/**
 * A milestone of a project ({@link Milestone}) or of a group ({@link GroupMilestone}), for the places where GitLab
 * names a milestone of either kind, such as the milestone of an issue or the milestones of a release. The shared
 * accessors read the milestone; switch over the two kinds to reach the project or group, the listings and the changes.
 */
public sealed interface AnyMilestone permits Milestone, GroupMilestone {

    /**
     * Returns the id of the milestone, which addresses it in the requests.
     *
     * @return the id
     */
    long id();

    /**
     * Returns the id of the milestone within its project or group.
     *
     * @return the iid
     */
    long iid();

    /**
     * Returns the title.
     *
     * @return the title
     */
    String title();

    /**
     * Returns the description.
     *
     * @return the description, or empty when GitLab sent none
     */
    Optional<String> description();

    /**
     * Returns the state as the client decoded it. The client maps a state it does not know to its own
     * {@code UNRECOGNIZED} constant.
     *
     * @return the state
     */
    GitLabMilestoneState state();

    /**
     * Returns the due date.
     *
     * @return the date, or empty when GitLab sent none
     */
    Optional<LocalDate> dueDate();

    /**
     * Returns the start date.
     *
     * @return the date, or empty when GitLab sent none
     */
    Optional<LocalDate> startDate();

    /**
     * Tells whether the milestone is expired: its due date has passed.
     *
     * @return {@code true} if GitLab reports the milestone as expired; {@code false} also when the flag is absent
     */
    boolean isExpired();

    /**
     * Returns the time the milestone was created.
     *
     * @return the creation time, or empty when GitLab gives none
     */
    Optional<Instant> createdAt();

    /**
     * Returns the time the milestone was last updated.
     *
     * @return the time of the last update, or empty when GitLab gives none
     */
    Optional<Instant> updatedAt();

    /**
     * Returns the complete response the milestone was built from.
     *
     * @return the response record
     */
    GitLabMilestone response();
}
