package support;

import data.FakerData;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ApiCommands {

    // ── Constants ────────────────────────────────────────────────────────────
    public static final String API_USERS_BASE = "/users";
    public static final String API_NOTES_BASE = "/notes";
    public static final String API_HEALTH_CHECK = "/health-check";

    public static final String CHANGE_PASSWORD = "/change-password";
    public static final String DELETE_ACCOUNT = "/delete-account";
    public static final String LOGIN = "/login";
    public static final String LOGOUT = "/logout";
    public static final String PROFILE = "/profile";
    public static final String REGISTER = "/register";

    public static final String ACCESS_TOKEN_INVALID = "Access token is not valid or has expired, you will need to login";
    public static final String ACCOUNT_DELETED_SUCCESSFULLY = "Account successfully deleted";
    public static final String CATEGORY_INVALID = "Category must be one of the categories: Home, Work, Personal";
    public static final String LOGIN_SUCCESSFUL = "Login successful";
    public static final String INCORRECT_EMAIL_OR_PASSWORD = "Incorrect email address or password";
    public static final String INVALID_CONTENT_FORMAT = "Invalid X-Content-Format header, Only application/json is supported.";
    public static final String NEW_PASSWORD_BETWEEN_6_30 = "New password must be between 6 and 30 characters";
    public static final String NOTE_COMPLETED_MUST_BE_BOOLEAN = "Note completed status must be boolean";
    public static final String NOTE_ID_MUST_BE_VALID = "Note ID must be a valid ID";
    public static final String NOTE_SUCCESSFULLY_CREATED = "Note successfully created";
    public static final String NOTE_SUCCESSFULLY_DELETED = "Note successfully deleted";
    public static final String NOTE_SUCCESSFULLY_RETRIEVED = "Note successfully retrieved";
    public static final String NOTE_SUCCESSFULLY_UPDATED = "Note successfully Updated";
    public static final String NOTES_API_RUNNING = "Notes API is Running";
    public static final String NOTES_SUCCESSFULLY_RETRIEVED = "Notes successfully retrieved";
    public static final String PROFILE_SUCCESSFUL = "Profile successful";
    public static final String PROFILE_UPDATED_SUCCESSFUL = "Profile updated successful";
    public static final String THE_PASSWORD_WAS_SUCCESSFULLY_UPDATED = "The password was successfully updated";
    public static final String USER_ACCOUNT_CREATED_SUCCESSFULLY = "User account created successfully";
    public static final String USER_HAS_BEEN_SUCCESSFULLY_LOGGED_OUT = "User has been successfully logged out";
    public static final String USER_NAME_BETWEEN_4_30 = "User name must be between 4 and 30 characters";
    public static final String VALID_EMAIL_REQUIRED = "A valid email address is required";

    // ── HTTP client (absorbed from ApiClient) ────────────────────────────────
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(20))
            .build();

    static {
        TestArtifactManager.initializeRunArtifacts();
        WebCommands.loadEnvIfPresent();
    }

    private static String apiBaseUrl() {
        return System.getProperty("BASE_URL", "https://practice.expandtesting.com")
                .replaceAll("/+$", "") + "/notes/api";
    }

    public ApiResponse get(String path, Map<String, String> headers) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(apiBaseUrl() + path))
                .timeout(Duration.ofSeconds(20))
                .GET();
        addHeaders(builder, headers);
        return send(builder.build());
    }

    public ApiResponse post(String path, JSONObject body, Map<String, String> headers) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(apiBaseUrl() + path))
                .timeout(Duration.ofSeconds(20))
                .POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8));
        addHeaders(builder, headers);
        return send(builder.build());
    }

    public ApiResponse put(String path, JSONObject body, Map<String, String> headers) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(apiBaseUrl() + path))
                .timeout(Duration.ofSeconds(20))
                .PUT(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8));
        addHeaders(builder, headers);
        return send(builder.build());
    }

    public ApiResponse patch(String path, JSONObject body, Map<String, String> headers) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(apiBaseUrl() + path))
                .timeout(Duration.ofSeconds(20))
                .method("PATCH", HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8));
        addHeaders(builder, headers);
        return send(builder.build());
    }

    public ApiResponse delete(String path, Map<String, String> headers) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(apiBaseUrl() + path))
                .timeout(Duration.ofSeconds(20))
                .DELETE();
        addHeaders(builder, headers);
        return send(builder.build());
    }

    private void addHeaders(HttpRequest.Builder builder, Map<String, String> headers) {
        builder.header("Content-Type", "application/json");
        if (headers != null) headers.forEach(builder::header);
    }

    private ApiResponse send(HttpRequest request) {
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            JSONObject body = response.body() == null || response.body().isBlank()
                    ? new JSONObject() : new JSONObject(response.body());
            return new ApiResponse(response.statusCode(), body);
        } catch (IOException | InterruptedException e) {
            String message = JiraReporter.failureSummary(e);
            throw new AssertionError("API request failed for " + request.method() + " " + request.uri() + ": " + message, e);
        }
    }

    public record ApiResponse(int statusCode, JSONObject body) {
    }

    // ── Workflow helpers ─────────────────────────────────────────────────────
    public static void createUserViaApi(ApiCommands client, String key) {
        FakerData.UserData user = FakerData.generateUserData();
        ApiResponse response = client.post(API_USERS_BASE + REGISTER, new JSONObject()
                .put("email", user.user_email())
                .put("name", user.user_name())
                .put("password", user.user_password()), null);
        JSONObject body = response.body();

        assertEquals(201, response.statusCode());
        assertTrue(body.getBoolean("success"));
        assertEquals(201, body.getInt("status"));
        assertEquals(USER_ACCOUNT_CREATED_SUCCESSFULLY, body.getString("message"));

        WebCommands.saveFixtureData(key, new JSONObject()
                .put("user_email", user.user_email())
                .put("user_id", body.getJSONObject("data").getString("id"))
                .put("user_name", user.user_name())
                .put("user_password", user.user_password()));
    }

    public static void logInUserViaApi(ApiCommands client, String key) {
        JSONObject user = WebCommands.readFixtureData(key);
        ApiResponse response = client.post(API_USERS_BASE + LOGIN, new JSONObject()
                .put("email", user.getString("user_email"))
                .put("password", user.getString("user_password")), null);
        JSONObject body = response.body();

        assertEquals(200, response.statusCode());
        assertEquals(LOGIN_SUCCESSFUL, body.getString("message"));

        WebCommands.updateFixtureData(key, new JSONObject().put("user_token", body.getJSONObject("data").getString("token")));
    }

    public static void deleteUserViaApi(ApiCommands client, String key) {
        JSONObject user = WebCommands.readFixtureData(key);
        ApiResponse response = client.delete(API_USERS_BASE + DELETE_ACCOUNT,
                Map.of("X-Auth-Token", user.getString("user_token")));
        assertEquals(200, response.statusCode());
        assertEquals(ACCOUNT_DELETED_SUCCESSFULLY, response.body().getString("message"));
    }

    public static void createNoteViaApi(ApiCommands client, String key) {
        JSONObject fixture = WebCommands.readFixtureData(key);
        FakerData.NoteData note = FakerData.generateNoteData();

        ApiResponse response = client.post(API_NOTES_BASE, new JSONObject()
                        .put("category", note.category())
                        .put("description", note.description())
                        .put("title", note.title()),
                Map.of("X-Auth-Token", fixture.getString("user_token")));
        JSONObject body = response.body();

        assertEquals(200, response.statusCode());
        assertEquals(NOTE_SUCCESSFULLY_CREATED, body.getString("message"));
        assertEquals(note.category(), body.getJSONObject("data").getString("category"));
        assertEquals(note.description(), body.getJSONObject("data").getString("description"));
        assertEquals(note.title(), body.getJSONObject("data").getString("title"));
        assertEquals(fixture.getString("user_id"), body.getJSONObject("data").getString("user_id"));

        WebCommands.updateFixtureData(key, new JSONObject()
                .put("note_category", body.getJSONObject("data").getString("category"))
                .put("note_completed", body.getJSONObject("data").optBoolean("completed", false))
                .put("note_description", body.getJSONObject("data").getString("description"))
                .put("note_id", body.getJSONObject("data").getString("id"))
                .put("note_title", body.getJSONObject("data").getString("title")));
    }

    public static void deleteNoteViaApi(ApiCommands client, String key) {
        JSONObject fixture = WebCommands.readFixtureData(key);
        ApiResponse response = client.delete(API_NOTES_BASE + "/" + fixture.getString("note_id"),
                Map.of("X-Auth-Token", fixture.getString("user_token")));

        assertEquals(200, response.statusCode());
        assertEquals(NOTE_SUCCESSFULLY_DELETED, response.body().getString("message"));

        fixture.remove("note_category");
        fixture.remove("note_completed");
        fixture.remove("note_description");
        fixture.remove("note_id");
        fixture.remove("note_title");
        WebCommands.saveFixtureData(key, fixture);
    }

    // ── Assertion helpers ────────────────────────────────────────────────────
    public static void assertBadRequest(ApiResponse response, String message) {
        assertEquals(400, response.statusCode());
        assertFalse(response.body().getBoolean("success"));
        assertEquals(message, response.body().getString("message"));
    }

    public static void assertUnauthorized(ApiResponse response, String message) {
        assertEquals(401, response.statusCode());
        assertFalse(response.body().getBoolean("success"));
        assertEquals(message, response.body().getString("message"));
    }
}
