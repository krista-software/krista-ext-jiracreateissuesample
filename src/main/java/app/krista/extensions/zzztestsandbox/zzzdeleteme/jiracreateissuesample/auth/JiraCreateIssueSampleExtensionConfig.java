package app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.auth;

import app.krista.sdk.atlassian.config.AtlassianProduct;
import app.krista.sdk.atlassian.registry.annotations.AtlassianExtension;
import app.krista.sdk.atlassian.registry.annotations.OAuthScope;

/**
 * Registry metadata for the krista-atlassian-sdk (read by the SDK's own auth/api/metadata endpoint,
 * never by the tab bar itself — the tabs still need customTabs() + the Application wiring, Trap 0).
 * Intentionally empty: every behavior is expressed as annotations. Scopes here MUST mirror
 * {@link JiraCreateIssueSampleService#scopes} exactly (Trap 2 / Trap 3).
 */
@AtlassianExtension(
        extensionType = "jira",
        product = AtlassianProduct.JIRA,
        jaxrsId = JiraCreateIssueSampleService.JAXRS_ID,
        displayName = "JiraCreateIssueSample")
@OAuthScope(value = "read:jira-user", description = "Identify the connected Jira account.",
        catalogRequests = {"Test Connection"})
@OAuthScope(value = "read:jira-work", description = "Read project and issue-type metadata.",
        catalogRequests = {"Test Connection"})
@OAuthScope(value = "write:jira-work", description = "Create a new Jira issue.",
        catalogRequests = {"Create Issue"})
@OAuthScope(value = "offline_access", description = "Keep the connection authorized via a refresh token.",
        catalogRequests = {})
public final class JiraCreateIssueSampleExtensionConfig {
    private JiraCreateIssueSampleExtensionConfig() {
    }
}
