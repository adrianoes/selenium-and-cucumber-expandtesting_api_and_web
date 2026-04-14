package pages;

import support.WebCommands;

import data.FakerData;
import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.By;

public class NoteModalPage {
    private final WebCommands commands = new WebCommands();

    public void expectAddModalVisible() {
        Assertions.assertTrue(WebCommands.driver().findElement(By.tagName("body")).getText().contains("Add new note"));
        Assertions.assertTrue(commands.visible(By.cssSelector("[data-testid='note-category']")).isDisplayed());
    }

    public void expectEditModalVisible() {
        Assertions.assertTrue(WebCommands.driver().findElement(By.tagName("body")).getText().contains("Edit note"));
        Assertions.assertTrue(commands.visible(By.cssSelector("[data-testid='note-category']")).isDisplayed());
    }

    public boolean fillAndSubmit(FakerData.NoteData note) {
        commands.selectByVisibleText(By.cssSelector("[data-testid='note-category']"), note.category());
        for (int i = 0; i < note.completed(); i++) {
            commands.click(By.cssSelector("[data-testid='note-completed']"));
        }
        commands.type(By.cssSelector("[data-testid='note-title']"), note.title());
        commands.type(By.cssSelector("[data-testid='note-description']"), note.description());
        boolean expectedCompleted = note.completed() % 2 != 0;
        commands.click(By.cssSelector("[data-testid='note-submit']"));
        return expectedCompleted;
    }

    public void selectCategory(String category) {
        commands.selectByVisibleText(By.cssSelector("[data-testid='note-category']"), category);
    }

    public void setTitle(String title) {
        commands.type(By.cssSelector("[data-testid='note-title']"), title);
    }

    public void setDescription(String description) {
        commands.type(By.cssSelector("[data-testid='note-description']"), description);
    }

    public void submit() {
        commands.click(By.cssSelector("[data-testid='note-submit']"));
    }

    public void expectTitleValidationError() {
        Assertions.assertTrue(WebCommands.driver().findElement(By.tagName("body")).getText().contains("Title should be between 4 and 100 characters"));
    }

    public void expectDescriptionValidationError() {
        Assertions.assertTrue(WebCommands.driver().findElement(By.tagName("body")).getText().contains("Description should be between 4 and 1000 characters"));
    }
}




