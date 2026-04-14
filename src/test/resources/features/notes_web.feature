Feature: Notes WEB

  @WEB @BASIC @FULL
  Scenario: TC550 - Create a new note successfully via WEB
    Given the notes website is up in the notes web flow
    And a valid user is registered and logged in in the notes web flow
    When a valid note is created in the notes web flow
    And the created note details page is opened in the notes web flow
    And the created note data is ready to be validated in the notes web flow
    And cleanup for the created note, user, and fixture file is prepared in the notes web flow
    Then the note should be created successfully via the notes web flow

  @WEB @FULL @NEGATIVE
  Scenario: TC560 - Reject note creation with an invalid title via WEB
    Given the notes website is up in the notes web flow
    And a valid user is registered and logged in in the notes web flow
    When note creation is attempted with an invalid title in the notes web flow
    And cleanup for the created user and fixture file is prepared in the notes web flow
    Then note creation should be rejected with an invalid title via the notes web flow

  @WEB @FULL @NEGATIVE
  Scenario: TC570 - Reject note creation with an invalid description via WEB
    Given the notes website is up in the notes web flow
    And a valid user is registered and logged in in the notes web flow
    When note creation is attempted with an invalid description in the notes web flow
    And cleanup for the created user and fixture file is prepared in the notes web flow
    Then note creation should be rejected with an invalid description via the notes web flow

  @WEB @BASIC @FULL
  Scenario: TC580 - Retrieve all notes successfully via WEB
    Given the notes website is up in the notes web flow
    And a valid user is registered and logged in in the notes web flow
    When multiple notes are created in the notes web flow
    And the created notes list is ready to be validated in the notes web flow
    And cleanup for the created user and fixture file is prepared in the notes web flow
    Then all created notes should be retrieved successfully via the notes web flow

  @WEB @BASIC @FULL
  Scenario: TC590 - Retrieve a note by id successfully via WEB
    Given the notes website is up in the notes web flow
    And a valid user is registered and logged in in the notes web flow
    And a valid note is created in the notes web flow
    When the created note details page is opened in the notes web flow
    And the created note data is ready to be validated in the notes web flow
    And cleanup for the created note, user, and fixture file is prepared in the notes web flow
    Then the created note should be retrieved by id successfully via the notes web flow

  @WEB @BASIC @FULL
  Scenario: TC600 - Update a note successfully via WEB
    Given the notes website is up in the notes web flow
    And a valid user is registered and logged in in the notes web flow
    And a valid note is created in the notes web flow
    And the created note details page is opened in the notes web flow
    When valid note updates are submitted in the notes web flow
    And cleanup for the created note, user, and fixture file is prepared in the notes web flow
    Then the note should be updated successfully via the notes web flow

  @WEB @FULL @NEGATIVE
  Scenario: TC610 - Reject note update with an invalid title via WEB
    Given the notes website is up in the notes web flow
    And a valid user is registered and logged in in the notes web flow
    And a valid note is created in the notes web flow
    And the created note details page is opened in the notes web flow
    When note update is attempted with an invalid title in the notes web flow
    And cleanup for the created note, user, and fixture file is prepared in the notes web flow
    Then note update should be rejected with an invalid title via the notes web flow

  @WEB @BASIC @FULL
  Scenario: TC620 - Toggle the note completed status successfully via WEB
    Given the notes website is up in the notes web flow
    And a valid user is registered and logged in in the notes web flow
    And a valid note is created in the notes web flow
    When the created note completed status is toggled in the notes web flow
    And cleanup for the created note, user, and fixture file is prepared in the notes web flow
    Then the note completed status should be updated successfully via the notes web flow

  @WEB @BASIC @FULL
  Scenario: TC630 - Delete a note successfully via WEB
    Given the notes website is up in the notes web flow
    And a valid user is registered and logged in in the notes web flow
    And a valid note is created in the notes web flow
    And the created note details page is opened in the notes web flow
    When the created note is deleted in the notes web flow
    And cleanup for the created user and fixture file is prepared in the notes web flow
    Then the note should be deleted successfully via the notes web flow

