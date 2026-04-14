package pages;

import support.WebCommands;

import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.By;

public class NoteDetailsPage {
    private final WebCommands commands = new WebCommands();

    public void expectLoaded() {
        WebCommands.waitUntilUrlContains("/notes/app/notes/");
        Assertions.assertTrue(commands.visible(By.cssSelector("[data-testid='note-card']")).isDisplayed());
    }

    public String noteTitle() {
        return commands.text(By.cssSelector("[data-testid='note-card-title']"));
    }

    public String noteDescription() {
        return commands.text(By.cssSelector("[data-testid='note-card-description']"));
    }

    public String noteUpdatedAt() {
        return commands.text(By.cssSelector("[data-testid='note-card-updated-at']"));
    }

    public boolean toggleSwitchSelected() {
        return commands.visible(By.cssSelector("[data-testid='toggle-note-switch']")).isSelected();
    }

    public void toggleCompleted() {
        commands.click(By.cssSelector("[data-testid='toggle-note-switch']"));
    }

    public String noteTitleBackgroundColor() {
        return commands.visible(By.cssSelector("[data-testid='note-card-title']")).getCssValue("background-color");
    }

    public String captureNoteIdFromUrl() {
        String url = WebCommands.driver().getCurrentUrl();
        String[] parts = url.split("/notes/app/notes/");
        return parts.length > 1 ? parts[1] : "";
    }

    public void openEditModal() {
        commands.click(By.cssSelector("[data-testid='note-edit']"));
    }

    public void deleteNote() {
        commands.click(By.cssSelector("[data-testid='note-delete']"));
        commands.click(By.cssSelector("[data-testid='note-delete-confirm']"));
    }
}




