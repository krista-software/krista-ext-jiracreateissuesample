# Overview

JiraCreateIssueSample connects Krista to Atlassian Jira Cloud via the Jira Cloud REST API v3. It is
deliberately minimal: one capability, one catalog request. Use it to create a new Jira issue directly
from Krista workflows and agents, authenticating as the connected user's own Jira account.

## Use cases

- **Create Issue** — file a new Jira issue (project, summary, description, issue type) and get back
  its issue key and a link that opens it directly in Jira.

## What you can do

The extension exposes 1 business request (plus the standard Setup-area Test Connection / Health
Check) — see [Supported Requests](pages/supported-requests.md) for the full list, or the sidebar for
the request's detailed page.

## Before you start

1. Obtain credentials — see [Authentication](pages/Authentication.md).
2. Configure the Setup tab — see [Configuration](pages/ExtensionConfiguration.md).
3. Run **Test Connection** (Setup area) to verify connectivity.
