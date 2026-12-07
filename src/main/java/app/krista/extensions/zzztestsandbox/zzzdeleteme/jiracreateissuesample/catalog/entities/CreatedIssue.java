package app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.catalog.entities;

import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Entity;
import app.krista.extension.impl.anno.Field;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A Jira Cloud issue created by the Create Issue catalog request. Not searchable/store-backed — this
 * sample extension has no entity-search capability, so supportStore is false.
 */
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "50d95e1e-1d1a-402e-8354-f6ee5b292977")
@Entity(name = "Created Issue",
        id = "localDomainEntity_7e4f9c2a-1b3d-4a6e-9f21-6d8a5c3b7e10",
        primaryKey = "Key",
        supportStore = false,
        description = "A Jira Cloud issue created by the Create Issue catalog request.")
public class CreatedIssue {

    @Field.Text(name = "Id", required = false, description = "Numeric Jira issue id.")
    public String id;

    @Field.Text(name = "Key", required = false, description = "Human-readable issue key, e.g. ENG-123.")
    public String key;

    @Field.Text(name = "Browse Url", required = false, description = "Link that opens the issue directly in Jira.")
    public String browseUrl;

    public Map<String, Object> toFields() {
        Map<String, Object> fieldMap = new LinkedHashMap<>();
        fieldMap.put("Id", id);
        fieldMap.put("Key", key);
        fieldMap.put("Browse Url", browseUrl);
        return fieldMap;
    }
}
