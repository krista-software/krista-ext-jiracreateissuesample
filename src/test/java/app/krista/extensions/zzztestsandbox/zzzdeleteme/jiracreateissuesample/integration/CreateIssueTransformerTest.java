package app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.integration;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.catalog.entities.CreatedIssue;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CreateIssueTransformerTest {

    @Test
    void mapsIdKeyAndDerivesBrowseUrlFromSiteUrl() {
        JsonObject json = new JsonObject();
        json.addProperty("id", "10042");
        json.addProperty("key", "ENG-123");
        json.addProperty("self", "https://api.atlassian.com/ex/jira/abc-123/rest/api/3/issue/10042");

        CreatedIssue issue = CreateIssueTransformer.toEntity(json, "https://example.atlassian.net");

        assertEquals("10042", issue.id);
        assertEquals("ENG-123", issue.key);
        assertEquals("https://example.atlassian.net/browse/ENG-123", issue.browseUrl);
    }

    @Test
    void stripsTrailingSlashFromSiteUrl() {
        JsonObject json = new JsonObject();
        json.addProperty("key", "ENG-1");
        CreatedIssue issue = CreateIssueTransformer.toEntity(json, "https://example.atlassian.net/");
        assertEquals("https://example.atlassian.net/browse/ENG-1", issue.browseUrl);
    }

    @Test
    void handlesMissingFieldsWithoutThrowing() {
        JsonObject json = new JsonObject();
        CreatedIssue issue = CreateIssueTransformer.toEntity(json, "https://example.atlassian.net");
        assertNull(issue.id);
        assertNull(issue.key);
        assertNull(issue.browseUrl);
    }

    @Test
    void returnsNullBrowseUrlWhenSiteUrlMissing() {
        JsonObject json = new JsonObject();
        json.addProperty("key", "ENG-1");
        CreatedIssue issue = CreateIssueTransformer.toEntity(json, null);
        assertNull(issue.browseUrl);
    }
}
