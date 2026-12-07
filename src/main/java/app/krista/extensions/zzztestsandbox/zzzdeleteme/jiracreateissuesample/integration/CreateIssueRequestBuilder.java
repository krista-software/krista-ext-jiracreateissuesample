package app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.integration;

import com.google.gson.JsonObject;

/** Builds the Jira Cloud REST API v3 CreateIssue request body (the IssueBean "fields" shape). */
public final class CreateIssueRequestBuilder {

    private CreateIssueRequestBuilder() {
    }

    public static JsonObject build(String projectKey, String summary, String description, String issueType) {
        if (isBlank(projectKey)) {
            throw new IllegalArgumentException("Project Key is required.");
        }
        if (isBlank(summary)) {
            throw new IllegalArgumentException("Summary is required.");
        }
        if (isBlank(issueType)) {
            throw new IllegalArgumentException("Issue Type is required.");
        }

        JsonObject project = new JsonObject();
        project.addProperty("key", projectKey);

        JsonObject issuetype = new JsonObject();
        issuetype.addProperty("name", issueType);

        JsonObject fields = new JsonObject();
        fields.add("project", project);
        fields.addProperty("summary", summary);
        fields.add("issuetype", issuetype);
        if (!isBlank(description)) {
            fields.add("description", AdfDescriptionBuilder.wrap(description));
        }

        JsonObject body = new JsonObject();
        body.add("fields", fields);
        return body;
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
