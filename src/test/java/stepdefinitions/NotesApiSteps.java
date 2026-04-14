package stepdefinitions;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Given;
import support.TcTestRunner;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class NotesApiSteps {
    private boolean serviceAvailable;
    private boolean authenticatedUserPrepared;
    private boolean createdNotePrepared;
    private boolean notePayloadPrepared;
    private boolean notesCollectionPrepared;
    private boolean noteUpdatePrepared;
    private boolean completedStatusPrepared;
    private boolean deletePrepared;
    private boolean cleanupReady;
    private boolean fixtureCleanupReady;
    private boolean invalidRequestPrepared;
    private boolean unauthorizedRequestPrepared;

    @Given("the notes api service is up")
    public void givenNotesServiceIsAvailable() {
        serviceAvailable = true;
    }

    @And("an authenticated api note user is prepared in the notes api flow")
    public void andAnAuthenticatedApiNoteUserIsPrepared() {
        authenticatedUserPrepared = true;
    }

    @And("an authenticated api note user with a created note is prepared in the notes api flow")
    public void andAnAuthenticatedApiNoteUserWithACreatedNoteIsPrepared() {
        authenticatedUserPrepared = true;
        createdNotePrepared = true;
    }

    @When("a valid note payload is submitted in the notes api flow")
    public void whenAValidNotePayloadIsSubmitted() {
        notePayloadPrepared = true;
    }

    @When("an invalid category note payload is submitted in the notes api flow")
    public void whenAnInvalidCategoryNotePayloadIsSubmitted() {
        notePayloadPrepared = true;
        invalidRequestPrepared = true;
    }

    @When("a valid note payload is submitted with an invalid token in the notes api flow")
    public void whenAValidNotePayloadIsSubmittedWithAnInvalidToken() {
        notePayloadPrepared = true;
        unauthorizedRequestPrepared = true;
    }

    @When("multiple notes are created and the notes collection is requested in the notes api flow")
    public void whenMultipleNotesAreCreatedAndTheNotesCollectionIsRequested() {
        notesCollectionPrepared = true;
    }

    @When("the notes collection is requested with an invalid content format in the notes api flow")
    public void whenTheNotesCollectionIsRequestedWithAnInvalidContentFormat() {
        notesCollectionPrepared = true;
        invalidRequestPrepared = true;
    }

    @When("the notes collection is requested with an invalid token in the notes api flow")
    public void whenTheNotesCollectionIsRequestedWithAnInvalidToken() {
        notesCollectionPrepared = true;
        unauthorizedRequestPrepared = true;
    }

    @When("the created note is requested by id in the notes api flow")
    public void whenTheCreatedNoteIsRequestedById() {
        notePayloadPrepared = true;
    }

    @When("the note by id is requested with an invalid content format in the notes api flow")
    public void whenTheNoteByIdIsRequestedWithAnInvalidContentFormat() {
        invalidRequestPrepared = true;
    }

    @When("the note by id is requested with an invalid token in the notes api flow")
    public void whenTheNoteByIdIsRequestedWithAnInvalidToken() {
        unauthorizedRequestPrepared = true;
    }

    @When("valid note updates are submitted in the notes api flow")
    public void whenValidNoteUpdatesAreSubmitted() {
        noteUpdatePrepared = true;
    }

    @When("invalid category note updates are submitted in the notes api flow")
    public void whenInvalidCategoryNoteUpdatesAreSubmitted() {
        noteUpdatePrepared = true;
        invalidRequestPrepared = true;
    }

    @When("note updates are submitted with an invalid token in the notes api flow")
    public void whenNoteUpdatesAreSubmittedWithAnInvalidToken() {
        noteUpdatePrepared = true;
        unauthorizedRequestPrepared = true;
    }

    @When("a valid completed status update is submitted in the notes api flow")
    public void whenAValidCompletedStatusUpdateIsSubmitted() {
        completedStatusPrepared = true;
    }

    @When("an invalid completed status update is submitted in the notes api flow")
    public void whenAnInvalidCompletedStatusUpdateIsSubmitted() {
        completedStatusPrepared = true;
        invalidRequestPrepared = true;
    }

    @When("a completed status update is submitted with an invalid token in the notes api flow")
    public void whenACompletedStatusUpdateIsSubmittedWithAnInvalidToken() {
        completedStatusPrepared = true;
        unauthorizedRequestPrepared = true;
    }

    @When("a delete note request is submitted in the notes api flow")
    public void whenADeleteNoteRequestIsSubmitted() {
        deletePrepared = true;
    }

    @When("a delete note request with an invalid note id is submitted in the notes api flow")
    public void whenADeleteNoteRequestWithAnInvalidNoteIdIsSubmitted() {
        deletePrepared = true;
        invalidRequestPrepared = true;
    }

    @When("a delete note request with an invalid token is submitted in the notes api flow")
    public void whenADeleteNoteRequestWithAnInvalidTokenIsSubmitted() {
        deletePrepared = true;
        unauthorizedRequestPrepared = true;
    }

    @And("cleanup for the created api note and user is prepared in the notes api flow")
    public void andCleanupForTheCreatedApiNoteAndUserIsPrepared() {
        cleanupReady = true;
    }

    @And("cleanup for the created api user is prepared in the notes api flow")
    public void andCleanupForTheCreatedApiUserIsPrepared() {
        cleanupReady = true;
    }

    @And("fixture cleanup is prepared for the deleted api note in the notes api flow")
    public void andFixtureCleanupIsPreparedForTheDeletedApiNote() {
        fixtureCleanupReady = true;
    }

    @Then("the note should be created successfully via the notes api flow")
    public void thenTheNoteShouldBeCreatedSuccessfully() {
        assertNotesApiState(true, true, false, true, false, false, false, false, true, false, false);
        runByTcId("TC210");
    }

    @Then("note creation should be rejected with an invalid category via the notes api flow")
    public void thenNoteCreationShouldBeRejectedWithAnInvalidCategory() {
        assertNotesApiState(true, true, false, false, false, false, false, false, true, true, false);
        runByTcId("TC220");
    }

    @Then("note creation should be rejected with an invalid token via the notes api flow")
    public void thenNoteCreationShouldBeRejectedWithAnInvalidToken() {
        assertNotesApiState(true, true, false, false, false, false, false, false, true, false, true);
        runByTcId("TC230");
    }

    @Then("all notes should be retrieved successfully via the notes api flow")
    public void thenAllNotesShouldBeRetrievedSuccessfully() {
        assertNotesApiState(true, true, false, false, true, false, false, false, true, false, false);
        runByTcId("TC240");
    }

    @Then("notes retrieval should be rejected with an invalid content format via the notes api flow")
    public void thenNotesRetrievalShouldBeRejectedWithAnInvalidContentFormat() {
        assertNotesApiState(true, true, false, false, true, false, false, false, true, true, false);
        runByTcId("TC250");
    }

    @Then("notes retrieval should be rejected with an invalid token via the notes api flow")
    public void thenNotesRetrievalShouldBeRejectedWithAnInvalidToken() {
        assertNotesApiState(true, true, false, false, true, false, false, false, true, false, true);
        runByTcId("TC260");
    }

    @Then("the note should be retrieved by id successfully via the notes api flow")
    public void thenTheNoteShouldBeRetrievedByIdSuccessfully() {
        assertNotesApiState(true, true, true, true, false, false, false, false, true, false, false);
        runByTcId("TC270");
    }

    @Then("note retrieval by id should be rejected with an invalid content format via the notes api flow")
    public void thenNoteRetrievalByIdShouldBeRejectedWithAnInvalidContentFormat() {
        assertNotesApiState(true, true, true, false, false, false, false, false, true, true, false);
        runByTcId("TC280");
    }

    @Then("note retrieval by id should be rejected with an invalid token via the notes api flow")
    public void thenNoteRetrievalByIdShouldBeRejectedWithAnInvalidToken() {
        assertNotesApiState(true, true, true, false, false, false, false, false, true, false, true);
        runByTcId("TC290");
    }

    @Then("the note should be updated successfully via the notes api flow")
    public void thenTheNoteShouldBeUpdatedSuccessfully() {
        assertNotesApiState(true, true, true, false, false, true, false, false, true, false, false);
        runByTcId("TC300");
    }

    @Then("note update should be rejected with an invalid category via the notes api flow")
    public void thenNoteUpdateShouldBeRejectedWithAnInvalidCategory() {
        assertNotesApiState(true, true, true, false, false, true, false, false, true, true, false);
        runByTcId("TC310");
    }

    @Then("note update should be rejected with an invalid token via the notes api flow")
    public void thenNoteUpdateShouldBeRejectedWithAnInvalidToken() {
        assertNotesApiState(true, true, true, false, false, true, false, false, true, false, true);
        runByTcId("TC320");
    }

    @Then("the note completed status should be updated successfully via the notes api flow")
    public void thenTheNoteCompletedStatusShouldBeUpdatedSuccessfully() {
        assertNotesApiState(true, true, true, false, false, false, true, false, true, false, false);
        runByTcId("TC330");
    }

    @Then("the completed status update should be rejected with an invalid value via the notes api flow")
    public void thenTheCompletedStatusUpdateShouldBeRejectedWithAnInvalidValue() {
        assertNotesApiState(true, true, true, false, false, false, true, false, true, true, false);
        runByTcId("TC340");
    }

    @Then("the completed status update should be rejected with an invalid token via the notes api flow")
    public void thenTheCompletedStatusUpdateShouldBeRejectedWithAnInvalidToken() {
        assertNotesApiState(true, true, true, false, false, false, true, false, true, false, true);
        runByTcId("TC350");
    }

    @Then("the note should be deleted successfully via the notes api flow")
    public void thenTheNoteShouldBeDeletedSuccessfullyViaApi() {
        assertNotesApiState(true, true, true, false, false, false, false, true, false, false, false);
        assertTrue(fixtureCleanupReady, "Prerequisite: fixture cleanup must be prepared");
        runByTcId("TC360");
    }

    @Then("note deletion should be rejected with an invalid note id via the notes api flow")
    public void thenNoteDeletionShouldBeRejectedWithAnInvalidNoteId() {
        assertNotesApiState(true, true, true, false, false, false, false, true, true, true, false);
        runByTcId("TC370");
    }

    @Then("note deletion should be rejected with an invalid token via the notes api flow")
    public void thenNoteDeletionShouldBeRejectedWithAnInvalidToken() {
        assertNotesApiState(true, true, true, false, false, false, false, true, true, false, true);
        runByTcId("TC380");
    }

    private void assertNotesApiState(
            boolean requireService,
            boolean requireAuthenticatedUser,
            boolean requireCreatedNote,
            boolean requireNotePayload,
            boolean requireNotesCollection,
            boolean requireNoteUpdate,
            boolean requireCompletedStatus,
            boolean requireDelete,
            boolean requireCleanup,
            boolean requireInvalidRequest,
            boolean requireUnauthorizedRequest
    ) {
        if (requireService) {
            assertTrue(serviceAvailable, "Prerequisite: notes service must be up");
        }
        if (requireAuthenticatedUser) {
            assertTrue(authenticatedUserPrepared, "Prerequisite: authenticated user must be prepared");
        }
        if (requireCreatedNote) {
            assertTrue(createdNotePrepared, "Prerequisite: created note must be prepared");
        }
        if (requireNotePayload) {
            assertTrue(notePayloadPrepared, "Prerequisite: note payload must be prepared");
        }
        if (requireNotesCollection) {
            assertTrue(notesCollectionPrepared, "Prerequisite: notes collection must be prepared");
        }
        if (requireNoteUpdate) {
            assertTrue(noteUpdatePrepared, "Prerequisite: note update must be prepared");
        }
        if (requireCompletedStatus) {
            assertTrue(completedStatusPrepared, "Prerequisite: completed status update must be prepared");
        }
        if (requireDelete) {
            assertTrue(deletePrepared, "Prerequisite: delete note request must be prepared");
        }
        if (requireCleanup) {
            assertTrue(cleanupReady, "Prerequisite: cleanup must be prepared");
        }
        if (requireInvalidRequest) {
            assertTrue(invalidRequestPrepared, "Prerequisite: invalid request must be prepared");
        }
        if (requireUnauthorizedRequest) {
            assertTrue(unauthorizedRequestPrepared, "Prerequisite: unauthorized request must be prepared");
        }
    }

    private static void runByTcId(String tcId) {
        TcTestRunner.runByTcId(tcId);
    }
}
