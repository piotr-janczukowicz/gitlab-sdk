package io.github.piotr_janczukowicz.gitlab.sdk.snippets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.codesnippets.GitLabPersonalSnippet;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.time.Instant;
import org.junit.jupiter.api.Test;

@UnitTest
class PersonalSnippetTimestampsTest {

    private static final Instant SAMPLE_INSTANT = Instant.parse("2025-03-04T05:06:07Z");

    private static PersonalSnippet sut(final GitLabPersonalSnippet response) {
        return new PersonalSnippet(mock(PersonalSnippets.class), response);
    }

    @Test
    void createdAt_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabPersonalSnippet response = mock(GitLabPersonalSnippet.class);
        final Instant value = SAMPLE_INSTANT;
        when(response.createdAt()).thenReturn(value);
        assertThat(sut(response).createdAt()).contains(value);
    }

    @Test
    void createdAt_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabPersonalSnippet response = mock(GitLabPersonalSnippet.class);
        when(response.createdAt()).thenReturn(null);
        assertThat(sut(response).createdAt()).isEmpty();
    }

    @Test
    void updatedAt_shouldReturnTheValue_whenTheResponseHasOne() {
        final GitLabPersonalSnippet response = mock(GitLabPersonalSnippet.class);
        final Instant value = SAMPLE_INSTANT;
        when(response.updatedAt()).thenReturn(value);
        assertThat(sut(response).updatedAt()).contains(value);
    }

    @Test
    void updatedAt_shouldBeEmpty_whenTheResponseHasNone() {
        final GitLabPersonalSnippet response = mock(GitLabPersonalSnippet.class);
        when(response.updatedAt()).thenReturn(null);
        assertThat(sut(response).updatedAt()).isEmpty();
    }
}
