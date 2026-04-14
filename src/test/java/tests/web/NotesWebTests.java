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
import org.openqa.selenium.WebElement;
import pages.HomePage;
import pages.LoginPage;
import pages.NoteDetailsPage;
import pages.NoteModalPage;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
@ExtendWith({NotesWebTests.PlaywrightStyleFilterExtension.class, NotesWebTests.JiraJunitExtension.class})
public class NotesWebTests {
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
    private static final Map<String, String> CATEGORY_COLOR_MAP = Map.of(
            "Home", "rgb(255, 145, 0)",
            "Work", "rgb(92, 107, 192)",
            "Personal", "rgb(50, 140, 160)"
    );
    private static final String COMPLETED_COLOR = "rgba(40, 46, 41, 0.6)";

    @Test
    @DisplayName("TC550 - Create a new note via WEB @WEB @BASIC @FULL")
    void shouldCreateNoteViaWeb() {
        String fixtureKey = WebCommands.createFixtureKey();
        HomePage homePage = new HomePage();
        LoginPage loginPage = new LoginPage();
        NoteDetailsPage noteDetailsPage = new NoteDetailsPage();

        WebCommands.createUserViaWeb(fixtureKey);
        WebCommands.logInUserViaWeb(fixtureKey);
        WebCommands.createNoteViaWeb(fixtureKey);
        JSONObject fixture = WebCommands.readFixtureData(fixtureKey);

        homePage.gotoPage();
        WebElement card = findCardOrFail(homePage, fixture.getString("note_title"));
        assertTrue(card.isDisplayed());
        assertTrue(homePage.noteCardTitle(card).contains(fixture.getString("note_title")));
        assertTrue(homePage.noteCardDescription(card).contains(fixture.getString("note_description")));

        String listUpdatedAt = homePage.noteCardUpdatedAt(card).trim();
        assertTrue(listUpdatedAt.length() > 10);

        if (fixture.getBoolean("note_completed")) {
            assertTrue(homePage.noteCardToggleSwitchSelected(card));
        } else {
            assertFalse(homePage.noteCardToggleSwitchSelected(card));
        }

        String expectedColor = fixture.getBoolean("note_completed")
                ? COMPLETED_COLOR
                : CATEGORY_COLOR_MAP.get(fixture.getString("note_category"));
        assertEquals(normalizeColor(expectedColor), normalizeColor(homePage.noteCardHeaderBackgroundColor(card)));

        WebCommands.driver().get(WebCommands.notesAppUrl() + "/notes/" + fixture.getString("note_id"));
        noteDetailsPage.expectLoaded();
        assertTrue(noteDetailsPage.noteTitle().contains(fixture.getString("note_title")));
        assertTrue(noteDetailsPage.noteDescription().contains(fixture.getString("note_description")));
        assertEquals(listUpdatedAt, noteDetailsPage.noteUpdatedAt().trim());

        if (fixture.getBoolean("note_completed")) {
            assertTrue(noteDetailsPage.toggleSwitchSelected());
        } else {
            assertFalse(noteDetailsPage.toggleSwitchSelected());
        }

        assertEquals(normalizeColor(expectedColor), normalizeColor(noteDetailsPage.noteTitleBackgroundColor()));
        assertEquals(fixture.getString("note_id"), noteDetailsPage.captureNoteIdFromUrl());

        WebCommands.deleteUserViaWeb();
        loginPage.expectAccountDeletedAlert();
        WebCommands.deleteJsonFile(fixtureKey);
    }

    @Test
    @DisplayName("TC560 - Create a new note via WEB - Invalid title @WEB @FULL @NEGATIVE")
    void shouldRejectInvalidTitleOnNoteCreationViaWeb() {
        String fixtureKey = WebCommands.createFixtureKey();
        HomePage homePage = new HomePage();
        LoginPage loginPage = new LoginPage();
        NoteModalPage noteModalPage = new NoteModalPage();

        WebCommands.createUserViaWeb(fixtureKey);
        WebCommands.logInUserViaWeb(fixtureKey);
        homePage.gotoPage();
        homePage.clickAddNote();

        FakerData.NoteData note = FakerData.generateNoteData();
        FakerData.InvalidNoteData invalidNote = FakerData.generateInvalidNoteData();
        noteModalPage.selectCategory(note.category());
        noteModalPage.setTitle(invalidNote.title());
        noteModalPage.setDescription(note.description());
        noteModalPage.submit();
        noteModalPage.expectTitleValidationError();

        WebCommands.deleteUserViaWeb();
        loginPage.expectAccountDeletedAlert();
        WebCommands.deleteJsonFile(fixtureKey);
    }

    @Test
    @DisplayName("TC570 - Create a new note via WEB - Invalid description @WEB @FULL @NEGATIVE")
    void shouldRejectInvalidDescriptionOnNoteCreationViaWeb() {
        String fixtureKey = WebCommands.createFixtureKey();
        HomePage homePage = new HomePage();
        LoginPage loginPage = new LoginPage();
        NoteModalPage noteModalPage = new NoteModalPage();

        WebCommands.createUserViaWeb(fixtureKey);
        WebCommands.logInUserViaWeb(fixtureKey);
        homePage.gotoPage();
        homePage.clickAddNote();

        FakerData.NoteData note = FakerData.generateNoteData();
        FakerData.InvalidNoteData invalidNote = FakerData.generateInvalidNoteData();
        noteModalPage.selectCategory(note.category());
        noteModalPage.setTitle(note.title());
        noteModalPage.setDescription(invalidNote.description());
        noteModalPage.submit();
        noteModalPage.expectDescriptionValidationError();

        WebCommands.deleteUserViaWeb();
        loginPage.expectAccountDeletedAlert();
        WebCommands.deleteJsonFile(fixtureKey);
    }

    @Test
    @DisplayName("TC580 - Get all notes via WEB @WEB @BASIC @FULL")
    void shouldGetAllNotesViaWeb() {
        String fixtureKey = WebCommands.createFixtureKey();
        HomePage homePage = new HomePage();
        LoginPage loginPage = new LoginPage();
        NoteModalPage noteModalPage = new NoteModalPage();

        WebCommands.createUserViaWeb(fixtureKey);
        WebCommands.logInUserViaWeb(fixtureKey);

        List<FakerData.NoteData> notes = List.of(FakerData.generateNoteData(), FakerData.generateNoteData(), FakerData.generateNoteData(), FakerData.generateNoteData());
        for (FakerData.NoteData note : notes) {
            homePage.gotoPage();
            homePage.clickAddNote();
            noteModalPage.expectAddModalVisible();
            noteModalPage.fillAndSubmit(note);
            homePage.gotoPage();
            WebElement createdCard = findCardOrFail(homePage, note.title());
            assertTrue(createdCard.isDisplayed());
        }

        homePage.gotoPage();
        for (FakerData.NoteData note : notes) {
            WebElement card = findCardOrFail(homePage, note.title());
            assertTrue(card.isDisplayed());
            assertTrue(homePage.noteCardTitle(card).contains(note.title()));
            assertTrue(homePage.noteCardDescription(card).contains(note.description()));
        }

        WebCommands.deleteUserViaWeb();
        loginPage.expectAccountDeletedAlert();
        WebCommands.deleteJsonFile(fixtureKey);
    }

    @Test
    @DisplayName("TC590 - Get note by ID via WEB @WEB @BASIC @FULL")
    void shouldGetNoteByIdViaWeb() {
        String fixtureKey = WebCommands.createFixtureKey();
        HomePage homePage = new HomePage();
        LoginPage loginPage = new LoginPage();
        NoteDetailsPage noteDetailsPage = new NoteDetailsPage();

        WebCommands.createUserViaWeb(fixtureKey);
        WebCommands.logInUserViaWeb(fixtureKey);
        WebCommands.createNoteViaWeb(fixtureKey);
        JSONObject fixture = WebCommands.readFixtureData(fixtureKey);

        homePage.gotoPage();
        homePage.clickViewByTitle(fixture.getString("note_title"));
        noteDetailsPage.expectLoaded();
        assertTrue(noteDetailsPage.noteTitle().contains(fixture.getString("note_title")));
        assertTrue(noteDetailsPage.noteDescription().contains(fixture.getString("note_description")));
        assertEquals(fixture.getString("note_id"), noteDetailsPage.captureNoteIdFromUrl());

        WebCommands.deleteUserViaWeb();
        loginPage.expectAccountDeletedAlert();
        WebCommands.deleteJsonFile(fixtureKey);
    }

    @Test
    @DisplayName("TC600 - Update note via WEB @WEB @BASIC @FULL")
    void shouldUpdateNoteViaWeb() {
        String fixtureKey = WebCommands.createFixtureKey();
        HomePage homePage = new HomePage();
        LoginPage loginPage = new LoginPage();
        NoteDetailsPage noteDetailsPage = new NoteDetailsPage();
        NoteModalPage noteModalPage = new NoteModalPage();

        WebCommands.createUserViaWeb(fixtureKey);
        WebCommands.logInUserViaWeb(fixtureKey);
        WebCommands.createNoteViaWeb(fixtureKey);
        JSONObject fixture = WebCommands.readFixtureData(fixtureKey);
        FakerData.NoteData updatedNote = FakerData.generateNoteData();

        homePage.gotoPage();
        homePage.clickViewByTitle(fixture.getString("note_title"));
        noteDetailsPage.expectLoaded();
        noteDetailsPage.openEditModal();
        noteModalPage.expectEditModalVisible();
        noteModalPage.setTitle(updatedNote.title());
        noteModalPage.setDescription(updatedNote.description());
        noteModalPage.submit();

        WebCommands.waitDriver().until(driver -> noteDetailsPage.noteTitle().contains(updatedNote.title()));
        WebCommands.waitDriver().until(driver -> noteDetailsPage.noteDescription().contains(updatedNote.description()));
        assertTrue(noteDetailsPage.noteTitle().contains(updatedNote.title()));
        assertTrue(noteDetailsPage.noteDescription().contains(updatedNote.description()));

        WebCommands.deleteUserViaWeb();
        loginPage.expectAccountDeletedAlert();
        WebCommands.deleteJsonFile(fixtureKey);
    }

    @Test
    @DisplayName("TC610 - Update note via WEB - Invalid title @WEB @FULL @NEGATIVE")
    void shouldRejectInvalidTitleOnNoteUpdateViaWeb() {
        String fixtureKey = WebCommands.createFixtureKey();
        HomePage homePage = new HomePage();
        LoginPage loginPage = new LoginPage();
        NoteDetailsPage noteDetailsPage = new NoteDetailsPage();
        NoteModalPage noteModalPage = new NoteModalPage();

        WebCommands.createUserViaWeb(fixtureKey);
        WebCommands.logInUserViaWeb(fixtureKey);
        WebCommands.createNoteViaWeb(fixtureKey);
        JSONObject fixture = WebCommands.readFixtureData(fixtureKey);
        FakerData.InvalidNoteData invalidNote = FakerData.generateInvalidNoteData();

        homePage.gotoPage();
        homePage.clickViewByTitle(fixture.getString("note_title"));
        noteDetailsPage.expectLoaded();
        noteDetailsPage.openEditModal();
        noteModalPage.expectEditModalVisible();
        noteModalPage.setTitle(invalidNote.title());
        noteModalPage.submit();
        noteModalPage.expectTitleValidationError();

        WebCommands.deleteUserViaWeb();
        loginPage.expectAccountDeletedAlert();
        WebCommands.deleteJsonFile(fixtureKey);
    }

    @Test
    @DisplayName("TC620 - Toggle note completed status via WEB @WEB @BASIC @FULL")
    void shouldToggleCompletedStatusViaWeb() {
        String fixtureKey = WebCommands.createFixtureKey();
        HomePage homePage = new HomePage();
        LoginPage loginPage = new LoginPage();

        WebCommands.createUserViaWeb(fixtureKey);
        WebCommands.logInUserViaWeb(fixtureKey);
        WebCommands.createNoteViaWeb(fixtureKey);
        JSONObject fixture = WebCommands.readFixtureData(fixtureKey);
        NoteDetailsPage noteDetailsPage = new NoteDetailsPage();

        homePage.gotoPage();
        homePage.clickViewByTitle(fixture.getString("note_title"));
        noteDetailsPage.expectLoaded();
        noteDetailsPage.toggleCompleted();

        if (fixture.getBoolean("note_completed")) {
            assertFalse(noteDetailsPage.toggleSwitchSelected());
        } else {
            assertTrue(noteDetailsPage.toggleSwitchSelected());
        }

        WebCommands.deleteUserViaWeb();
        loginPage.expectAccountDeletedAlert();
        WebCommands.deleteJsonFile(fixtureKey);
    }

    @Test
    @DisplayName("TC630 - Delete note via WEB @WEB @BASIC @FULL")
    void shouldDeleteNoteViaWeb() {
        String fixtureKey = WebCommands.createFixtureKey();
        HomePage homePage = new HomePage();
        LoginPage loginPage = new LoginPage();
        NoteDetailsPage noteDetailsPage = new NoteDetailsPage();

        WebCommands.createUserViaWeb(fixtureKey);
        WebCommands.logInUserViaWeb(fixtureKey);
        WebCommands.createNoteViaWeb(fixtureKey);
        JSONObject fixture = WebCommands.readFixtureData(fixtureKey);

        homePage.gotoPage();
        homePage.clickViewByTitle(fixture.getString("note_title"));
        noteDetailsPage.expectLoaded();
        noteDetailsPage.deleteNote();
        homePage.expectNotesListVisible();
        homePage.expectEmptyNotesMessage();

        WebCommands.deleteUserViaWeb();
        loginPage.expectAccountDeletedAlert();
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

    private static String normalizeColor(String color) {
        return color.replace("rgba(", "rgb(").replace(", 1)", ")").trim();
    }

    private static WebElement findCardOrFail(HomePage homePage, String title) {
        WebElement card = null;
        for (int attempt = 0; attempt < 3; attempt++) {
            homePage.gotoPage();
            card = homePage.noteCardByTitle(title);
            if (card != null) {
                return card;
            }
        }
        assertNotNull(card, "Expected note card for title " + title);
        return card;
    }

    public static class JiraJunitExtension implements TestWatcher, TestExecutionExceptionHandler {
        private static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(JiraJunitExtension.class);

        @Override
        public void handleTestExecutionException(ExtensionContext context, Throwable cause) throws Throwable {
            Object testInstance = context.getTestInstance().orElse(null);
            if (testInstance instanceof NotesWebTests webBase) {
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