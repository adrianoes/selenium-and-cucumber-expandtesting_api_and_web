Feature: Users WEB

  @WEB @BASIC @FULL
  Scenario: TC400 - Register a new user successfully via WEB
    Given the notes website is up in the users web flow
    When valid user registration data is submitted in the users web flow
    And valid credentials are entered and the created user logs in in the users web flow
    And cleanup for the created user and fixture file is prepared in the users web flow
    Then the user account should be registered successfully via the users web flow

  @WEB @BASIC @FULL
  Scenario: TC410 - Log in successfully via WEB
    Given the notes website is up in the users web flow
    And valid user registration data is submitted in the users web flow
    When valid credentials are entered and the created user logs in in the users web flow
    And the home page is ready for logged user validation in the users web flow
    And cleanup for the created user and fixture file is prepared in the users web flow
    Then the user should log in successfully via the users web flow

  @WEB @BASIC @FULL
  Scenario: TC420 - Validate created profile data via WEB
    Given the notes website is up in the users web flow
    And valid user registration data is submitted in the users web flow
    And valid credentials are entered and the created user logs in in the users web flow
    When the created user profile page is opened in the users web flow
    And the created user data is ready to be validated in the users web flow
    And cleanup for the created user and fixture file is prepared in the users web flow
    Then the user profile data should match the created account via the users web flow

  @WEB @BASIC @FULL
  Scenario: TC430 - Delete a created user via WEB
    Given the notes website is up in the users web flow
    And valid user registration data is submitted in the users web flow
    When valid credentials are entered and the created user logs in in the users web flow
    And cleanup for the created user and fixture file is prepared in the users web flow
    Then the created user account should be deleted successfully via the users web flow

  @WEB @FULL @NEGATIVE
  Scenario: TC440 - Reject registration with an invalid email via WEB
    Given the notes website is up in the users web flow
    When invalid email registration data is submitted in the users web flow
    Then registration should be rejected with an invalid email via the users web flow

  @WEB @FULL @NEGATIVE
  Scenario: TC450 - Reject registration with mismatched passwords via WEB
    Given the notes website is up in the users web flow
    When mismatched password registration data is submitted in the users web flow
    Then registration should be rejected when the passwords do not match via the users web flow

  @WEB @FULL @NEGATIVE
  Scenario: TC460 - Reject login with an invalid email via WEB
    Given the notes website is up in the users web flow
    And an existing user is available for login validation in the users web flow
    When invalid email credentials are submitted on the login page in the users web flow
    And cleanup for the created user and fixture file is prepared in the users web flow
    Then login should be rejected with an invalid email via the users web flow

  @WEB @FULL @NEGATIVE
  Scenario: TC470 - Reject login with a wrong password via WEB
    Given the notes website is up in the users web flow
    And an existing user is available for login validation in the users web flow
    When wrong password credentials are submitted on the login page in the users web flow
    And cleanup for the created user and fixture file is prepared in the users web flow
    Then login should be rejected with a wrong password via the users web flow

  @WEB @BASIC @FULL
  Scenario: TC480 - Retrieve user profile information via WEB
    Given the notes website is up in the users web flow
    And valid user registration data is submitted in the users web flow
    And valid credentials are entered and the created user logs in in the users web flow
    When the created user profile page is opened in the users web flow
    And the created user data is ready to be validated in the users web flow
    And cleanup for the created user and fixture file is prepared in the users web flow
    Then the user profile information should be retrieved successfully via the users web flow

  @WEB @BASIC @FULL
  Scenario: TC490 - Update user profile information via WEB
    Given the notes website is up in the users web flow
    And valid user registration data is submitted in the users web flow
    And valid credentials are entered and the created user logs in in the users web flow
    And the created user profile page is opened in the users web flow
    When valid profile updates are submitted in the users web flow
    And cleanup for the created user and fixture file is prepared in the users web flow
    Then the user profile should be updated successfully via the users web flow

  @WEB @FULL @NEGATIVE
  Scenario: TC500 - Reject profile update with an invalid company name via WEB
    Given the notes website is up in the users web flow
    And an existing user is logged in on the profile page in the users web flow
    When an invalid company name is submitted on the profile page in the users web flow
    And cleanup for the created user and fixture file is prepared in the users web flow
    Then the profile update should be rejected with an invalid company name via the users web flow

  @WEB @FULL @NEGATIVE
  Scenario: TC510 - Reject profile update with an invalid phone number via WEB
    Given the notes website is up in the users web flow
    And an existing user is logged in on the profile page in the users web flow
    When an invalid phone number is submitted on the profile page in the users web flow
    And cleanup for the created user and fixture file is prepared in the users web flow
    Then the profile update should be rejected with an invalid phone number via the users web flow

  @WEB @BASIC @FULL
  Scenario: TC520 - Change the user password successfully via WEB
    Given the notes website is up in the users web flow
    And valid user registration data is submitted in the users web flow
    And valid credentials are entered and the created user logs in in the users web flow
    And the created user profile page is opened in the users web flow
    When a valid password change is submitted in the users web flow
    And cleanup for the created user and fixture file is prepared in the users web flow
    Then the user password should be changed successfully via the users web flow

  @WEB @FULL @NEGATIVE
  Scenario: TC530 - Reject password change with a wrong current password via WEB
    Given the notes website is up in the users web flow
    And an existing user is logged in on the profile page in the users web flow
    When a wrong current password is submitted for password change in the users web flow
    And cleanup for the created user and fixture file is prepared in the users web flow
    Then the password change should be rejected with a wrong current password via the users web flow

  @WEB @BASIC @FULL
  Scenario: TC540 - Log out the user successfully via WEB
    Given the notes website is up in the users web flow
    And valid user registration data is submitted in the users web flow
    And an existing user is logged in on the home page in the users web flow
    When the user logs out from the home page in the users web flow
    And cleanup for the created user and fixture file is prepared in the users web flow
    Then the user should be logged out successfully via the users web flow

