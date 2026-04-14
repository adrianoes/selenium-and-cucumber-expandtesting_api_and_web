package runner;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

@RunWith(Cucumber.class)
@CucumberOptions(
        features = "src/test/resources/features/users_api.feature",
        glue = {"stepdefinitions"},
        plugin = {
                "pretty",
                "summary",
                "html:target/cucumber-reports/users-api.html",
                "json:target/cucumber-reports/users-api.json"
        },
        monochrome = true
)
public class UsersApiRunner {
}


