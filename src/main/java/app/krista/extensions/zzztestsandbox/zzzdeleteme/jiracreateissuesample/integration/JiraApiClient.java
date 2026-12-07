package app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.integration;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.auth.JiraCreateIssueSampleAttributes;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.auth.JiraCreateIssueSampleService;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.jiracreateissuesample.catalog.entities.CreatedIssue;
import app.krista.sdk.atlassian.oauth.AccessibleResource;
import app.krista.sdk.atlassian.oauth.AtlassianTokenSource;
import app.krista.sdk.atlassian.oauth.ClientCredentialsTokenProvider;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import okhttp3.Credentials;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.jvnet.hk2.annotations.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * HTTP client for the Jira Cloud REST API v3. Framework touchpoints only (okhttp + Gson); keeps its
 * own HTTP layer rather than adopting the SDK's Jersey REST clients, re-sourcing credentials from the
 * SDK via the {@link AtlassianTokenSource} seam — see adding-krista-atlassian-tabs/SKILL.md Trap 8.
 *
 * {@code MustAuthorizeException} thrown by {@code JiraCreateIssueSampleService#getToken()} when the
 * connected user hasn't signed in yet is deliberately NOT caught here — it must propagate out of the
 * catalog request so the platform drives the sign-in popup.
 */
@Service
public class JiraApiClient {

    private static final Logger LOG = LoggerFactory.getLogger(JiraApiClient.class);
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static final Gson GSON = new Gson();

    private static final OkHttpClient HTTP = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build();

    private final JiraCreateIssueSampleAttributes attributes;
    private final JiraCreateIssueSampleService service;

    @Inject
    public JiraApiClient(JiraCreateIssueSampleAttributes attributes, JiraCreateIssueSampleService service) {
        this.attributes = attributes;
        this.service = service;
    }

    private record ApiContext(String baseUrl, String authHeader, String siteUrl) {
    }

    /**
     * Resolves the REST v3 base URL, Authorization header, and the browsable Jira site URL for
     * whichever credential mode the admin configured — Basic (email + API token), OAuth 2.0 2LO
     * (service account), or OAuth 2.0 3LO (interactive, per-user — the mode this sample is built for).
     */
    private ApiContext resolveApiContext() throws IOException {
        if (attributes.areBasicCredentialsPresent()) {
            String siteUrl = attributes.getHostUrl();
            String authHeader = Credentials.basic(attributes.getUserName(), attributes.getAuthToken());
            return new ApiContext(siteUrl + "/rest/api/3", authHeader, siteUrl);
        }
        AtlassianTokenSource source = attributes.isServiceAccountModeEnabled()
                ? new ClientCredentialsTokenProvider(attributes) : service;
        AccessibleResource resource = source.getAccessibleResources();
        String cloudId = resource.getId();
        String siteUrl = resource.getUrl();
        String authHeader = "Bearer " + source.getToken();
        return new ApiContext("https://api.atlassian.com/ex/jira/" + cloudId + "/rest/api/3", authHeader, siteUrl);
    }

    public CreatedIssue createIssue(String projectKey, String summary, String description, String issueType)
            throws IOException {
        ApiContext ctx = resolveApiContext();
        JsonObject body = CreateIssueRequestBuilder.build(projectKey, summary, description, issueType);

        Request request = new Request.Builder()
                .url(ctx.baseUrl() + "/issue")
                .header("Authorization", ctx.authHeader())
                .header("Accept", "application/json")
                .post(RequestBody.create(GSON.toJson(body), JSON))
                .build();

        try (Response response = HTTP.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "";
            if (!response.isSuccessful()) {
                throw JiraApiException.fromHttpError(response.code(), responseBody);
            }
            JsonObject json = GSON.fromJson(responseBody, JsonObject.class);
            return CreateIssueTransformer.toEntity(json, ctx.siteUrl());
        }
    }

    /** Cheap, real authenticated call for Test Connection — proves the specific scopes this extension
     * needs actually work, not just that a token was acquired. */
    public JsonObject getMyself() throws IOException {
        ApiContext ctx = resolveApiContext();
        Request request = new Request.Builder()
                .url(ctx.baseUrl() + "/myself")
                .header("Authorization", ctx.authHeader())
                .header("Accept", "application/json")
                .get().build();

        try (Response response = HTTP.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "";
            if (!response.isSuccessful()) {
                throw JiraApiException.fromHttpError(response.code(), responseBody);
            }
            return GSON.fromJson(responseBody, JsonObject.class);
        }
    }
}
