Feature: Users API

  @API @BASIC @FULL
  Scenario: TC010 - Create a new user successfully via API
    Given the users api service is up
    When a valid user registration payload is submitted in the users api flow
    And cleanup for the created api user is prepared in the users api flow
    Then the user should be created successfully via the users api flow

  @API @FULL @NEGATIVE
  Scenario: TC020 - Reject user registration with an invalid email via API
    Given the users api service is up
    When an invalid email registration payload is submitted in the users api flow
    Then user registration should be rejected with an invalid email via the users api flow

  @API @BASIC @FULL
  Scenario: TC030 - Log in an existing user successfully via API
    Given the users api service is up
    And an existing api user is prepared in the users api flow
    When valid login credentials are submitted in the users api flow
    And cleanup for the created api user is prepared in the users api flow
    Then the user should log in successfully via the users api flow

  @API @FULL @NEGATIVE
  Scenario: TC040 - Reject login with an invalid email via API
    Given the users api service is up
    And an existing api user is prepared in the users api flow
    When invalid email login credentials are submitted in the users api flow
    And cleanup for the created api user is prepared in the users api flow
    Then login should be rejected with an invalid email via the users api flow

  @API @FULL @NEGATIVE
  Scenario: TC050 - Reject login with a wrong password via API
    Given the users api service is up
    And an existing api user is prepared in the users api flow
    When wrong password login credentials are submitted in the users api flow
    And cleanup for the created api user is prepared in the users api flow
    Then login should be rejected with a wrong password via the users api flow

  @API @BASIC @FULL
  Scenario: TC060 - Retrieve user profile information successfully via API
    Given the users api service is up
    And an authenticated api user is prepared in the users api flow
    When the authenticated user profile is requested in the users api flow
    And cleanup for the created api user is prepared in the users api flow
    Then the user profile should be retrieved successfully via the users api flow

  @API @FULL @NEGATIVE
  Scenario: TC070 - Reject profile retrieval with an invalid content format via API
    Given the users api service is up
    And an authenticated api user is prepared in the users api flow
    When the user profile is requested with an invalid content format in the users api flow
    And cleanup for the created api user is prepared in the users api flow
    Then profile retrieval should be rejected with an invalid content format via the users api flow

  @API @FULL @NEGATIVE
  Scenario: TC080 - Reject profile retrieval with an invalid token via API
    Given the users api service is up
    And an authenticated api user is prepared in the users api flow
    When the user profile is requested with an invalid token in the users api flow
    And cleanup for the created api user is prepared in the users api flow
    Then profile retrieval should be rejected with an invalid token via the users api flow

  @API @BASIC @FULL
  Scenario: TC090 - Update the user profile successfully via API
    Given the users api service is up
    And an authenticated api user is prepared in the users api flow
    When valid user profile updates are submitted in the users api flow
    And cleanup for the created api user is prepared in the users api flow
    Then the user profile should be updated successfully via the users api flow

  @API @FULL @NEGATIVE
  Scenario: TC100 - Reject user profile update with invalid data via API
    Given the users api service is up
    And an authenticated api user is prepared in the users api flow
    When invalid user profile updates are submitted in the users api flow
    And cleanup for the created api user is prepared in the users api flow
    Then the user profile update should be rejected with invalid data via the users api flow

  @API @FULL @NEGATIVE
  Scenario: TC110 - Reject user profile update with an invalid token via API
    Given the users api service is up
    And an authenticated api user is prepared in the users api flow
    When user profile updates are submitted with an invalid token in the users api flow
    And cleanup for the created api user is prepared in the users api flow
    Then the user profile update should be rejected with an invalid token via the users api flow

  @API @BASIC @FULL
  Scenario: TC120 - Change the user password successfully via API
    Given the users api service is up
    And an authenticated api user is prepared in the users api flow
    When a valid password change request is submitted in the users api flow
    And cleanup for the created api user is prepared in the users api flow
    Then the user password should be changed successfully via the users api flow

  @API @FULL @NEGATIVE
  Scenario: TC130 - Reject password change with a short password via API
    Given the users api service is up
    And an authenticated api user is prepared in the users api flow
    When a short password change request is submitted in the users api flow
    And cleanup for the created api user is prepared in the users api flow
    Then the password change should be rejected with a short password via the users api flow

  @API @FULL @NEGATIVE
  Scenario: TC140 - Reject password change with an invalid token via API
    Given the users api service is up
    And an authenticated api user is prepared in the users api flow
    When a password change request is submitted with an invalid token in the users api flow
    And cleanup for the created api user is prepared in the users api flow
    Then the password change should be rejected with an invalid token via the users api flow

  @API @BASIC @FULL
  Scenario: TC150 - Log out the user successfully via API
    Given the users api service is up
    And an authenticated api user is prepared in the users api flow
    When a logout request is submitted in the users api flow
    And cleanup for the created api user is prepared in the users api flow
    Then the user should be logged out successfully via the users api flow

  @API @FULL @NEGATIVE
  Scenario: TC160 - Reject logout with an invalid content format via API
    Given the users api service is up
    And an authenticated api user is prepared in the users api flow
    When a logout request with an invalid content format is submitted in the users api flow
    And cleanup for the created api user is prepared in the users api flow
    Then logout should be rejected with an invalid content format via the users api flow

  @API @FULL @NEGATIVE
  Scenario: TC170 - Reject logout with an invalid token via API
    Given the users api service is up
    And an authenticated api user is prepared in the users api flow
    When a logout request with an invalid token is submitted in the users api flow
    And cleanup for the created api user is prepared in the users api flow
    Then logout should be rejected with an invalid token via the users api flow

  @API @BASIC @FULL
  Scenario: TC180 - Delete the user account successfully via API
    Given the users api service is up
    And an authenticated api user is prepared in the users api flow
    When a delete account request is submitted in the users api flow
    And fixture cleanup is prepared for the deleted api user in the users api flow
    Then the user account should be deleted successfully via the users api flow

  @API @FULL @NEGATIVE
  Scenario: TC190 - Reject account deletion with an invalid content format via API
    Given the users api service is up
    And an authenticated api user is prepared in the users api flow
    When a delete account request with an invalid content format is submitted in the users api flow
    And cleanup for the created api user is prepared in the users api flow
    Then account deletion should be rejected with an invalid content format via the users api flow

  @API @FULL @NEGATIVE
  Scenario: TC200 - Reject account deletion with an invalid token via API
    Given the users api service is up
    And an authenticated api user is prepared in the users api flow
    When a delete account request with an invalid token is submitted in the users api flow
    And cleanup for the created api user is prepared in the users api flow
    Then account deletion should be rejected with an invalid token via the users api flow

