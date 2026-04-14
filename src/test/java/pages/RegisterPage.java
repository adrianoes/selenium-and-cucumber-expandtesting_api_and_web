package pages;

import support.WebCommands;

import data.FakerData;
import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriverException;

public class RegisterPage {
    private static final String EXPECTED_SUCCESS_MESSAGE = "User account created successfully";
    private final WebCommands commands = new WebCommands();

    public void gotoPage() {
        WebCommands.driver().get(WebCommands.notesAppUrl() + "/register");
    }

    public void expectLoaded() {
        WebCommands.waitUntilUrlContains("/notes/app/register");
        Assertions.assertTrue(WebCommands.driver().findElement(By.tagName("body")).getText().contains("Using a valid email address is highly recommended"));
    }

    public void fillForm(FakerData.UserData user) {
        commands.type(By.cssSelector("[data-testid='register-email']"), user.user_email());
        commands.type(By.cssSelector("[data-testid='register-name']"), user.user_name());
        commands.type(By.cssSelector("[data-testid='register-password']"), user.user_password());
        commands.type(By.cssSelector("[data-testid='register-confirm-password']"), user.user_password());
    }

    public void submit() {
        commands.click(By.cssSelector("[data-testid='register-submit']"));
    }

    public void fillFormWithConfirmPassword(FakerData.UserData user, String confirmPassword) {
        commands.type(By.cssSelector("[data-testid='register-email']"), user.user_email());
        commands.type(By.cssSelector("[data-testid='register-name']"), user.user_name());
        commands.type(By.cssSelector("[data-testid='register-password']"), user.user_password());
        commands.type(By.cssSelector("[data-testid='register-confirm-password']"), confirmPassword);
    }

    public void expectSuccess() {
        String waitSuccessMessage = "User account created successfully";

        try {
            WebCommands.waitDriver().until(driver -> {
                String url = driver.getCurrentUrl();
                String body = driver.findElement(By.tagName("body")).getText();
            return body.contains(waitSuccessMessage)
                        || url.contains("/notes/app/login");
            });
        } catch (TimeoutException exception) {
            String body = WebCommands.driver().findElement(By.tagName("body")).getText();
            String url = WebCommands.driver().getCurrentUrl();
            throw new AssertionError(
                "Registration success check is inconsistent in RegisterPage.expectSuccess. The wait condition is checking for '"
                    + waitSuccessMessage
                    + "' but the expected success message is '"
                    + EXPECTED_SUCCESS_MESSAGE
                    + "'. Actual URL: "
                    + url
                    + ". Actual page content: "
                    + summarizeBody(body),
                    exception
            );
        }

        try {
            String body = WebCommands.driver().findElement(By.tagName("body")).getText();
            String url = WebCommands.driver().getCurrentUrl();
            Assertions.assertTrue(
                    body.contains(EXPECTED_SUCCESS_MESSAGE) || url.contains("/notes/app/login"),
                    "Expected successful registration message or redirect to login"
            );
        } catch (WebDriverException exception) {
            throw new AssertionError("Failed to validate successful registration state", exception);
        }
    }

    private String summarizeBody(String body) {
        String normalized = body.replaceAll("\\s+", " ").trim();
        return normalized.length() <= 240 ? normalized : normalized.substring(0, 240) + "...";
    }

    public void expectAlertMessage(String message) {
        String text = commands.text(By.cssSelector("[data-testid='alert-message']"));
        Assertions.assertTrue(text.contains(message));
    }
}




