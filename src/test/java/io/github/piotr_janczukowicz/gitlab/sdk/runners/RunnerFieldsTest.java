package io.github.piotr_janczukowicz.gitlab.sdk.runners;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.runners.GitLabCiRunnerDetails;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class RunnerFieldsTest {

    private static Runner sut(final GitLabCiRunnerDetails response) {
        return new Runner(mock(GitLabSdk.class), response);
    }

    @Test
    void runsUntagged_shouldBeTrue_whenTheResponseSaysSo() {
        final GitLabCiRunnerDetails response = mock(GitLabCiRunnerDetails.class);
        when(response.runUntagged()).thenReturn(true);
        assertThat(sut(response).runsUntagged()).isTrue();
    }

    @Test
    void runsUntagged_shouldBeFalse_whenTheResponseHasNoValue() {
        final GitLabCiRunnerDetails response = mock(GitLabCiRunnerDetails.class);
        when(response.runUntagged()).thenReturn(null);
        assertThat(sut(response).runsUntagged()).isFalse();
    }

    @Test
    void isLocked_shouldBeTrue_whenTheResponseSaysSo() {
        final GitLabCiRunnerDetails response = mock(GitLabCiRunnerDetails.class);
        when(response.locked()).thenReturn(true);
        assertThat(sut(response).isLocked()).isTrue();
    }

    @Test
    void isLocked_shouldBeFalse_whenTheResponseHasNoValue() {
        final GitLabCiRunnerDetails response = mock(GitLabCiRunnerDetails.class);
        when(response.locked()).thenReturn(null);
        assertThat(sut(response).isLocked()).isFalse();
    }

    @Test
    void maximumTimeout_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabCiRunnerDetails response = mock(GitLabCiRunnerDetails.class);
        when(response.maximumTimeout()).thenReturn(3);
        assertThat(sut(response).maximumTimeout()).hasValue(3);
    }

    @Test
    void maximumTimeout_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabCiRunnerDetails response = mock(GitLabCiRunnerDetails.class);
        when(response.maximumTimeout()).thenReturn(null);
        assertThat(sut(response).maximumTimeout()).isEmpty();
    }

    @Test
    void maintenanceNote_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabCiRunnerDetails response = mock(GitLabCiRunnerDetails.class);
        final String value = "sample";
        when(response.maintenanceNote()).thenReturn(value);
        assertThat(sut(response).maintenanceNote()).contains(value);
    }

    @Test
    void maintenanceNote_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabCiRunnerDetails response = mock(GitLabCiRunnerDetails.class);
        when(response.maintenanceNote()).thenReturn(null);
        assertThat(sut(response).maintenanceNote()).isEmpty();
    }
}
