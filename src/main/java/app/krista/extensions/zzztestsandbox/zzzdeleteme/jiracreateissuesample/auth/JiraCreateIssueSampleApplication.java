package app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.auth;

import app.krista.sdk.atlassian.extension.authentication.AtlassianManagedCallbackResource;
import org.jvnet.hk2.annotations.ContractsProvided;
import org.jvnet.hk2.annotations.Service;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;
import java.util.Set;

/**
 * JAX-RS application registering every resource the Authentication/Audit tabs and the own-credentials
 * OAuth callback need (Trap 0). Forgetting the callback resource here is the single most common wiring
 * gap — it compiles and both tabs load, but consent then 404s.
 */
@Service
@ApplicationPath("/")
@ContractsProvided(Application.class)
public final class JiraCreateIssueSampleApplication extends Application {

    @Override
    public Set<Class<?>> getClasses() {
        return Set.of(
                JiraCreateIssueSampleAuthUiResource.class,
                JiraCreateIssueSampleAuditResource.class,
                JiraCreateIssueSampleOAuthCallbackResource.class,
                AtlassianManagedCallbackResource.class);
    }
}
