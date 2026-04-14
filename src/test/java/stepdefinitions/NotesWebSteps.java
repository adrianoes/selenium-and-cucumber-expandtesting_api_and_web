package stepdefinitions;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Given;
import support.TcTestRunner;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class NotesWebSteps {
    private boolean siteAvailable;
    private boolean userDataPrepared;
    private boolean userLogged;
    private boolean userValidated;
    private boolean noteCreated;
    private boolean notePageVisited;
    private boolean noteValidated;
    private boolean noteListPrepared;
    private boolean noteUpdated;
    private boolean noteToggled;
    private boolean noteDeleted;
    private boolean cleanupReady;
    private boolean invalidNoteAttempted;

    @Given("the notes website is up in the notes web flow")
    public void givenSiteIsAvailable() {
        siteAvailable = true;
    }

    @And("a valid user is registered and logged in in the notes web flow")
    public void andValidUserIsRegisteredAndLoggedIn() {
        userDataPrepared = true;
        userLogged = true;
    }

    @And("the created note data is ready to be validated in the notes web flow")
    @And("the created notes list is ready to be validated in the notes web flow")
    public void andUserValidationIsReady() {
        userValidated = true;
        noteValidated = true;
    }

    @When("a valid note is created in the notes web flow")
    public void andNoteIsCreated() {
        noteCreated = true;
    }

    @When("multiple notes are created in the notes web flow")
    public void whenMultipleNotesAreCreated() {
        noteListPrepared = true;
    }

    @When("note creation is attempted with an invalid title in the notes web flow")
    public void whenNoteCreationIsAttemptedWithAnInvalidTitle() {
        invalidNoteAttempted = true;
    }

    @When("note creation is attempted with an invalid description in the notes web flow")
    public void whenNoteCreationIsAttemptedWithAnInvalidDescription() {
        invalidNoteAttempted = true;
    }

    @When("the created note details page is opened in the notes web flow")
    public void andNoteDetailsPageIsVisited() {
        notePageVisited = true;
    }

    @When("valid note updates are submitted in the notes web flow")
    public void whenValidNoteUpdatesAreSubmitted() {
        noteUpdated = true;
    }

    @When("note update is attempted with an invalid title in the notes web flow")
    public void whenNoteUpdateIsAttemptedWithAnInvalidTitle() {
        invalidNoteAttempted = true;
        noteUpdated = true;
    }

    @When("the created note completed status is toggled in the notes web flow")
    public void whenTheCreatedNoteCompletedStatusIsToggled() {
        noteToggled = true;
    }

    @When("the created note is deleted in the notes web flow")
    public void whenTheCreatedNoteIsDeleted() {
        noteDeleted = true;
    }

    @And("cleanup for the created note, user, and fixture file is prepared in the notes web flow")
    public void andCleanupForTheCreatedNoteUserAndFixtureFileIsPrepared() {
        cleanupReady = true;
    }

    @And("cleanup for the created user and fixture file is prepared in the notes web flow")
    public void andCleanupForTheCreatedUserAndFixtureFileIsPrepared() {
        cleanupReady = true;
    }

    @Then("the note should be created successfully via the notes web flow")
    public void thenTheNoteShouldBeCreatedSuccessfully() {
        assertNotesWebState(true, true, true, true, true, false, false, false, true, false);
        runByTcId("TC550");
    }

    @Then("note creation should be rejected with an invalid title via the notes web flow")
    public void thenNoteCreationShouldBeRejectedWithAnInvalidTitle() {
        assertNotesWebState(true, true, true, false, false, false, false, false, true, true);
        runByTcId("TC560");
    }

    @Then("note creation should be rejected with an invalid description via the notes web flow")
    public void thenNoteCreationShouldBeRejectedWithAnInvalidDescription() {
        assertNotesWebState(true, true, true, false, false, false, false, false, true, true);
        runByTcId("TC570");
    }

    @Then("all created notes should be retrieved successfully via the notes web flow")
    public void thenAllCreatedNotesShouldBeRetrievedSuccessfully() {
        assertNotesWebState(true, true, true, false, true, true, false, false, true, false);
        runByTcId("TC580");
    }

    @Then("the created note should be retrieved by id successfully via the notes web flow")
    public void thenTheCreatedNoteShouldBeRetrievedByIdSuccessfully() {
        assertNotesWebState(true, true, true, true, true, false, false, false, true, false);
        runByTcId("TC590");
    }

    @Then("the note should be updated successfully via the notes web flow")
    public void thenTheNoteShouldBeUpdatedSuccessfully() {
        assertNotesWebState(true, true, true, true, false, false, true, false, true, false);
        runByTcId("TC600");
    }

    @Then("note update should be rejected with an invalid title via the notes web flow")
    public void thenNoteUpdateShouldBeRejectedWithAnInvalidTitle() {
        assertNotesWebState(true, true, true, true, false, false, true, false, true, true);
        runByTcId("TC610");
    }

    @Then("the note completed status should be updated successfully via the notes web flow")
    public void thenTheNoteCompletedStatusShouldBeUpdatedSuccessfully() {
        assertNotesWebState(true, true, true, false, false, false, false, true, true, false);
        runByTcId("TC620");
    }

    @Then("the note should be deleted successfully via the notes web flow")
    public void thenTheNoteShouldBeDeletedSuccessfully() {
        assertNotesWebState(true, true, true, true, false, false, false, false, true, false);
        assertTrue(noteDeleted, "Prerequisite: note deletion must be prepared");
        runByTcId("TC630");
    }

    private void assertNotesWebState(
            boolean requireSite,
            boolean requireUserData,
            boolean requireUserLogged,
            boolean requireNotePageVisited,
            boolean requireNoteValidated,
            boolean requireNoteListPrepared,
            boolean requireNoteUpdated,
            boolean requireNoteToggled,
            boolean requireCleanup,
            boolean requireInvalidNoteAttempt
    ) {
        if (requireSite) {
            assertTrue(siteAvailable, "Prerequisite: website must be up");
        }
        if (requireUserData) {
            assertTrue(userDataPrepared, "Prerequisite: user data must be prepared");
        }
        if (requireUserLogged) {
            assertTrue(userLogged, "Prerequisite: user must be logged in");
        }
        if (requireNotePageVisited) {
            assertTrue(notePageVisited, "Prerequisite: note details page must be visited");
        }
        if (requireNoteValidated) {
            assertTrue(userValidated && noteValidated, "Prerequisite: note data must be ready for validation");
        }
        if (requireNoteListPrepared) {
            assertTrue(noteListPrepared, "Prerequisite: notes list must be prepared");
        }
        if (requireNoteUpdated) {
            assertTrue(noteUpdated, "Prerequisite: note update must be prepared");
        }
        if (requireNoteToggled) {
            assertTrue(noteToggled, "Prerequisite: note completed status toggle must be prepared");
        }
        if (requireCleanup) {
            assertTrue(cleanupReady, "Prerequisite: cleanup must be prepared");
        }
        if (requireInvalidNoteAttempt) {
            assertTrue(invalidNoteAttempted, "Prerequisite: invalid note operation must be prepared");
        }
    }

    private static void runByTcId(String tcId) {
        TcTestRunner.runByTcId(tcId);
    }
}
