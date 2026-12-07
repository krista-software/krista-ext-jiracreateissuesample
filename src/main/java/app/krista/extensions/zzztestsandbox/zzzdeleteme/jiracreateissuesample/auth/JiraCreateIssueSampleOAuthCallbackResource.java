package app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.auth;

import app.krista.extension.executor.Invoker;
import app.krista.ksdk.authentication.AuthorizationListener;
import app.krista.ksdk.context.RequestContext;
import app.krista.sdk.atlassian.extension.authentication.AbstractAtlassianAuthResource;
import app.krista.sdk.atlassian.oauth.OAuthStateManager;
import com.github.scribejava.core.model.OAuth2AccessToken;
import com.github.scribejava.core.oauth.OAuth20Service;

import javax.inject.Inject;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

/**
 * Trap 11 — own-credentials OAuth is NOT optional and NOT served at "/sdk/auth/callback". The SDK
 * sends redirect_uri = "{jaxrsId}/callback", which nothing under "/sdk" serves, so this extension must
 * register a root "/callback" resource that performs the token exchange itself.
 */
@Path("/")
public final class JiraCreateIssueSampleOAuthCallbackResource {

    private final SessionManager sessionManager;
    private final JiraCreateIssueSampleService jiraService;
    private final JiraCreateIssueSampleAttributes attributes;
    private final RequestContext requestContext;
    private final AuthorizationListener authorizationListener;

    @Inject
    public JiraCreateIssueSampleOAuthCallbackResource(SessionManager sessionManager,
                                                       JiraCreateIssueSampleService jiraService,
                                                       JiraCreateIssueSampleAttributes attributes,
                                                       RequestContext requestContext,
                                                       AuthorizationListener authorizationListener,
                                                       Invoker invoker) {
        this.sessionManager = sessionManager;
        this.jiraService = jiraService;
        this.attributes = attributes;
        this.requestContext = requestContext;
        this.authorizationListener = authorizationListener;
    }

    @GET
    @Path("/callback")
    @Produces(MediaType.TEXT_HTML)
    public String callback(@QueryParam("code") String code, @QueryParam("state") String state) {
        if (code == null || code.isBlank()) {
            return AbstractAtlassianAuthResource.callbackErrorHtml("No authorization code received.");
        }
        String accountId = (state == null || state.isBlank())
                ? null : new OAuthStateManager(sessionManager).validateAndConsume(state);
        if (accountId == null) {
            accountId = state;
        }
        // Own-credentials only — force "own" on both the service and attributes so
        // isManagedCredentialsEnabled() can't flip to managed mid-round-trip.
        jiraService.forceCredentialsMode("own");
        attributes.setCredentialsMode("own");
        OAuth20Service oauth = jiraService.getOauthService();
        try {
            OAuth2AccessToken token = oauth.getAccessToken(code);
            String invokerId = requestContext.getInvokerId();
            String appKey = oauth.getApiKey() + "#" + oauth.getApiSecret() + "#" + invokerId;
            sessionManager.store((accountId != null && !accountId.isBlank())
                    ? accountId + "#" + invokerId : appKey, token.getRefreshToken());
            try {
                authorizationListener.authorized();
            } catch (Exception ignored) {
                // Tokens are already stored; an audit/notification hiccup here must not fail the callback.
            }
            return AbstractAtlassianAuthResource.CALLBACK_SUCCESS_HTML;
        } catch (Exception e) {
            return AbstractAtlassianAuthResource.callbackErrorHtml("Authentication failed: " + e.getMessage());
        }
    }
}
