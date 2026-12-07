package io.github.piotr_janczukowicz.gitlab.sdk.code;

import static io.github.piotr_janczukowicz.gitlab.sdk.code.CodeFixtures.createdFile;
import static io.github.piotr_janczukowicz.gitlab.sdk.code.CodeFixtures.file;
import static io.github.piotr_janczukowicz.gitlab.sdk.code.CodeFixtures.updatedFile;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.repositoryfiles.GitLabProjectRepositoryFilesCreatePayload;
import io.github.piotr_janczukowicz.gitlab.api.repositoryfiles.GitLabProjectRepositoryFilesGetFilter;
import io.github.piotr_janczukowicz.gitlab.api.repositoryfiles.GitLabProjectRepositoryFilesUpdatePayload;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.gitlab.sdk.Project;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@UnitTest
class FileContentEncodingTest {

    private static final String ID = "my-group/my-project";
    private static final String PATH = "docs/unicode.txt";
    private static final String TEXT = "zażółć gęślą jaźń ✓";

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);
    private final Project project = GitLabSdk.of(gitLab).project(ID);

    @Test
    void createFile_shouldPassTextUnchanged_whenContentIsNonAscii() throws IOException {
        when(gitLab.repositoryFiles().create(eq(ID), eq(PATH), any(GitLabProjectRepositoryFilesCreatePayload.class)))
                .thenReturn(createdFile(PATH, "dev"));
        when(gitLab.repositoryFiles().get(ID, PATH, GitLabProjectRepositoryFilesGetFilter.of("dev")))
                .thenReturn(Optional.of(file(PATH, TEXT.getBytes(StandardCharsets.UTF_8))));

        final RepositoryFile result = project.createFile(PATH, TEXT, "Add it", "dev");

        final ArgumentCaptor<GitLabProjectRepositoryFilesCreatePayload> payload =
                ArgumentCaptor.forClass(GitLabProjectRepositoryFilesCreatePayload.class);
        verify(gitLab.repositoryFiles()).create(eq(ID), eq(PATH), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().content()).isEqualTo(TEXT);
            softly.assertThat(result.text()).isEqualTo(TEXT);
        });
    }

    @Test
    void update_shouldPassTextUnchanged_whenContentIsNonAscii() throws IOException {
        final RepositoryFile sut = new RepositoryFile(project, "dev", file(PATH, new byte[0]));
        when(gitLab.repositoryFiles().update(eq(ID), eq(PATH), any(GitLabProjectRepositoryFilesUpdatePayload.class)))
                .thenReturn(updatedFile(PATH, "dev"));
        when(gitLab.repositoryFiles().get(ID, PATH, GitLabProjectRepositoryFilesGetFilter.of("dev")))
                .thenReturn(Optional.of(file(PATH, TEXT.getBytes(StandardCharsets.UTF_8))));

        final RepositoryFile result = sut.update(TEXT, "Change it");

        final ArgumentCaptor<GitLabProjectRepositoryFilesUpdatePayload> payload =
                ArgumentCaptor.forClass(GitLabProjectRepositoryFilesUpdatePayload.class);
        verify(gitLab.repositoryFiles()).update(eq(ID), eq(PATH), payload.capture());
        assertSoftly(softly -> {
            softly.assertThat(payload.getValue().content()).isEqualTo(TEXT);
            softly.assertThat(result.text()).isEqualTo(TEXT);
        });
    }
}
