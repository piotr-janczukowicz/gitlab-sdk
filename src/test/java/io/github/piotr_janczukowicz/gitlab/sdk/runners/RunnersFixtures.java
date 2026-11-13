package io.github.piotr_janczukowicz.gitlab.sdk.runners;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCiResetTokenResult;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCiResetTokenResultBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCiRunnerManager;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCiRunnerManagerBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCiRunnerWithUuid;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabCiRunnerWithUuidBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabProjectIdentityBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabRunnerType;
import io.github.piotr_janczukowicz.gitlab.api.runners.GitLabCiJobBasicWithProject;
import io.github.piotr_janczukowicz.gitlab.api.runners.GitLabCiJobBasicWithProjectBuilder;
import io.github.piotr_janczukowicz.gitlab.api.runners.GitLabCiRunnerDetails;
import io.github.piotr_janczukowicz.gitlab.api.runners.GitLabCiRunnerDetailsBuilder;
import java.time.Instant;
import java.util.List;

final class RunnersFixtures {

    static final String TOKEN = "gl-runner-s3cr3t";

    private RunnersFixtures() {
        throw new UnsupportedOperationException("Utility class");
    }

    static GitLabCiRunnerWithUuid listed(final long id) {
        return GitLabCiRunnerWithUuidBuilder.builder()
                .id(id)
                .description("shared")
                .runnerType(GitLabRunnerType.PROJECT_TYPE)
                .build();
    }

    static GitLabCiRunnerDetails runner(final long id) {
        return GitLabCiRunnerDetailsBuilder.builder()
                .id(id)
                .status("online")
                .runnerType(GitLabRunnerType.PROJECT_TYPE)
                .build();
    }

    static GitLabCiRunnerDetails fullRunner(final long id) {
        return GitLabCiRunnerDetailsBuilder.builder(runner(id))
                .description("build box")
                .name("gitlab-runner")
                .paused(false)
                .online(true)
                .tagList(List.of("docker", "linux"))
                .contactedAt(Instant.parse("2026-01-02T03:04:05Z"))
                .build();
    }

    static GitLabCiResetTokenResult resetResult() {
        return GitLabCiResetTokenResultBuilder.builder()
                .token(TOKEN)
                .tokenExpiresAt(Instant.parse("2027-01-01T00:00:00Z"))
                .build();
    }

    static GitLabCiRunnerManager manager(final long id) {
        return GitLabCiRunnerManagerBuilder.builder().id(id).systemId("s_" + id).build();
    }

    static GitLabCiJobBasicWithProject job(final long id) {
        return GitLabCiJobBasicWithProjectBuilder.builder()
                .id(id)
                .name("build")
                .project(GitLabProjectIdentityBuilder.builder().id(3L).build())
                .build();
    }
}
