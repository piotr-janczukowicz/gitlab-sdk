package io.github.piotr_janczukowicz.gitlab.sdk.repository;

import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.gitlab.api.common.GitLabDiff;
import io.github.piotr_janczukowicz.gitlab.api.repositories.GitLabCompare;
import io.github.piotr_janczukowicz.gitlab.sdk.Project;
import io.github.piotr_janczukowicz.gitlab.sdk.code.Commit;
import io.github.piotr_janczukowicz.gitlab.sdk.internal.Handles;
import io.github.piotr_janczukowicz.util.ListUtils;
import java.util.List;
import java.util.Optional;

/**
 * The result of comparing two refs of a {@link Project}, as GitLab returned it. The object is immutable, and
 * {@link #response()} gives the complete response for every field the accessors here do not cover.
 */
public final class Comparison {

    private final Project project;
    private final GitLabCompare response;

    /**
     * Wraps a response. Applications normally get this object from {@link Project#compare(String, String)}; call the
     * constructor only to wrap a response that was loaded some other way.
     *
     * @param project the project whose refs were compared
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public Comparison(final Project project, final GitLabCompare response) {
        this.project = requireNonNull(project, "project");
        this.response = requireNonNull(response, "response");
    }

    /**
     * Returns the project whose refs were compared.
     *
     * @return the project
     */
    public Project project() {
        return project;
    }

    /**
     * Returns the last commit of the compared range, as a handle built from the summary GitLab sent: the SHA, title,
     * message and creation time work at once, and {@link Commit#find()} loads the full commit. No request is made.
     *
     * @return the commit, or empty when GitLab does not return one with a SHA
     */
    public Optional<Commit> commit() {
        return Handles.commit(project, response.commit());
    }

    /**
     * Returns the commits of the range, as handles like {@link #commit()}; a listed commit without a SHA is left out.
     * When {@link #isTimedOut()} is {@code true} the commits are still complete.
     *
     * @return an unmodifiable list, empty when GitLab returns none
     */
    public List<Commit> commits() {
        return Handles.commits(project, response.commits());
    }

    /**
     * Returns the diffs of the range. When {@link #isTimedOut()} is {@code true} the list may be incomplete.
     *
     * @return an unmodifiable list, empty when GitLab returns none
     */
    public List<GitLabDiff> diffs() {
        final List<GitLabDiff> diffs = response.diffs();
        return ListUtils.copyNonNull(diffs);
    }

    /**
     * Tells whether the comparison exceeded GitLab's size limits.
     *
     * @return {@code true} if GitLab reports a timeout
     */
    public boolean isTimedOut() {
        return Boolean.TRUE.equals(response.compareTimeout());
    }

    /**
     * Tells whether both refs point to the same commit.
     *
     * @return {@code true} if GitLab reports the same ref
     */
    public boolean isSameRef() {
        return Boolean.TRUE.equals(response.compareSameRef());
    }

    /**
     * Returns the web address of the comparison.
     *
     * @return the URL, or empty when GitLab does not return one
     */
    public Optional<String> webUrl() {
        return Optional.ofNullable(response.webUrl());
    }

    /**
     * Returns the complete response this object was built from.
     *
     * @return the response record
     */
    public GitLabCompare response() {
        return response;
    }
}
