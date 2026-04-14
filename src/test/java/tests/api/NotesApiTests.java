package tests.api;

import data.FakerData;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;
import support.ApiCommands;
import support.JiraReporter;
import support.WebCommands;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
@ExtendWith({NotesApiTests.PlaywrightStyleFilterExtension.class, NotesApiTests.JiraJunitExtension.class})
public class NotesApiTests {
    private final ApiCommands apiClient = new ApiCommands();
    private String notesUrl(String path) {
        return ApiCommands.API_NOTES_BASE + path;
    }

    private JSONObject readFixture(String key) {
        return WebCommands.readFixtureData(key);
    }

    private JSONObject createAndLoginUser(String key) {
        ApiCommands.createUserViaApi(apiClient, key);
        ApiCommands.logInUserViaApi(apiClient, key);
        return readFixture(key);
    }

    @Test
    @DisplayName("TC210 - Create a new note via API @API @BASIC @FULL")
    void shouldCreateNote() {
        String key = WebCommands.createFixtureKey();
        JSONObject user = createAndLoginUser(key);
        FakerData.NoteData note = FakerData.generateNoteData();

        ApiCommands.ApiResponse response = apiClient.post(notesUrl(""), new JSONObject()
                        .put("category", note.category())
                        .put("description", note.description())
                        .put("title", note.title()),
                Map.of("X-Auth-Token", user.getString("user_token")));
        JSONObject body = response.body();

        assertEquals(200, response.statusCode());
        assertTrue(body.getBoolean("success"));
        assertEquals(ApiCommands.NOTE_SUCCESSFULLY_CREATED, body.getString("message"));
        assertEquals(note.category(), body.getJSONObject("data").getString("category"));
        assertEquals(note.description(), body.getJSONObject("data").getString("description"));
        assertEquals(note.title(), body.getJSONObject("data").getString("title"));
        assertEquals(user.getString("user_id"), body.getJSONObject("data").getString("user_id"));

        WebCommands.updateFixtureData(key, new JSONObject()
                .put("note_category", body.getJSONObject("data").getString("category"))
                .put("note_completed", body.getJSONObject("data").optBoolean("completed", false))
                .put("note_description", body.getJSONObject("data").getString("description"))
                .put("note_id", body.getJSONObject("data").getString("id"))
                .put("note_title", body.getJSONObject("data").getString("title")));

        ApiCommands.deleteNoteViaApi(apiClient, key);
        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC220 - Create a new note via API - Bad request @API @FULL @NEGATIVE")
    void shouldRejectInvalidCategoryOnNoteCreation() {
        String key = WebCommands.createFixtureKey();
        JSONObject user = createAndLoginUser(key);
        FakerData.NoteData note = FakerData.generateNoteData();

        ApiCommands.ApiResponse response = apiClient.post(notesUrl(""), new JSONObject()
                        .put("category", "invalid")
                        .put("description", note.description())
                        .put("title", note.title()),
                Map.of("X-Auth-Token", user.getString("user_token")));

        ApiCommands.assertBadRequest(response, ApiCommands.CATEGORY_INVALID);

        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC230 - Create a new note via API - Unauthorized request @API @FULL @NEGATIVE")
    void shouldRejectUnauthorizedNoteCreation() {
        String key = WebCommands.createFixtureKey();
        JSONObject user = createAndLoginUser(key);
        FakerData.NoteData note = FakerData.generateNoteData();

        ApiCommands.ApiResponse response = apiClient.post(notesUrl(""), new JSONObject()
                        .put("category", note.category())
                        .put("description", note.description())
                        .put("title", note.title()),
                Map.of("X-Auth-Token", "@" + user.getString("user_token")));

        ApiCommands.assertUnauthorized(response, ApiCommands.ACCESS_TOKEN_INVALID);

        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC240 - Get all notes via API @API @BASIC @FULL")
    void shouldGetAllNotes() {
        String key = WebCommands.createFixtureKey();
        createAndLoginUser(key);
        JSONObject user = readFixture(key);

        List<FakerData.NoteData> noteDataList = List.of(FakerData.generateNoteData(), FakerData.generateNoteData(), FakerData.generateNoteData(), FakerData.generateNoteData());
        List<String> categories = List.of(noteDataList.get(0).category(), "Home", "Work", "Personal");
        List<Boolean> completed = List.of(false, false, false, true);
        List<String> titles = noteDataList.stream().map(FakerData.NoteData::title).toList();
        List<String> descriptions = noteDataList.stream().map(FakerData.NoteData::description).toList();
        List<String> noteIds = new ArrayList<>();

        for (int i = 0; i < 4; i++) {
            ApiCommands.ApiResponse createResponse = apiClient.post(notesUrl(""), new JSONObject()
                            .put("category", categories.get(i))
                            .put("completed", completed.get(i))
                            .put("description", descriptions.get(i))
                            .put("title", titles.get(i)),
                    Map.of("X-Auth-Token", user.getString("user_token")));
            JSONObject createBody = createResponse.body();

            assertEquals(200, createResponse.statusCode());
            assertEquals(ApiCommands.NOTE_SUCCESSFULLY_CREATED, createBody.getString("message"));
            assertEquals(categories.get(i), createBody.getJSONObject("data").getString("category"));
            assertEquals(completed.get(i), createBody.getJSONObject("data").getBoolean("completed"));
            assertEquals(descriptions.get(i), createBody.getJSONObject("data").getString("description"));
            assertEquals(titles.get(i), createBody.getJSONObject("data").getString("title"));
            assertEquals(user.getString("user_id"), createBody.getJSONObject("data").getString("user_id"));
            noteIds.add(createBody.getJSONObject("data").getString("id"));
        }

        ApiCommands.ApiResponse response = apiClient.get(notesUrl(""), Map.of("X-Auth-Token", user.getString("user_token")));
        JSONObject body = response.body();
        JSONArray data = body.getJSONArray("data");

        assertEquals(200, response.statusCode());
        assertTrue(body.getBoolean("success"));
        assertEquals(ApiCommands.NOTES_SUCCESSFULLY_RETRIEVED, body.getString("message"));
        assertTrue(data.length() >= 4);

        for (int i = 0; i < 4; i++) {
            JSONObject item = data.getJSONObject(i);
            assertEquals(categories.get(3 - i), item.getString("category"));
            assertEquals(completed.get(3 - i), item.getBoolean("completed"));
            assertEquals(descriptions.get(3 - i), item.getString("description"));
            assertEquals(noteIds.get(3 - i), item.getString("id"));
            assertEquals(titles.get(3 - i), item.getString("title"));
            assertEquals(user.getString("user_id"), item.getString("user_id"));
        }

        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC250 - Get all notes via API - Bad request @API @FULL @NEGATIVE")
    void shouldRejectBadGetAllNotesRequest() {
        String key = WebCommands.createFixtureKey();
        createAndLoginUser(key);
        JSONObject user = readFixture(key);

        List<FakerData.NoteData> noteDataList = List.of(FakerData.generateNoteData(), FakerData.generateNoteData(), FakerData.generateNoteData(), FakerData.generateNoteData());
        List<String> categories = List.of(noteDataList.get(0).category(), "Home", "Work", "Personal");
        List<Boolean> completed = List.of(false, false, false, true);
        List<String> titles = noteDataList.stream().map(FakerData.NoteData::title).toList();
        List<String> descriptions = noteDataList.stream().map(FakerData.NoteData::description).toList();

        for (int i = 0; i < 4; i++) {
            ApiCommands.ApiResponse createResponse = apiClient.post(notesUrl(""), new JSONObject()
                            .put("category", categories.get(i))
                            .put("completed", completed.get(i))
                            .put("description", descriptions.get(i))
                            .put("title", titles.get(i)),
                    Map.of("X-Auth-Token", user.getString("user_token")));
            assertEquals(200, createResponse.statusCode());
            assertEquals(ApiCommands.NOTE_SUCCESSFULLY_CREATED, createResponse.body().getString("message"));
        }

        ApiCommands.ApiResponse response = apiClient.get(notesUrl(""), Map.of(
                "X-Auth-Token", user.getString("user_token"),
                "x-content-format", "badRequest"
        ));

        ApiCommands.assertBadRequest(response, ApiCommands.INVALID_CONTENT_FORMAT);

        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC260 - Get all notes via API - Unauthorized request @API @FULL @NEGATIVE")
    void shouldRejectUnauthorizedGetAllNotesRequest() {
        String key = WebCommands.createFixtureKey();
        createAndLoginUser(key);
        JSONObject user = readFixture(key);

        List<FakerData.NoteData> noteDataList = List.of(FakerData.generateNoteData(), FakerData.generateNoteData(), FakerData.generateNoteData(), FakerData.generateNoteData());
        List<String> categories = List.of(noteDataList.get(0).category(), "Home", "Work", "Personal");
        List<Boolean> completed = List.of(false, false, false, true);
        List<String> titles = noteDataList.stream().map(FakerData.NoteData::title).toList();
        List<String> descriptions = noteDataList.stream().map(FakerData.NoteData::description).toList();

        for (int i = 0; i < 4; i++) {
            ApiCommands.ApiResponse createResponse = apiClient.post(notesUrl(""), new JSONObject()
                            .put("category", categories.get(i))
                            .put("completed", completed.get(i))
                            .put("description", descriptions.get(i))
                            .put("title", titles.get(i)),
                    Map.of("X-Auth-Token", user.getString("user_token")));
            assertEquals(200, createResponse.statusCode());
        }

        ApiCommands.ApiResponse response = apiClient.get(notesUrl(""), Map.of("X-Auth-Token", "@" + user.getString("user_token")));
        ApiCommands.assertUnauthorized(response, ApiCommands.ACCESS_TOKEN_INVALID);

        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC270 - Get note by ID via API @API @BASIC @FULL")
    void shouldGetNoteById() {
        String key = WebCommands.createFixtureKey();
        createAndLoginUser(key);
        ApiCommands.createNoteViaApi(apiClient, key);
        JSONObject fixture = readFixture(key);

        ApiCommands.ApiResponse response = apiClient.get(notesUrl("/" + fixture.getString("note_id")), Map.of("X-Auth-Token", fixture.getString("user_token")));
        JSONObject body = response.body();

        assertEquals(200, response.statusCode());
        assertTrue(body.getBoolean("success"));
        assertEquals(ApiCommands.NOTE_SUCCESSFULLY_RETRIEVED, body.getString("message"));
        assertEquals(fixture.getString("note_id"), body.getJSONObject("data").getString("id"));
        assertEquals(fixture.getString("note_title"), body.getJSONObject("data").getString("title"));
        assertEquals(fixture.getString("note_description"), body.getJSONObject("data").getString("description"));
        assertEquals(fixture.getString("user_id"), body.getJSONObject("data").getString("user_id"));

        ApiCommands.deleteNoteViaApi(apiClient, key);
        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC280 - Get note by ID via API - Bad request @API @FULL @NEGATIVE")
    void shouldRejectBadGetNoteByIdRequest() {
        String key = WebCommands.createFixtureKey();
        createAndLoginUser(key);
        ApiCommands.createNoteViaApi(apiClient, key);
        JSONObject fixture = readFixture(key);

        ApiCommands.ApiResponse response = apiClient.get(notesUrl("/" + fixture.getString("note_id")), Map.of(
                "X-Auth-Token", fixture.getString("user_token"),
                "x-content-format", "badRequest"
        ));

        ApiCommands.assertBadRequest(response, ApiCommands.INVALID_CONTENT_FORMAT);

        ApiCommands.deleteNoteViaApi(apiClient, key);
        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC290 - Get note by ID via API - Unauthorized request @API @FULL @NEGATIVE")
    void shouldRejectUnauthorizedGetNoteByIdRequest() {
        String key = WebCommands.createFixtureKey();
        createAndLoginUser(key);
        ApiCommands.createNoteViaApi(apiClient, key);
        JSONObject fixture = readFixture(key);

        ApiCommands.ApiResponse response = apiClient.get(notesUrl("/" + fixture.getString("note_id")), Map.of("X-Auth-Token", "@" + fixture.getString("user_token")));

        ApiCommands.assertUnauthorized(response, ApiCommands.ACCESS_TOKEN_INVALID);

        ApiCommands.deleteNoteViaApi(apiClient, key);
        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC300 - Update an existing note via API @API @BASIC @FULL")
    void shouldUpdateExistingNote() {
        String key = WebCommands.createFixtureKey();
        createAndLoginUser(key);
        ApiCommands.createNoteViaApi(apiClient, key);
        JSONObject fixture = readFixture(key);
        FakerData.NoteUpdateData noteUpdate = FakerData.generateNoteUpdateData();

        ApiCommands.ApiResponse response = apiClient.put(notesUrl("/" + fixture.getString("note_id")), new JSONObject()
                        .put("category", fixture.getString("note_category"))
                        .put("completed", noteUpdate.completed())
                        .put("description", noteUpdate.description())
                        .put("title", noteUpdate.title()),
                Map.of("X-Auth-Token", fixture.getString("user_token")));
        JSONObject body = response.body();

        assertEquals(200, response.statusCode());
        assertTrue(body.getBoolean("success"));
        assertEquals(ApiCommands.NOTE_SUCCESSFULLY_UPDATED, body.getString("message"));
        assertEquals(noteUpdate.description(), body.getJSONObject("data").getString("description"));
        assertEquals(noteUpdate.title(), body.getJSONObject("data").getString("title"));
        assertEquals(noteUpdate.completed(), body.getJSONObject("data").getBoolean("completed"));

        ApiCommands.deleteNoteViaApi(apiClient, key);
        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC310 - Update an existing note via API - Bad request @API @FULL @NEGATIVE")
    void shouldRejectInvalidCategoryOnUpdate() {
        String key = WebCommands.createFixtureKey();
        createAndLoginUser(key);
        ApiCommands.createNoteViaApi(apiClient, key);
        JSONObject fixture = readFixture(key);
        FakerData.NoteUpdateData noteUpdate = FakerData.generateNoteUpdateData();

        ApiCommands.ApiResponse response = apiClient.put(notesUrl("/" + fixture.getString("note_id")), new JSONObject()
                        .put("category", "invalid")
                        .put("completed", false)
                        .put("description", noteUpdate.description())
                        .put("title", noteUpdate.title()),
                Map.of("X-Auth-Token", fixture.getString("user_token")));

        ApiCommands.assertBadRequest(response, ApiCommands.CATEGORY_INVALID);

        ApiCommands.deleteNoteViaApi(apiClient, key);
        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC320 - Update an existing note via API - Unauthorized request @API @FULL @NEGATIVE")
    void shouldRejectUnauthorizedNoteUpdate() {
        String key = WebCommands.createFixtureKey();
        createAndLoginUser(key);
        ApiCommands.createNoteViaApi(apiClient, key);
        JSONObject fixture = readFixture(key);
        FakerData.NoteUpdateData noteUpdate = FakerData.generateNoteUpdateData();

        ApiCommands.ApiResponse response = apiClient.put(notesUrl("/" + fixture.getString("note_id")), new JSONObject()
                        .put("category", fixture.getString("note_category"))
                        .put("completed", false)
                        .put("description", noteUpdate.description())
                        .put("title", noteUpdate.title()),
                Map.of("X-Auth-Token", "@" + fixture.getString("user_token")));

        ApiCommands.assertUnauthorized(response, ApiCommands.ACCESS_TOKEN_INVALID);

        ApiCommands.deleteNoteViaApi(apiClient, key);
        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC330 - Update completed status of a note via API @API @BASIC @FULL")
    void shouldToggleCompletedStatusViaApi() {
        String key = WebCommands.createFixtureKey();
        createAndLoginUser(key);
        ApiCommands.createNoteViaApi(apiClient, key);
        JSONObject fixture = readFixture(key);

        ApiCommands.ApiResponse response = apiClient.patch(notesUrl("/" + fixture.getString("note_id")), new JSONObject().put("completed", false),
                Map.of("X-Auth-Token", fixture.getString("user_token")));
        JSONObject body = response.body();

        assertEquals(200, response.statusCode());
        assertTrue(body.getBoolean("success"));
        assertEquals(ApiCommands.NOTE_SUCCESSFULLY_UPDATED, body.getString("message"));
        assertFalse(body.getJSONObject("data").getBoolean("completed"));

        ApiCommands.deleteNoteViaApi(apiClient, key);
        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC340 - Update completed status of a note via API - Bad request @API @FULL @NEGATIVE")
    void shouldRejectInvalidCompletedStatusPatch() {
        String key = WebCommands.createFixtureKey();
        createAndLoginUser(key);
        ApiCommands.createNoteViaApi(apiClient, key);
        JSONObject fixture = readFixture(key);

        ApiCommands.ApiResponse response = apiClient.patch(notesUrl("/" + fixture.getString("note_id")), new JSONObject().put("completed", "invalid"),
                Map.of("X-Auth-Token", fixture.getString("user_token")));

        ApiCommands.assertBadRequest(response, ApiCommands.NOTE_COMPLETED_MUST_BE_BOOLEAN);

        ApiCommands.deleteNoteViaApi(apiClient, key);
        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC350 - Update completed status of a note via API - Unauthorized request @API @FULL @NEGATIVE")
    void shouldRejectUnauthorizedCompletedStatusPatch() {
        String key = WebCommands.createFixtureKey();
        createAndLoginUser(key);
        ApiCommands.createNoteViaApi(apiClient, key);
        JSONObject fixture = readFixture(key);

        ApiCommands.ApiResponse response = apiClient.patch(notesUrl("/" + fixture.getString("note_id")), new JSONObject().put("completed", false),
                Map.of("X-Auth-Token", "@" + fixture.getString("user_token")));

        ApiCommands.assertUnauthorized(response, ApiCommands.ACCESS_TOKEN_INVALID);

        ApiCommands.deleteNoteViaApi(apiClient, key);
        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC360 - Delete a note by ID via API @API @BASIC @FULL")
    void shouldDeleteNoteById() {
        String key = WebCommands.createFixtureKey();
        createAndLoginUser(key);
        ApiCommands.createNoteViaApi(apiClient, key);
        JSONObject fixture = readFixture(key);

        ApiCommands.ApiResponse response = apiClient.delete(notesUrl("/" + fixture.getString("note_id")), Map.of("X-Auth-Token", fixture.getString("user_token")));
        JSONObject body = response.body();

        assertEquals(200, response.statusCode());
        assertTrue(body.getBoolean("success"));
        assertEquals(ApiCommands.NOTE_SUCCESSFULLY_DELETED, body.getString("message"));

        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC370 - Delete a note by ID via API - Bad request @API @FULL @NEGATIVE")
    void shouldRejectBadDeleteNoteRequest() {
        String key = WebCommands.createFixtureKey();
        createAndLoginUser(key);
        ApiCommands.createNoteViaApi(apiClient, key);
        JSONObject fixture = readFixture(key);

        ApiCommands.ApiResponse response = apiClient.delete(notesUrl("/+" + fixture.getString("note_id")), Map.of("X-Auth-Token", fixture.getString("user_token")));

        ApiCommands.assertBadRequest(response, ApiCommands.NOTE_ID_MUST_BE_VALID);

        ApiCommands.deleteNoteViaApi(apiClient, key);
        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC380 - Delete a note by ID via API - Unauthorized request @API @FULL @NEGATIVE")
    void shouldRejectUnauthorizedDeleteNoteRequest() {
        String key = WebCommands.createFixtureKey();
        createAndLoginUser(key);
        ApiCommands.createNoteViaApi(apiClient, key);
        JSONObject fixture = readFixture(key);

        ApiCommands.ApiResponse response = apiClient.delete(notesUrl("/" + fixture.getString("note_id")), Map.of("X-Auth-Token", "@" + fixture.getString("user_token")));

        ApiCommands.assertUnauthorized(response, ApiCommands.ACCESS_TOKEN_INVALID);

        ApiCommands.deleteNoteViaApi(apiClient, key);
        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    private List<Path> captureFailureArtifacts(ExtensionContext context) {
        return List.of();
    }

    public static class PlaywrightStyleFilterExtension implements ExecutionCondition {
        @Override
        public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
            if (context.getTestMethod().isEmpty()) {
                return ConditionEvaluationResult.enabled("Class container");
            }

            String title = context.getDisplayName();
            String grep = System.getProperty("test.grep", "").trim();
            String grepInvert = System.getProperty("test.grep.invert", "").trim();

            if (!grep.isEmpty() && !Pattern.compile(grep, Pattern.CASE_INSENSITIVE).matcher(title).find()) {
                return ConditionEvaluationResult.disabled("Filtered out by test.grep");
            }

            if (!grepInvert.isEmpty() && Pattern.compile(grepInvert, Pattern.CASE_INSENSITIVE).matcher(title).find()) {
                return ConditionEvaluationResult.disabled("Filtered out by test.grep.invert");
            }

            return ConditionEvaluationResult.enabled("Matched filters");
        }
    }

    public static class JiraJunitExtension implements TestWatcher {
        @Override
        public void testFailed(ExtensionContext context, Throwable cause) {
            String displayName = context.getDisplayName();
            String specName = context.getRequiredTestClass().getSimpleName() + ".java";
            List<Path> artifacts = new ArrayList<>(JiraReporter.createJunitFailureArtifacts(
                    displayName,
                    context.getRequiredTestClass().getName(),
                    cause
            ));

            Object testInstance = context.getTestInstance().orElse(null);
            if (testInstance instanceof NotesApiTests apiBase) {
                artifacts.addAll(apiBase.captureFailureArtifacts(context));
            }

            JiraReporter.reportFailure("junit", displayName, specName, JiraReporter.failureSummary(cause), artifacts);
        }
    }
}