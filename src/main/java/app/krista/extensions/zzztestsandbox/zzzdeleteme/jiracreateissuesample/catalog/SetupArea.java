package app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.catalog;

import app.krista.extension.executor.ExtensionResponse;
import app.krista.extension.executor.ExtensionResponseBuilder;
import app.krista.extension.executor.Invoker;
import app.krista.extension.impl.anno.CatalogRequest;
import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Field;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.integration.JiraApiClient;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.integration.JiraApiException;
import com.google.gson.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Standard connectivity area — Test Connection calls Jira's own GET /rest/api/3/myself so a passing
 * result proves this extension's actual OAuth scopes work, not just that a token was acquired.
 */
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "50d95e1e-1d1a-402e-8354-f6ee5b292977")
public class SetupArea {

    private static final Logger LOG = LoggerFactory.getLogger(SetupArea.class);

    private final JiraApiClient client;
    private final String invokerId;

    @Inject
    public SetupArea(JiraApiClient client, Invoker invoker) {
        this.client = client;
        this.invokerId = invoker.getInvokerId();
    }

    @CatalogRequest(
            id = "localDomainRequest_1f2e3d4c-5b6a-4978-8765-0a1b2c3d4e5f",
            name = "Test Connection",
            description = "Validate connectivity and authentication against Jira Cloud.",
            area = "SetUp",
            type = CatalogRequest.Type.QUERY_SYSTEM,
            tool = true)
    @Field.Boolean(name = "Success", required = false)
    @Field.Text(name = "Message", required = false)
    public ExtensionResponse testConnection() {
        Map<String, Object> out = new LinkedHashMap<>();
        try {
            JsonObject myself = client.getMyself();
            String displayName = myself != null && myself.has("displayName") && !myself.get("displayName").isJsonNull()
                    ? myself.get("displayName").getAsString() : "the connected account";
            out.put("Success", true);
            out.put("Message", "Connected to Jira as " + displayName + ".");
        } catch (JiraApiException e) {
            LOG.error("Test connection failed for invoker {}", invokerId, e);
            out.put("Success", false);
            out.put("Message", e.getMessage());
        } catch (IOException e) {
            LOG.error("Test connection failed for invoker {}", invokerId, e);
            out.put("Success", false);
            out.put("Message", "Could not reach Jira: " + e.getMessage());
        }
        return new ExtensionResponseBuilder().success(out).build();
    }

    @CatalogRequest(
            id = "localDomainRequest_2a3b4c5d-6e7f-4809-9a1b-2c3d4e5f6071",
            name = "Health Check",
            description = "Check extension and system health.",
            area = "SetUp",
            type = CatalogRequest.Type.CHANGE_SYSTEM,
            tool = true)
    @Field.Boolean(name = "Is Healthy", required = false)
    @Field(name = "Heap Used MB", type = "Number", required = false)
    @Field.Text(name = "Details", required = false)
    public ExtensionResponse healthCheck() {
        Map<String, Object> out = new LinkedHashMap<>();
        MemoryMXBean memBean = ManagementFactory.getMemoryMXBean();
        long heapUsedMb = memBean.getHeapMemoryUsage().getUsed() / (1024 * 1024);
        out.put("Is Healthy", true);
        out.put("Heap Used MB", (double) heapUsedMb);
        out.put("Details", "OK");
        return new ExtensionResponseBuilder().success(out).build();
    }
}
