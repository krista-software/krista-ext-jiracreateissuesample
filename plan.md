# JiraCreateIssueSample — Implementation Plan

## Summary

A minimal Krista Global Catalog extension for **Atlassian Jira Cloud**, scoped to exactly one catalog
request: **Create Issue**, which calls the Jira Cloud REST API v3 endpoint `POST /rest/api/3/issue`.
Each user authenticates with their own Atlassian account (OAuth 2.0, 3-legged / interactive). The
request is also exposed to the Krista AI assistant (`tool = true`) so it can be invoked from agentic
chat. Nothing beyond this one request is in scope.

| | |
|---|---|
| Extension name (module) | `jiracreateissuesample` |
| Title | `JiraCreateIssueSample` |
| Version | `1.0.0` |
| Package | `app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample` |
| Ecosystem | ZZZ Test Sandbox |
| Domain | ZZZ Delete Me |

## Area: Issue

| Request | Inputs | Output | External endpoint | Reused / New |
|---|---|---|---|---|
| Create Issue | `projectKey` (Text, required), `summary` (Text, required), `description` (Text, optional), `issueType` (Text, required) | `Entity(CreatedIssue)` | `POST https://api.atlassian.com/ex/jira/{cloudId}/rest/api/3/issue` | **New** |

`tool = true` on Create Issue — callable from the Krista AI assistant (MCP).

Build-time note: Jira API v3 requires the `description` field as an Atlassian Document Format (ADF)
node, not plain text. The plain-text `description` input is wrapped into a minimal
`{"type":"doc","version":1,"content":[{"type":"paragraph","content":[{"type":"text","text":"..."}]}]}`
node before the call. The response's `self` URL is the REST API URL, not a browsable one; the entity's
`browseUrl` is derived as `{jiraSiteUrl}/browse/{key}` using the site URL resolved during OAuth/cloudId
lookup.

## Entities

| Entity | Fields | Reused / New |
|---|---|---|
| `CreatedIssue` | `id` (Text), `key` (Text), `browseUrl` (Text) | **New** |

## Authentication — Pattern E (Atlassian SDK)

The wizard's confirmed authentication answer was **`oauth2-interactive`** (Krista pattern C by the
default mapping). Per `krista-extension-builder` SKILL.md's AUTH DECISION table, **Atlassian products
(Jira/Confluence/Bitbucket/JSM) are always implemented with Pattern E — the `krista-atlassian-sdk` —
regardless of the wizard's auth-type answer**, the same non-negotiable override that applies to
Microsoft products and Pattern D. This is not a conflict with the user's selection: Pattern E's OAuth
2.0 3-legged flow *is* the interactive, per-user authentication the user asked for — it is simply
implemented via the dedicated, shipping SDK (which also provides the Authentication + Audit Dashboard
tabs out of the box) instead of a hand-rolled Pattern C `RequestAuthenticator`/ScribeJava
implementation. Hand-rolling Pattern C here is explicitly called out in the skill as the exact mistake
that ships a Jira extension with no Authentication/Audit tab, so Pattern E is used.

What this means concretely:
- Each user connects their own Atlassian account via the standard consent screen (3LO) — no shared
  service account.
- The extension gets an **Authentication tab** and an **Audit Dashboard tab** for free from the SDK
  (`adding-krista-atlassian-tabs` skill), plus a required root `/callback` resource for the
  own-credentials OAuth redirect.
- Likely OAuth scopes: `write:jira-work` (create the issue), `read:jira-work` (resolve project/
  issue-type metadata if needed), `offline_access` (refresh token).

## Capabilities

| Capability | Enabled | Notes |
|---|---|---|
| Entity search | No | Single write-only request; no searchable domain object |
| Webhooks / WAIT_FOR_EVENT | No | Not in scope |
| MCP (`tool = true`) | **Yes** | Create Issue is agent-callable |
| Solutions tab | No | Not in scope |
| File handling | No | No binary/attachment operations |

## Domain reuse

`domain-catalog.json` reported `"found": false` for ZZZ Test Sandbox / ZZZ Delete Me — this
ecosystem/domain is brand new, so there was nothing published to check for overlap against. The
`Create Issue` request and the `CreatedIssue` entity are both built fresh; no domain-reuse review
question was needed.

## Placeholder IDs — must replace before deploy

- **Flagged: `extension.placeholderIds = true`.** "ZZZ Test Sandbox" / "ZZZ Delete Me" are a new
  ecosystem/domain with no real Krista-registered `@Domain` id / `ecosystemId` / `ecosystemVersion` yet
  available. The build will mint stable placeholder UUIDs so the code compiles, but **this extension
  will not bind to the real Krista catalog until those are swapped for the actual registered values**
  (or the domain is registered for real, if "ZZZ Test Sandbox" / "ZZZ Delete Me" is meant to stay a
  disposable sandbox domain, that's a decision for whoever deploys this, not this build).
