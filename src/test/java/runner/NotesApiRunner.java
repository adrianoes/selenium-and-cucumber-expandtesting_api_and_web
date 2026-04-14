package runner;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

@RunWith(Cucumber.class)
@CucumberOptions(
        features = "src/test/resources/features/notes_api.feature",
        glue = {"stepdefinitions"},
        plugin = {
                "pretty",
                "summary",
                "html:target/cucumber-reports/notes-api.html",
                "json:target/cucumber-reports/notes-api.json"
        },
        monochrome = true
)
public class NotesApiRunner {
}


