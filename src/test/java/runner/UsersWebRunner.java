package runner;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

@RunWith(Cucumber.class)
@CucumberOptions(
        features = "src/test/resources/features/users_web.feature",
        glue = {"stepdefinitions"},
        plugin = {
                "pretty",
                "summary",
                "html:target/cucumber-reports/users-web.html",
                "json:target/cucumber-reports/users-web.json"
        },
        monochrome = true
)
public class UsersWebRunner {
}


