package app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.integration;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateIssueRequestBuilderTest {

    @Test
    void buildsFieldsWithProjectSummaryIssueTypeAndAdfDescription() {
        JsonObject body = CreateIssueRequestBuilder.build("ENG", "Fix the thing", "Steps to repro", "Bug");
        JsonObject fields = body.getAsJsonObject("fields");

        assertEquals("ENG", fields.getAsJsonObject("project").get("key").getAsString());
        assertEquals("Fix the thing", fields.get("summary").getAsString());
        assertEquals("Bug", fields.getAsJsonObject("issuetype").get("name").getAsString());
        assertEquals("doc", fields.getAsJsonObject("description").get("type").getAsString());
    }

    @Test
    void omitsDescriptionFieldWhenBlank() {
        JsonObject body = CreateIssueRequestBuilder.build("ENG", "Fix the thing", null, "Bug");
        assertFalse(body.getAsJsonObject("fields").has("description"));

        JsonObject bodyBlank = CreateIssueRequestBuilder.build("ENG", "Fix the thing", "   ", "Bug");
        assertFalse(bodyBlank.getAsJsonObject("fields").has("description"));
    }

    @Test
    void rejectsBlankProjectKey() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> CreateIssueRequestBuilder.build(" ", "Summary", null, "Bug"));
        assertTrue(e.getMessage().toLowerCase().contains("project key"));
    }

    @Test
    void rejectsMissingSummary() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> CreateIssueRequestBuilder.build("ENG", null, null, "Bug"));
        assertTrue(e.getMessage().toLowerCase().contains("summary"));
    }

    @Test
    void rejectsBlankIssueType() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> CreateIssueRequestBuilder.build("ENG", "Summary", null, ""));
        assertTrue(e.getMessage().toLowerCase().contains("issue type"));
    }
}
