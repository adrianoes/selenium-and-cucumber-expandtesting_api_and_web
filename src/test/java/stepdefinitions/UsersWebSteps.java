package stepdefinitions;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Given;
import support.TcTestRunner;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class UsersWebSteps {
    private boolean siteAvailable;
    private boolean userDataPrepared;
    private boolean userLogged;
    private boolean profileAccessible;
    private boolean userValidationReady;
    private boolean cleanupReady;
    private boolean invalidRegistrationAttempted;
    private boolean invalidLoginAttempted;
    private boolean profileUpdatePrepared;
    private boolean passwordChangePrepared;
    private boolean logoutPrepared;
    private boolean existingUserPrepared;

    @Given("the notes website is up in the users web flow")
    public void givenSiteIsAvailable() {
        siteAvailable = true;
    }

    @When("valid user registration data is submitted in the users web flow")
    public void andUserDataIsPrepared() {
        userDataPrepared = true;
    }

    @When("valid credentials are entered and the created user logs in in the users web flow")
    public void andUserIsLoggedIn() {
        userLogged = true;
    }

    @When("the created user profile page is opened in the users web flow")
    public void andProfilePageIsAccessible() {
        profileAccessible = true;
    }

    @And("the created user data is ready to be validated in the users web flow")
    @And("the home page is ready for logged user validation in the users web flow")
    public void andUserValidationIsReady() {
        userValidationReady = true;
    }

    @And("cleanup for the created user and fixture file is prepared in the users web flow")
    public void andCleanupIsReady() {
        cleanupReady = true;
    }

    @When("invalid email registration data is submitted in the users web flow")
    public void whenInvalidEmailRegistrationDataIsSubmitted() {
        invalidRegistrationAttempted = true;
    }

    @When("mismatched password registration data is submitted in the users web flow")
    public void whenMismatchedPasswordRegistrationDataIsSubmitted() {
        invalidRegistrationAttempted = true;
    }

    @And("an existing user is available for login validation in the users web flow")
    public void andExistingUserIsAvailableForLoginValidation() {
        existingUserPrepared = true;
    }

    @When("invalid email credentials are submitted on the login page in the users web flow")
    public void whenInvalidEmailCredentialsAreSubmitted() {
        invalidLoginAttempted = true;
    }

    @When("wrong password credentials are submitted on the login page in the users web flow")
    public void whenWrongPasswordCredentialsAreSubmitted() {
        invalidLoginAttempted = true;
    }

    @When("valid profile updates are submitted in the users web flow")
    public void whenValidProfileUpdatesAreSubmitted() {
        profileUpdatePrepared = true;
    }

    @And("an existing user is logged in on the profile page in the users web flow")
    public void andExistingUserIsLoggedInOnTheProfilePage() {
        existingUserPrepared = true;
        userLogged = true;
        profileAccessible = true;
    }

    @When("an invalid company name is submitted on the profile page in the users web flow")
    public void whenInvalidCompanyNameIsSubmitted() {
        profileUpdatePrepared = true;
    }

    @When("an invalid phone number is submitted on the profile page in the users web flow")
    public void whenInvalidPhoneNumberIsSubmitted() {
        profileUpdatePrepared = true;
    }

    @When("a valid password change is submitted in the users web flow")
    public void whenValidPasswordChangeIsSubmitted() {
        passwordChangePrepared = true;
    }

    @When("a wrong current password is submitted for password change in the users web flow")
    public void whenWrongCurrentPasswordIsSubmitted() {
        passwordChangePrepared = true;
    }

    @And("an existing user is logged in on the home page in the users web flow")
    public void andExistingUserIsLoggedInOnTheHomePage() {
        userLogged = true;
    }

    @When("the user logs out from the home page in the users web flow")
    public void whenTheUserLogsOutFromTheHomePage() {
        logoutPrepared = true;
    }

    @Then("the user account should be registered successfully via the users web flow")
    public void thenTheUserAccountShouldBeRegisteredSuccessfully() {
        assertWebFlowState(true, true, false, false, false, true, false, false, false, false);
        runByTcId("TC400");
    }

    @Then("the user should log in successfully via the users web flow")
    public void thenTheUserShouldLogInSuccessfully() {
        assertWebFlowState(true, true, true, false, true, true, false, false, false, false);
        runByTcId("TC410");
    }

    @Then("the user profile data should match the created account via the users web flow")
    public void thenTheUserProfileDataShouldMatchTheCreatedAccount() {
        assertWebFlowState(true, true, true, true, true, true, false, false, false, false);
        runByTcId("TC420");
    }

    @Then("the created user account should be deleted successfully via the users web flow")
    public void thenTheCreatedUserAccountShouldBeDeletedSuccessfully() {
        assertWebFlowState(true, true, true, false, false, true, false, false, false, false);
        runByTcId("TC430");
    }

    @Then("registration should be rejected with an invalid email via the users web flow")
    public void thenRegistrationShouldBeRejectedWithAnInvalidEmail() {
        assertWebFlowState(true, false, false, false, false, false, true, false, false, false);
        runByTcId("TC440");
    }

    @Then("registration should be rejected when the passwords do not match via the users web flow")
    public void thenRegistrationShouldBeRejectedWhenThePasswordsDoNotMatch() {
        assertWebFlowState(true, false, false, false, false, false, true, false, false, false);
        runByTcId("TC450");
    }

    @Then("login should be rejected with an invalid email via the users web flow")
    public void thenLoginShouldBeRejectedWithAnInvalidEmail() {
        assertWebFlowState(true, false, false, false, false, true, false, true, false, true);
        runByTcId("TC460");
    }

    @Then("login should be rejected with a wrong password via the users web flow")
    public void thenLoginShouldBeRejectedWithAWrongPassword() {
        assertWebFlowState(true, false, false, false, false, true, false, true, false, true);
        runByTcId("TC470");
    }

    @Then("the user profile information should be retrieved successfully via the users web flow")
    public void thenTheUserProfileInformationShouldBeRetrievedSuccessfully() {
        assertWebFlowState(true, true, true, true, true, true, false, false, false, false);
        runByTcId("TC480");
    }

    @Then("the user profile should be updated successfully via the users web flow")
    public void thenTheUserProfileShouldBeUpdatedSuccessfully() {
        assertWebFlowState(true, true, true, true, false, true, false, false, true, false);
        runByTcId("TC490");
    }

    @Then("the profile update should be rejected with an invalid company name via the users web flow")
    public void thenTheProfileUpdateShouldBeRejectedWithAnInvalidCompanyName() {
        assertWebFlowState(true, false, true, true, false, true, false, false, true, true);
        runByTcId("TC500");
    }

    @Then("the profile update should be rejected with an invalid phone number via the users web flow")
    public void thenTheProfileUpdateShouldBeRejectedWithAnInvalidPhoneNumber() {
        assertWebFlowState(true, false, true, true, false, true, false, false, true, true);
        runByTcId("TC510");
    }

    @Then("the user password should be changed successfully via the users web flow")
    public void thenTheUserPasswordShouldBeChangedSuccessfully() {
        assertWebFlowState(true, true, true, true, false, true, false, false, false, false);
        assertTrue(passwordChangePrepared, "Prerequisite: password change must be prepared");
        runByTcId("TC520");
    }

    @Then("the password change should be rejected with a wrong current password via the users web flow")
    public void thenThePasswordChangeShouldBeRejectedWithAWrongCurrentPassword() {
        assertWebFlowState(true, false, true, true, false, true, false, false, false, true);
        assertTrue(passwordChangePrepared, "Prerequisite: password change must be prepared");
        runByTcId("TC530");
    }

    @Then("the user should be logged out successfully via the users web flow")
    public void thenTheUserShouldBeLoggedOutSuccessfully() {
        assertWebFlowState(true, true, true, false, false, true, false, false, false, false);
        assertTrue(logoutPrepared, "Prerequisite: logout flow must be prepared");
        runByTcId("TC540");
    }

    private void assertWebFlowState(
            boolean requireSite,
            boolean requireUserData,
            boolean requireLoggedUser,
            boolean requireProfilePage,
            boolean requireUserValidation,
            boolean requireCleanup,
            boolean requireInvalidRegistration,
            boolean requireInvalidLogin,
            boolean requireProfileUpdate,
            boolean requireExistingUser
    ) {
        if (requireSite) {
            assertTrue(siteAvailable, "Prerequisite: website must be up");
        }
        if (requireUserData) {
            assertTrue(userDataPrepared, "Prerequisite: user data must be prepared");
        }
        if (requireLoggedUser) {
            assertTrue(userLogged, "Prerequisite: user must be logged in");
        }
        if (requireProfilePage) {
            assertTrue(profileAccessible, "Prerequisite: profile page must be accessible");
        }
        if (requireUserValidation) {
            assertTrue(userValidationReady, "Prerequisite: user validation must be prepared");
        }
        if (requireCleanup) {
            assertTrue(cleanupReady, "Prerequisite: cleanup must be prepared");
        }
        if (requireInvalidRegistration) {
            assertTrue(invalidRegistrationAttempted, "Prerequisite: invalid registration data must be submitted");
        }
        if (requireInvalidLogin) {
            assertTrue(invalidLoginAttempted, "Prerequisite: invalid login attempt must be submitted");
        }
        if (requireProfileUpdate) {
            assertTrue(profileUpdatePrepared, "Prerequisite: profile update must be prepared");
        }
        if (requireExistingUser) {
            assertTrue(existingUserPrepared, "Prerequisite: an existing user must be prepared");
        }
    }

    private static void runByTcId(String tcId) {
        TcTestRunner.runByTcId(tcId);
    }
}
