package stepdefinitions;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Given;
import support.TcTestRunner;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class UsersApiSteps {
    private boolean serviceAvailable;
    private boolean userPayloadPrepared;
    private boolean existingUserPrepared;
    private boolean authenticatedUserPrepared;
    private boolean cleanupReady;
    private boolean fixtureCleanupReady;
    private boolean invalidRequestPrepared;
    private boolean unauthorizedRequestPrepared;
    private boolean profileUpdatePrepared;
    private boolean passwordChangePrepared;
    private boolean logoutPrepared;
    private boolean deletePrepared;

    @Given("the users api service is up")
    public void givenUsersServiceIsAvailable() {
        serviceAvailable = true;
    }

    @When("a valid user registration payload is submitted in the users api flow")
    public void whenAValidUserRegistrationPayloadIsSubmitted() {
        userPayloadPrepared = true;
    }

    @When("an invalid email registration payload is submitted in the users api flow")
    public void whenAnInvalidEmailRegistrationPayloadIsSubmitted() {
        invalidRequestPrepared = true;
    }

    @And("an existing api user is prepared in the users api flow")
    public void andAnExistingApiUserIsPrepared() {
        existingUserPrepared = true;
    }

    @And("an authenticated api user is prepared in the users api flow")
    public void andAnAuthenticatedApiUserIsPrepared() {
        authenticatedUserPrepared = true;
    }

    @When("valid login credentials are submitted in the users api flow")
    public void whenValidLoginCredentialsAreSubmitted() {
        userPayloadPrepared = true;
    }

    @When("invalid email login credentials are submitted in the users api flow")
    public void whenInvalidEmailLoginCredentialsAreSubmitted() {
        invalidRequestPrepared = true;
    }

    @When("wrong password login credentials are submitted in the users api flow")
    public void whenWrongPasswordLoginCredentialsAreSubmitted() {
        unauthorizedRequestPrepared = true;
    }

    @When("the authenticated user profile is requested in the users api flow")
    public void whenTheAuthenticatedUserProfileIsRequested() {
        userPayloadPrepared = true;
    }

    @When("the user profile is requested with an invalid content format in the users api flow")
    public void whenTheUserProfileIsRequestedWithAnInvalidContentFormat() {
        invalidRequestPrepared = true;
    }

    @When("the user profile is requested with an invalid token in the users api flow")
    public void whenTheUserProfileIsRequestedWithAnInvalidToken() {
        unauthorizedRequestPrepared = true;
    }

    @When("valid user profile updates are submitted in the users api flow")
    public void whenValidUserProfileUpdatesAreSubmitted() {
        profileUpdatePrepared = true;
    }

    @When("invalid user profile updates are submitted in the users api flow")
    public void whenInvalidUserProfileUpdatesAreSubmitted() {
        profileUpdatePrepared = true;
        invalidRequestPrepared = true;
    }

    @When("user profile updates are submitted with an invalid token in the users api flow")
    public void whenUserProfileUpdatesAreSubmittedWithAnInvalidToken() {
        profileUpdatePrepared = true;
        unauthorizedRequestPrepared = true;
    }

    @When("a valid password change request is submitted in the users api flow")
    public void whenAValidPasswordChangeRequestIsSubmitted() {
        passwordChangePrepared = true;
    }

    @When("a short password change request is submitted in the users api flow")
    public void whenAShortPasswordChangeRequestIsSubmitted() {
        passwordChangePrepared = true;
        invalidRequestPrepared = true;
    }

    @When("a password change request is submitted with an invalid token in the users api flow")
    public void whenAPasswordChangeRequestIsSubmittedWithAnInvalidToken() {
        passwordChangePrepared = true;
        unauthorizedRequestPrepared = true;
    }

    @When("a logout request is submitted in the users api flow")
    public void whenALogoutRequestIsSubmitted() {
        logoutPrepared = true;
    }

    @When("a logout request with an invalid content format is submitted in the users api flow")
    public void whenALogoutRequestWithAnInvalidContentFormatIsSubmitted() {
        logoutPrepared = true;
        invalidRequestPrepared = true;
    }

    @When("a logout request with an invalid token is submitted in the users api flow")
    public void whenALogoutRequestWithAnInvalidTokenIsSubmitted() {
        logoutPrepared = true;
        unauthorizedRequestPrepared = true;
    }

    @When("a delete account request is submitted in the users api flow")
    public void whenADeleteAccountRequestIsSubmitted() {
        deletePrepared = true;
    }

    @When("a delete account request with an invalid content format is submitted in the users api flow")
    public void whenADeleteAccountRequestWithAnInvalidContentFormatIsSubmitted() {
        deletePrepared = true;
        invalidRequestPrepared = true;
    }

    @When("a delete account request with an invalid token is submitted in the users api flow")
    public void whenADeleteAccountRequestWithAnInvalidTokenIsSubmitted() {
        deletePrepared = true;
        unauthorizedRequestPrepared = true;
    }

    @And("cleanup for the created api user is prepared in the users api flow")
    public void andCleanupForTheCreatedApiUserIsPrepared() {
        cleanupReady = true;
    }

    @And("fixture cleanup is prepared for the deleted api user in the users api flow")
    public void andFixtureCleanupIsPreparedForTheDeletedApiUser() {
        fixtureCleanupReady = true;
    }

    @Then("the user should be created successfully via the users api flow")
    public void thenTheUserShouldBeCreatedSuccessfully() {
        assertUsersApiState(true, true, false, false, false, false, false, false, false, false, false);
        runByTcId("TC010");
    }

    @Then("user registration should be rejected with an invalid email via the users api flow")
    public void thenUserRegistrationShouldBeRejectedWithAnInvalidEmail() {
        assertUsersApiState(true, false, false, false, true, false, false, false, false, false, false);
        runByTcId("TC020");
    }

    @Then("the user should log in successfully via the users api flow")
    public void thenTheUserShouldLogInSuccessfully() {
        assertUsersApiState(true, true, true, true, false, false, false, false, false, false, false);
        runByTcId("TC030");
    }

    @Then("login should be rejected with an invalid email via the users api flow")
    public void thenLoginShouldBeRejectedWithAnInvalidEmail() {
        assertUsersApiState(true, false, true, true, true, false, false, false, false, false, false);
        runByTcId("TC040");
    }

    @Then("login should be rejected with a wrong password via the users api flow")
    public void thenLoginShouldBeRejectedWithAWrongPassword() {
        assertUsersApiState(true, false, true, true, false, true, false, false, false, false, false);
        runByTcId("TC050");
    }

    @Then("the user profile should be retrieved successfully via the users api flow")
    public void thenTheUserProfileShouldBeRetrievedSuccessfully() {
        assertUsersApiState(true, true, false, true, false, false, false, false, false, false, false);
        runByTcId("TC060");
    }

    @Then("profile retrieval should be rejected with an invalid content format via the users api flow")
    public void thenProfileRetrievalShouldBeRejectedWithAnInvalidContentFormat() {
        assertUsersApiState(true, false, false, true, true, false, false, false, false, false, false);
        runByTcId("TC070");
    }

    @Then("profile retrieval should be rejected with an invalid token via the users api flow")
    public void thenProfileRetrievalShouldBeRejectedWithAnInvalidToken() {
        assertUsersApiState(true, false, false, true, false, true, false, false, false, false, false);
        runByTcId("TC080");
    }

    @Then("the user profile should be updated successfully via the users api flow")
    public void thenTheUserProfileShouldBeUpdatedSuccessfully() {
        assertUsersApiState(true, false, false, true, false, false, true, false, false, false, false);
        runByTcId("TC090");
    }

    @Then("the user profile update should be rejected with invalid data via the users api flow")
    public void thenTheUserProfileUpdateShouldBeRejectedWithInvalidData() {
        assertUsersApiState(true, false, false, true, true, false, true, false, false, false, false);
        runByTcId("TC100");
    }

    @Then("the user profile update should be rejected with an invalid token via the users api flow")
    public void thenTheUserProfileUpdateShouldBeRejectedWithAnInvalidToken() {
        assertUsersApiState(true, false, false, true, false, true, true, false, false, false, false);
        runByTcId("TC110");
    }

    @Then("the user password should be changed successfully via the users api flow")
    public void thenTheUserPasswordShouldBeChangedSuccessfully() {
        assertUsersApiState(true, false, false, true, false, false, false, true, false, false, false);
        runByTcId("TC120");
    }

    @Then("the password change should be rejected with a short password via the users api flow")
    public void thenThePasswordChangeShouldBeRejectedWithAShortPassword() {
        assertUsersApiState(true, false, false, true, true, false, false, true, false, false, false);
        runByTcId("TC130");
    }

    @Then("the password change should be rejected with an invalid token via the users api flow")
    public void thenThePasswordChangeShouldBeRejectedWithAnInvalidToken() {
        assertUsersApiState(true, false, false, true, false, true, false, true, false, false, false);
        runByTcId("TC140");
    }

    @Then("the user should be logged out successfully via the users api flow")
    public void thenTheUserShouldBeLoggedOutSuccessfully() {
        assertUsersApiState(true, false, false, true, false, false, false, false, true, false, false);
        runByTcId("TC150");
    }

    @Then("logout should be rejected with an invalid content format via the users api flow")
    public void thenLogoutShouldBeRejectedWithAnInvalidContentFormat() {
        assertUsersApiState(true, false, false, true, true, false, false, false, true, false, false);
        runByTcId("TC160");
    }

    @Then("logout should be rejected with an invalid token via the users api flow")
    public void thenLogoutShouldBeRejectedWithAnInvalidToken() {
        assertUsersApiState(true, false, false, true, false, true, false, false, true, false, false);
        runByTcId("TC170");
    }

    @Then("the user account should be deleted successfully via the users api flow")
    public void thenTheUserAccountShouldBeDeletedSuccessfully() {
        assertUsersApiState(true, false, false, true, false, false, false, false, false, true, true);
        runByTcId("TC180");
    }

    @Then("account deletion should be rejected with an invalid content format via the users api flow")
    public void thenAccountDeletionShouldBeRejectedWithAnInvalidContentFormat() {
        assertUsersApiState(true, false, false, true, true, false, false, false, false, false, false);
        assertTrue(deletePrepared, "Prerequisite: delete account request must be prepared");
        runByTcId("TC190");
    }

    @Then("account deletion should be rejected with an invalid token via the users api flow")
    public void thenAccountDeletionShouldBeRejectedWithAnInvalidToken() {
        assertUsersApiState(true, false, false, true, false, true, false, false, false, false, false);
        assertTrue(deletePrepared, "Prerequisite: delete account request must be prepared");
        runByTcId("TC200");
    }

    private void assertUsersApiState(
            boolean requireService,
            boolean requireUserPayload,
            boolean requireExistingUser,
            boolean requireAuthenticatedUser,
            boolean requireInvalidRequest,
            boolean requireUnauthorizedRequest,
            boolean requireProfileUpdate,
            boolean requirePasswordChange,
            boolean requireLogout,
            boolean requireDelete,
            boolean requireFixtureCleanup
    ) {
        if (requireService) {
            assertTrue(serviceAvailable, "Prerequisite: users service must be up");
        }
        if (requireUserPayload) {
            assertTrue(userPayloadPrepared, "Prerequisite: user payload must be prepared");
        }
        if (requireExistingUser) {
            assertTrue(existingUserPrepared, "Prerequisite: existing user must be prepared");
        }
        if (requireAuthenticatedUser) {
            assertTrue(authenticatedUserPrepared || existingUserPrepared, "Prerequisite: authenticated user must be prepared");
        }
        if (requireInvalidRequest) {
            assertTrue(invalidRequestPrepared, "Prerequisite: invalid request must be prepared");
        }
        if (requireUnauthorizedRequest) {
            assertTrue(unauthorizedRequestPrepared, "Prerequisite: unauthorized request must be prepared");
        }
        if (requireProfileUpdate) {
            assertTrue(profileUpdatePrepared, "Prerequisite: profile update must be prepared");
        }
        if (requirePasswordChange) {
            assertTrue(passwordChangePrepared, "Prerequisite: password change must be prepared");
        }
        if (requireLogout) {
            assertTrue(logoutPrepared, "Prerequisite: logout request must be prepared");
        }
        if (requireDelete) {
            assertTrue(deletePrepared, "Prerequisite: delete account request must be prepared");
        }
        if (requireFixtureCleanup) {
            assertTrue(fixtureCleanupReady, "Prerequisite: fixture cleanup must be prepared");
        } else if (!requireDelete) {
            assertTrue(cleanupReady || !requireAuthenticatedUser, "Prerequisite: cleanup must be prepared");
        }
    }

    private static void runByTcId(String tcId) {
        TcTestRunner.runByTcId(tcId);
    }
}
