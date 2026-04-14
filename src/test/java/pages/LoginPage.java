package pages;

import support.WebCommands;

import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.By;

public class LoginPage {
    private final WebCommands commands = new WebCommands();

    public void gotoPage() {
        WebCommands.driver().get(WebCommands.notesAppUrl() + "/login");
    }

    public void expectLoaded() {
        WebCommands.waitUntilUrlContains("/notes/app/login");
        Assertions.assertTrue(commands.visible(By.cssSelector("[data-testid='login-email']")).isDisplayed());
    }

    public void login(String email, String password) {
        commands.type(By.cssSelector("[data-testid='login-email']"), email);
        commands.type(By.cssSelector("[data-testid='login-password']"), password);
        commands.click(By.cssSelector("[data-testid='login-submit']"));
    }

    public void expectAccountDeletedAlert() {
        WebCommands.waitUntilUrlContains("/notes/app/login");
        String text = commands.text(By.cssSelector("[data-testid='alert-message']"));
        Assertions.assertTrue(text.contains("Your account has been deleted. You should create a new account to continue."));
    }

    public void expectInvalidCredentialsAlert() {
        String text = commands.text(By.cssSelector("[data-testid='alert-message']"));
        Assertions.assertTrue(text.contains("Incorrect email address or password"));
    }

    public void expectLoginLinkVisible() {
        Assertions.assertTrue(commands.visible(By.cssSelector("a[href='/notes/app/login']")).isDisplayed());
    }
}




