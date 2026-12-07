package app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.integration;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

/**
 * Jira Cloud REST API v3 requires rich-text fields (e.g. issue description) as Atlassian Document
 * Format (ADF), not plain text. This wraps a plain-text description into the minimal ADF doc/paragraph
 * shape Jira accepts.
 */
public final class AdfDescriptionBuilder {

    private AdfDescriptionBuilder() {
    }

    public static JsonObject wrap(String plainText) {
        JsonObject paragraph = new JsonObject();
        paragraph.addProperty("type", "paragraph");
        JsonArray paragraphContent = new JsonArray();
        JsonObject textNode = new JsonObject();
        textNode.addProperty("type", "text");
        textNode.addProperty("text", plainText);
        paragraphContent.add(textNode);
        paragraph.add("content", paragraphContent);

        JsonArray docContent = new JsonArray();
        docContent.add(paragraph);

        JsonObject doc = new JsonObject();
        doc.addProperty("type", "doc");
        doc.addProperty("version", 1);
        doc.add("content", docContent);
        return doc;
    }
}
