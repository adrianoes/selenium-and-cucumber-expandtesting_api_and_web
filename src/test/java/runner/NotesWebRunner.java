package runner;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

@RunWith(Cucumber.class)
@CucumberOptions(
        features = "src/test/resources/features/notes_web.feature",
        glue = {"stepdefinitions"},
        plugin = {
                "pretty",
                "summary",
                "html:target/cucumber-reports/notes-web.html",
                "json:target/cucumber-reports/notes-web.json"
        },
        monochrome = true
)
public class NotesWebRunner {
}


