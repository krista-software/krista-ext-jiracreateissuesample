package app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.auth;

import app.krista.extension.executor.Invoker;
import app.krista.extensions.util.KeyValueStore;
import app.krista.ksdk.authentication.AuthorizationListener;
import app.krista.ksdk.context.RequestContext;
import app.krista.sdk.atlassian.extension.authentication.AbstractAtlassianAuthResource;

import javax.inject.Inject;
import javax.ws.rs.Path;

/**
 * Serves the krista-atlassian-sdk's "Authentication" tab (get/save/test credentials, 3LO authorize
 * URL, token revoke) — all of it is implemented by the base class; this subclass wires it to this
 * extension's own Attributes/Service/SessionManager/audit store and the account-marking hook (Trap 6).
 */
@Path("/sdk")
public final class JiraCreateIssueSampleAuthUiResource
        extends AbstractAtlassianAuthResource<JiraCreateIssueSampleAttributes> {

    private final JiraCreateIssueSampleAttributes attributes;
    private final KeyValueStore keyValueStore;
    private final AuthorizationListener authorizationListener;

    @Inject
    public JiraCreateIssueSampleAuthUiResource(JiraCreateIssueSampleAttributes attributes,
                                                JiraCreateIssueSampleService service,
                                                SessionManager sessionManager,
                                                RequestContext requestContext,
                                                KeyValueStore keyValueStore,
                                                AuthorizationListener authorizationListener,
                                                JiraCreateIssueSampleAuditService auditService) {
        super("jira", requestContext.getInvokerId(), sessionManager, service, auditService.getAuditStore());
        this.attributes = attributes;
        this.keyValueStore = keyValueStore;
        this.authorizationListener = authorizationListener;
    }

    @Override
    protected JiraCreateIssueSampleAttributes loadAttributes(String key) {
        return attributes;
    }

    @Override
    protected boolean saveAttributes(JiraCreateIssueSampleAttributes candidate, String key) {
        // The Krista Setup-tab attribute screen is the system of record; the candidate is already
        // applied in-memory by the base class before this hook runs.
        return true;
    }

    /** Trap 6 — mark the SPECIFIC account from the OAuth state authorized, not the browser's context,
     * or the catalog request blocked on that account never resumes after sign-in. */
    @Override
    protected void onOAuthCallbackSuccess(String refreshTokenKey, String accountId) {
        if (accountId != null && !accountId.isBlank()) {
            authorizationListener.authorized(accountId);
        } else {
            authorizationListener.authorized();
        }
    }

    @Override
    protected void removeTokens(JiraCreateIssueSampleAttributes candidate) {
        if (candidate.areOAuthCredentialsPresent() || candidate.isManagedCredentialsEnabled()) {
            keyValueStore.remove(appWideTokenKey(candidate));
        }
    }
}
