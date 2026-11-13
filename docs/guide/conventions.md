# Conventions in detail

All objects behave the same way, so you learn them once. [Conventions](../../README.md#conventions) in the README is the short form.


- Objects are **immutable**. An operation returns a new object; the old one keeps its old state.
- A method returns an **SDK object** wherever the SDK has a class for what GitLab names, and the client's record only
  where it has none: enums, filters, payloads and value records such as a diff, an event or a namespace. A user, a
  commit or a job that a response only names (an assignee, an approver, a reaction's author, a schedule's owner, the
  commits of a comparison, the jobs of a runner) is a **handle**: it makes no request and holds its identity (a user's
  id and username; a commit's SHA, title, message and creation time; a job's id, name, status, stage, pipeline and
  creation time). `find()` loads the rest; `response()` and the fields it does not hold throw `IllegalStateException`.
  The other fields of the summary stay in the `response()` of the object that named it, or in the client's own call. A group a response names is a group handle. A milestone a response names (of an issue, a
  merge request or a release) carries all its fields, so it is a loaded `Milestone` or `GroupMilestone`, typed as
  `AnyMilestone`. Two methods keep the client's records: `Pipeline.variables()` returns `GitLabCiVariable` records,
  since pipeline variables are not project variables, and `Pipeline.triggerJobs()` returns `GitLabCiBridge` records,
  since the job API is not confirmed to serve bridges.
- A **project or group** is a `String`: its numeric id or its path, as in the client (`my-group/my-project`). Every object
  returned by create, update or transfer of a project or group (`ProjectDraft.send()`, `GroupDraft.send()`,
  `ProjectUpdate.send()`, `GroupUpdate.send()`, `transfer(...)`, and also `fork(...)`) is addressed by its numeric id
  afterwards. Issues and merge requests are addressed by their `iid`, the number within the project.
- A **lookup** (`project.issue(42)`, `sdk.user(7)`, `project.file("README.md", "main")`) returns an `Optional`, empty
  when GitLab answers 404. A lookup in an area that can be unavailable (wikis, audit events) is empty
  when GitLab answers 404 (expected in some cases where the feature is not available); a 403 or the client's
  `GitLabTierException` passes through.
- A **list** is a lazy, single-use `Stream`. Pages are fetched as you consume it, so `limit(...)` stops further
  requests; a transport failure during iteration is an `UncheckedIOException`.
- **Several fields at once** go through `update()`: `issue.update().title("New").labels(List.of("bug")).send()` sends
  one request with only the fields you set. `send()` with nothing set throws `IllegalStateException`. Projects, groups,
  members, webhooks, variables, environments, pipeline schedules, schedule variables and triggers, runners, deploy keys,
  issues, merge requests, labels, group labels, milestones, releases, release links, draft notes, wiki pages, snippets
  and personal snippets have an `update()`.
- **State changes** that are not fields are methods on the object: `close()`, `reopen()`, `merge()`, `approve()`,
  `retry()`, `cancel()`, `protect()`.
- A `ProjectPackage` and a `RegistryRepository` find their project through the `project_id` of their response: from a
  project list `project()` is that project, from a group list it is a handle of the project named by the
  `project_id`; neither makes a request, as for `Deployment`, `Milestone` and `MergeRequest`. A response without a
  project id makes `project()` and the calls that need the project (`files()`, `tags()`, `delete()`, and the
  `download` and `delete` of their files and tags) throw `IllegalStateException`.
- A `Reaction` and a `Runner` are the objects **without parent navigation**. A
  `Wiki`, a `ProjectSnippets`, a `PersonalSnippets`, a `Dependencies` and an `AuditEvents` are area handles (one
  accessor per owner: `project.wiki()`, `group.wiki()`, `project.snippets()`, `sdk.snippets()`,
  `project.dependencies()`, `project.auditEvents()`, `group.auditEvents()`; the accessor and the `forProject(...)`,
  `forGroup(...)` and `forSdk(...)` factories make no request) with neither `response()` nor parent navigation;
  wiki pages return their wiki from `wiki()`, a `Snippet`, a `PersonalSnippet` and a `Dependency` return their handle from `snippets()` or `dependencies()`, a `Snippet` and a `Dependency` also their project from `project()`, and
  an `AuditEvent` returns its `AuditEvents` from `auditEvents()`.
  One class serves issues, issue notes, merge requests and merge request notes, so a `Reaction` has no `issue()` or
  `mergeRequest()`; `refresh()` and `delete()` use the owner it was made on. One class serves instance, group and
  project runners, and a runner can be enabled in several projects, so a `Runner` has no `project()` or `group()`;
  `update()`, `delete()` and the other calls use the global runner id.
- **Same-key CI/CD variables** of different environment scopes: a project `Variable` names its own scope in
  `refresh()`, `update()` and `delete()`; a `GroupVariable` cannot, because the client does not offer the scope filter
  on the group operations (GitLab documents one), so same-key group variables of different scopes cannot be told apart
  through the SDK.
- **Dates** are `LocalDate`s where GitLab means a date (milestone `dueDate()` and `startDate()`, member `expiresAt()`),
  and a milestone date is sent as `yyyy-MM-dd`. A milestone date is empty when GitLab sends none.
- `refresh()` reloads an object and throws `IllegalStateException` when it is gone. An object has it when the API can
  load that one object again by an id; a value, a response that is returned once (a created token), and a record the API
  can only reach through its owner (an access request, a package file, a dependency) have none. A commit and an audit
  event do not change, so they have none either. Where the API has a lookup, load these again through it
  (`project.file(path, ref)`, `mergeRequest.approvals()`).
- Where GitLab's list returns a smaller record than a single lookup (merge requests, pipelines, commits, the forks of a
  project, the projects and subgroups of a group, and the issues and merge requests of a milestone), the SDK loads each
  item with one more request as the stream reaches it. The Javadoc says so, and `limit(...)` bounds the cost. An item
  that is gone before it is loaded is skipped.
- A field that GitLab may leave out is an `Optional` (`issue.description()`, `mergeRequest.targetBranch()`,
  `releaseLink.type()`).
- A **state, status, type or level** is the REST client's enum (`issue.state()`, `pipeline.status()`, `job.status()`,
  `member.accessLevel()`). The client maps a value it does not know to its `UNRECOGNIZED` constant, which is left to the
  caller; a method that writes takes the enum of its own operation.
- **Flags** that GitLab may leave out read as `false` (`approvals.isApproved()`, `approvals.userHasApproved()`,
  `dependency.isMalware()`). A setter that names a boolean API field is called by that field (`isProtected(boolean)` on
  variable updates).
- **Text content** of a file is sent and read as UTF-8: `project.createFile(path, content, message, branch)` and
  `file.text()`. `file.bytes()` returns the exact bytes, including those of a binary file.
- **Clearing a field** is a separate `clear...()` method where the client's payloads distinguish an omitted field from a
  cleared one: the update builders use its tri-state `OptionalNull` to send JSON `null` (`clearExpiresAt()` on member
  updates, `clearKubernetesNamespace()`, `clearFluxResourcePath()` and `clearClusterAgentId()` on environment updates).
  A `clear...()` call counts as a change, and for one field the last call wins. Elsewhere `null` cannot be sent, so a
  milestone date or a draft-note position cannot be cleared. GitLab's documentation does not say whether it then clears the value.
- **An empty string is sent as given** (`description("")` on an update builder, and `clearDescription()` on issue and
  project updates, which sends one); GitLab's documentation does not say whether it then clears the value.
- **No deprecated GitLab operation or parameter** is offered: the SDK has no epics, vulnerabilities or vulnerability
  findings, never sends the `content` and `file_name` parameters of a snippet, and never pages audit events by offset.
  [What the SDK covers](coverage.md#deliberately-not-offered-deprecated-by-gitlab) gives the reasons.
- Every object whose response has `createdAt` or `updatedAt` has an accessor of the same name that returns an
  `Optional<Instant>`, empty when GitLab leaves the time out; `Commit.createdAt()` converts the client's
  `OffsetDateTime`. The `iid` of an issue or a merge request is a `long`.
- `IOException` and the client's `GitLabApiException` pass through unchanged.
- A call that needs a tier your instance lacks fails in the client's tier guard when you configured the tier on the
  client; the SDK adds no tier logic of its own.

## Secrets

These values are credentials. Store them in a secret store and never log them:

- the secret of a new deploy token: `token()`, and the `token()` of its `response()`;
- the token you set on a webhook: `update().token(...)`;
- the token of a pipeline trigger: `PipelineTrigger.token()`;
- the registration and authentication tokens of runners: `GitLabCiResetTokenResult.token()`, and the `runners_token`
  in the `response()` of a project or a group;
- the value of a CI/CD variable: `Variable.value()`, `GroupVariable.value()`, `ScheduleVariable.value()` and
  `update().value(...)`.

The `response()` of a job, of a pipeline and of a project can carry URLs and variables of your instance; log what you
need, not the whole record. The artifacts of a job, the files of a package and the images of the container registry can
carry credentials too.

No SDK object overrides `toString()` to print a response: only `WikiPageChanges` and the snippet `FileChange` do, and
they hold file text. So an object prints no secret, and the client's records print a secret as redacted.
