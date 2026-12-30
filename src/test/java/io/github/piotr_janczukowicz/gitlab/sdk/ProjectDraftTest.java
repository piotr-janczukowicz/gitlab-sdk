package io.github.piotr_janczukowicz.gitlab.sdk;

import static io.github.piotr_janczukowicz.gitlab.sdk.ManagementFormsTest.fieldOf;
import static io.github.piotr_janczukowicz.gitlab.sdk.ProjectsFixtures.loadedProject;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabProjectBuilder;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabVisibility;
import io.github.piotr_janczukowicz.gitlab.api.projects.GitLabProjectWithAccessAndCatalog;
import io.github.piotr_janczukowicz.http.MultipartFormData;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@UnitTest
class ProjectDraftTest {

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);
    private final GitLabSdk sdk = GitLabSdk.of(gitLab);

    private void coreAnswers() throws IOException {
        when(gitLab.projects().project().create(any(MultipartFormData.class)))
                .thenReturn(GitLabProjectBuilder.builder().id(42L).build());
        when(gitLab.projects().project().get("42")).thenReturn(Optional.of(loadedProject(42L, "demo")));
    }

    private String sentBody() throws IOException {
        final ArgumentCaptor<MultipartFormData> form = ArgumentCaptor.forClass(MultipartFormData.class);
        verify(gitLab.projects().project()).create(form.capture());
        return ManagementFormsTest.textOf(form.getValue());
    }

    @Test
    void send_shouldCreateThenReloadViaGet_whenCreated() throws IOException {
        coreAnswers();
        final GitLabProjectWithAccessAndCatalog loaded = loadedProject(42L, "demo");
        when(gitLab.projects().project().get("42")).thenReturn(Optional.of(loaded));

        final Project created = sdk.newProject("demo").send();

        assertSoftly(softly -> {
            softly.assertThat(created.id()).isEqualTo("42");
            softly.assertThat(created.response()).isSameAs(loaded);
        });
    }

    @Test
    void send_shouldSendEverySetField_whenAllAreSet() throws IOException {
        coreAnswers();

        sdk.newProject("zażółć")
                .path("demo")
                .namespaceId(7L)
                .description("opis")
                .visibility(GitLabVisibility.INTERNAL)
                .defaultBranch("trunk")
                .initializeWithReadme(true)
                .send();

        final String body = sentBody();
        assertSoftly(softly -> {
            softly.assertThat(fieldOf(body, "name")).contains("zażółć");
            softly.assertThat(fieldOf(body, "path")).contains("demo");
            softly.assertThat(fieldOf(body, "namespace_id")).contains("7");
            softly.assertThat(fieldOf(body, "description")).contains("opis");
            softly.assertThat(fieldOf(body, "visibility")).contains("internal");
            softly.assertThat(fieldOf(body, "default_branch")).contains("trunk");
            softly.assertThat(fieldOf(body, "initialize_with_readme")).contains("true");
        });
    }

    @Test
    void send_shouldSendOnlyName_whenNothingElseIsSet() throws IOException {
        coreAnswers();

        sdk.newProject("demo").send();

        assertThat(sentBody())
                .contains("name=\"name\"")
                .doesNotContain("name=\"path\"")
                .doesNotContain("name=\"visibility\"")
                .doesNotContain("initialize_with_readme");
    }

    @Test
    void send_shouldThrowIllegalStateException_whenGoneAfterCreate() throws IOException {
        coreAnswers();
        when(gitLab.projects().project().get("42")).thenReturn(Optional.empty());

        final Throwable thrown = catchThrowable(() -> sdk.newProject("demo").send());

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("42");
    }

    @Test
    void newProject_shouldThrowIllegalArgumentException_whenNameIsBlank() {
        final Throwable thrown = catchThrowable(() -> sdk.newProject(" "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void newProject_shouldThrowNullPointerException_whenNameIsNull() {
        final Throwable thrown = catchThrowable(() -> sdk.newProject(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }

    @Test
    void path_shouldThrowIllegalArgumentException_whenBlank() {
        final Throwable thrown = catchThrowable(() -> sdk.newProject("demo").path(" "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void visibility_shouldThrowNullPointerException_whenNull() {
        final Throwable thrown = catchThrowable(() -> sdk.newProject("demo").visibility(null));

        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }
}
