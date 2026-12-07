package app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.auth;

import app.krista.ksdk.context.AuthorizationContext;
import app.krista.sdk.atlassian.authn.AbstractAtlassianRequestAuthenticator;
import org.jvnet.hk2.annotations.Service;

import javax.inject.Inject;

/**
 * Trap 3b — unlike the Microsoft skill's RequestAuthenticator, this one IS a normal HK2 @Service: the
 * Atlassian base class's only constructor dependency is AuthorizationContext (bindable by HK2), and
 * JiraCreateIssueSampleService is itself @Service, so the main @Extension class can @Inject this
 * directly. Do not build it with `new` (that's the Microsoft-pattern workaround; it is not needed here).
 */
@Service
public final class JiraCreateIssueSampleRequestAuthenticator extends AbstractAtlassianRequestAuthenticator {

    private final JiraCreateIssueSampleService service;

    @Inject
    public JiraCreateIssueSampleRequestAuthenticator(JiraCreateIssueSampleService service,
                                                      AuthorizationContext authorizationContext) {
        super(authorizationContext);
        this.service = service;
    }

    @Override
    protected String buildAuthorizationUrl(String accountId) {
        return service.buildSecuredAuthorizationUrl(accountId);
    }
}
