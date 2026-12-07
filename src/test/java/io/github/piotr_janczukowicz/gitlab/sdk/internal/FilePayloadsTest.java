package io.github.piotr_janczukowicz.gitlab.sdk.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import io.github.piotr_janczukowicz.gitlab.api.repositoryfiles.GitLabProjectRepositoryFilesCreateEncoding;
import io.github.piotr_janczukowicz.gitlab.api.repositoryfiles.GitLabProjectRepositoryFilesCreatePayload;
import io.github.piotr_janczukowicz.gitlab.api.repositoryfiles.GitLabProjectRepositoryFilesUpdateEncoding;
import io.github.piotr_janczukowicz.gitlab.api.repositoryfiles.GitLabProjectRepositoryFilesUpdatePayload;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.lang.reflect.Constructor;
import org.junit.jupiter.api.Test;

@UnitTest
class FilePayloadsTest {

    private static final byte[] BINARY = {0, -1, 10, 13};

    @Test
    void constructor_shouldThrowUnsupportedOperationException_whenCalled() throws ReflectiveOperationException {
        final Constructor<FilePayloads> constructor = FilePayloads.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        final Throwable thrown = catchThrowable(constructor::newInstance);

        assertThat(thrown).hasCauseInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void create_shouldHoldBranchContentAndMessage_whenContentIsText() {
        final GitLabProjectRepositoryFilesCreatePayload result = FilePayloads.create("main", "zażółć ✓", "Add file");

        assertSoftly(softly -> {
            softly.assertThat(result.branch()).isEqualTo("main");
            softly.assertThat(result.content()).isEqualTo("zażółć ✓");
            softly.assertThat(result.commitMessage()).isEqualTo("Add file");
            softly.assertThat(result.encoding()).isNull();
        });
    }

    @Test
    void create_shouldHoldEmptyContent_whenTextIsEmpty() {
        final GitLabProjectRepositoryFilesCreatePayload result = FilePayloads.create("main", "", "Add file");

        assertThat(result.content()).isEmpty();
    }

    @Test
    void create_shouldThrowNullPointerException_whenTextIsNull() {
        final Throwable thrown = catchThrowable(() -> FilePayloads.create("main", (String) null, "m"));

        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }

    @Test
    void create_shouldThrowIllegalArgumentException_whenBranchIsBlank() {
        final Throwable thrown = catchThrowable(() -> FilePayloads.create(" ", "c", "m"));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void create_shouldThrowIllegalArgumentException_whenMessageIsBlank() {
        final Throwable thrown = catchThrowable(() -> FilePayloads.create("main", "c", " "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void create_shouldHoldBase64Content_whenContentIsBytes() {
        final GitLabProjectRepositoryFilesCreatePayload result = FilePayloads.create("main", BINARY, "Add file");

        assertSoftly(softly -> {
            softly.assertThat(result.branch()).isEqualTo("main");
            softly.assertThat(result.content()).isEqualTo("AP8KDQ==");
            softly.assertThat(result.commitMessage()).isEqualTo("Add file");
            softly.assertThat(result.encoding()).isEqualTo(GitLabProjectRepositoryFilesCreateEncoding.BASE64);
        });
    }

    @Test
    void create_shouldHoldEmptyContent_whenBytesAreEmpty() {
        final GitLabProjectRepositoryFilesCreatePayload result = FilePayloads.create("main", new byte[0], "Add file");

        assertSoftly(softly -> {
            softly.assertThat(result.content()).isEmpty();
            softly.assertThat(result.encoding()).isEqualTo(GitLabProjectRepositoryFilesCreateEncoding.BASE64);
        });
    }

    @Test
    void create_shouldThrowNullPointerException_whenBytesAreNull() {
        final Throwable thrown = catchThrowable(() -> FilePayloads.create("main", (byte[]) null, "m"));

        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }

    @Test
    void create_shouldThrowIllegalArgumentException_whenBytesBranchIsBlank() {
        final Throwable thrown = catchThrowable(() -> FilePayloads.create(" ", BINARY, "m"));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void create_shouldThrowIllegalArgumentException_whenBytesMessageIsBlank() {
        final Throwable thrown = catchThrowable(() -> FilePayloads.create("main", BINARY, " "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void update_shouldHoldBranchContentAndMessage_whenContentIsText() {
        final GitLabProjectRepositoryFilesUpdatePayload result = FilePayloads.update("main", "zażółć ✓", "Change");

        assertSoftly(softly -> {
            softly.assertThat(result.branch()).isEqualTo("main");
            softly.assertThat(result.content()).isEqualTo("zażółć ✓");
            softly.assertThat(result.commitMessage()).isEqualTo("Change");
            softly.assertThat(result.encoding()).isNull();
        });
    }

    @Test
    void update_shouldThrowNullPointerException_whenTextIsNull() {
        final Throwable thrown = catchThrowable(() -> FilePayloads.update("main", (String) null, "m"));

        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }

    @Test
    void update_shouldThrowIllegalArgumentException_whenBranchIsBlank() {
        final Throwable thrown = catchThrowable(() -> FilePayloads.update(" ", "c", "m"));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void update_shouldThrowIllegalArgumentException_whenMessageIsBlank() {
        final Throwable thrown = catchThrowable(() -> FilePayloads.update("main", "c", " "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void update_shouldHoldBase64Content_whenContentIsBytes() {
        final GitLabProjectRepositoryFilesUpdatePayload result = FilePayloads.update("main", BINARY, "Change");

        assertSoftly(softly -> {
            softly.assertThat(result.content()).isEqualTo("AP8KDQ==");
            softly.assertThat(result.encoding()).isEqualTo(GitLabProjectRepositoryFilesUpdateEncoding.BASE64);
        });
    }

    @Test
    void update_shouldThrowNullPointerException_whenBytesAreNull() {
        final Throwable thrown = catchThrowable(() -> FilePayloads.update("main", (byte[]) null, "m"));

        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }

    @Test
    void update_shouldThrowIllegalArgumentException_whenBytesBranchIsBlank() {
        final Throwable thrown = catchThrowable(() -> FilePayloads.update(" ", BINARY, "m"));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void update_shouldThrowIllegalArgumentException_whenBytesMessageIsBlank() {
        final Throwable thrown = catchThrowable(() -> FilePayloads.update("main", BINARY, " "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }
}
