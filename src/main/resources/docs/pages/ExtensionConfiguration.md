# Configuration

The extension is configured through the **Setup** tab in Krista, and through the **Authentication**
tab (see [Authentication](pages/Authentication.md)) for the per-user Jira sign-in. Configuration is
stored per-invoker — each invoker keeps its own independent connection.

## Setup tab fields

| Field | Required | Default | Description |
|-------|----------|---------|-------------|
| Jira Site URL | No | -- | Your Jira Cloud site, e.g. `https://yourcompany.atlassian.net`. Only needed for the Basic (email + API token) credential mode; OAuth 2.0 resolves the site automatically. |
| Account Email | No | -- | Atlassian account email. Only needed for the Basic credential mode. |
| API Token | No (secured) | -- | Atlassian API token, pasted from `id.atlassian.com/manage-profile/security/api-tokens`. Only needed for the Basic credential mode. |
| OAuth Client ID | No | -- | Your own Atlassian OAuth 2.0 (3LO) app's Client ID. Needed for "Your Own Credentials" OAuth mode. |
| OAuth Client Secret | No (secured) | -- | Your own Atlassian OAuth 2.0 (3LO) app's Client Secret. Needed for "Your Own Credentials" OAuth mode. |

These fields are provided by `krista-atlassian-sdk` and cover all three Atlassian credential modes in
one extension (Basic, OAuth 2.0 2LO service account, and OAuth 2.0 3LO interactive). This sample is
built and tested around the **interactive, per-user OAuth 2.0 (3LO)** mode — see
[Authentication](pages/Authentication.md).

## Required vs optional

No Setup-tab field above is individually required — which ones you need depends entirely on which
credential mode you pick on the **Authentication** tab. Run **Test Connection** (Setup area) after
configuring to confirm the chosen mode actually works.

## Notes

- Each user who wants to create issues as themselves signs in via the Authentication tab's "Authorize"
  button — this is the "Authenticate as User" / 3LO model, not a single shared service account.
