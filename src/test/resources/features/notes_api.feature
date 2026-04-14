Feature: Notes API

  @API @BASIC @FULL
  Scenario: TC210 - Create a new note successfully via API
    Given the notes api service is up
    And an authenticated api note user is prepared in the notes api flow
    When a valid note payload is submitted in the notes api flow
    And cleanup for the created api note and user is prepared in the notes api flow
    Then the note should be created successfully via the notes api flow

  @API @FULL @NEGATIVE
  Scenario: TC220 - Reject note creation with an invalid category via API
    Given the notes api service is up
    And an authenticated api note user is prepared in the notes api flow
    When an invalid category note payload is submitted in the notes api flow
    And cleanup for the created api user is prepared in the notes api flow
    Then note creation should be rejected with an invalid category via the notes api flow

  @API @FULL @NEGATIVE
  Scenario: TC230 - Reject note creation with an invalid token via API
    Given the notes api service is up
    And an authenticated api note user is prepared in the notes api flow
    When a valid note payload is submitted with an invalid token in the notes api flow
    And cleanup for the created api user is prepared in the notes api flow
    Then note creation should be rejected with an invalid token via the notes api flow

  @API @BASIC @FULL
  Scenario: TC240 - Retrieve all notes successfully via API
    Given the notes api service is up
    And an authenticated api note user is prepared in the notes api flow
    When multiple notes are created and the notes collection is requested in the notes api flow
    And cleanup for the created api user is prepared in the notes api flow
    Then all notes should be retrieved successfully via the notes api flow

  @API @FULL @NEGATIVE
  Scenario: TC250 - Reject retrieving all notes with an invalid content format via API
    Given the notes api service is up
    And an authenticated api note user is prepared in the notes api flow
    When the notes collection is requested with an invalid content format in the notes api flow
    And cleanup for the created api user is prepared in the notes api flow
    Then notes retrieval should be rejected with an invalid content format via the notes api flow

  @API @FULL @NEGATIVE
  Scenario: TC260 - Reject retrieving all notes with an invalid token via API
    Given the notes api service is up
    And an authenticated api note user is prepared in the notes api flow
    When the notes collection is requested with an invalid token in the notes api flow
    And cleanup for the created api user is prepared in the notes api flow
    Then notes retrieval should be rejected with an invalid token via the notes api flow

  @API @BASIC @FULL
  Scenario: TC270 - Retrieve a note by id successfully via API
    Given the notes api service is up
    And an authenticated api note user with a created note is prepared in the notes api flow
    When the created note is requested by id in the notes api flow
    And cleanup for the created api note and user is prepared in the notes api flow
    Then the note should be retrieved by id successfully via the notes api flow

  @API @FULL @NEGATIVE
  Scenario: TC280 - Reject retrieving a note by id with an invalid content format via API
    Given the notes api service is up
    And an authenticated api note user with a created note is prepared in the notes api flow
    When the note by id is requested with an invalid content format in the notes api flow
    And cleanup for the created api note and user is prepared in the notes api flow
    Then note retrieval by id should be rejected with an invalid content format via the notes api flow

  @API @FULL @NEGATIVE
  Scenario: TC290 - Reject retrieving a note by id with an invalid token via API
    Given the notes api service is up
    And an authenticated api note user with a created note is prepared in the notes api flow
    When the note by id is requested with an invalid token in the notes api flow
    And cleanup for the created api note and user is prepared in the notes api flow
    Then note retrieval by id should be rejected with an invalid token via the notes api flow

  @API @BASIC @FULL
  Scenario: TC300 - Update an existing note successfully via API
    Given the notes api service is up
    And an authenticated api note user with a created note is prepared in the notes api flow
    When valid note updates are submitted in the notes api flow
    And cleanup for the created api note and user is prepared in the notes api flow
    Then the note should be updated successfully via the notes api flow

  @API @FULL @NEGATIVE
  Scenario: TC310 - Reject note update with an invalid category via API
    Given the notes api service is up
    And an authenticated api note user with a created note is prepared in the notes api flow
    When invalid category note updates are submitted in the notes api flow
    And cleanup for the created api note and user is prepared in the notes api flow
    Then note update should be rejected with an invalid category via the notes api flow

  @API @FULL @NEGATIVE
  Scenario: TC320 - Reject note update with an invalid token via API
    Given the notes api service is up
    And an authenticated api note user with a created note is prepared in the notes api flow
    When note updates are submitted with an invalid token in the notes api flow
    And cleanup for the created api note and user is prepared in the notes api flow
    Then note update should be rejected with an invalid token via the notes api flow

  @API @BASIC @FULL
  Scenario: TC330 - Update note completed status successfully via API
    Given the notes api service is up
    And an authenticated api note user with a created note is prepared in the notes api flow
    When a valid completed status update is submitted in the notes api flow
    And cleanup for the created api note and user is prepared in the notes api flow
    Then the note completed status should be updated successfully via the notes api flow

  @API @FULL @NEGATIVE
  Scenario: TC340 - Reject completed status update with an invalid value via API
    Given the notes api service is up
    And an authenticated api note user with a created note is prepared in the notes api flow
    When an invalid completed status update is submitted in the notes api flow
    And cleanup for the created api note and user is prepared in the notes api flow
    Then the completed status update should be rejected with an invalid value via the notes api flow

  @API @FULL @NEGATIVE
  Scenario: TC350 - Reject completed status update with an invalid token via API
    Given the notes api service is up
    And an authenticated api note user with a created note is prepared in the notes api flow
    When a completed status update is submitted with an invalid token in the notes api flow
    And cleanup for the created api note and user is prepared in the notes api flow
    Then the completed status update should be rejected with an invalid token via the notes api flow

  @API @BASIC @FULL
  Scenario: TC360 - Delete a note successfully via API
    Given the notes api service is up
    And an authenticated api note user with a created note is prepared in the notes api flow
    When a delete note request is submitted in the notes api flow
    And fixture cleanup is prepared for the deleted api note in the notes api flow
    Then the note should be deleted successfully via the notes api flow

  @API @FULL @NEGATIVE
  Scenario: TC370 - Reject note deletion with an invalid note id via API
    Given the notes api service is up
    And an authenticated api note user with a created note is prepared in the notes api flow
    When a delete note request with an invalid note id is submitted in the notes api flow
    And cleanup for the created api note and user is prepared in the notes api flow
    Then note deletion should be rejected with an invalid note id via the notes api flow

  @API @FULL @NEGATIVE
  Scenario: TC380 - Reject note deletion with an invalid token via API
    Given the notes api service is up
    And an authenticated api note user with a created note is prepared in the notes api flow
    When a delete note request with an invalid token is submitted in the notes api flow
    And cleanup for the created api note and user is prepared in the notes api flow
    Then note deletion should be rejected with an invalid token via the notes api flow

