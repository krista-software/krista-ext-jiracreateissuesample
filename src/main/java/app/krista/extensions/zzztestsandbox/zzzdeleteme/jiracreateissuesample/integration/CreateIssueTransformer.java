package app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.integration;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.catalog.entities.CreatedIssue;
import com.google.gson.JsonObject;

/**
 * Maps the Jira Cloud REST API v3 CreateIssue response ({@code id}/{@code key}/{@code self}) to the
 * {@link CreatedIssue} entity. {@code self} is the REST API URL, not a browsable one, so the browsable
 * link is derived from the Jira site URL instead.
 */
public final class CreateIssueTransformer {

    private CreateIssueTransformer() {
    }

    public static CreatedIssue toEntity(JsonObject json, String siteUrl) {
        CreatedIssue issue = new CreatedIssue();
        issue.id = getString(json, "id");
        issue.key = getString(json, "key");
        issue.browseUrl = buildBrowseUrl(siteUrl, issue.key);
        return issue;
    }

    private static String buildBrowseUrl(String siteUrl, String key) {
        if (siteUrl == null || siteUrl.isBlank() || key == null || key.isBlank()) {
            return null;
        }
        String base = siteUrl.endsWith("/") ? siteUrl.substring(0, siteUrl.length() - 1) : siteUrl;
        return base + "/browse/" + key;
    }

    private static String getString(JsonObject json, String field) {
        return json != null && json.has(field) && !json.get(field).isJsonNull()
                ? json.get(field).getAsString() : null;
    }
}
