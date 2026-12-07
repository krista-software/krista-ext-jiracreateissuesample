# Test Connection

## Overview
Validates connectivity and authentication against Jira Cloud by calling `GET /rest/api/3/myself`.

## Request Details
- **Area**: Setup
- **Type**: QUERY_SYSTEM
- **External API**: `GET /rest/api/3/myself`
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
None.

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Success | Boolean | `true` if Jira accepted the request. |
| Message | Text | The connected account's display name on success, or an actionable error on failure. |

## Example
**Input**: (none)
**Output**: Success = `true`, Message = `Connected to Jira as Jane Doe.`

## Error Handling
- Reports the same connectivity/scope errors as [Create Issue](pages/CreateIssue.md) (401/403/404/429),
  surfaced in **Message** rather than thrown, since this request's whole purpose is to report failures
  without crashing.
