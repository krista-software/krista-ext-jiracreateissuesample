# Create Issue

## Overview
Creates a new issue in Atlassian Jira Cloud and returns its issue key and a link that opens it
directly in Jira. This is the one business capability this extension provides.

## Request Details
- **Area**: Issue
- **Type**: CHANGE_SYSTEM
- **External API**: `POST /rest/api/3/issue`
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
| Parameter | Type | Required | Description |
|---|---|---|---|
| Project Key | Text | Yes | The Jira project's key, e.g. `ENG`. |
| Summary | Text | Yes | The issue's one-line summary/title. |
| Description | Paragraph | No | Free-text description; wrapped into Jira's Atlassian Document Format (ADF) automatically. Omitted from the request entirely if left blank. |
| Issue Type | Text | Yes | The issue type name as configured in the target project, e.g. `Task`, `Bug`, `Story`. |

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Issue | Entity(Created Issue) | The created issue — see [Entities](pages/entities.md). |
| Success | Boolean | `true` if the issue was created. |
| Error Message | Text | Present only when `Success` is `false`. |

## Example
**Input**: Project Key=`ENG`, Summary=`Fix the login redirect`, Description=`Users land on a 404 after SSO`, Issue Type=`Bug`
**Output**: Issue = `{ Id: "10042", Key: "ENG-123", Browse Url: "https://yourcompany.atlassian.net/browse/ENG-123" }`, Success = `true`

## Error Handling
- **400 Bad Request** — the project key, issue type, or a required field is invalid; the error message
  includes Jira's own field-level detail (e.g. "issuetype: valid issue type is required").
- **401 Unauthorized** — the connection's credentials are missing or expired; re-authorize on the
  Authentication tab.
- **403 Forbidden** — the connected account is missing a required OAuth scope (see
  [Authentication](pages/Authentication.md)).
- **404 Not Found** — the project key does not exist or the connected account cannot see it.
- **429 Too Many Requests** — Jira rate-limited the request; retry after a short delay.
- If the connected user's token is missing or expired, the platform prompts for re-authorization rather
  than this request failing silently.
