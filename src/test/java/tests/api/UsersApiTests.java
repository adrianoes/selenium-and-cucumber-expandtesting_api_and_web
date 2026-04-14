package tests.api;

import data.FakerData;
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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
@ExtendWith({UsersApiTests.PlaywrightStyleFilterExtension.class, UsersApiTests.JiraJunitExtension.class})
public class UsersApiTests {
    private final ApiCommands apiClient = new ApiCommands();
    private String usersUrl(String path) {
        return ApiCommands.API_USERS_BASE + path;
    }

    private JSONObject readFixture(String key) {
        return WebCommands.readFixtureData(key);
    }

    @Test
    @DisplayName("TC010 - Create a New User via API @API @BASIC @FULL")
    void shouldCreateNewUser() {
        String key = WebCommands.createFixtureKey();
        ApiCommands.createUserViaApi(apiClient, key);
        ApiCommands.logInUserViaApi(apiClient, key);
        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC020 - Create a New User via API - Bad request @API @FULL @NEGATIVE")
    void shouldRejectInvalidEmailOnRegistration() {
        FakerData.UserData user = FakerData.generateUserData();
        ApiCommands.ApiResponse response = apiClient.post(usersUrl(ApiCommands.REGISTER), new JSONObject()
                .put("name", user.user_name())
                .put("email", "@" + user.user_email())
                .put("password", user.user_password()), null);

        ApiCommands.assertBadRequest(response, ApiCommands.VALID_EMAIL_REQUIRED);
    }

    @Test
    @DisplayName("TC030 - Log in as an existing user via API @API @BASIC @FULL")
    void shouldLoginExistingUser() {
        String key = WebCommands.createFixtureKey();
        ApiCommands.createUserViaApi(apiClient, key);
        JSONObject user = readFixture(key);

        ApiCommands.ApiResponse response = apiClient.post(usersUrl(ApiCommands.LOGIN), new JSONObject()
                .put("email", user.getString("user_email"))
                .put("password", user.getString("user_password")), null);
        JSONObject body = response.body();

        assertEquals(200, response.statusCode());
        assertTrue(body.getBoolean("success"));
        assertEquals(ApiCommands.LOGIN_SUCCESSFUL, body.getString("message"));
        assertEquals(user.getString("user_email"), body.getJSONObject("data").getString("email"));
        assertEquals(user.getString("user_id"), body.getJSONObject("data").getString("id"));
        assertEquals(user.getString("user_name"), body.getJSONObject("data").getString("name"));

        ApiCommands.logInUserViaApi(apiClient, key);
        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC040 - Log in as an existing user via API - Bad request @API @FULL @NEGATIVE")
    void shouldRejectInvalidEmailOnLogin() {
        String key = WebCommands.createFixtureKey();
        ApiCommands.createUserViaApi(apiClient, key);
        JSONObject user = readFixture(key);

        ApiCommands.ApiResponse response = apiClient.post(usersUrl(ApiCommands.LOGIN), new JSONObject()
                .put("email", "@" + user.getString("user_email"))
                .put("password", user.getString("user_password")), null);

        ApiCommands.assertBadRequest(response, ApiCommands.VALID_EMAIL_REQUIRED);

        ApiCommands.logInUserViaApi(apiClient, key);
        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC050 - Log in as an existing user via API - Unauthorized request @API @FULL @NEGATIVE")
    void shouldRejectWrongPasswordOnLogin() {
        String key = WebCommands.createFixtureKey();
        ApiCommands.createUserViaApi(apiClient, key);
        JSONObject user = readFixture(key);

        ApiCommands.ApiResponse response = apiClient.post(usersUrl(ApiCommands.LOGIN), new JSONObject()
                .put("email", user.getString("user_email"))
                .put("password", "@" + user.getString("user_password")), null);

        ApiCommands.assertUnauthorized(response, ApiCommands.INCORRECT_EMAIL_OR_PASSWORD);

        ApiCommands.logInUserViaApi(apiClient, key);
        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC060 - Retrieve user profile information via API @API @BASIC @FULL")
    void shouldRetrieveUserProfile() {
        String key = WebCommands.createFixtureKey();
        ApiCommands.createUserViaApi(apiClient, key);
        ApiCommands.logInUserViaApi(apiClient, key);
        JSONObject user = readFixture(key);

        ApiCommands.ApiResponse response = apiClient.get(usersUrl(ApiCommands.PROFILE), Map.of("X-Auth-Token", user.getString("user_token")));
        JSONObject body = response.body();

        assertEquals(200, response.statusCode());
        assertTrue(body.getBoolean("success"));
        assertEquals(ApiCommands.PROFILE_SUCCESSFUL, body.getString("message"));
        assertEquals(user.getString("user_email"), body.getJSONObject("data").getString("email"));
        assertEquals(user.getString("user_id"), body.getJSONObject("data").getString("id"));
        assertEquals(user.getString("user_name"), body.getJSONObject("data").getString("name"));

        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC070 - Retrieve user profile information via API - Bad request @API @FULL @NEGATIVE")
    void shouldRejectBadContentFormatOnProfile() {
        String key = WebCommands.createFixtureKey();
        ApiCommands.createUserViaApi(apiClient, key);
        ApiCommands.logInUserViaApi(apiClient, key);
        JSONObject user = readFixture(key);

        ApiCommands.ApiResponse response = apiClient.get(usersUrl(ApiCommands.PROFILE), Map.of(
                "X-Auth-Token", user.getString("user_token"),
                "x-content-format", "badRequest"
        ));

        ApiCommands.assertBadRequest(response, ApiCommands.INVALID_CONTENT_FORMAT);

        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC080 - Retrieve user profile information via API - Unauthorized request @API @FULL @NEGATIVE")
    void shouldRejectUnauthorizedProfileRequest() {
        String key = WebCommands.createFixtureKey();
        ApiCommands.createUserViaApi(apiClient, key);
        ApiCommands.logInUserViaApi(apiClient, key);
        JSONObject user = readFixture(key);

        ApiCommands.ApiResponse response = apiClient.get(usersUrl(ApiCommands.PROFILE), Map.of("X-Auth-Token", "@" + user.getString("user_token")));

        ApiCommands.assertUnauthorized(response, ApiCommands.ACCESS_TOKEN_INVALID);

        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC090 - Update the user profile information via API @API @BASIC @FULL")
    void shouldUpdateUserProfile() {
        String key = WebCommands.createFixtureKey();
        ApiCommands.createUserViaApi(apiClient, key);
        ApiCommands.logInUserViaApi(apiClient, key);
        JSONObject user = readFixture(key);
        FakerData.UserProfileUpdateData updatedUser = FakerData.generateUserProfileUpdateData();

        ApiCommands.ApiResponse response = apiClient.patch(usersUrl(ApiCommands.PROFILE), new JSONObject()
                        .put("name", updatedUser.name())
                        .put("phone", updatedUser.phone())
                        .put("company", updatedUser.company()),
                Map.of("X-Auth-Token", user.getString("user_token")));
        JSONObject body = response.body();

        assertEquals(200, response.statusCode());
        assertTrue(body.getBoolean("success"));
        assertEquals(ApiCommands.PROFILE_UPDATED_SUCCESSFUL, body.getString("message"));
        assertEquals(user.getString("user_email"), body.getJSONObject("data").getString("email"));
        assertEquals(user.getString("user_id"), body.getJSONObject("data").getString("id"));
        assertEquals(updatedUser.name(), body.getJSONObject("data").getString("name"));
        assertEquals(updatedUser.phone(), body.getJSONObject("data").getString("phone"));
        assertEquals(updatedUser.company(), body.getJSONObject("data").getString("company"));

        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC100 - Update the user profile information via API - Bad request @API @FULL @NEGATIVE")
    void shouldRejectBadProfileUpdate() {
        String key = WebCommands.createFixtureKey();
        ApiCommands.createUserViaApi(apiClient, key);
        ApiCommands.logInUserViaApi(apiClient, key);
        JSONObject user = readFixture(key);
        FakerData.UserProfileUpdateData profileUpdate = FakerData.generateUserProfileUpdateData();

        ApiCommands.ApiResponse response = apiClient.patch(usersUrl(ApiCommands.PROFILE), new JSONObject()
                        .put("company", profileUpdate.company())
                        .put("name", "6@#")
                        .put("phone", profileUpdate.phone()),
                Map.of("X-Auth-Token", user.getString("user_token")));

        ApiCommands.assertBadRequest(response, ApiCommands.USER_NAME_BETWEEN_4_30);

        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC110 - Update the user profile information via API - Unauthorized request @API @FULL @NEGATIVE")
    void shouldRejectUnauthorizedProfileUpdate() {
        String key = WebCommands.createFixtureKey();
        ApiCommands.createUserViaApi(apiClient, key);
        ApiCommands.logInUserViaApi(apiClient, key);
        JSONObject user = readFixture(key);
        FakerData.UserProfileUpdateData updatedUser = FakerData.generateUserProfileUpdateData();

        ApiCommands.ApiResponse response = apiClient.patch(usersUrl(ApiCommands.PROFILE), new JSONObject()
                        .put("name", updatedUser.name())
                        .put("phone", updatedUser.phone())
                        .put("company", updatedUser.company()),
                Map.of("X-Auth-Token", "@" + user.getString("user_token")));

        ApiCommands.assertUnauthorized(response, ApiCommands.ACCESS_TOKEN_INVALID);

        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC120 - Change a user's password via API @API @BASIC @FULL")
    void shouldChangePassword() {
        String key = WebCommands.createFixtureKey();
        ApiCommands.createUserViaApi(apiClient, key);
        ApiCommands.logInUserViaApi(apiClient, key);
        JSONObject user = readFixture(key);
        String newPassword = FakerData.generatePassword();

        ApiCommands.ApiResponse response = apiClient.post(usersUrl(ApiCommands.CHANGE_PASSWORD), new JSONObject()
                        .put("currentPassword", user.getString("user_password"))
                        .put("newPassword", newPassword),
                Map.of("X-Auth-Token", user.getString("user_token")));
        JSONObject body = response.body();

        assertEquals(200, response.statusCode());
        assertTrue(body.getBoolean("success"));
        assertEquals(ApiCommands.THE_PASSWORD_WAS_SUCCESSFULLY_UPDATED, body.getString("message"));
        assertNotEquals(user.getString("user_password"), newPassword);

        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC130 - Change a user's password via API - Bad request @API @FULL @NEGATIVE")
    void shouldRejectShortPasswordChange() {
        String key = WebCommands.createFixtureKey();
        ApiCommands.createUserViaApi(apiClient, key);
        ApiCommands.logInUserViaApi(apiClient, key);
        JSONObject user = readFixture(key);

        ApiCommands.ApiResponse response = apiClient.post(usersUrl(ApiCommands.CHANGE_PASSWORD), new JSONObject()
                        .put("currentPassword", user.getString("user_password"))
                        .put("newPassword", "123"),
                Map.of("X-Auth-Token", user.getString("user_token")));

        ApiCommands.assertBadRequest(response, ApiCommands.NEW_PASSWORD_BETWEEN_6_30);

        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC140 - Change a user's password via API - Unauthorized request @API @FULL @NEGATIVE")
    void shouldRejectUnauthorizedPasswordChange() {
        String key = WebCommands.createFixtureKey();
        ApiCommands.createUserViaApi(apiClient, key);
        ApiCommands.logInUserViaApi(apiClient, key);
        JSONObject user = readFixture(key);
        String newPassword = FakerData.generatePassword();

        ApiCommands.ApiResponse response = apiClient.post(usersUrl(ApiCommands.CHANGE_PASSWORD), new JSONObject()
                        .put("currentPassword", user.getString("user_password"))
                        .put("newPassword", newPassword),
                Map.of("X-Auth-Token", "@" + user.getString("user_token")));

        ApiCommands.assertUnauthorized(response, ApiCommands.ACCESS_TOKEN_INVALID);

        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC150 - Log out a user via API @API @BASIC @FULL")
    void shouldLogoutUser() {
        String key = WebCommands.createFixtureKey();
        ApiCommands.createUserViaApi(apiClient, key);
        ApiCommands.logInUserViaApi(apiClient, key);
        JSONObject user = readFixture(key);

        ApiCommands.ApiResponse response = apiClient.delete(usersUrl(ApiCommands.LOGOUT), Map.of("X-Auth-Token", user.getString("user_token")));
        JSONObject body = response.body();

        assertEquals(200, response.statusCode());
        assertTrue(body.getBoolean("success"));
        assertEquals(ApiCommands.USER_HAS_BEEN_SUCCESSFULLY_LOGGED_OUT, body.getString("message"));

        ApiCommands.logInUserViaApi(apiClient, key);
        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC160 - Log out a user via API - Bad request @API @FULL @NEGATIVE")
    void shouldRejectBadLogoutRequest() {
        String key = WebCommands.createFixtureKey();
        ApiCommands.createUserViaApi(apiClient, key);
        ApiCommands.logInUserViaApi(apiClient, key);
        JSONObject user = readFixture(key);

        ApiCommands.ApiResponse response = apiClient.delete(usersUrl(ApiCommands.LOGOUT), Map.of(
                "X-Auth-Token", user.getString("user_token"),
                "x-content-format", "badRequest"
        ));

        ApiCommands.assertBadRequest(response, ApiCommands.INVALID_CONTENT_FORMAT);

        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC170 - Log out a user via API - Unauthorized request @API @FULL @NEGATIVE")
    void shouldRejectUnauthorizedLogoutRequest() {
        String key = WebCommands.createFixtureKey();
        ApiCommands.createUserViaApi(apiClient, key);
        ApiCommands.logInUserViaApi(apiClient, key);
        JSONObject user = readFixture(key);

        ApiCommands.ApiResponse response = apiClient.delete(usersUrl(ApiCommands.LOGOUT), Map.of("X-Auth-Token", "@" + user.getString("user_token")));

        ApiCommands.assertUnauthorized(response, ApiCommands.ACCESS_TOKEN_INVALID);

        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC180 - Delete user account via API @API @BASIC @FULL")
    void shouldDeleteUserAccount() {
        String key = WebCommands.createFixtureKey();
        ApiCommands.createUserViaApi(apiClient, key);
        ApiCommands.logInUserViaApi(apiClient, key);
        JSONObject user = readFixture(key);

        ApiCommands.ApiResponse response = apiClient.delete(usersUrl(ApiCommands.DELETE_ACCOUNT), Map.of("X-Auth-Token", user.getString("user_token")));
        JSONObject body = response.body();

        assertEquals(200, response.statusCode());
        assertTrue(body.getBoolean("success"));
        assertEquals(ApiCommands.ACCOUNT_DELETED_SUCCESSFULLY, body.getString("message"));

        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC190 - Delete user account via API - Bad request @API @FULL @NEGATIVE")
    void shouldRejectBadDeleteAccountRequest() {
        String key = WebCommands.createFixtureKey();
        ApiCommands.createUserViaApi(apiClient, key);
        ApiCommands.logInUserViaApi(apiClient, key);
        JSONObject user = readFixture(key);

        ApiCommands.ApiResponse response = apiClient.delete(usersUrl(ApiCommands.DELETE_ACCOUNT), Map.of(
                "X-Auth-Token", user.getString("user_token"),
                "x-content-format", "badRequest"
        ));

        ApiCommands.assertBadRequest(response, ApiCommands.INVALID_CONTENT_FORMAT);

        ApiCommands.deleteUserViaApi(apiClient, key);
        WebCommands.deleteJsonFile(key);
    }

    @Test
    @DisplayName("TC200 - Delete user account via API - Unauthorized request @API @FULL @NEGATIVE")
    void shouldRejectUnauthorizedDeleteAccountRequest() {
        String key = WebCommands.createFixtureKey();
        ApiCommands.createUserViaApi(apiClient, key);
        ApiCommands.logInUserViaApi(apiClient, key);
        JSONObject user = readFixture(key);

        ApiCommands.ApiResponse response = apiClient.delete(usersUrl(ApiCommands.DELETE_ACCOUNT), Map.of("X-Auth-Token", "@" + user.getString("user_token")));

        ApiCommands.assertUnauthorized(response, ApiCommands.ACCESS_TOKEN_INVALID);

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
            if (testInstance instanceof UsersApiTests apiBase) {
                artifacts.addAll(apiBase.captureFailureArtifacts(context));
            }

            JiraReporter.reportFailure("junit", displayName, specName, JiraReporter.failureSummary(cause), artifacts);
        }
    }
}