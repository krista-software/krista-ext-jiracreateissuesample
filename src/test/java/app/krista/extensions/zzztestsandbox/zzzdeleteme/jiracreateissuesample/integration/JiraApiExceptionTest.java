package app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.integration;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JiraApiExceptionTest {

    @Test
    void mapsBadRequestWithErrorMessagesDetail() {
        String body = "{\"errorMessages\":[],\"errors\":{\"issuetype\":\"valid issue type is required\"}}";
        JiraApiException e = JiraApiException.fromHttpError(400, body);

        assertEquals(400, e.getStatusCode());
        assertTrue(e.getMessage().contains("issuetype"));
        assertTrue(e.getMessage().contains("valid issue type is required"));
    }

    @Test
    void mapsUnauthorizedToCredentialsMessage() {
        JiraApiException e = JiraApiException.fromHttpError(401, "");
        assertTrue(e.getMessage().toLowerCase().contains("authentication failed"));
    }

    @Test
    void mapsForbiddenToScopeMessage() {
        JiraApiException e = JiraApiException.fromHttpError(403, "");
        assertTrue(e.getMessage().toLowerCase().contains("scope"));
    }

    @Test
    void mapsNotFoundWithDetail() {
        String body = "{\"errorMessages\":[\"No project could be found with key 'ZZZ'.\"],\"errors\":{}}";
        JiraApiException e = JiraApiException.fromHttpError(404, body);
        assertTrue(e.getMessage().contains("No project could be found"));
    }

    @Test
    void fallsBackGracefullyOnUnparseableBody() {
        JiraApiException e = JiraApiException.fromHttpError(500, "not json");
        assertEquals(500, e.getStatusCode());
        assertTrue(e.getMessage().contains("500"));
    }
}
