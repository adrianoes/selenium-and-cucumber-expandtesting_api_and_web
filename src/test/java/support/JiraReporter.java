package support;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class JiraReporter {
    private static final HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build();
    private static final Pattern TAG_PATTERN = Pattern.compile("@([A-Z_]+)");
    private static final String ENABLE_FLAG = "jirareporter";

    private JiraReporter() {
    }

    public static boolean isConfigured() {
        loadEnvIfPresent();
        return isEnabled()
            && value("JIRA_BASE_URL") != null
                && value("JIRA_EMAIL") != null
                && value("JIRA_API_TOKEN") != null
                && value("JIRA_PROJECT_KEY") != null;
    }

    public static void reportFailure(String engine, String title, String specName, String details, List<Path> artifacts) {
        if (!isConfigured()) {
            return;
        }

        try {
            String issueKey = createIssue(engine, title, specName, details, collectLabels(engine, title));
            System.out.println("[jira-reporter] Created Jira issue: " + issueUrl(issueKey));
            for (Path artifact : collectArtifacts(engine, artifacts, specName)) {
                attachFile(issueKey, artifact);
            }
        } catch (Exception exception) {
            System.err.println("[jira-reporter] Jira integration failed: " + exception.getMessage());
        }
    }

    public static String failureSummary(Throwable throwable) {
        if (throwable == null) {
            return "Unknown failure";
        }

        String directMessage = throwable.getMessage();
        if (directMessage != null && !directMessage.isBlank()) {
            String firstLine = directMessage.split("\\R", 2)[0].trim();
            if (!firstLine.isEmpty()) {
                return firstLine;
            }
        }

        Throwable current = throwable;
        while (current.getCause() != null && current.getCause() != current) {
            current = current.getCause();
        }

        String message = current.getMessage();
        if (message == null || message.isBlank()) {
            message = current.getClass().getSimpleName();
        }

        String firstLine = message.split("\\R", 2)[0].trim();
        String summary = firstLine.isEmpty() ? current.getClass().getSimpleName() : firstLine;
        String source = sourceLocation(throwable);
        return source == null ? summary : summary + " [Source: " + source + "]";
    }

    public static List<Path> createJunitFailureArtifacts(String displayName, String className, Throwable cause) {
        List<Path> artifacts = new ArrayList<>();
        String sanitizedName = sanitize(displayName);

        Path logPath = Path.of("target", "test-results", "junit-" + sanitizedName + ".txt");
        Path reportPath = Path.of("target", "test-results", "junit-report-" + sanitizedName + ".xml");
        Path htmlPath = Path.of("target", "test-results", "junit-report-" + sanitizedName + ".html");

        try {
            Files.createDirectories(logPath.getParent());
            Files.writeString(logPath, buildFailureLog(displayName, className, cause), StandardCharsets.UTF_8);
            artifacts.add(logPath);
        } catch (Exception ignored) {
        }

        try {
            Files.createDirectories(reportPath.getParent());
            Files.writeString(reportPath, buildFailureReport(displayName, className, cause), StandardCharsets.UTF_8);
            artifacts.add(reportPath);
        } catch (Exception ignored) {
        }

        try {
            Files.createDirectories(htmlPath.getParent());
            Files.writeString(htmlPath, buildFailureHtml(displayName, className, cause), StandardCharsets.UTF_8);
            artifacts.add(htmlPath);
        } catch (Exception ignored) {
        }

        return artifacts;
    }

    private static String createIssue(String engine, String title, String specName, String details, List<String> labels) throws IOException, InterruptedException {
        JSONObject payload = new JSONObject()
                .put("fields", new JSONObject()
                        .put("project", new JSONObject().put("key", value("JIRA_PROJECT_KEY")))
                        .put("issuetype", new JSONObject().put("name", value("JIRA_ISSUE_TYPE") == null ? "Bug" : value("JIRA_ISSUE_TYPE")))
                        .put("summary", engine + " failure: " + title)
                        .put("description", compactDetails(details))
                        .put("labels", new JSONArray(labels)));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(value("JIRA_BASE_URL").replaceAll("/+$", "") + "/rest/api/2/issue"))
                .timeout(Duration.ofSeconds(20))
                .header("Authorization", authHeader())
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString(), StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalStateException("Failed to create Jira issue: " + response.body());
        }

        return new JSONObject(response.body()).getString("key");
    }

    private static void attachFile(String issueKey, Path file) throws IOException, InterruptedException {
        if (!Files.exists(file) || Files.size(file) == 0L) {
            return;
        }

        String boundary = "----CopilotBoundary" + System.nanoTime();
        byte[] fileBytes = Files.readAllBytes(file);
        String header = "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"file\"; filename=\"" + file.getFileName() + "\"\r\n"
                + "Content-Type: application/octet-stream\r\n\r\n";
        String footer = "\r\n--" + boundary + "--\r\n";

        byte[] headerBytes = header.getBytes(StandardCharsets.UTF_8);
        byte[] footerBytes = footer.getBytes(StandardCharsets.UTF_8);
        byte[] body = new byte[headerBytes.length + fileBytes.length + footerBytes.length];
        System.arraycopy(headerBytes, 0, body, 0, headerBytes.length);
        System.arraycopy(fileBytes, 0, body, headerBytes.length, fileBytes.length);
        System.arraycopy(footerBytes, 0, body, headerBytes.length + fileBytes.length, footerBytes.length);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(value("JIRA_BASE_URL").replaceAll("/+$", "") + "/rest/api/2/issue/" + issueKey + "/attachments"))
                .timeout(Duration.ofSeconds(20))
                .header("Authorization", authHeader())
                .header("X-Atlassian-Token", "no-check")
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(body))
                .build();

        CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static String authHeader() {
        String raw = value("JIRA_EMAIL") + ":" + value("JIRA_API_TOKEN");
        return "Basic " + Base64.getEncoder().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }

    private static boolean isEnabled() {
        String raw = System.getProperty(ENABLE_FLAG);
        if (raw == null || raw.isBlank()) {
            return false;
        }

        return raw.equalsIgnoreCase("true")
                || raw.equalsIgnoreCase("1")
                || raw.equalsIgnoreCase("yes")
                || raw.equalsIgnoreCase("on");
    }

    private static String issueUrl(String issueKey) {
        return value("JIRA_BASE_URL").replaceAll("/+$", "") + "/browse/" + issueKey;
    }

    private static List<String> collectLabels(String engine, String title) {
        Set<String> labels = new LinkedHashSet<>();
        labels.add("automated-test");
        labels.add("selenium");
        labels.add(engine.toLowerCase());

        Matcher matcher = TAG_PATTERN.matcher(title);
        while (matcher.find()) {
            String tag = matcher.group(1);
            switch (tag) {
                case "API" -> labels.add("api-test");
                case "WEB" -> labels.add("web-test");
                case "API_AND_WEB" -> {
                    labels.add("api-test");
                    labels.add("web-test");
                }
                default -> {
                }
            }
        }

        return new ArrayList<>(labels);
    }

    private static List<Path> collectArtifacts(String engine, List<Path> artifacts, String specName) {
        Set<Path> resolved = new LinkedHashSet<>();
        if (artifacts != null) {
            resolved.addAll(artifacts);
        }

        attachExecutionReports(engine, resolved, specName);
        return new ArrayList<>(resolved);
    }

    private static void attachExecutionReports(String engine, Set<Path> artifacts, String specName) {
        attachSurefireFiles(artifacts, specName);
        if ("cucumber".equalsIgnoreCase(engine) || specName.endsWith("Runner.java")) {
            attachCucumberFiles(artifacts, specName);
        }
    }

    private static void attachSurefireFiles(Set<Path> artifacts, String specName) {
        Path directory = Path.of("target", "surefire-reports");
        if (!Files.isDirectory(directory)) {
            return;
        }

        String className = specName.endsWith(".java") ? specName.substring(0, specName.length() - 5) : specName;

        try {
            Files.list(directory)
                    .filter(Files::isRegularFile)
                    .filter(path -> {
                        String fileName = path.getFileName().toString();
                        return fileName.contains(className)
                                && fileName.endsWith(".xml");
                    })
                    .forEach(artifacts::add);
        } catch (IOException ignored) {
        }
    }

    private static void attachCucumberFiles(Set<Path> artifacts, String specName) {
        Path directory = Path.of("target", "cucumber-reports");
        if (!Files.isDirectory(directory)) {
            return;
        }

        String baseName = specName.endsWith(".java") ? specName.substring(0, specName.length() - 5) : specName;
        baseName = baseName.replaceAll("Runner$", "");
        String kebabName = baseName
                .replaceAll("([a-z0-9])([A-Z])", "$1-$2")
                .toLowerCase();

        try {
            Files.list(directory)
                    .filter(Files::isRegularFile)
                    .filter(path -> {
                        String fileName = path.getFileName().toString().toLowerCase();
                        return fileName.startsWith(kebabName + ".") || fileName.startsWith(kebabName + "-");
                    })
                    .forEach(artifacts::add);
        } catch (IOException ignored) {
        }
    }

    private static String compactDetails(String details) {
        if (details == null || details.isBlank()) {
            return "No error details were captured.";
        }

        return details.split("\\R", 2)[0].trim();
    }

    private static String buildFailureLog(String displayName, String className, Throwable cause) {
        return String.join(System.lineSeparator(),
                "Test: " + displayName,
                "Class: " + className,
                "Status: failed",
                "Cause: " + failureSummary(cause),
                "",
                "Error:",
                stackTrace(cause)
        );
    }

    private static String buildFailureReport(String displayName, String className, Throwable cause) {
        return "<testFailureReport>" + System.lineSeparator()
                + "  <testName>" + escapeXml(displayName) + "</testName>" + System.lineSeparator()
                + "  <className>" + escapeXml(className) + "</className>" + System.lineSeparator()
                + "  <status>failed</status>" + System.lineSeparator()
                + "  <cause>" + escapeXml(failureSummary(cause)) + "</cause>" + System.lineSeparator()
                + "</testFailureReport>" + System.lineSeparator();
    }

    private static String buildFailureHtml(String displayName, String className, Throwable cause) {
        String summary = failureSummary(cause);
        String source = sourceLocation(cause);
        String sourceText = source == null ? "Not available" : source;
        String trace = escapeHtml(stackTrace(cause));

        return "<!DOCTYPE html>\n"
                + "<html lang=\"en\">\n"
                + "<head>\n"
                + "  <meta charset=\"UTF-8\">\n"
                + "  <title>JUnit Failure Report</title>\n"
                + "  <style>\n"
                + "    body { font-family: Segoe UI, Arial, sans-serif; margin: 24px; color: #1f2937; background: #f8fafc; }\n"
                + "    .card { background: #ffffff; border: 1px solid #dbe4ee; border-radius: 12px; padding: 20px; margin-bottom: 16px; box-shadow: 0 8px 24px rgba(15, 23, 42, 0.06); }\n"
                + "    h1 { margin-top: 0; font-size: 24px; }\n"
                + "    h2 { font-size: 16px; margin-bottom: 8px; }\n"
                + "    .label { color: #475569; font-weight: 600; }\n"
                + "    .failure { color: #b91c1c; font-weight: 700; }\n"
                + "    pre { white-space: pre-wrap; word-break: break-word; background: #0f172a; color: #e2e8f0; padding: 16px; border-radius: 10px; overflow-x: auto; }\n"
                + "  </style>\n"
                + "</head>\n"
                + "<body>\n"
                + "  <div class=\"card\">\n"
                + "    <h1>JUnit Failure Report</h1>\n"
                + "    <p><span class=\"label\">Test:</span> " + escapeHtml(displayName) + "</p>\n"
                + "    <p><span class=\"label\">Class:</span> " + escapeHtml(className) + "</p>\n"
                + "    <p><span class=\"label\">Status:</span> <span class=\"failure\">failed</span></p>\n"
                + "    <p><span class=\"label\">Cause:</span> " + escapeHtml(summary) + "</p>\n"
                + "    <p><span class=\"label\">Source:</span> " + escapeHtml(sourceText) + "</p>\n"
                + "  </div>\n"
                + "  <div class=\"card\">\n"
                + "    <h2>Stack Trace</h2>\n"
                + "    <pre>" + trace + "</pre>\n"
                + "  </div>\n"
                + "</body>\n"
                + "</html>\n";
    }

    private static String stackTrace(Throwable cause) {
        StringWriter writer = new StringWriter();
        cause.printStackTrace(new PrintWriter(writer));
        return writer.toString();
    }

    private static String sanitize(String value) {
        return value.replaceAll("[^a-zA-Z0-9-_]+", "-");
    }

    private static String escapeXml(String value) {
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    private static String escapeHtml(String value) {
        return escapeXml(value);
    }

    private static String sourceLocation(Throwable throwable) {
        for (StackTraceElement element : throwable.getStackTrace()) {
            if (isProjectFrame(element)) {
                return element.getFileName() + ":" + element.getLineNumber();
            }
        }

        Throwable current = throwable.getCause();
        while (current != null) {
            for (StackTraceElement element : current.getStackTrace()) {
                if (isProjectFrame(element)) {
                    return element.getFileName() + ":" + element.getLineNumber();
                }
            }
            current = current.getCause();
        }

        return null;
    }

    private static boolean isProjectFrame(StackTraceElement element) {
        String className = element.getClassName();
        return className.startsWith("pages.")
                || className.startsWith("tests.")
                || className.startsWith("support.")
                || className.startsWith("stepdefinitions.");
    }

    private static String value(String key) {
        String fromSystem = System.getProperty(key);
        if (fromSystem != null && !fromSystem.isBlank()) {
            return fromSystem;
        }

        String fromEnv = System.getenv(key);
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv;
        }

        return null;
    }

    private static void loadEnvIfPresent() {
        Path envFile = Path.of(".env");
        if (!Files.exists(envFile)) {
            return;
        }

        try {
            List<String> lines = Files.readAllLines(envFile, StandardCharsets.UTF_8);
            for (String rawLine : lines) {
                String line = rawLine.trim();
                if (line.isEmpty() || line.startsWith("#") || !line.contains("=")) {
                    continue;
                }

                int separator = line.indexOf('=');
                String key = line.substring(0, separator).trim();
                String value = line.substring(separator + 1).trim();
                if ((value.startsWith("\"") && value.endsWith("\"")) || (value.startsWith("'") && value.endsWith("'"))) {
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
}



