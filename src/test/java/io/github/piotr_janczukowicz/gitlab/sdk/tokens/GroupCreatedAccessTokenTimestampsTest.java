package io.github.piotr_janczukowicz.gitlab.sdk.tokens;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.accesstokens.GitLabResourceAccessTokenWithToken;
import io.github.piotr_janczukowicz.gitlab.sdk.Group;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.time.Instant;
import org.junit.jupiter.api.Test;

@UnitTest
class GroupCreatedAccessTokenTimestampsTest {

    private static final Instant SAMPLE_INSTANT = Instant.parse("2025-03-04T05:06:07Z");

    private static GroupCreatedAccessToken sut(final GitLabResourceAccessTokenWithToken response) {
        return new GroupCreatedAccessToken(mock(Group.class), response);
    }

    @Test
    void createdAt_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabResourceAccessTokenWithToken response = mock(GitLabResourceAccessTokenWithToken.class);
        final Instant value = SAMPLE_INSTANT;
        when(response.createdAt()).thenReturn(value);
        assertThat(sut(response).createdAt()).contains(value);
    }

    @Test
    void createdAt_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabResourceAccessTokenWithToken response = mock(GitLabResourceAccessTokenWithToken.class);
        when(response.createdAt()).thenReturn(null);
        assertThat(sut(response).createdAt()).isEmpty();
    }
}
