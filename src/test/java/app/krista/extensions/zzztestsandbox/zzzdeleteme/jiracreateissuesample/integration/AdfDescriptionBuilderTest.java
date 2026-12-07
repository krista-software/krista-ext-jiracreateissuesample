package app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.integration;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdfDescriptionBuilderTest {

    @Test
    void wrapsPlainTextInADocParagraphNode() {
        JsonObject doc = AdfDescriptionBuilder.wrap("Hello world");

        assertEquals("doc", doc.get("type").getAsString());
        assertEquals(1, doc.get("version").getAsInt());
        JsonObject paragraph = doc.getAsJsonArray("content").get(0).getAsJsonObject();
        assertEquals("paragraph", paragraph.get("type").getAsString());
        JsonObject text = paragraph.getAsJsonArray("content").get(0).getAsJsonObject();
        assertEquals("text", text.get("type").getAsString());
        assertEquals("Hello world", text.get("text").getAsString());
    }

    @Test
    void preservesSpecialCharactersInText() {
        JsonObject doc = AdfDescriptionBuilder.wrap("Line with \"quotes\" & <symbols>");
        String text = doc.getAsJsonArray("content").get(0).getAsJsonObject()
                .getAsJsonArray("content").get(0).getAsJsonObject().get("text").getAsString();
        assertTrue(text.contains("\"quotes\""));
        assertTrue(text.contains("<symbols>"));
    }
}
