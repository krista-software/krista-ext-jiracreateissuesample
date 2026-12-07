# Release Notes

- **Developer Name** : Extension Builder (connector-agent)
- **Krista Service APIs Java** : 1.0.126
- **Global Catalog Version** : Not Available

## v1.0.0 (December 2026)

Initial release — a minimal, single-request Jira Cloud integration.

### New Features
* **Create Issue** — create a new Jira Cloud issue (project, summary, description, issue type) and get
  back its issue key and a browsable link, authenticating as the connected user (OAuth 2.0 3LO).
* Exposed to the Krista AI assistant (`tool = true`) so it can be invoked from agentic chat.

### Resolved Bugs
* Not Available

### Dependency Updates
* Not Available

### Known Issues
* Not Available

### Limitations and Caveats
* Scope is deliberately minimal — exactly one catalog request, one entity, no entity search, no
  webhooks, no Solutions tab.
* Requires the connected Atlassian account to hold `write:jira-work` (and `read:jira-work` /
  `read:jira-user` for Test Connection) in the target Jira site.
