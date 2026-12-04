package io.github.piotr_janczukowicz.gitlab.sdk.milestones;

import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMilestone;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabMilestoneState;

/** Conversions shared by the project and group milestone classes. */
final class MilestoneValues {

    private MilestoneValues() {
        throw new UnsupportedOperationException("Utility class");
    }

    static GitLabMilestoneState state(final GitLabMilestone response) {
        return requireNonNull(response.state(), "state");
    }

    static long id(final GitLabMilestone response) {
        return requireNonNull(response.id(), "id");
    }

    static long iid(final GitLabMilestone response) {
        return requireNonNull(response.iid(), "iid");
    }
}
