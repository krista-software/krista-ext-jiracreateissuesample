package app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.catalog;

import app.krista.extension.executor.ExtensionResponse;
import app.krista.extension.executor.ExtensionResponseBuilder;
import app.krista.extension.executor.Invoker;
import app.krista.extension.impl.anno.Attribute;
import app.krista.extension.impl.anno.CatalogRequest;
import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Field;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.auth.JiraCreateIssueSampleAuditService;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.catalog.entities.CreatedIssue;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.integration.JiraApiClient;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.integration.JiraApiException;

import javax.inject.Inject;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The extension's one catalog request: Create Issue (POST /rest/api/3/issue). {@code area = "Issue"}
 * matches an area already registered under this domain exactly, case-sensitively.
 */
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "50d95e1e-1d1a-402e-8354-f6ee5b292977")
public class IssueArea {

    private final JiraApiClient client;
    private final JiraCreateIssueSampleAuditService auditService;
    private final String invokerId;

    @Inject
    public IssueArea(JiraApiClient client, JiraCreateIssueSampleAuditService auditService, Invoker invoker) {
        this.client = client;
        this.auditService = auditService;
        this.invokerId = invoker.getInvokerId();
    }

    @CatalogRequest(
            id = "localDomainRequest_3a9b6f41-2d7c-4e58-9a13-8c5f2e6b4d90",
            name = "Create Issue",
            description = "Create a new Jira Cloud issue (POST /rest/api/3/issue).",
            area = "Issue",
            type = CatalogRequest.Type.CHANGE_SYSTEM,
            tool = true)
    @Field.Desc(name = "Issue", type = "Entity(Created Issue)", required = false)
    @Field.Boolean(name = "Success", required = false)
    @Field.Text(name = "Error Message", required = false)
    public ExtensionResponse createIssue(
            @Field.Text(name = "Project Key", required = true,
                    attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String projectKey,
            @Field.Text(name = "Summary", required = true,
                    attributes = {@Attribute(name = "visualWidth", value = "L")}, options = {}) String summary,
            @Field(name = "Description", type = "Paragraph", required = false,
                    attributes = {@Attribute(name = "visualWidth", value = "L")}, options = {}) String description,
            @Field.Text(name = "Issue Type", required = true,
                    attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String issueType) {

        Map<String, Object> out = new LinkedHashMap<>();
        auditService.triggered(invokerId, "Create Issue");
        try {
            CreatedIssue issue = client.createIssue(projectKey, summary, description, issueType);
            out.put("Issue", issue);
            out.put("Success", true);
            auditService.success(invokerId, "Create Issue");
            return new ExtensionResponseBuilder().success(out).build();
        } catch (IllegalArgumentException e) {
            // Input validation (CreateIssueRequestBuilder) — never reaches Jira.
            out.put("Success", false);
            out.put("Error Message", e.getMessage());
            auditService.failure(invokerId, "Create Issue", e);
            return new ExtensionResponseBuilder().failure(e.getMessage()).build();
        } catch (JiraApiException e) {
            out.put("Success", false);
            out.put("Error Message", e.getMessage());
            auditService.failure(invokerId, "Create Issue", e);
            return new ExtensionResponseBuilder().failure(e.getMessage()).build();
        } catch (IOException e) {
            String message = "Could not reach Jira: " + e.getMessage();
            out.put("Success", false);
            out.put("Error Message", message);
            auditService.failure(invokerId, "Create Issue", e);
            return new ExtensionResponseBuilder().failure(message).build();
        }
        // A MustAuthorizeException from client.createIssue() (connected user hasn't signed in / token
        // expired) is deliberately NOT caught here — it must propagate so the platform drives the
        // sign-in popup instead of this request silently failing.
    }
}
