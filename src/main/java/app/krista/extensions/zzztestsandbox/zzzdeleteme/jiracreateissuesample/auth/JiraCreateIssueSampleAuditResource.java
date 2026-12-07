package app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.auth;

import app.krista.extension.executor.Invoker;
import app.krista.sdk.atlassian.audit.AbstractAuditResource;
import app.krista.sdk.atlassian.audit.AuditData;
import app.krista.sdk.atlassian.audit.KeyValueAuditStore;

import javax.inject.Inject;
import javax.ws.rs.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Serves the krista-atlassian-sdk's "Audit" tab. Shares the ONE KeyValueAuditStore with the
 * Authentication-tab resource via {@link JiraCreateIssueSampleAuditService#getAuditStore()} (Trap 5).
 */
@Path("/sdk/audit")
public final class JiraCreateIssueSampleAuditResource extends AbstractAuditResource {

    private final KeyValueAuditStore auditStore;
    private final JiraCreateIssueSampleAttributes attributes;

    @Inject
    public JiraCreateIssueSampleAuditResource(JiraCreateIssueSampleAuditService auditService,
                                               JiraCreateIssueSampleAttributes attributes,
                                               Invoker invoker) {
        super(invoker.getInvokerId());
        this.auditStore = auditService.getAuditStore();
        this.attributes = attributes;
    }

    @Override
    protected AuditData getAuditData(String invokerId, Long from, Long to, String type, String status) {
        return auditStore.getData(invokerId, from, to, type, status);
    }

    @Override
    protected void clearAuditRecords(String invokerId, Long from, Long to) {
        auditStore.clearRecords(invokerId, from, to);
    }

    @Override
    protected Map<String, Object> getGlobalCounter() {
        return auditStore.getGlobalCounter();
    }

    /**
     * Health panel — active auth method, host, and username, with the client id masked and the client
     * secret never returned at all, even masked (Trap 7). Wrapped so a health-panel error can't break
     * the tab.
     */
    @Override
    protected Map<String, Object> buildHealthResponse() {
        Map<String, Object> health = new LinkedHashMap<>();
        try {
            boolean oauth = attributes.areOAuthCredentialsPresent();
            boolean basic = attributes.areBasicCredentialsPresent();
            health.put("authType", oauth ? "OAUTH2" : basic ? "BASIC" : "not configured");
            health.put("host", attributes.getHostUrl());
            health.put("username", attributes.getUserName());
            health.put("clientId", mask(attributes.getClientId()));
        } catch (Exception e) {
            health.put("status", "health check failed: " + e.getMessage());
        }
        return health;
    }
}
