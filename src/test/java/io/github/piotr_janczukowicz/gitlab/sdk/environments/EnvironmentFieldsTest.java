package io.github.piotr_janczukowicz.gitlab.sdk.environments;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabClusterAgent;
import io.github.piotr_janczukowicz.gitlab.api.environments.GitLabEnvironment;
import io.github.piotr_janczukowicz.gitlab.sdk.Project;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class EnvironmentFieldsTest {

    private static Environment sut(final GitLabEnvironment response) {
        return new Environment(mock(Project.class), response);
    }

    @Test
    void clusterAgent_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabEnvironment response = mock(GitLabEnvironment.class);
        final GitLabClusterAgent value = mock(GitLabClusterAgent.class);
        when(response.clusterAgent()).thenReturn(value);
        assertThat(sut(response).clusterAgent()).contains(value);
    }

    @Test
    void clusterAgent_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabEnvironment response = mock(GitLabEnvironment.class);
        when(response.clusterAgent()).thenReturn(null);
        assertThat(sut(response).clusterAgent()).isEmpty();
    }
}
