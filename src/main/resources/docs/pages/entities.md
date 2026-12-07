# Entities

Data structures returned by the requests. Request output tables link here instead of repeating the
full field list.

## Created Issue
The Jira issue created by [Create Issue](pages/CreateIssue.md). Primary key: **Key**. Not searchable —
this extension has no entity-search capability.

| Field | Type | Description |
|---|---|---|
| Id | Text | Numeric Jira issue id. |
| Key | Text | Human-readable issue key, e.g. `ENG-123`. |
| Browse Url | Text | Link that opens the issue directly in Jira. |
