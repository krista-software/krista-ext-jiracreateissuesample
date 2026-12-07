package app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample;

import app.krista.extension.authorization.RequestAuthenticator;
import app.krista.extension.executor.Invoker;
import app.krista.extension.impl.anno.Extension;
import app.krista.extension.impl.anno.Field;
import app.krista.extension.impl.anno.InvokerRequest;
import app.krista.extension.impl.anno.Java;
import app.krista.extension.impl.anno.StaticResource;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.auth.JiraCreateIssueSampleAttributes;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.auth.JiraCreateIssueSampleRequestAuthenticator;

import javax.inject.Inject;
import java.util.Map;

/**
 * JiraCreateIssueSample extension entry point.
 *
 * Pattern E (Atlassian): auth lifecycle and the Authentication/Audit tabs come from
 * krista-atlassian-sdk via {@link JiraCreateIssueSampleAttributes} / the auth package — this class
 * only declares the five standard credential fields and wires the lifecycle hooks, per
 * adding-krista-atlassian-tabs/SKILL.md Trap 10.
 */
@Field.Text(value = JiraCreateIssueSampleAttributes.AUTH_TOKEN, isSecured = true, required = false)
@Field.Text(value = JiraCreateIssueSampleAttributes.USER_NAME, required = false)
@Field.Text(value = JiraCreateIssueSampleAttributes.HOST_URL, required = false)
@Field.Text(value = JiraCreateIssueSampleAttributes.CLIENT_ID, required = false)
@Field.Text(value = JiraCreateIssueSampleAttributes.CLIENT_SECRET, isSecured = true, required = false)
@Extension(name = "JiraCreateIssueSample", version = "1.0.0", jaxrsId = "jiracreateissuesample",
        description = "Creates a new Jira Cloud issue via the Jira Cloud REST API v3, authenticating as the connected user (OAuth 2.0 3LO).")
@StaticResource(path = "docs", file = "docs")
@Java(version = Java.Version.JAVA_21)
public final class JiraCreateIssueSampleExtension {

    private final Invoker invoker;
    private final JiraCreateIssueSampleAttributes attributes;
    private final JiraCreateIssueSampleRequestAuthenticator requestAuthenticator;

    @Inject
    public JiraCreateIssueSampleExtension(Invoker invoker, JiraCreateIssueSampleAttributes attributes,
                                           JiraCreateIssueSampleRequestAuthenticator requestAuthenticator) {
        this.invoker = invoker;
        this.attributes = attributes;
        this.requestAuthenticator = requestAuthenticator;
    }

    /**
     * Setup-tab tabs. "jiracreateissuesample" is this extension's jaxrsId — a custom jaxrsId is never
     * auto-prefixed with "rest/", so every tab URL below must carry it explicitly (adding-krista-
     * atlassian-tabs/SKILL.md Trap 1).
     */
    @InvokerRequest(InvokerRequest.Type.CUSTOM_TABS)
    public Map<String, String> customTabs() {
        return Map.of(
                "Documentation", "static/docs",
                "Authentication", "jiracreateissuesample/sdk/auth/",
                "Jira Audit", "jiracreateissuesample/sdk/audit/");
    }

    @InvokerRequest(InvokerRequest.Type.VALIDATE_ATTRIBUTES)
    public void validateAttributes(Map<String, Object> connectionAttributes) {
        attributes.setAttributes(connectionAttributes);
        attributes.validateAttributes(connectionAttributes);
    }

    /** Setup-tab Test Connection hook — checks already-saved config. Distinct from the Authentication
     * tab's own Test Connection, which checks the candidate/not-yet-saved form data. */
    @InvokerRequest(InvokerRequest.Type.TEST_CONNECTION)
    public void testConnection() {
        attributes.runTestConnection(invoker.getAttributes());
    }

    @InvokerRequest(InvokerRequest.Type.INVOKER_UPDATED)
    public void attributesUpdated(Map<String, Object> oldAttributes, Map<String, Object> newAttributes) {
        attributes.update(newAttributes);
    }

    @InvokerRequest(InvokerRequest.Type.AUTHENTICATOR)
    public RequestAuthenticator getRequestAuthenticator() {
        return requestAuthenticator;
    }
}
