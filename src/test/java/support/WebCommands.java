package support;

import com.github.javafaker.Faker;
import data.FakerData;
import org.json.JSONObject;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.HomePage;
import pages.LoginPage;
import pages.NoteDetailsPage;
import pages.NoteModalPage;
import pages.ProfilePage;
import pages.RegisterPage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class WebCommands {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    private static final ThreadLocal<WebDriverWait> WAIT = new ThreadLocal<>();
    private static final ThreadLocal<ScenarioContext> CONTEXT = ThreadLocal.withInitial(ScenarioContext::new);

    private static final Faker FAKER = new Faker();
    private static final Path FIXTURE_DIR = Path.of("target", "test-fixtures");

    static {
        TestArtifactManager.initializeRunArtifacts();
        loadEnvIfPresent();
        java.util.logging.Logger.getLogger("org.openqa.selenium.devtools.CdpVersionFinder").setLevel(Level.SEVERE);
    }

    private final WebDriver driver;
    private final WebDriverWait wait;

    public WebCommands() {
        this.driver = DRIVER.get();
        this.wait = WAIT.get();
    }

    public static String baseUrl() {
        return System.getProperty("BASE_URL", "https://practice.expandtesting.com").replaceAll("/+$", "");
    }

    public static String notesAppUrl() {
        return baseUrl() + "/notes/app";
    }

    public static void startWebSession() {
        if (DRIVER.get() != null) {
            return;
        }

        ChromeOptions options = new ChromeOptions();
        Map<String, Object> prefs = new HashMap<>();
        Map<String, Object> contentSettings = new HashMap<>();
        contentSettings.put("notifications", 2);
        contentSettings.put("popups", 2);
        contentSettings.put("ads", 2);
        prefs.put("profile.default_content_setting_values", contentSettings);
        options.setExperimentalOption("prefs", prefs);
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--disable-background-networking");
        options.addArguments("--disable-features=PrivacySandboxAdsApis,OptimizationHints,InterestFeedContentSuggestions");

        LoggingPreferences logs = new LoggingPreferences();
        logs.enable(LogType.BROWSER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);

        boolean headless = Boolean.parseBoolean(System.getProperty("headless", System.getProperty("HEADLESS", "true")));
        if (headless) {
            options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080");
        } else {
            options.addArguments("--start-maximized");
        }

        ChromeDriver chrome = new ChromeDriver(options);
        configureAdBlocking(chrome);
        DRIVER.set(chrome);
        WAIT.set(new WebDriverWait(chrome, Duration.ofSeconds(15)));
    }

    public static void stopWebSession() {
        WebDriver current = DRIVER.get();
        if (current != null) {
            current.quit();
        }
        DRIVER.remove();
        WAIT.remove();
    }

    public static WebDriver driver() {
        return DRIVER.get();
    }

    public static WebDriverWait waitDriver() {
        return WAIT.get();
    }

    public static ScenarioContext scenarioContext() {
        return CONTEXT.get();
    }

    public static void resetScenarioContext() {
        CONTEXT.remove();
        CONTEXT.set(new ScenarioContext());
    }

    public static void waitUntilUrlContains(String path) {
        WAIT.get().until(ExpectedConditions.urlContains(path));
    }

    public static Path captureScreenshot(Path destination) {
        try {
            Files.createDirectories(destination.getParent());
            byte[] bytes = ((TakesScreenshot) DRIVER.get()).getScreenshotAs(OutputType.BYTES);
            Files.write(destination, bytes);
            return destination;
        } catch (IOException | WebDriverException exception) {
            throw new RuntimeException("Failed to capture screenshot", exception);
        }
    }

    public static Path captureBrowserLogs(Path destination) {
        try {
            Files.createDirectories(destination.getParent());
            StringBuilder builder = new StringBuilder();
            DRIVER.get().manage().logs().get(LogType.BROWSER)
                    .forEach(entry -> builder.append(entry.toString()).append(System.lineSeparator()));
            if (builder.isEmpty()) {
                String currentUrl = DRIVER.get().getCurrentUrl();
                String title = DRIVER.get().getTitle();
                String body = DRIVER.get().findElement(By.tagName("body")).getText().replaceAll("\\s+", " ").trim();
                if (body.length() > 500) {
                    body = body.substring(0, 500) + "...";
                }
                builder.append("No browser console entries were captured.").append(System.lineSeparator())
                        .append("Current URL: ").append(currentUrl).append(System.lineSeparator())
                        .append("Page title: ").append(title).append(System.lineSeparator())
                        .append("Body excerpt: ").append(body).append(System.lineSeparator());
            }
            Files.writeString(destination, builder.toString(), StandardCharsets.UTF_8);
            return destination;
        } catch (IOException | WebDriverException exception) {
            throw new RuntimeException("Failed to capture browser logs", exception);
        }
    }

    public WebElement visible(By locator) {
        bypassAdsIfPresent();
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement firstInteractable(By locator) {
        bypassAdsIfPresent();
        return wait.until(currentDriver -> {
            List<WebElement> elements = currentDriver.findElements(locator);
            for (WebElement element : elements) {
                if (element.isDisplayed() && element.isEnabled()) {
                    return element;
                }
            }
            return null;
        });
    }

    public void click(By locator) {
        WebElement element = firstInteractable(locator);
        try {
            wait.until(ExpectedConditions.elementToBeClickable(element)).click();
        } catch (WebDriverException exception) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }

    public void type(By locator, String value) {
        WebElement element = firstInteractable(locator);
        try {
            element.clear();
            element.sendKeys(value);
        } catch (WebDriverException exception) {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].value = arguments[1];" +
                            "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
                            "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                    element,
                    value
            );
        }
    }

    public String text(By locator) {
        return visible(locator).getText();
    }

    public void selectByVisibleText(By locator, String value) {
        new Select(firstInteractable(locator)).selectByVisibleText(value);
    }

    public static String createFixtureKey() {
        return FAKER.number().digits(16);
    }

    public static Path fixturePath(String key) {
        return FIXTURE_DIR.resolve("testdata-" + key + ".json");
    }

    public static void saveFixtureData(String key, JSONObject data) {
        try {
            Files.createDirectories(FIXTURE_DIR);
            Files.writeString(fixturePath(key), data.toString(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new RuntimeException("Failed to save fixture data", exception);
        }
    }

    public static JSONObject readFixtureData(String key) {
        try {
            return new JSONObject(Files.readString(fixturePath(key), StandardCharsets.UTF_8));
        } catch (IOException exception) {
            throw new RuntimeException("Failed to read fixture data", exception);
        }
    }

    public static void updateFixtureData(String key, JSONObject delta) {
        JSONObject current = readFixtureData(key);
        for (String property : delta.keySet()) {
            current.put(property, delta.get(property));
        }
        saveFixtureData(key, current);
    }

    public static void deleteJsonFile(String key) {
        try {
            Files.deleteIfExists(fixturePath(key));
        } catch (IOException ignored) {
        }
    }

    public static void createUserViaWeb(String fixtureKey) {
        FakerData.UserData user = FakerData.generateUserData();
        RegisterPage registerPage = new RegisterPage();

        registerPage.gotoPage();
        registerPage.expectLoaded();
        registerPage.fillForm(user);
        registerPage.submit();
        registerPage.expectSuccess();

        String userId = String.valueOf(((JavascriptExecutor) driver()).executeScript(
                "return window.localStorage.getItem('user-id') || window.sessionStorage.getItem('user-id') || '';"));

        saveFixtureData(fixtureKey, new JSONObject()
                .put("user_email", user.user_email())
                .put("user_id", userId == null ? "" : userId)
                .put("user_name", user.user_name())
                .put("user_password", user.user_password()));
    }

    public static void logInUserViaWeb(String fixtureKey) {
        JSONObject fixture = readFixtureData(fixtureKey);
        HomePage homePage = new HomePage();
        LoginPage loginPage = new LoginPage();
        ProfilePage profilePage = new ProfilePage();

        loginPage.gotoPage();
        loginPage.expectLoaded();
        loginPage.login(fixture.getString("user_email"), fixture.getString("user_password"));
        homePage.expectLoggedAreaVisible();

        String authToken = String.valueOf(((JavascriptExecutor) driver()).executeScript(
                "return window.localStorage.getItem('authToken') || window.localStorage.getItem('token') || " +
                        "window.sessionStorage.getItem('authToken') || window.sessionStorage.getItem('token') || '';"));
        if (authToken != null && !authToken.isBlank()) {
            updateFixtureData(fixtureKey, new JSONObject().put("user_token", authToken));
        }

        profilePage.gotoPage();
        profilePage.expectLoaded();
        String resolvedUserId = profilePage.userIdValue();
        updateFixtureData(fixtureKey, new JSONObject().put("user_id", resolvedUserId));
        profilePage.expectUserId(resolvedUserId);
        profilePage.expectUserData(fixture.getString("user_email"), fixture.getString("user_name"));
    }

    public static void deleteUserViaWeb() {
        ProfilePage profilePage = new ProfilePage();
        LoginPage loginPage = new LoginPage();

        profilePage.gotoPage();
        profilePage.deleteAccount();
        loginPage.expectAccountDeletedAlert();
    }

    public static void createNoteViaWeb(String fixtureKey) {
        FakerData.NoteData note = FakerData.generateNoteData();
        HomePage homePage = new HomePage();
        NoteModalPage noteModalPage = new NoteModalPage();
        NoteDetailsPage noteDetailsPage = new NoteDetailsPage();

        homePage.gotoPage();
        homePage.clickAddNote();
        noteModalPage.expectAddModalVisible();
        noteModalPage.fillAndSubmit(note);
        homePage.gotoPage();

        WebElement card = homePage.noteCardByTitle(note.title());
        assertNotNull(card);
        homePage.clickViewByTitle(note.title());
        noteDetailsPage.expectLoaded();
        String noteId = noteDetailsPage.captureNoteIdFromUrl();
        boolean completed = note.completed() % 2 != 0;

        JSONObject fixture = readFixtureData(fixtureKey);
        saveFixtureData(fixtureKey, new JSONObject(fixture.toString())
                .put("note_id", noteId)
                .put("note_title", note.title())
                .put("note_description", note.description())
                .put("note_category", note.category())
                .put("note_completed", completed));
    }

    private static void bypassAdsIfPresent() {
        WebDriver current = DRIVER.get();
        if (current == null) {
            return;
        }
        try {
            ((JavascriptExecutor) current).executeScript(
                    "const clearHash = () => { if (window.location.hash.includes('google_vignette')) " +
                            "history.replaceState(null, '', window.location.pathname + window.location.search); };" +
                            "const hideIframes = () => document.querySelectorAll('iframe').forEach((frame) => { " +
                            "frame.style.display = 'none'; frame.setAttribute('aria-hidden', 'true'); });" +
                            "clearHash(); hideIframes();"
            );
        } catch (WebDriverException ignored) {
        }
    }

    private static void configureAdBlocking(ChromeDriver chrome) {
        try {
            chrome.executeCdpCommand("Network.enable", Map.of());
            chrome.executeCdpCommand("Network.setBlockedURLs", Map.of(
                    "urls", List.of(
                            "*://*.doubleclick.net/*",
                            "*://*.googlesyndication.com/*",
                            "*://*.googleadservices.com/*",
                            "*://*.google-analytics.com/*",
                            "*://*.googletagmanager.com/*",
                            "*://*.adservice.google.com/*",
                            "*://*.adnxs.com/*",
                            "*://*.taboola.com/*",
                            "*://*.outbrain.com/*"
                    )
            ));
        } catch (Exception ignored) {
        }
    }

    public static void loadEnvIfPresent() {
        Path envFile = Path.of(".env");
        if (!Files.exists(envFile)) {
            return;
        }

        try {
            for (String rawLine : Files.readAllLines(envFile, StandardCharsets.UTF_8)) {
                String line = rawLine.trim();
                if (line.isEmpty() || line.startsWith("#") || !line.contains("=")) {
                    continue;
                }

                int separator = line.indexOf('=');
                String key = line.substring(0, separator).trim();
                String value = line.substring(separator + 1).trim();
                if ((value.startsWith("\"") && value.endsWith("\"")) ||
                        (value.startsWith("'") && value.endsWith("'"))) {
                    value = value.substring(1, value.length() - 1);
                }

                if (System.getProperty(key) == null) {
                    System.setProperty(key, value);
                }
            }
        } catch (IOException exception) {
            throw new RuntimeException("Failed to load .env file", exception);
        }
    }

    public static class ScenarioContext {
        private final Map<String, Object> values = new HashMap<>();

        public void put(String key, Object value) {
            values.put(key, value);
        }

        public String getString(String key) {
            Object value = values.get(key);
            return value == null ? null : String.valueOf(value);
        }

        public Boolean getBoolean(String key) {
            Object value = values.get(key);
            return value instanceof Boolean bool ? bool : null;
        }

        public Object get(String key) {
            return values.get(key);
        }
    }
}