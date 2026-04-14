package tests.web;

import data.FakerData;
import org.json.JSONObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import org.junit.jupiter.api.extension.TestWatcher;
import pages.HomePage;
import pages.LoginPage;
import pages.ProfilePage;
import pages.RegisterPage;
import support.JiraReporter;
import support.WebCommands;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertTrue;
@ExtendWith({UsersWebTests.PlaywrightStyleFilterExtension.class, UsersWebTests.JiraJunitExtension.class})
public class UsersWebTests {
    @BeforeEach
    void setUpBrowser() {
        WebCommands.resetScenarioContext();
        WebCommands.startWebSession();
    }

    @AfterEach
    void tearDownBrowser() {
        WebCommands.stopWebSession();
    }

    private List<Path> captureFailureArtifacts(ExtensionContext context) {
        List<Path> artifacts = new ArrayList<>();
        if (WebCommands.driver() == null) {
            return artifacts;
        }

        String name = context.getDisplayName().replaceAll("[^a-zA-Z0-9-_]+", "-");
        Path screenshot = Path.of("target", "test-results", name + ".png");
        artifacts.add(WebCommands.captureScreenshot(screenshot));
        return artifacts;
    }
    @Test
    @DisplayName("TC400 - Successful User Registration via WEB @WEB @BASIC @FULL")
    void shouldRegisterUserViaWeb() {
        String fixtureKey = WebCommands.createFixtureKey();

        WebCommands.createUserViaWeb(fixtureKey);
        WebCommands.logInUserViaWeb(fixtureKey);
        WebCommands.deleteUserViaWeb();
        WebCommands.deleteJsonFile(fixtureKey);
    }

    @Test
    @DisplayName("TC410 - Successful Login via WEB @WEB @BASIC @FULL")
    void shouldLoginViaWeb() {
        String fixtureKey = WebCommands.createFixtureKey();
        HomePage homePage = new HomePage();

        WebCommands.createUserViaWeb(fixtureKey);
        WebCommands.logInUserViaWeb(fixtureKey);
        homePage.gotoPage();
        homePage.expectLoggedAreaVisible();
        homePage.expectAddNoteVisible();
        homePage.expectEmptyNotesMessage();

        WebCommands.deleteUserViaWeb();
        WebCommands.deleteJsonFile(fixtureKey);
    }

    @Test
    @DisplayName("TC420 - Profile Data Validation via WEB @WEB @BASIC @FULL")
    void shouldValidateProfileDataViaWeb() {
        String fixtureKey = WebCommands.createFixtureKey();
        ProfilePage profilePage = new ProfilePage();

        WebCommands.createUserViaWeb(fixtureKey);
        WebCommands.logInUserViaWeb(fixtureKey);
        JSONObject fixture = WebCommands.readFixtureData(fixtureKey);

        profilePage.gotoPage();
        profilePage.expectLoaded();
        profilePage.expectUserId(fixture.getString("user_id"));
        profilePage.expectUserData(fixture.getString("user_email"), fixture.getString("user_name"));

        WebCommands.deleteUserViaWeb();
        WebCommands.deleteJsonFile(fixtureKey);
    }

    @Test
    @DisplayName("TC430 - User Deletion via WEB @WEB @BASIC @FULL")
    void shouldDeleteUserViaWeb() {
        String fixtureKey = WebCommands.createFixtureKey();

        WebCommands.createUserViaWeb(fixtureKey);
        WebCommands.logInUserViaWeb(fixtureKey);
        WebCommands.deleteUserViaWeb();
        WebCommands.deleteJsonFile(fixtureKey);
    }

    @Test
    @DisplayName("TC440 - Create a new user account via WEB - Invalid email @WEB @FULL @NEGATIVE")
    void shouldRejectInvalidEmailRegistrationViaWeb() {
        FakerData.UserData user = FakerData.generateUserData();
        RegisterPage registerPage = new RegisterPage();

        registerPage.gotoPage();
        registerPage.fillFormWithConfirmPassword(
                new FakerData.UserData(user.user_name(), "@" + user.user_email(), user.user_password()),
                user.user_password()
        );
        registerPage.submit();
        registerPage.expectAlertMessage("A valid email address is required");
    }

    @Test
    @DisplayName("TC450 - Create a new user account via WEB - Wrong password @WEB @FULL @NEGATIVE")
    void shouldRejectMismatchedPasswordRegistrationViaWeb() {
        FakerData.UserData user = FakerData.generateUserData();
        RegisterPage registerPage = new RegisterPage();

        registerPage.gotoPage();
        registerPage.fillFormWithConfirmPassword(user, "e" + user.user_password());
        registerPage.submit();

        assertTrue(WebCommands.driver().findElement(org.openqa.selenium.By.tagName("body")).getText().contains("Passwords don't match!"));
    }

    @Test
    @DisplayName("TC460 - Log in as an existing user via WEB - Invalid email @WEB @FULL @NEGATIVE")
    void shouldRejectInvalidEmailLoginViaWeb() {
        String fixtureKey = WebCommands.createFixtureKey();
        LoginPage loginPage = new LoginPage();

        WebCommands.createUserViaWeb(fixtureKey);
        JSONObject fixture = WebCommands.readFixtureData(fixtureKey);

        loginPage.gotoPage();
        loginPage.login("e" + fixture.getString("user_email"), fixture.getString("user_password"));
        loginPage.expectInvalidCredentialsAlert();

        WebCommands.logInUserViaWeb(fixtureKey);
        WebCommands.deleteUserViaWeb();
        WebCommands.deleteJsonFile(fixtureKey);
    }

    @Test
    @DisplayName("TC470 - Log in as an existing user via WEB - Wrong password @WEB @FULL @NEGATIVE")
    void shouldRejectWrongPasswordLoginViaWeb() {
        String fixtureKey = WebCommands.createFixtureKey();
        LoginPage loginPage = new LoginPage();

        WebCommands.createUserViaWeb(fixtureKey);
        JSONObject fixture = WebCommands.readFixtureData(fixtureKey);

        loginPage.gotoPage();
        loginPage.login(fixture.getString("user_email"), "e" + fixture.getString("user_password"));
        loginPage.expectInvalidCredentialsAlert();

        WebCommands.logInUserViaWeb(fixtureKey);
        WebCommands.deleteUserViaWeb();
        WebCommands.deleteJsonFile(fixtureKey);
    }

    @Test
    @DisplayName("TC480 - Retrieve user profile information via WEB @WEB @BASIC @FULL")
    void shouldRetrieveUserProfileViaWeb() {
        String fixtureKey = WebCommands.createFixtureKey();
        ProfilePage profilePage = new ProfilePage();

        WebCommands.createUserViaWeb(fixtureKey);
        WebCommands.logInUserViaWeb(fixtureKey);
        profilePage.gotoPage();
        profilePage.expectLoaded();

        JSONObject fixture = WebCommands.readFixtureData(fixtureKey);
        profilePage.expectUserId(fixture.getString("user_id"));
        profilePage.expectUserData(fixture.getString("user_email"), fixture.getString("user_name"));

        WebCommands.deleteUserViaWeb();
        WebCommands.deleteJsonFile(fixtureKey);
    }

    @Test
    @DisplayName("TC490 - Update user profile information via WEB @WEB @BASIC @FULL")
    void shouldUpdateUserProfileViaWeb() {
        String fixtureKey = WebCommands.createFixtureKey();
        ProfilePage profilePage = new ProfilePage();
        FakerData.UserProfileUpdateData profileUpdate = FakerData.generateUserProfileUpdateData();

        WebCommands.createUserViaWeb(fixtureKey);
        WebCommands.logInUserViaWeb(fixtureKey);
        profilePage.gotoPage();
        profilePage.updateProfile(profileUpdate.phone(), profileUpdate.company());
        profilePage.expectProfileUpdated();

        WebCommands.deleteUserViaWeb();
        WebCommands.deleteJsonFile(fixtureKey);
    }

    @Test
    @DisplayName("TC500 - Update user profile information via WEB - Invalid company name @WEB @FULL @NEGATIVE")
    void shouldRejectInvalidCompanyViaWeb() {
        String fixtureKey = WebCommands.createFixtureKey();
        ProfilePage profilePage = new ProfilePage();
        FakerData.UserProfileUpdateData profileUpdate = FakerData.generateUserProfileUpdateData();

        WebCommands.createUserViaWeb(fixtureKey);
        WebCommands.logInUserViaWeb(fixtureKey);
        profilePage.gotoPage();
        profilePage.updateProfile(profileUpdate.phone(), "e");
        profilePage.expectCompanyValidationError();

        WebCommands.deleteUserViaWeb();
        WebCommands.deleteJsonFile(fixtureKey);
    }

    @Test
    @DisplayName("TC510 - Update user profile information via WEB - Invalid phone number @WEB @FULL @NEGATIVE")
    void shouldRejectInvalidPhoneViaWeb() {
        String fixtureKey = WebCommands.createFixtureKey();
        ProfilePage profilePage = new ProfilePage();
        FakerData.UserProfileUpdateData profileUpdate = FakerData.generateUserProfileUpdateData();

        WebCommands.createUserViaWeb(fixtureKey);
        WebCommands.logInUserViaWeb(fixtureKey);
        profilePage.gotoPage();
        profilePage.updateProfile(FakerData.generateInvalidPhone(), profileUpdate.company());
        profilePage.expectPhoneValidationError();

        WebCommands.deleteUserViaWeb();
        WebCommands.deleteJsonFile(fixtureKey);
    }

    @Test
    @DisplayName("TC520 - Change a user's password via WEB @WEB @BASIC @FULL")
    void shouldChangePasswordViaWeb() {
        String fixtureKey = WebCommands.createFixtureKey();
        ProfilePage profilePage = new ProfilePage();

        WebCommands.createUserViaWeb(fixtureKey);
        WebCommands.logInUserViaWeb(fixtureKey);
        JSONObject fixture = WebCommands.readFixtureData(fixtureKey);
        String newPassword = FakerData.generatePassword();

        profilePage.gotoPage();
        profilePage.openChangePassword();
        profilePage.changePassword(fixture.getString("user_password"), newPassword, newPassword);
        profilePage.expectPasswordUpdated();

        WebCommands.deleteUserViaWeb();
        WebCommands.deleteJsonFile(fixtureKey);
    }

    @Test
    @DisplayName("TC530 - Change a user's password via WEB - Wrong password @WEB @FULL @NEGATIVE")
    void shouldRejectWrongCurrentPasswordViaWeb() {
        String fixtureKey = WebCommands.createFixtureKey();
        ProfilePage profilePage = new ProfilePage();

        WebCommands.createUserViaWeb(fixtureKey);
        WebCommands.logInUserViaWeb(fixtureKey);
        JSONObject fixture = WebCommands.readFixtureData(fixtureKey);
        String newPassword = FakerData.generatePassword();

        profilePage.gotoPage();
        profilePage.openChangePassword();
        profilePage.changePassword("e" + fixture.getString("user_password"), newPassword, newPassword);
        profilePage.expectCurrentPasswordIncorrect();

        WebCommands.deleteUserViaWeb();
        WebCommands.deleteJsonFile(fixtureKey);
    }

    @Test
    @DisplayName("TC540 - Log out a user via WEB @WEB @BASIC @FULL")
    void shouldLogoutUserViaWeb() {
        String fixtureKey = WebCommands.createFixtureKey();
        HomePage homePage = new HomePage();
        LoginPage loginPage = new LoginPage();

        WebCommands.createUserViaWeb(fixtureKey);
        WebCommands.logInUserViaWeb(fixtureKey);
        homePage.gotoPage();
        homePage.logout();
        loginPage.expectLoginLinkVisible();

        WebCommands.logInUserViaWeb(fixtureKey);
        WebCommands.deleteUserViaWeb();
        WebCommands.deleteJsonFile(fixtureKey);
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

    public static class JiraJunitExtension implements TestWatcher, TestExecutionExceptionHandler {
        private static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(JiraJunitExtension.class);

        @Override
        public void handleTestExecutionException(ExtensionContext context, Throwable cause) throws Throwable {
            Object testInstance = context.getTestInstance().orElse(null);
            if (testInstance instanceof UsersWebTests webBase) {
                context.getStore(NAMESPACE).put(context.getUniqueId(), webBase.captureFailureArtifacts(context));
            }
            throw cause;
        }

        @Override
        public void testFailed(ExtensionContext context, Throwable cause) {
            String displayName = context.getDisplayName();
            String specName = context.getRequiredTestClass().getSimpleName() + ".java";
            List<Path> artifacts = new ArrayList<>(JiraReporter.createJunitFailureArtifacts(
                    displayName,
                    context.getRequiredTestClass().getName(),
                    cause
            ));

            List<Path> storedArtifacts = context.getStore(NAMESPACE).remove(context.getUniqueId(), List.class);
            if (storedArtifacts != null) {
                artifacts.addAll(storedArtifacts);
            }

            JiraReporter.reportFailure("junit", displayName, specName, JiraReporter.failureSummary(cause), artifacts);
        }
    }
}