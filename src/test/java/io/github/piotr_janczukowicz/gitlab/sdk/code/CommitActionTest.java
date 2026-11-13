package io.github.piotr_janczukowicz.gitlab.sdk.code;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import io.github.piotr_janczukowicz.gitlab.api.commits.GitLabProjectCommitsCreateCommitsAction;
import io.github.piotr_janczukowicz.gitlab.api.commits.GitLabProjectCommitsCreateCommitsActionAction;
import io.github.piotr_janczukowicz.gitlab.api.commits.GitLabProjectCommitsCreateCommitsActionEncoding;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@UnitTest
class CommitActionTest {

    @Test
    void payload_shouldHoldTextContentWithoutEncoding_whenCreatingFromText() {
        final CommitAction sut = CommitAction.create("a/b.txt", "hello");

        final GitLabProjectCommitsCreateCommitsAction result = sut.payload();

        assertThat(result)
                .isEqualTo(new GitLabProjectCommitsCreateCommitsAction(
                        GitLabProjectCommitsCreateCommitsActionAction.CREATE,
                        "a/b.txt",
                        "hello",
                        null,
                        null,
                        null,
                        null));
    }

    @Test
    void payload_shouldHoldBase64WithEncoding_whenCreatingFromBytes() {
        final CommitAction sut = CommitAction.create("a.bin", new byte[] {0, -1, 10, 13});

        final GitLabProjectCommitsCreateCommitsAction result = sut.payload();

        assertThat(result)
                .isEqualTo(new GitLabProjectCommitsCreateCommitsAction(
                        GitLabProjectCommitsCreateCommitsActionAction.CREATE,
                        "a.bin",
                        "AP8KDQ==",
                        GitLabProjectCommitsCreateCommitsActionEncoding.BASE64,
                        null,
                        null,
                        null));
    }

    @Test
    void payload_shouldHoldEmptyContent_whenBytesAreEmpty() {
        final CommitAction sut = CommitAction.update("a.bin", new byte[0]);

        final GitLabProjectCommitsCreateCommitsAction result = sut.payload();

        assertSoftly(softly -> {
            softly.assertThat(result.action()).isEqualTo(GitLabProjectCommitsCreateCommitsActionAction.UPDATE);
            softly.assertThat(result.encoding()).isEqualTo(GitLabProjectCommitsCreateCommitsActionEncoding.BASE64);
            softly.assertThat(result.content()).isEmpty();
        });
    }

    @Test
    void payload_shouldHoldUpdateWithText_whenUpdatingFromText() {
        final CommitAction sut = CommitAction.update("a.txt", "new");

        final GitLabProjectCommitsCreateCommitsAction result = sut.payload();

        assertThat(result)
                .isEqualTo(new GitLabProjectCommitsCreateCommitsAction(
                        GitLabProjectCommitsCreateCommitsActionAction.UPDATE, "a.txt", "new", null, null, null, null));
    }

    @Test
    void payload_shouldHoldOnlyActionAndPath_whenDeleting() {
        final CommitAction sut = CommitAction.delete("old.txt");

        final GitLabProjectCommitsCreateCommitsAction result = sut.payload();

        assertThat(result)
                .isEqualTo(new GitLabProjectCommitsCreateCommitsAction(
                        GitLabProjectCommitsCreateCommitsActionAction.DELETE, "old.txt", null, null, null, null, null));
    }

    @Test
    void payload_shouldHoldPreviousPath_whenMoving() {
        final CommitAction sut = CommitAction.move("old.txt", "new.txt");

        final GitLabProjectCommitsCreateCommitsAction result = sut.payload();

        assertThat(result)
                .isEqualTo(new GitLabProjectCommitsCreateCommitsAction(
                        GitLabProjectCommitsCreateCommitsActionAction.MOVE,
                        "new.txt",
                        null,
                        null,
                        null,
                        null,
                        "old.txt"));
    }

    @Test
    void create_shouldThrowNullPointerException_whenContentIsNull() {
        final Throwable text = catchThrowable(() -> CommitAction.create("a.txt", (String) null));
        final Throwable bytes = catchThrowable(() -> CommitAction.create("a.txt", (byte[]) null));
        final Throwable updateText = catchThrowable(() -> CommitAction.update("a.txt", (String) null));
        final Throwable updateBytes = catchThrowable(() -> CommitAction.update("a.txt", (byte[]) null));

        assertSoftly(softly -> {
            softly.assertThat(text).isInstanceOf(NullPointerException.class).hasMessageContaining("content");
            softly.assertThat(bytes).isInstanceOf(NullPointerException.class).hasMessageContaining("content");
            softly.assertThat(updateText).isInstanceOf(NullPointerException.class);
            softly.assertThat(updateBytes).isInstanceOf(NullPointerException.class);
        });
    }

    @Test
    void create_shouldThrowIllegalArgumentException_whenPathIsBlank() {
        final Throwable create = catchThrowable(() -> CommitAction.create(" ", "x"));
        final Throwable createBytes = catchThrowable(() -> CommitAction.create(" ", new byte[0]));
        final Throwable update = catchThrowable(() -> CommitAction.update(" ", "x"));
        final Throwable updateBytes = catchThrowable(() -> CommitAction.update(" ", new byte[0]));
        final Throwable delete = catchThrowable(() -> CommitAction.delete(" "));
        final Throwable moveFrom = catchThrowable(() -> CommitAction.move(" ", "b"));
        final Throwable moveTo = catchThrowable(() -> CommitAction.move("a", " "));

        assertSoftly(softly -> {
            softly.assertThat(create).isInstanceOf(IllegalArgumentException.class);
            softly.assertThat(createBytes).isInstanceOf(IllegalArgumentException.class);
            softly.assertThat(update).isInstanceOf(IllegalArgumentException.class);
            softly.assertThat(updateBytes).isInstanceOf(IllegalArgumentException.class);
            softly.assertThat(delete).isInstanceOf(IllegalArgumentException.class);
            softly.assertThat(moveFrom).isInstanceOf(IllegalArgumentException.class);
            softly.assertThat(moveTo).isInstanceOf(IllegalArgumentException.class);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"../x", "a/../b", "./x", "/x", "a//b", "a/"})
    void factories_shouldThrowIllegalArgumentException_whenPathIsNotAFilePath(final String path) {
        final Throwable create = catchThrowable(() -> CommitAction.create(path, "x"));
        final Throwable createBytes = catchThrowable(() -> CommitAction.create(path, new byte[0]));
        final Throwable update = catchThrowable(() -> CommitAction.update(path, "x"));
        final Throwable updateBytes = catchThrowable(() -> CommitAction.update(path, new byte[0]));
        final Throwable delete = catchThrowable(() -> CommitAction.delete(path));
        final Throwable moveTo = catchThrowable(() -> CommitAction.move("a", path));
        final Throwable moveFrom = catchThrowable(() -> CommitAction.move(path, "b"));

        assertSoftly(softly -> {
            softly.assertThat(create).isInstanceOf(IllegalArgumentException.class);
            softly.assertThat(createBytes).isInstanceOf(IllegalArgumentException.class);
            softly.assertThat(update).isInstanceOf(IllegalArgumentException.class);
            softly.assertThat(updateBytes).isInstanceOf(IllegalArgumentException.class);
            softly.assertThat(delete).isInstanceOf(IllegalArgumentException.class);
            softly.assertThat(moveTo)
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("path");
            softly.assertThat(moveFrom)
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("previousPath");
        });
    }

    @Test
    void delete_shouldThrowNullPointerException_whenPathIsNull() {
        final Throwable delete = catchThrowable(() -> CommitAction.delete(null));
        final Throwable move = catchThrowable(() -> CommitAction.move("a", null));

        assertSoftly(softly -> {
            softly.assertThat(delete).isInstanceOf(NullPointerException.class);
            softly.assertThat(move).isInstanceOf(NullPointerException.class);
        });
    }

    @Test
    void create_shouldKeepContentAsGiven_whenArrayChangesAfterwards() {
        final byte[] content = {1, 2};
        final CommitAction sut = CommitAction.create("a.bin", content);
        content[0] = 9;

        final GitLabProjectCommitsCreateCommitsAction result = sut.payload();

        assertThat(result.content()).isEqualTo("AQI=");
    }
}
