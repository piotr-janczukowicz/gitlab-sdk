package io.github.piotr_janczukowicz.gitlab.sdk.issues;

import static io.github.piotr_janczukowicz.gitlab.sdk.issues.IssuesFixtures.groupLabel;
import static io.github.piotr_janczukowicz.gitlab.sdk.issues.IssuesFixtures.label;
import static io.github.piotr_janczukowicz.gitlab.sdk.issues.IssuesFixtures.projectIn;
import static io.github.piotr_janczukowicz.gitlab.sdk.issues.IssuesFixtures.projectWithoutNamespace;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabGroupLabel;
import io.github.piotr_janczukowicz.gitlab.api.labels.GitLabProjectLabel;
import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.gitlab.sdk.Project;
import io.github.piotr_janczukowicz.gitlab.sdk.internal.Internals;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

@UnitTest
class LabelTest {

    private static final String ID = "my-group/my-project";

    private final GitLab gitLab = mock(GitLab.class, RETURNS_DEEP_STUBS);
    private final Project project = GitLabSdk.of(gitLab).project(ID);
    private final GitLabProjectLabel response = label("bug", "#FF0000");
    private final Label sut = new Label(project, response);
    private final Label handle = Internals.labelHandle(project, "bug");

    @Test
    void accessors_shouldReturnResponseValues_whenLabelIsLoaded() {
        assertSoftly(softly -> {
            softly.assertThat(sut.name()).isEqualTo("bug");
            softly.assertThat(sut.color()).isEqualTo("#FF0000");
            softly.assertThat(sut.description()).isEmpty();
            softly.assertThat(sut.project()).isSameAs(project);
            softly.assertThat(sut.response()).isSameAs(response);
        });
    }

    @Test
    void delete_shouldCallCore_whenCalled() throws IOException {
        sut.delete();

        verify(gitLab.labels()).deleteByName(ID, "bug");
    }

    @Test
    void refresh_shouldReturnNewLabel_whenGitLabHasIt() throws IOException {
        final GitLabProjectLabel reloaded = label("bug", "#0000FF");
        when(gitLab.labels().get(ID, "bug")).thenReturn(Optional.of(reloaded));

        final Label refreshed = sut.refresh();

        assertThat(refreshed.response()).isSameAs(reloaded);
    }

    @Test
    void refresh_shouldThrowIllegalStateException_whenGone() throws IOException {
        when(gitLab.labels().get(ID, "bug")).thenReturn(Optional.empty());

        final Throwable thrown = catchThrowable(sut::refresh);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("Label bug is gone");
    }

    @Test
    void name_shouldReturnName_whenLabelIsAHandle() {
        final String name = handle.name();

        assertThat(name).isEqualTo("bug");
    }

    @Test
    void accessors_shouldThrowIllegalStateException_whenLabelIsAHandle() {
        final List<Throwable> thrown = List.of(
                catchThrowable(handle::color), catchThrowable(handle::description), catchThrowable(handle::response));

        assertThat(thrown)
                .isNotEmpty()
                .allSatisfy(each -> assertThat(each)
                        .isInstanceOf(IllegalStateException.class)
                        .hasMessage("Label bug is not loaded; call find()"));
    }

    @Test
    void delete_shouldDeleteByName_whenLabelIsAHandle() throws IOException {
        handle.delete();

        verify(gitLab.labels()).deleteByName(ID, "bug");
    }

    @Test
    void find_shouldReturnLoadedLabel_whenGitLabAnswers() throws IOException {
        when(gitLab.labels().get(ID, "bug")).thenReturn(Optional.of(response));

        final Optional<Label> found = handle.find();

        assertThat(found.map(Label::color)).hasValue("#FF0000");
    }

    @Test
    void find_shouldReturnEmpty_whenGitLabAnswers404() throws IOException {
        when(gitLab.labels().get(ID, "bug")).thenReturn(Optional.empty());

        final Optional<Label> found = handle.find();

        assertThat(found).isEmpty();
    }

    @Test
    void refresh_shouldLoad_whenLabelIsAHandle() throws IOException {
        when(gitLab.labels().get(ID, "bug")).thenReturn(Optional.of(response));

        final Label refreshed = handle.refresh();

        assertThat(refreshed.response()).isSameAs(response);
    }

    @Test
    void labelHandle_shouldMakeNoRequest_whenBuilt() {
        final GitLab client = mock(GitLab.class);
        final Project quiet = GitLabSdk.of(client).project(ID);

        final Label built = Internals.labelHandle(quiet, "bug");

        assertThat(built.name()).isEqualTo("bug");
        verifyNoInteractions(client);
    }

    @Test
    void labelHandle_shouldThrowIllegalArgumentException_whenNameIsBlank() {
        final Throwable thrown = catchThrowable(() -> Internals.labelHandle(project, " "));

        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructor_shouldThrowNullPointerException_whenResponseHasNoName() {
        final GitLabProjectLabel nameless = label(null, "#FF0000");

        final Throwable thrown = catchThrowable(() -> new Label(project, nameless));

        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }

    @Test
    void promote_shouldPromoteByName_whenLabelIsAHandle() throws IOException {
        when(gitLab.projects().project().get(ID)).thenReturn(Optional.of(projectIn("group", 77L, "my-group")));
        when(gitLab.labels().promoteByName(ID, "bug")).thenReturn(groupLabel("bug", "#FF0000"));

        final GroupLabel result = handle.promote();

        assertThat(result.group().id()).isEqualTo("77");
    }

    @Test
    void promote_shouldCallPromoteByName_whenProjectIsInGroup() throws IOException {
        final GitLabGroupLabel promoted = groupLabel("bug", "#FF0000");
        when(gitLab.labels().promoteByName(ID, "bug")).thenReturn(promoted);
        when(gitLab.projects().project().get(ID)).thenReturn(Optional.of(projectIn("group", 77L, "my-group")));

        final GroupLabel result = sut.promote();

        assertSoftly(softly -> {
            softly.assertThat(result.response()).isSameAs(promoted);
            softly.assertThat(result.group().id()).isEqualTo("77");
        });
    }

    @Test
    void promote_shouldPromoteAfterLoadingProject_whenCalled() throws IOException {
        when(gitLab.labels().promoteByName(ID, "bug")).thenReturn(groupLabel("bug", "#FF0000"));
        when(gitLab.projects().project().get(ID)).thenReturn(Optional.of(projectIn("group", 77L, "my-group")));

        sut.promote();

        final InOrder order = inOrder(gitLab.projects().project(), gitLab.labels());
        order.verify(gitLab.projects().project()).get(ID);
        order.verify(gitLab.labels()).promoteByName(ID, "bug");
    }

    @Test
    void promote_shouldNotPromote_whenProjectCannotBeLoaded() throws IOException {
        when(gitLab.projects().project().get(ID)).thenThrow(new IOException("down"));

        final Throwable thrown = catchThrowable(sut::promote);

        assertThat(thrown).isInstanceOf(IOException.class);
        verify(gitLab.labels(), never()).promoteByName(any(), any());
    }

    @Test
    void promote_shouldNotPromote_whenProjectIsGone() throws IOException {
        when(gitLab.projects().project().get(ID)).thenReturn(Optional.empty());

        final Throwable thrown = catchThrowable(sut::promote);

        assertThat(thrown).isInstanceOf(IllegalStateException.class);
        verify(gitLab.labels(), never()).promoteByName(any(), any());
    }

    @Test
    void promote_shouldPassCoreException_whenProjectIsInUserNamespace() throws IOException {
        when(gitLab.projects().project().get(ID)).thenReturn(Optional.of(projectIn("user", 5L, "jane")));
        when(gitLab.labels().promoteByName(ID, "bug")).thenThrow(new IOException("rejected"));

        final Throwable thrown = catchThrowable(sut::promote);

        assertThat(thrown).isInstanceOf(IOException.class).hasMessage("rejected");
        verify(gitLab.labels()).promoteByName(ID, "bug");
    }

    @Test
    void promote_shouldAddressGroupByFullPath_whenNamespaceHasNoId() throws IOException {
        when(gitLab.projects().project().get(ID)).thenReturn(Optional.of(projectIn("group", null, "my-group")));
        when(gitLab.labels().promoteByName(ID, "bug")).thenReturn(groupLabel("bug", "#FF0000"));

        final GroupLabel result = sut.promote();

        assertThat(result.group().id()).isEqualTo("my-group");
    }

    @Test
    void promote_shouldTreatMissingKindAsGroup_whenNamespaceHasId() throws IOException {
        when(gitLab.projects().project().get(ID)).thenReturn(Optional.of(projectIn(null, 9L, null)));
        when(gitLab.labels().promoteByName(ID, "bug")).thenReturn(groupLabel("bug", "#FF0000"));

        final GroupLabel result = sut.promote();

        assertThat(result.group().id()).isEqualTo("9");
    }

    @Test
    void promote_shouldThrowIllegalStateException_whenPromotedButNoGroupDerivable() throws IOException {
        when(gitLab.projects().project().get(ID)).thenReturn(Optional.of(projectIn("user", 5L, "jane")));
        when(gitLab.labels().promoteByName(ID, "bug")).thenReturn(groupLabel("bug", "#FF0000"));

        final Throwable thrown = catchThrowable(sut::promote);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("was promoted");
    }

    @Test
    void promote_shouldThrowIllegalStateException_whenNamespaceNamesNoGroup() throws IOException {
        when(gitLab.projects().project().get(ID)).thenReturn(Optional.of(projectIn(null, null, " ")));
        when(gitLab.labels().promoteByName(ID, "bug")).thenReturn(groupLabel("bug", "#FF0000"));

        final Throwable thrown = catchThrowable(sut::promote);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("was promoted");
    }

    @Test
    void promote_shouldThrowIllegalStateException_whenProjectHasNoNamespaceAndPromotionSucceeds() throws IOException {
        when(gitLab.projects().project().get(ID)).thenReturn(Optional.of(projectWithoutNamespace()));
        when(gitLab.labels().promoteByName(ID, "bug")).thenReturn(groupLabel("bug", "#FF0000"));

        final Throwable thrown = catchThrowable(sut::promote);

        assertThat(thrown).isInstanceOf(IllegalStateException.class).hasMessageContaining("was promoted");
    }
}
