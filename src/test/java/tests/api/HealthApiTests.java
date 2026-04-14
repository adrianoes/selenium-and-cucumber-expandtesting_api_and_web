package tests.api;

import org.json.JSONObject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;
import support.ApiCommands;
import support.JiraReporter;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
@ExtendWith({HealthApiTests.PlaywrightStyleFilterExtension.class, HealthApiTests.JiraJunitExtension.class})
public class HealthApiTests {
    private final ApiCommands apiClient = new ApiCommands();
    @Test
    @DisplayName("TC001 - Check the health of the API Notes service via API @API @BASIC @FULL")
    void shouldCheckApiHealth() {
        ApiCommands.ApiResponse response = apiClient.get(ApiCommands.API_HEALTH_CHECK, null);
        JSONObject body = response.body();

        assertEquals(200, response.statusCode());
        assertEquals(ApiCommands.NOTES_API_RUNNING, body.getString("message"));
        assertTrue(body.getBoolean("success"));
    }

    private List<Path> captureFailureArtifacts(ExtensionContext context) {
        return List.of();
    }

    public static class PlaywrightStyleFilterExtension implements ExecutionCondition {
        @Override
        public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
            if (context.getTestMethod().isEmpty()) {
                return ConditionEvaluationResult.enabled("Class container");
            }

            String title = context.getDisplayName();
            String grep = System.getProperty("test.grep", "").trim();
            String grepInvert = System.getProperty("test.grep.invert", "").trim();

            if (!grep.isEmpty() && !Pattern.compile(grep, Pattern.CASE_INSENSITIVE).matcher(title).find()) {
                return ConditionEvaluationResult.disabled("Filtered out by test.grep");
            }

            if (!grepInvert.isEmpty() && Pattern.compile(grepInvert, Pattern.CASE_INSENSITIVE).matcher(title).find()) {
                return ConditionEvaluationResult.disabled("Filtered out by test.grep.invert");
            }

            return ConditionEvaluationResult.enabled("Matched filters");
        }
    }

    public static class JiraJunitExtension implements TestWatcher {
        @Override
        public void testFailed(ExtensionContext context, Throwable cause) {
            String displayName = context.getDisplayName();
            String specName = context.getRequiredTestClass().getSimpleName() + ".java";
            List<Path> artifacts = new ArrayList<>(JiraReporter.createJunitFailureArtifacts(
                    displayName,
                    context.getRequiredTestClass().getName(),
                    cause
            ));

            Object testInstance = context.getTestInstance().orElse(null);
            if (testInstance instanceof HealthApiTests apiBase) {
                artifacts.addAll(apiBase.captureFailureArtifacts(context));
            }

            JiraReporter.reportFailure("junit", displayName, specName, JiraReporter.failureSummary(cause), artifacts);
        }
    }
}