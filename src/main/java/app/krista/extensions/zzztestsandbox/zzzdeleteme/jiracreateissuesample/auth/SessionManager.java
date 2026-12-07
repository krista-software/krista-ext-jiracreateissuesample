package app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.auth;

import app.krista.extensions.util.KeyValueStore;
import app.krista.sdk.atlassian.oauth.KeyValueRefreshTokenStore;
import org.jvnet.hk2.annotations.Service;

import javax.inject.Inject;

/**
 * One HK2 service, backed by the platform KeyValueStore. The OAuth service, the auth-UI resource, and
 * the audit health panel all inject this same store (adding-krista-atlassian-tabs/SKILL.md, "4.
 * Refresh-token store").
 */
@Service
public final class SessionManager extends KeyValueRefreshTokenStore {

    @Inject
    public SessionManager(KeyValueStore keyValueStore) {
        super(keyValueStore);
    }
}
