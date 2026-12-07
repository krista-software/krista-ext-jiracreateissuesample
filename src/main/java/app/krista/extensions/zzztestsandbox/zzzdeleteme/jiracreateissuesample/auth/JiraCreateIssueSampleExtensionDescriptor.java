package app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.auth;

import app.krista.sdk.atlassian.registry.AtlassianExtensionDescriptor;

/**
 * ServiceLoader descriptor that points the krista-atlassian-sdk registry at this extension's config.
 * Registered in:
 *   src/main/resources/META-INF/services/app.krista.sdk.atlassian.registry.AtlassianExtensionDescriptor
 */
public final class JiraCreateIssueSampleExtensionDescriptor implements AtlassianExtensionDescriptor {
    @Override
    public Class<?> getConfigClass() {
        return JiraCreateIssueSampleExtensionConfig.class;
    }
}
