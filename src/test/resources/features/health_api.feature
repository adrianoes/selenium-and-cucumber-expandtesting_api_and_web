@API @BASIC @FULL
Feature: Health API

  Scenario: TC001 - Check the health of the API Notes service via API @API @BASIC @FULL
    Given the notes service is up for health api validation
    When the api health endpoint is requested
    Then the health api service should respond successfully

