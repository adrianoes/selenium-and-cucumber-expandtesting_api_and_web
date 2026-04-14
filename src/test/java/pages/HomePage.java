package pages;

import support.WebCommands;

import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;

import java.util.List;

public class HomePage {
    private final WebCommands commands = new WebCommands();

    public void gotoPage() {
        WebCommands.driver().get(WebCommands.notesAppUrl());
    }

    public void expectWelcomeVisible() {
        Assertions.assertTrue(commands.text(By.tagName("body")).contains("Welcome to Notes App"));
    }

    public void clickCreateAccount() {
        commands.click(By.cssSelector("[data-testid='open-register-view']"));
    }

    public void clickAddNote() {
        commands.click(By.cssSelector("[data-testid='add-new-note']"));
    }

    public void expectNotesListVisible() {
        Assertions.assertTrue(commands.visible(By.cssSelector("[data-testid='notes-list']")).isDisplayed());
    }

    public WebElement noteCardByTitle(String title) {
        try {
            return WebCommands.waitDriver().until(driver -> {
                List<WebElement> cards = driver.findElements(By.cssSelector("[data-testid='note-card']"));
                for (WebElement card : cards) {
                    String cardTitle = card.findElement(By.cssSelector("[data-testid='note-card-title']")).getText();
                    if (cardTitle.contains(title)) {
                        return card;
                    }
                }
                return null;
            });
        } catch (TimeoutException exception) {
            return null;
        }
    }

    public String noteCardTitle(WebElement card) {
        return card.findElement(By.cssSelector("[data-testid='note-card-title']")).getText();
    }

    public String noteCardDescription(WebElement card) {
        return card.findElement(By.cssSelector("[data-testid='note-card-description']")).getText();
    }

    public String noteCardUpdatedAt(WebElement card) {
        return card.findElement(By.cssSelector("[data-testid='note-card-updated-at']")).getText();
    }

    public boolean noteCardToggleSwitchSelected(WebElement card) {
        return card.findElement(By.cssSelector("[data-testid='toggle-note-switch']")).isSelected();
    }

    public String noteCardHeaderBackgroundColor(WebElement card) {
        return card.findElement(By.cssSelector("[data-testid='note-card-title']"))
                .getCssValue("background-color");
    }

    public void clickViewByTitle(String title) {
        WebElement card = noteCardByTitle(title);
        Assertions.assertNotNull(card, "Expected note card for title " + title);
        card.findElement(By.cssSelector("[data-testid='note-view']")).click();
    }

    public void expectLoggedAreaVisible() {
        Assertions.assertTrue(commands.visible(By.cssSelector("[data-testid='profile']")).isDisplayed());
        Assertions.assertTrue(commands.visible(By.cssSelector("[data-testid='logout']")).isDisplayed());
    }

    public void expectAddNoteVisible() {
        Assertions.assertTrue(commands.visible(By.cssSelector("[data-testid='add-new-note']")).isDisplayed());
    }

    public void expectEmptyNotesMessage() {
        Assertions.assertTrue(WebCommands.driver().findElement(By.tagName("body")).getText().contains("don't have any notes"));
    }

    public void logout() {
        commands.click(By.cssSelector("[data-testid='logout']"));
    }

    public void goToProfile() {
        commands.click(By.cssSelector("[data-testid='profile']"));
        if (!WebCommands.driver().getCurrentUrl().contains("/notes/app/profile")) {
            WebCommands.driver().get(WebCommands.notesAppUrl() + "/profile");
        }
    }

    public int noteCardsCount() {
        return WebCommands.driver().findElements(By.cssSelector("[data-testid='note-card']")).size();
    }

    public void toggleNoteCompleted(WebElement card) {
        card.findElement(By.cssSelector("[data-testid='toggle-note-switch']")).click();
    }
}




