package pages;

import support.WebCommands;

import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;

public class ProfilePage {
    private final WebCommands commands = new WebCommands();

    public void gotoPage() {
        WebCommands.driver().get(WebCommands.notesAppUrl() + "/profile");
    }

    public void expectLoaded() {
        WebCommands.waitUntilUrlContains("/notes/app/profile");
        Assertions.assertTrue(WebCommands.driver().findElement(By.tagName("body")).getText().contains("Profile settings"));
    }

    public void expectUserData(String email, String fullName) {
        Assertions.assertEquals(email, commands.visible(By.cssSelector("[data-testid='user-email']")).getAttribute("value"));
        Assertions.assertEquals(fullName, commands.visible(By.cssSelector("[data-testid='user-name']")).getAttribute("value"));
    }

    public void expectUserId(String userId) {
        Assertions.assertEquals(userId, commands.visible(By.cssSelector("[data-testid='user-id']")).getAttribute("value"));
    }

    public String userIdValue() {
        return commands.visible(By.cssSelector("[data-testid='user-id']")).getAttribute("value");
    }

    public void updateProfile(String phone, String company) {
        commands.type(By.cssSelector("input[name='phone']"), phone);
        commands.type(By.cssSelector("input[name='company']"), company);
        commands.click(By.xpath("//button[contains(normalize-space(),'Update profile')]"));
    }

    public void expectProfileUpdated() {
        String text = commands.text(By.cssSelector("[data-testid='alert-message']"));
        Assertions.assertTrue(text.contains("Profile updated successful"));
    }

    public void expectCompanyValidationError() {
        Assertions.assertTrue(WebCommands.driver().findElement(By.tagName("body")).getText().contains("company name should be between 4 and 30 characters"));
    }

    public void expectPhoneValidationError() {
        Assertions.assertTrue(WebCommands.driver().findElement(By.tagName("body")).getText().contains("Phone number should be between 8 and 20 digits"));
    }

    public void openChangePassword() {
        commands.click(By.xpath("//button[contains(normalize-space(),'Change password')]"));
    }

    public void changePassword(String currentPassword, String newPassword, String confirmPassword) {
        commands.type(By.cssSelector("[data-testid='current-password']"), currentPassword);
        commands.type(By.cssSelector("[data-testid='new-password']"), newPassword);
        commands.type(By.cssSelector("[data-testid='confirm-password']"), confirmPassword);
        commands.click(By.xpath("//button[contains(normalize-space(),'Update password')]"));
    }

    public void expectPasswordUpdated() {
        String text = commands.text(By.cssSelector("[data-testid='alert-message']"));
        Assertions.assertTrue(text.contains("The password was successfully updated"));
    }

    public void expectCurrentPasswordIncorrect() {
        String text = commands.text(By.cssSelector("[data-testid='alert-message']"));
        Assertions.assertTrue(text.contains("The current password is incorrect"));
    }

    public void deleteAccount() {
        WebElement button = commands.firstInteractable(By.cssSelector("[data-testid='delete-account']"));
        ((JavascriptExecutor) WebCommands.driver()).executeScript("arguments[0].scrollIntoView({block:'center'});", button);
        try {
            button.click();
        } catch (WebDriverException exception) {
            ((JavascriptExecutor) WebCommands.driver()).executeScript("arguments[0].click();", button);
        }
        commands.click(By.cssSelector("[data-testid='note-delete-confirm']"));
    }
}




