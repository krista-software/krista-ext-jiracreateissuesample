package app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.auth;

import app.krista.extensions.util.KeyValueStore;
import app.krista.sdk.atlassian.audit.KeyValueAuditStore;
import org.jvnet.hk2.annotations.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.util.Map;

/**
 * Owns the ONE {@link KeyValueAuditStore} this extension uses — both the Authentication-tab resource
 * and the Audit-tab resource obtain it via {@link #getAuditStore()} so OAuth/auth-tab events and
 * catalog-request events land in the same dashboard (Trap 5). Audit calls must never throw into real
 * catalog-request execution, so every method is wrapped and logged at debug on failure.
 */
@Service
public final class JiraCreateIssueSampleAuditService {

    private static final Logger LOG = LoggerFactory.getLogger(JiraCreateIssueSampleAuditService.class);

    private final KeyValueAuditStore auditStore;

    @Inject
    public JiraCreateIssueSampleAuditService(KeyValueStore keyValueStore) {
        this.auditStore = new KeyValueAuditStore(keyValueStore, "jira");
    }

    public KeyValueAuditStore getAuditStore() {
        return auditStore;
    }

    public void triggered(String invokerId, String catalogName) {
        try {
            auditStore.record(invokerId, "CATALOG_REQUEST_TRIGGERED", "triggered", catalogName,
                    null, null, Map.of());
        } catch (Exception e) {
            LOG.debug("Audit record (triggered) failed for invoker {}", invokerId, e);
        }
    }

    public void success(String invokerId, String catalogName) {
        try {
            auditStore.record(invokerId, "CATALOG_REQUEST_SUCCESS", "success", catalogName,
                    null, null, Map.of());
        } catch (Exception e) {
            LOG.debug("Audit record (success) failed for invoker {}", invokerId, e);
        }
    }

    public void failure(String invokerId, String catalogName, Throwable cause) {
        try {
            auditStore.record(invokerId, "CATALOG_REQUEST_FAILURE", "failure", catalogName,
                    cause.getMessage(), cause.getClass().getSimpleName(), Map.of());
        } catch (Exception e) {
            LOG.debug("Audit record (failure) failed for invoker {}", invokerId, e);
        }
    }

    public void authFailure(String invokerId, String catalogName, Throwable cause) {
        try {
            auditStore.recordAuthError(invokerId, catalogName, cause);
        } catch (Exception e) {
            LOG.debug("Audit record (authFailure) failed for invoker {}", invokerId, e);
        }
    }
}
