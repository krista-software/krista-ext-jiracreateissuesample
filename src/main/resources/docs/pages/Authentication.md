# Authentication

JiraCreateIssueSample authenticates with **OAuth 2.0, interactive (3-legged / authorization code)** —
each user connects their own Atlassian account through Jira's standard sign-in and consent screen,
rather than a single shared service account. This is implemented on `krista-atlassian-sdk`, which also
supports Basic (email + API token) and OAuth 2.0 2LO (service account) as admin-selectable fallbacks,
but this extension is built and tested around the per-user 3LO flow.

## Obtaining credentials

1. In the [Atlassian Developer Console](https://developer.atlassian.com/console/myapps/), create an
   OAuth 2.0 (3LO) app (or reuse one you already manage).
2. Add the scopes this extension needs (see **Required scopes** below) under the app's Permissions tab.
3. On the extension's **Authentication** tab, choose "Your Own Credentials", paste the app's Client ID
   and Client Secret, and copy the callback/redirect URL the tab shows into the app's
   Authorization → OAuth 2.0 (3LO) → Callback URL field in the Developer Console.
4. Click **Authorize** and sign in with the Jira account that should create issues.

## Required scopes / permissions

| Scope | Why it's needed |
|---|---|
| `write:jira-work` | Create the issue (Create Issue — `POST /rest/api/3/issue`) |
| `read:jira-work` | Resolve project/issue-type metadata used while diagnosing Test Connection |
| `read:jira-user` | Identify the connected account (Test Connection) |
| `offline_access` | Keep the connection authorized via a refresh token, without re-prompting for sign-in on every access-token expiry |

## Verifying

Run **Test Connection** in the Setup area. A successful result calls `GET /rest/api/3/myself` and
reports back the connected account's display name — confirming both connectivity and that the scopes
above are actually granted, not just that a token was acquired. A failure returns an actionable
message (e.g. missing scope, expired/invalid token).
