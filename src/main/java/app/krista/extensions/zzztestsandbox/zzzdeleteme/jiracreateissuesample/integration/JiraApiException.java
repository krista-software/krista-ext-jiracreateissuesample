package app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.integration;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

/** Maps a Jira Cloud REST API v3 HTTP error response to a clear, actionable message. */
public final class JiraApiException extends RuntimeException {

    private final int statusCode;

    public JiraApiException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public static JiraApiException fromHttpError(int statusCode, String responseBody) {
        String detail = extractDetail(responseBody);
        String message = switch (statusCode) {
            case 400 -> "Jira rejected the request"
                    + (detail != null ? ": " + detail : " (check the project key, issue type, and required fields).");
            case 401 -> "Jira authentication failed — the connection's credentials are missing or expired.";
            case 403 -> "Jira denied this request — the connected account is missing a required OAuth scope"
                    + " (e.g. write:jira-work).";
            case 404 -> "Jira project or issue type not found" + (detail != null ? ": " + detail : ".");
            case 429 -> "Jira rate-limited this request — retry after a short delay.";
            default -> "Jira Create Issue failed with HTTP " + statusCode + (detail != null ? ": " + detail : ".");
        };
        return new JiraApiException(statusCode, message);
    }

    private static String extractDetail(String responseBody) {
        if (responseBody == null || responseBody.isBlank()) {
            return null;
        }
        try {
            JsonObject json = new Gson().fromJson(responseBody, JsonObject.class);
            if (json == null) {
                return null;
            }
            StringBuilder sb = new StringBuilder();
            if (json.has("errorMessages") && json.get("errorMessages").isJsonArray()) {
                json.getAsJsonArray("errorMessages").forEach(e -> sb.append(e.getAsString()).append(' '));
            }
            if (json.has("errors") && json.get("errors").isJsonObject()) {
                json.getAsJsonObject("errors").entrySet()
                        .forEach(e -> sb.append(e.getKey()).append(": ").append(e.getValue().getAsString()).append(' '));
            }
            String result = sb.toString().trim();
            return result.isEmpty() ? null : result;
        } catch (Exception e) {
            return null;
        }
    }
}
