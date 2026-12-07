package app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.auth;

import app.krista.extension.executor.Invoker;
import app.krista.ksdk.context.AuthorizationContext;
import app.krista.ksdk.context.RequestContext;
import app.krista.sdk.atlassian.oauth.AbstractAtlassianOAuthService;
import org.jvnet.hk2.annotations.Service;

import javax.inject.Inject;
import java.util.List;

/**
 * OAuth 2.0 service for JiraCreateIssueSample. The base class (krista-atlassian-sdk) implements the
 * ScribeJava service build, CSRF-protected state, refresh-token rotation, access-token caching, and
 * cloudId/accessible-resources resolution — this subclass only supplies the scopes/jaxrsId/prompt.
 *
 * Also implements the extension's own {@code AtlassianTokenSource} seam (base class), so business
 * logic can call {@code getToken()} / {@code getAccessibleResources()} directly instead of adopting the
 * SDK's Jersey REST clients — see Trap 8 and integration/JiraApiClient.
 */
@Service
public final class JiraCreateIssueSampleService extends AbstractAtlassianOAuthService {

    public static final String JAXRS_ID = "jiracreateissuesample";
    public static final String AUTHORIZATION_PROMPT = "consent";

    /**
     * write:jira-work — create the issue (POST /rest/api/3/issue).
     * read:jira-work / read:jira-user — resolve project/issue-type/account metadata (Test Connection).
     * offline_access — refresh token, so the connection survives past the initial access-token expiry.
     */
    public static final List<String> scopes = List.of(
            "read:jira-user", "read:jira-work", "write:jira-work", "offline_access");

    @Inject
    public JiraCreateIssueSampleService(RequestContext requestContext, SessionManager sessionManager,
                                         Invoker invoker, AuthorizationContext authorizationContext,
                                         JiraCreateIssueSampleAttributes attributes) {
        super(requestContext, sessionManager, invoker, authorizationContext, attributes);
    }

    @Override
    protected List<String> getScopes() {
        return scopes;
    }

    @Override
    protected String getJaxrsId() {
        return JAXRS_ID;
    }

    @Override
    protected String getAuthorizationPrompt() {
        return AUTHORIZATION_PROMPT;
    }
}
