# Parity with gitlab4j-api

What the SDK offers compared with [gitlab4j-api](https://github.com/gitlab4j/gitlab4j-api) 6.3.0.
[What the SDK covers](coverage.md) names every object and method; this page says where the SDK differs from gitlab4j
and why.

## How to read this page

- **Rule.** A gitlab4j method counts as offered when the SDK has a method that calls the same GitLab operation, not one
  with the same name. gitlab4j quirks are not copied: `getApprovalStatus` (returns the closes-issues list),
  `geProjectIssuesStatistics` (a typo), the hard-coded `owned=true` of `getCommits`, silent `null` returns and duplicated
  deprecated aliases.
- **What was compared.** The gitlab4j method lists of `ProjectApi`, `GroupApi`, `UserApi`, `IssuesApi`,
  `MergeRequestApi`, `PipelineApi`, `JobApi`, `CommitsApi`, `RepositoryApi`, `RepositoryFileApi`, `TagsApi` and 17
  smaller classes were read from the gitlab4j-api repository when the SDK was designed; the gitlab4j sources were not
  read again for this page. Each row says what its comparison was:
  - **compared with gitlab4j's method list**: the gitlab4j methods of that class were compared when the SDK was
    designed; they were not read again later. This is the label of every row below that is not "compared against the
    client's operations" or "not compared with gitlab4j's method list".
  - **compared against the client's operations**: the SDK was compared with the operations of the client
    (`gitlab-rest-client`), not with a gitlab4j method list; a gitlab4j method the client has no operation for is not
    named.
  - **not compared with gitlab4j's method list**: the operations were taken from the client's call list, so this page
    makes no claim about the methods of that class; see the `coverage.md` section named in the row.
- **Reasons.** A reason that cites "GitLab's API description" comes from the OpenAPI description the client is generated
  from (`openapi_v3.yaml`), not from a page of docs.gitlab.com. docs.gitlab.com is cited only for the pages that were
  really read; they are listed in [Deprecated by GitLab](coverage.md#deliberately-not-offered-deprecated-by-gitlab).

The reasons a method is not offered are one of: **deprecated** (GitLab marks it deprecated, so the SDK calls no such
operation), **the client cannot** (the client's call returns nothing, lacks a field or cannot decode the answer; each has a
[gap in the client](#gaps-in-the-client)), **no client operation**, **admin only, not offered** (instance and administrator
APIs wait for `sdk.admin()`), **out of scope**, or **not wrapped** (the client can do it and the SDK does not offer it; use
the client).

## Classes compared

| gitlab4j class | Comparison | Offered | Offered differently | Not offered, and why |
|---|---|---|---|---|
| `ProjectApi`, lists and account part | compared with gitlab4j's method list | list all projects with the client's filter (owned, starred, member, search, order); the personal and starred projects of a user; project users, ancestor groups and invited groups; events with a filter; star and unstar; languages; housekeeping; templates (list and load) | `invitedGroups()` lists the groups invited into the project (`GET /projects/{id}/invited_groups`); the ancestors are `groups()` | `stars()`: the client cannot. Search by the search API: not offered (see below). The instance and administrator calls: admin only, not offered |
| `ProjectApi`, settings part | not compared with gitlab4j's method list: the operations were taken from the client's call list | badges (list, load, add, preview, update, delete); push rules (Premium); access tokens (list, load, create, rotate, revoke); remote mirrors (list, load, add, update, sync, delete); the pull mirror (Premium: load, configure, update); approval rules (Premium: list, load, create, update, delete); the approval configuration; the avatar download; the markdown upload | none recorded | avatar upload: not wrapped (a multipart update the SDK does not wrap). Custom attributes: admin only, not offered. Starting a pull mirror: not wrapped (the client's payload is the pull-request event of GitHub). The public key of a remote mirror: the client cannot. Creating an access token with the Planner or Security Manager role: the client cannot. `approvals_before_merge` and `require_password_to_approve`: deprecated in GitLab's API description, readable only in `response()`. The `users` and `groups` fields of an approval rule: deprecated in GitLab's API description. The list and deletion of the uploads of a project: not wrapped |
| `GroupApi`, lists and account part | compared with gitlab4j's method list | list all groups with the client's filter; descendant groups; the groups invited into a group (`Group.invitedGroups()`) and the groups a group has been invited to (`Group.invitingGroups()`); the subgroups, projects, members, labels and variables are covered by the project and group objects | The two group relations are named by direction: `invitedGroups()` and `invitingGroups()` (docs.gitlab.com/api/groups, read: "List groups where the given group has been invited" for `/groups/:id/groups/shared`, "List invited groups in a group" for `/groups/:id/invited_groups`) | group search: not offered (see below). The administrator calls: admin only, not offered |
| `GroupApi`, settings part | not compared with gitlab4j's method list, as for `ProjectApi` | badges (list, load, add, preview, update, delete); push rules (Premium); access tokens (list, load, create, rotate, revoke); approval rules (Premium: list, create, update); the avatar download; the LDAP group links (Premium: list, add by CN or filter, delete); the SAML group links (Premium: list, load, add, delete) | the LDAP delete takes the provider with the CN or the filter | `transferProject`: admin only per GitLab's API description, not offered (`Project.transfer(namespace)` covers the other direction). Avatar upload and the uploads of a group: not wrapped. Custom attributes: admin only, not offered. Load and delete of a group approval rule: the client cannot. Access tokens with the Planner or Security Manager role: the client cannot. `deleteByCn` and `deleteByProviderAndCn` of the LDAP links: deprecated in GitLab's API description |
| `UserApi` | compared with gitlab4j's method list (the non-administrator part) | list users with the client's filter; load by id and by username; the signed-in profile; the SSH keys, email addresses and GPG keys of the signed-in account (list, add, delete); the associations count | `me.profile()` is the signed-in user | the administrator calls (create, modify, block, impersonation tokens, keys and emails of other users): admin only, not offered. GPG key revocation and the lookups of a single key: not wrapped. The memberships of a user (`GET /users/:id/memberships`): admin only, not offered (docs.gitlab.com/api/users, read: "You must be an administrator"); the client has `listMemberships`, so this is not a client gap |
| `IssuesApi` | compared with gitlab4j's method list | list for a project, a group and the instance (with the client's filters); load; create; update (also confidential, milestone, due date); remove the milestone (`IssueUpdate.clearMilestone()`, sends `milestone_id=0` per docs.gitlab.com/api/issues, read); delete; move; time estimate and spent time with their resets and the time statistics; links (list, load, create, delete); participants; closing and related merge requests | `closeIssue` is `Issue.close()` and `reopen()`; `assignIssue` is `update().assignees(...)` | issue statistics: the client cannot. Clearing a due date: the client cannot (its payload has no way to send null). Subscribe, unsubscribe, to-do, reorder, clone, metric images and user-agent details: not wrapped. The epic issue calls: deprecated (the epics REST API) |
| `MergeRequestApi` | compared with gitlab4j's method list | list for a project, a group and the instance (with the client's filters); load; create; update (also assignees, reviewers, milestone, squash, remove source branch, discussion lock, allow collaboration); remove the milestone (`MergeRequestUpdate.clearMilestone()`, `milestone_id=0` per docs.gitlab.com/api/merge_requests, read); close; reopen; merge; cancel the automatic merge; delete; rebase (asynchronous); approve and unapprove; approvals; the approval state and the approval rules of a merge request (Premium); the diffs; the diff versions; participants; the issues it closes; create a pipeline; pipelines and commits; create an approval rule with approver ids (`createApprovalRule(name, approvalsRequired, userIds, groupIds)`); time estimate and spent time with their resets and the time statistics | `getMergeRequestChanges` is `diffs()`; `acceptMergeRequest` is `merge(options)` | the `changes` endpoint: deprecated since GitLab 15.7 (confirmed on docs.gitlab.com, see the deprecated list in `coverage.md`). `rebase()` returns nothing: the client cannot decode GitLab's answer. Raw diffs: the client cannot (the call discards the body). Blocks, status checks, suggested reviewers, reviewer states, to-do, subscribe, unsubscribe, the merge ref, resetting the approvals and the related issues: not wrapped |
| `PipelineApi` | compared against the client's operations | list; load; create; retry; cancel; delete; the jobs of a pipeline; variables (`Pipeline.variables()`); the test report summary; trigger jobs; firing a pipeline with a trigger token (`Project.triggerPipeline`); create a pipeline with variables (`createPipeline(payload)` carries them) | `triggerJobs()` replaces the bridges operation | bridges: deprecated (the client marks `listBridges` deprecated). The full test report (`getTestReport`): not wrapped. Pipeline metadata update and latest pipeline: not wrapped, no reason recorded |
| `JobApi` | compared against the client's operations | list; load; retry; cancel; play; erase; the artifacts archive (to a `Path` or a stream); the artifact tree; keep and delete artifacts | none recorded | `Job.trace()`: the client cannot (it decodes the text as a job record). A single artifact file: the client cannot (the call returns nothing). Job-token parameters on the artifact calls: not wrapped |
| `CommitsApi` | compared with gitlab4j's method list | list with the client's filter; load; diffs; comments (list and add, also on a line); statuses (list, also filtered by ref, name and all, and add); a commit of several files (create, update, delete and move actions, text or binary); cherry-pick; revert; the merge requests and refs of a commit; the signature | `getCommitsStream` is `commits(filter)`; `getCommit` is `commit(sha)` (empty on 404) | the `chmod` action, `start_branch`, `start_project`, `force`, `author_name` and `author_email` of a multi-file commit, the commit sequence, a dry run or a custom message for a cherry-pick or revert, and filtering statuses by stage, pipeline or order: not wrapped (the client has the status filter; a status can still carry a pipeline through `createStatus(payload)`). Whether GitLab accepts the multipart form of a multi-file commit is covered by unit tests against recorded responses; not checked against a live GitLab instance |
| `RepositoryApi` | compared with gitlab4j's method list | branches (list, load, create, protect, unprotect, delete, delete merged); tags; tree (path, ref, recursive); compare (straight or from the merge base); contributors; merge base; changelog notes | none recorded | raw blob and archive download: the client cannot (the raw file download is offered). Changelog creation: the client cannot. Batch reads, changed paths, diverging commits, diff stats and repository health: not wrapped |
| `RepositoryFileApi` | compared with gitlab4j's method list | get a file at a ref (text or bytes); create; update; delete (text or binary); blame of the whole file or of a line range; the raw file download to a `Path` or a stream (`Project.downloadFile(path, ref, ...)`, `RepositoryFile.raw(...)`; the client's streaming `getRaw`) | none recorded | file metadata without the content (`RepositoryFile.info()`): the client cannot. |

## Classes not compared method by method

These were not compared with the gitlab4j methods one by one, so no count of covered methods is claimed. The SDK does offer the area; the `coverage.md` section says what it holds.

| gitlab4j class | Where the SDK covers the area |
|---|---|
| `TagsApi` | `Project.tags(...)` and the protected tags; `code` and `protection` |
| `LabelsApi` | project and group labels, subscriptions; `issues` |
| `NotesApi` | notes of issues and merge requests; `issues` and `mergerequests` (snippet and epic notes are not offered) |
| `MilestonesApi` | `milestones` |
| `ReleasesApi` | `releases` |
| `EnvironmentsApi` | `environments` |
| `DeploymentsApi` | `environments` |
| `DeployKeysApi` | `deploy` (project deploy keys; no instance-level deploy keys) |
| `DeployTokensApi` | `deploy` (project and group deploy tokens) |
| `ProtectedBranchesApi` | `protection` |
| `DiscussionsApi` | `discussions` (commit, snippet and epic discussions are not offered) |
| `AwardEmojiApi` | `reactions` (snippet and epic-note reactions are not offered) |
| `RunnersApi` | `runners` (registration and instance-level administration are not offered) |
| `SnippetsApi` | `snippets` |
| `WikisApi` | `wikis` |
| `PackagesApi` | `packages` |
| `ContainerRegistryApi` | `registry` |
| `AuditEventApi` | `audit` (project and group; the instance events are an administrator API) |

## Areas of gitlab4j-api the SDK does not offer

| Area | Why |
|---|---|
| Instance and administrator APIs: user administration, impersonation tokens, application settings, license, health check | admin only, not offered |
| Custom attributes of users, projects and groups | admin only, not offered |
| Issue boards | out of scope; not compared further |
| Epics | deprecated: the REST API is deprecated in GitLab 17.0 (docs.gitlab.com/api/epics, read when the SDK area was written) |
| Vulnerabilities and vulnerability findings | deprecated, or in the process of being deprecated (docs.gitlab.com, read when the SDK area was written) |
| Search | the client cannot: its search calls return nothing, so the result type is unknown |
| Avatar upload | not wrapped (a multipart update of a project or group) |
| A user's memberships | admin only, not offered (docs.gitlab.com/api/users, read); the client has `GitLabUsersApi.listMemberships` |

## Gaps in the client

Each of these is something the client (`gitlab-rest-client`) lacks or types differently. The SDK method named is not
offered, or behaves as described, until the client changes.

| What the client lacks | Effect in the SDK |
|---|---|
| the three issue statistics calls return nothing (no response schema in the description) | `issuesStatistics(filter)` on `Project`, `Group` and `GitLabSdk` not offered |
| no typed answer for the rebase (`{"rebase_in_progress": true}`, 202) | `MergeRequest.rebase()` returns nothing |
| only the raw blob, the repository archive and the merge request raw diff calls return nothing (their bodies are discarded). The raw FILE download is not a gap: the client's `getRaw` streams to a `Path` or an `OutputStream` | `rawBlob`, `archive` and the raw diff not offered; the raw file is offered (`Project.rawFile`, `RepositoryFile.raw`) |
| the changelog creation payload has no `version`, which GitLab requires | changelog creation not offered |
| no file metadata call: `head` and `headBlame` return only a boolean | `RepositoryFile.info()` not offered |
| `createCommits` takes only a multipart body; no typed JSON payload with `actions` (a conditional need: only if GitLab rejects the multipart form) | `newCommit` sends form fields; covered by unit tests against recorded responses, not checked against a live GitLab instance |
| `GET /projects/{id}/starrers` is decoded as bare users, but GitLab documents `starred_since` and a nested `user` | `Project.stars()` not offered |
| nothing: the client types every template answer as `GitLabTemplate` (`name`, `content`) | `Project.template` returns it |
| deleting an email and a GPG key returns nothing and does not map 404, unlike an SSH key | a gone email or GPG key fails with the client's exception on `delete()` |
| `star` and `unstar` can answer 304 per the description; how the client treats an empty 304 body is unchecked | `star()` and `unstar()` may fail for a project that is already in that state |
| the access token response enums lack `PLANNER` and `SECURITY_MANAGER`, though the create enums have them | `createAccessToken` refuses those two roles; listing such a token may fail to decode |
| no operation to load or delete a single group approval rule | `GroupApprovalRule` has no `refresh()` or `delete()`; `Group` has no `approvalRule(id)` |
| `GET /projects/{id}/remote_mirrors/{id}/public_key` returns nothing | the public key of a remote mirror cannot be read |
| the installed client jar types `protectedBranches` of a group approval rule as one object, while the description and the client source have a list (the jar is older than the source) | a group rule with protected branches may fail to decode until the client is rebuilt and installed |
| note, no change needed: `POST /projects/{id}/mirror/pull` is typed with a GitHub-style pull-request payload | `updatePullMirror` uses the `PUT` call; starting a pull is not offered |
| `GitLabRemoteMirror` and `GitLabPullMirror` print the address, which can carry credentials, in `toString()` | the SDK objects print nothing; `response()` returns the client record, whose `toString()` prints it |
| `getTrace` returns a job record although `/trace` is plain text | `Job.trace()` not offered |
| the single artifact call returns nothing (the body is discarded) | a single artifact file not offered |

## Totals

The counts are of the rows of this page, not of methods. No method count is claimed: the gitlab4j method lists were not
re-read for this page.

| | Count |
|---|---|
| gitlab4j classes in the tables | 28 |
| classes compared (`ProjectApi` and `GroupApi` only for their lists and account part) | 10: 8 with gitlab4j's method list, 2 against the client's operations (`PipelineApi`, `JobApi`) |
| settings part of `ProjectApi` and `GroupApi`, not compared with gitlab4j's method list | 2 rows |
| classes not compared method by method | 18 |
| gaps in the client | 18 |
