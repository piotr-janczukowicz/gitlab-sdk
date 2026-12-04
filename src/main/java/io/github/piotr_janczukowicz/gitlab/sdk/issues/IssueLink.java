package io.github.piotr_janczukowicz.gitlab.sdk.issues;

import static io.github.piotr_janczukowicz.gitlab.sdk.internal.Resources.requirePresent;
import static io.github.piotr_janczukowicz.util.ValidationUtils.requireNonNull;

import io.github.piotr_janczukowicz.gitlab.api.issuelinks.GitLabIssueLink;
import io.github.piotr_janczukowicz.gitlab.api.issuelinks.GitLabIssueLinkType;
import io.github.piotr_janczukowicz.gitlab.sdk.internal.Internals;
import java.io.IOException;

/**
 * A link between two issues, as GitLab returned it. The object is immutable, and {@link #response()} gives the complete
 * response, which names both issues. A link is addressed through the issue it was loaded from.
 */
public final class IssueLink {

    private final Issue issue;
    private final GitLabIssueLink response;

    /**
     * Wraps a response. Applications normally get this object from the issue; call the constructor only to wrap a
     * response that was loaded some other way.
     *
     * @param issue the issue the link was loaded from
     * @param response the response record the object is built from
     * @throws NullPointerException if an argument is {@code null}
     */
    public IssueLink(final Issue issue, final GitLabIssueLink response) {
        this.issue = requireNonNull(issue, "issue");
        this.response = requireNonNull(response, "response");
    }

    /**
     * Returns the issue the link was loaded from.
     *
     * @return the issue
     */
    public Issue issue() {
        return issue;
    }

    /**
     * Returns the id of the link.
     *
     * @return the link id
     */
    public long id() {
        return requireNonNull(response.id(), "id");
    }

    /**
     * Returns the link type as the client decoded it. The client maps a type it does not know to its own
     * {@code UNRECOGNIZED} constant.
     *
     * @return the link type
     */
    public GitLabIssueLinkType type() {
        return requireNonNull(response.linkType(), "linkType");
    }

    /**
     * Loads the link again ({@code GET /projects/{id}/issues/{issue_iid}/links/{issue_link_id}}). This object is not
     * changed.
     *
     * @return the link as GitLab holds it now
     * @throws IllegalStateException if the link is gone
     * @throws IOException if the transport fails
     */
    public IssueLink refresh() throws IOException {
        return requirePresent(issue.link(id()), "Issue link " + id());
    }

    /**
     * Deletes the link, not the issues ({@code DELETE /projects/{id}/issues/{issue_iid}/links/{issue_link_id}}).
     *
     * @throws IOException if the transport fails
     */
    public void delete() throws IOException {
        Internals.gitlab(issue.project()).issueLinks().delete(issue.project().id(), issue.iid(), String.valueOf(id()));
    }

    /**
     * Returns the complete response this object was built from.
     *
     * @return the response record
     */
    public GitLabIssueLink response() {
        return response;
    }
}
