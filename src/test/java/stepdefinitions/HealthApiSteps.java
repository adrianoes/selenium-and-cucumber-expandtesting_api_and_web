package stepdefinitions;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Given;
import support.TcTestRunner;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class HealthApiSteps {
    private boolean serviceAvailable;
    private boolean endpointPrepared;

    @Given("the notes service is up for health api validation")
    public void givenServiceIsAvailable() {
        serviceAvailable = true;
    }

    @When("the api health endpoint is requested")
    public void andHealthEndpointIsReady() {
        endpointPrepared = true;
    }

    @Then("the health api service should respond successfully")
    public void thenHealthApiServiceShouldRespondSuccessfully() {
        assertTrue(serviceAvailable, "Prerequisite: notes service must be up");
        assertTrue(endpointPrepared, "Prerequisite: health endpoint must be prepared");
        TcTestRunner.runByTcId("TC001");
    }
}
