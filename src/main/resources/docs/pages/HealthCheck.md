# Health Check

## Overview
Reports the extension's own JVM health (heap usage). Does not call Jira — use
[Test Connection](pages/TestConnection.md) to check Jira connectivity itself.

## Request Details
- **Area**: Setup
- **Type**: CHANGE_SYSTEM
- **External API**: none (internal JVM metrics only)
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
None.

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Is Healthy | Boolean | `true` when the extension process is running normally. |
| Heap Used MB | Number | Current JVM heap usage, in megabytes. |
| Details | Text | `OK`, or a short note if unhealthy. |

## Example
**Input**: (none)
**Output**: Is Healthy = `true`, Heap Used MB = `128`, Details = `OK`
