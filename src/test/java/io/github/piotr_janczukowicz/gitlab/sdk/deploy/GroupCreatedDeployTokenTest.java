package io.github.piotr_janczukowicz.gitlab.sdk.deploy;

import static io.github.piotr_janczukowicz.gitlab.sdk.deploy.DeployFixtures.SECRET;
import static io.github.piotr_janczukowicz.gitlab.sdk.deploy.DeployFixtures.created;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.deploytokens.GitLabDeployTokenWithToken;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class GroupCreatedDeployTokenTest {

    private static final String PROJECT_ID = "my-group/demo";
    private static final String GROUP_ID = "my-group";

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);
    private final GitLabSdk sdk = GitLabSdk.of(gitLab);

    @Test
    void response_shouldReturnRecordWithRedactedToString_whenGroupToken() {
        final GitLabDeployTokenWithToken record = created(9L, "ci");

        final GroupCreatedDeployToken sut = new GroupCreatedDeployToken(sdk.group(GROUP_ID), record);

        assertSoftly(softly -> {
            softly.assertThat(sut.response()).isSameAs(record);
            softly.assertThat(sut.response().toString()).doesNotContain(SECRET);
        });
    }

    @Test
    void group_shouldReturnTheOwnerOfTheToken_whenGroupToken() {
        final GroupCreatedDeployToken sut = new GroupCreatedDeployToken(sdk.group(GROUP_ID), created(9L, "ci"));

        assertThat(sut.group().id()).isEqualTo(GROUP_ID);
    }

    @Test
    void token_shouldExposeTheSecret_whenGroupToken() {
        final GroupCreatedDeployToken sut = new GroupCreatedDeployToken(sdk.group(GROUP_ID), created(9L, "ci"));

        assertSoftly(softly -> {
            softly.assertThat(sut.token()).isEqualTo(SECRET);
            softly.assertThat(sut.deployToken().id()).isEqualTo(9L);
            softly.assertThat(sut.deployToken().group().id()).isEqualTo(GROUP_ID);
        });
    }

    @Test
    void toString_shouldNotContainSecret_whenGroupToken() {
        final GroupCreatedDeployToken sut = new GroupCreatedDeployToken(sdk.group(GROUP_ID), created(9L, "ci"));

        assertThat(sut.toString()).doesNotContain(SECRET);
    }
}
