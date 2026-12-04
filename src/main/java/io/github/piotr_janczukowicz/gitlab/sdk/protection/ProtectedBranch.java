package io.github.piotr_janczukowicz.gitlab.sdk.protection;

import static io.github.piotr_janczukowicz.gitlab.sdk.internal.Resources.requirePresent;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.gitlab.api.GitLab;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabProtectedBranch;
import io.github.piotr_janczukowicz.gitlab.api.common.GitLabProtectedRefAccessLevel;
import io.github.piotr_janczukowicz.gitlab.api.protectedbranches.GitLabProjectProtectedBranchesUpdatePayload;
import io.github.piotr_janczukowicz.gitlab.api.protectedbranches.GitLabProjectProtectedBranchesUpdatePayloadBuilder;
import io.github.piotr_janczukowicz.gitlab.sdk.Project;
import io.github.piotr_janczukowicz.gitlab.sdk.internal.Internals;
import java.io.IOException;
import java.util.List;

/**
 * A protected branch of a {@link Project}, as GitLab returned it. The object is immutable: it keeps the data of the
 * moment it was loaded, and {@link #response()} gives the complete response for every field the accessors here do not
 * cover. The branch is addressed by its name, which may be a wildcard and may contain slashes; the name reaches the
 * core client unchanged and the core encodes it. User-, group-, deploy-key- and member-role-based rules are not
 * wrapped: they are left out of the access lists and stay available from {@link #response()}. The v1
 * {@code Branch.protect()} stays the quick way to protect an existing branch with the default rules.
 */
public final class ProtectedBranch {

    private final Project project;
    private final GitLabProtectedBranch response;

    /**
     * Wraps a response. Applications normally get this object from the object that owns it; call the constructor only
     * to wrap a response that was loaded some other way.
     *
     * @param project the project the object belongs to
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public ProtectedBranch(final Project project, final GitLabProtectedBranch response) {
        this.project = requireNonNull(project, "project");
        this.response = requireNonNull(response, "response");
    }

    /**
     * Returns the project the branch belongs to.
     *
     * @return the project
     */
    public Project project() {
        return project;
    }

    /**
     * Returns the name or wildcard of the protected branch.
     *
     * @return the name
     */
    public String name() {
        return requireNonNull(response.name(), "name");
    }

    /**
     * Tells whether force pushes are allowed.
     *
     * @return {@code true} if GitLab reports force pushes as allowed; a missing flag is {@code false}
     */
    public boolean allowsForcePush() {
        return Boolean.TRUE.equals(response.allowForcePush());
    }

    /**
     * Tells whether merge requests need the approval of a code owner.
     *
     * @return {@code true} if GitLab reports the approval as required; a missing flag is {@code false}
     */
    public boolean requiresCodeOwnerApproval() {
        return Boolean.TRUE.equals(response.codeOwnerApprovalRequired());
    }

    /**
     * Returns the access levels allowed to push. Only role-based rules are listed; rules of a user, a group, a deploy
     * key or a member role are skipped and stay available from {@link #response()}.
     *
     * @return the levels, empty when GitLab returned none; a level the client does not know is {@code UNRECOGNIZED}
     */
    public List<GitLabProtectedRefAccessLevel> pushAccess() {
        return ProtectedAccesses.accesses(response.pushAccessLevels());
    }

    /**
     * Returns the access levels allowed to merge. Only role-based rules are listed; rules of a user, a group, a deploy
     * key or a member role are skipped and stay available from {@link #response()}.
     *
     * @return the levels, empty when GitLab returned none; a level the client does not know is {@code UNRECOGNIZED}
     */
    public List<GitLabProtectedRefAccessLevel> mergeAccess() {
        return ProtectedAccesses.accesses(response.mergeAccessLevels());
    }

    /**
     * Allows or forbids force pushes ({@code PATCH /projects/{id}/protected_branches/{name}}). This object is not
     * changed.
     *
     * @param isAllowed {@code true} to allow force pushes
     * @return the branch as GitLab answered
     * @throws IOException if the transport fails
     */
    public ProtectedBranch allowForcePush(final boolean isAllowed) throws IOException {
        return update(GitLabProjectProtectedBranchesUpdatePayloadBuilder.builder()
                .allowForcePush(isAllowed)
                .build());
    }

    /**
     * Requires or waives the approval of a code owner ({@code PATCH /projects/{id}/protected_branches/{name}}). This
     * object is not changed. GitLab offers code owner approval in its paid tiers.
     *
     * @param isRequired {@code true} to require the approval
     * @return the branch as GitLab answered
     * @throws IOException if the transport fails
     */
    public ProtectedBranch requireCodeOwnerApproval(final boolean isRequired) throws IOException {
        return update(GitLabProjectProtectedBranchesUpdatePayloadBuilder.builder()
                .codeOwnerApprovalRequired(isRequired)
                .build());
    }

    /**
     * Removes the protection ({@code DELETE /projects/{id}/protected_branches/{name}}). The branch itself stays.
     *
     * @throws IOException if the transport fails
     */
    public void unprotect() throws IOException {
        gitLab().protectedBranches().delete(project.id(), name());
    }

    /**
     * Loads the protected branch again ({@code GET /projects/{id}/protected_branches/{name}}). This object is not
     * changed.
     *
     * @return the protected branch as GitLab holds it now
     * @throws IllegalStateException if the branch is no longer protected
     * @throws IOException if the transport fails
     */
    public ProtectedBranch refresh() throws IOException {
        return requirePresent(project.protectedBranch(name()), "Protected branch " + name());
    }

    /**
     * Returns the complete response this object was built from.
     *
     * @return the response record
     */
    public GitLabProtectedBranch response() {
        return response;
    }

    private ProtectedBranch update(final GitLabProjectProtectedBranchesUpdatePayload payload) throws IOException {
        return new ProtectedBranch(project, gitLab().protectedBranches().update(project.id(), name(), payload));
    }

    private GitLab gitLab() {
        return Internals.gitLab(project);
    }
}
