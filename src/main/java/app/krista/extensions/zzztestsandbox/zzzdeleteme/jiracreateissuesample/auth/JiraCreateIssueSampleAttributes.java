package app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.auth;

// NOTE ON PACKAGE PATHS: adding-krista-atlassian-tabs/SKILL.md gives krista-atlassian-sdk class names
// and usage verbatim, but only ONE fully-qualified path is stated explicitly in the skill text itself —
// the ServiceLoader descriptor interface, "app.krista.sdk.atlassian.registry.AtlassianExtensionDescriptor"
// (see JiraCreateIssueSampleExtensionDescriptor). Every other SDK import below (BaseAtlassianAttributes,
// CredentialFieldNames, etc.) is inferred by analogy with that one confirmed path and with the parallel,
// fully-shown microsoft-auth-sdk package structure (app.krista.sdk.msauth.*) in
// adding-krista-msauth-tabs' templates. Per the skill's own advice, verify these against the real
// krista-atlassian-sdk jar (`javap -p -v -cp <jar> <class>`) before relying on this in production.
import app.krista.extension.executor.Invoker;
import app.krista.ksdk.context.AuthorizationContext;
import app.krista.ksdk.context.RequestContext;
import app.krista.sdk.atlassian.attributes.BaseAtlassianAttributes;
import app.krista.sdk.atlassian.attributes.CredentialFieldNames;
import org.jvnet.hk2.annotations.Service;

// SessionManager (below) is this extension's OWN class in this same package — see
// SessionManager.java, "extends KeyValueRefreshTokenStore" per the skill's exact naming; it is NOT an
// SDK or platform context type, so it needs no import here.

import javax.inject.Inject;
import java.util.Map;

/**
 * JiraCreateIssueSample's connection/credential model. The base class (krista-atlassian-sdk) provides
 * attribute resolution, complete/partial/mixed detection, and the validateAttributes/testConnection
 * flow; this subclass only contributes field labels, the extension type, and the credential-snapshot
 * fallback (Trap 3a).
 */
@Service
public class JiraCreateIssueSampleAttributes extends BaseAtlassianAttributes {

    public static final String HOST_URL = "Jira Site URL";
    public static final String USER_NAME = "Account Email";
    public static final String AUTH_TOKEN = "API Token";
    public static final String CLIENT_ID = "OAuth Client ID";
    public static final String CLIENT_SECRET = "OAuth Client Secret";
    public static final String CREDENTIALS_MODE = "Credentials Mode";
    public static final String SERVICE_ACCOUNT = "Service Account";

    private final RequestContext requestContext;
    private final SessionManager sessionManager;

    @Inject
    public JiraCreateIssueSampleAttributes(Invoker invoker, RequestContext requestContext,
                                            SessionManager sessionManager, AuthorizationContext authorizationContext) {
        super(invoker, new CredentialFieldNames(HOST_URL, USER_NAME, AUTH_TOKEN, CLIENT_ID, CLIENT_SECRET));
        this.requestContext = requestContext;
        this.sessionManager = sessionManager;
    }

    @Override
    protected String getCredentialsModeFieldName() {
        return CREDENTIALS_MODE;
    }

    @Override
    protected String getExtensionType() {
        return "jira";
    }

    @Override
    protected String getServiceAccountFieldName() {
        return SERVICE_ACCOUNT;
    }

    /**
     * Trap 3a — credentials saved only through the Authentication tab live solely in the KeyValueStore
     * snapshot (keys "cred.<invokerId>.<field>") and are absent from the Setup-tab attribute store, so
     * the getters below fall back to the snapshot whenever the base-class value is blank.
     */
    private String credSnap(String field) {
        if (sessionManager == null || requestContext == null) {
            return null;
        }
        return sessionManager.get("cred." + requestContext.getInvokerId() + "." + field);
    }

    @Override
    public String getClientId() {
        String v = super.getClientId();
        return (v != null && !v.isBlank()) ? v : credSnap("clientId");
    }

    @Override
    public String getClientSecret() {
        String v = super.getClientSecret();
        return (v != null && !v.isBlank()) ? v : credSnap("clientSecret");
    }

    @Override
    public String getHostUrl() {
        String v = super.getHostUrl();
        return (v != null && !v.isBlank()) ? v : credSnap("hostUrl");
    }

    @Override
    public String getUserName() {
        String v = super.getUserName();
        return (v != null && !v.isBlank()) ? v : credSnap("userName");
    }

    @Override
    public String getAuthToken() {
        String v = super.getAuthToken();
        return (v != null && !v.isBlank()) ? v : credSnap("authToken");
    }

    /**
     * Setup-tab Test Connection hook (invoked via {@link #runTestConnection(Map)}). Rejects a
     * partial Basic or partial OAuth credential set; the real authenticated connectivity proof
     * (GET /rest/api/3/myself) runs separately in the Setup area's "Test Connection" catalog request.
     */
    @Override
    protected void testConnection(Map<String, Object> candidateAttributes) {
        if (!areBasicCredentialsPresent() && !areOAuthCredentialsPresent()) {
            throw new IllegalStateException("No complete credential set configured — provide either "
                    + "an Account Email + API Token, or an OAuth Client ID + Client Secret and "
                    + "authorize via the Authentication tab.");
        }
    }

    /** Public entry point for {@link #testConnection(Map)} — the base-class method is protected, and
     * the main @Extension class (a different package) needs to call it from its own TEST_CONNECTION hook. */
    public void runTestConnection(Map<String, Object> savedAttributes) {
        testConnection(savedAttributes);
    }
}
