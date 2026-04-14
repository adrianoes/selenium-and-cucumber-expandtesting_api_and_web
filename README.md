# selenium-and-cucumber-expandtesting_api_and_web

API and WEB testing in [expandtesting](https://practice.expandtesting.com/notes/app/) note app. This project contains basic examples on how to use Selenium to test API and WEB tests. Good practices such as page objects model, hooks, custom commands and tags, among others, are used. All the necessary support documentation to develop this project is placed here. When it comes to the API part, it deals with the x-www-form-urlencoded content type.

# Pre-requirements:

| Requirement                             | Version       | Note                                                            |
|:----------------------------------------|:--------------| :-------------------------------------------------------------- |
| Visual Studio Code                      | 1.115.0       | -                                                               |
| JDK                                     | 17.0.12       | -                                                               |
| Maven                                   | 3.9.12        | -                                                               |
| Google Chrome                           | 147.0.7727.56 | -                                                               |
| Selenium Java maven dependency          | 4.40.0        | -                                                               |
| Cucumber JVM: Java Maven Repository     | 7.33.0        | -                                                               |
| Cucumber JVM: Core Maven Repository     | 7.33.0        | -                                                               |
| Cucumber JVM: JUnit 4 Maven Repository  | 7.33.0        | -                                                               |
| Java Faker Maven Repository             | 1.0.2         | -                                                               |
| JUnit Jupiter Maven Repository          | 5.9.2         | -                                                               |
| JUnit Vintage Engine Maven Repository   | 5.9.2         | -                                                               |
| JUnit Platform Launcher                 | 1.9.2         | -                                                               |
| JSON In Java                            | 20251224      | -                                                               |
| Gherkin plugin for IntelliJ             | 253.28294.218 | -                                                               |
| Cucumber for JAVA plugin for IntelliJ   | 253.30387.2   | -                                                               |

# Installation:

- See [Visual Studio Code page](https://code.visualstudio.com/) and install the latest VSC stable version. Keep all the prefereced options as they are until you reach the possibility to check the checkboxes below: 
  - :white_check_mark: Add "Open with code" action to Windows Explorer file context menu. 
  - :white_check_mark: Add "Open with code" action to Windows Explorer directory context menu.
Check then both to add both options in context menu.
- See [Java SE 17 Archive Downloads](https://www.oracle.com/br/java/technologies/javase/jdk17-archive-downloads.html), download the proper version for your OS and install it by keeping the preferenced options.
    - Right click :point_right: **My Computer** and select :point_right: **Properties**. On the :point_right: **Advanced** tab, select :point_right: **Environment Variables**, :point_right: **New** in System Variables frame and create a variable called JAVA_HOME containing the path that leads to where the JDK software is located (e.g. C:\Program Files\Java\jdk-17).
    - Right click :point_right: **My Computer** and select :point_right: **Properties**. On the :point_right: **Advanced** tab, select :point_right: **Environment Variables**, and then edit Path system variable with the new %JAVA_HOME%\bin entry.
- See [Maven download page](https://maven.apache.org/download.cgi), download the xxxBinary zip archive and unzip it in a place of your preference (e.g. C:\Program Files\Maven\apache-maven-3.9.12).
    - Right click :point_right: **My Computer** and select :point_right: **Properties**. On the :point_right: **Advanced** tab, select :point_right: **Environment Variables**, :point_right: **New** in System Variables frame and create a variable called MAVEN_HOME containing the path that leads to where the apache-maven software is located (e.g. C:\Program Files\Maven\apache-maven-3.9.12).
    - Right click :point_right: **My Computer** and select :point_right: **Properties**. On the :point_right: **Advanced** tab, select :point_right: **Environment Variables**, and then edit Path system variable with the new %MAVEN_HOME%\bin entry.
- See [Google Chrome download page](https://www.google.com/chrome/) and install the latest version of Google Chrome browser. Keep all the preferenced options as they are.
- **Note:** ChromeDriver is automatically managed by Selenium Manager (included in Selenium 4.6+), so manual installation is not required.
- Add the dependencies below in the `pom.xml` file right below the `properties` tag, then hit :point_right: **Sync maven changes**. The source URL for each dependency is kept in comments so it is easy to update versions later. Your dependency tag in the `pom.xml` file should be like this:

  ```
    <dependencies>
        <!-- Source: https://mvnrepository.com/artifact/org.seleniumhq.selenium/selenium-java/4.40.0 -->
        <dependency>
            <groupId>org.seleniumhq.selenium</groupId>
            <artifactId>selenium-java</artifactId>
            <version>4.40.0</version>
            <scope>compile</scope>
        </dependency>

        <!-- Source: https://mvnrepository.com/artifact/io.cucumber/cucumber-java/7.33.0 -->
        <dependency>
            <groupId>io.cucumber</groupId>
            <artifactId>cucumber-java</artifactId>
            <version>7.33.0</version>
            <scope>compile</scope>
        </dependency>

        <!-- Source: https://mvnrepository.com/artifact/io.cucumber/cucumber-core/7.33.0 -->
        <dependency>
            <groupId>io.cucumber</groupId>
            <artifactId>cucumber-core</artifactId>
            <version>7.33.0</version>
            <scope>compile</scope>
        </dependency>

        <!-- Source: https://mvnrepository.com/artifact/io.cucumber/cucumber-junit/7.33.0 -->
        <dependency>
            <groupId>io.cucumber</groupId>
            <artifactId>cucumber-junit</artifactId>
            <version>7.33.0</version>
            <scope>test</scope>
        </dependency>

        <!-- Source: https://mvnrepository.com/artifact/com.github.javafaker/javafaker/1.0.2 -->
        <dependency>
            <groupId>com.github.javafaker</groupId>
            <artifactId>javafaker</artifactId>
            <version>1.0.2</version>
            <scope>compile</scope>
        </dependency>

        <!-- Source: https://mvnrepository.com/artifact/org.junit.jupiter/junit-jupiter/5.9.2 -->
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>5.9.2</version>
            <scope>test</scope>
        </dependency>

        <!-- Source: https://mvnrepository.com/artifact/org.junit.vintage/junit-vintage-engine/5.9.2 -->
        <dependency>
            <groupId>org.junit.vintage</groupId>
            <artifactId>junit-vintage-engine</artifactId>
            <version>5.9.2</version>
            <scope>test</scope>
        </dependency>

        <!-- Source: https://mvnrepository.com/artifact/org.junit.platform/junit-platform-launcher/1.9.2 -->
        <dependency>
            <groupId>org.junit.platform</groupId>
            <artifactId>junit-platform-launcher</artifactId>
            <version>1.9.2</version>
            <scope>test</scope>
        </dependency>

        <!-- Source: https://mvnrepository.com/artifact/org.json/json/20251224 -->
        <dependency>
            <groupId>org.json</groupId>
            <artifactId>json</artifactId>
            <version>20251224</version>
            <scope>compile</scope>
        </dependency>

    </dependencies>
  ``` 

# Tests:

- `mvn "-Dheadless=true" "-Dtest=tests.web.UsersWebTests#shouldRegisterUserViaWeb" test` - Run a single headless test without Cucumber.
- `mvn "-Dheadless=true" "-Dtest=tests.web.UsersWebTests" test` - Run a single headless suite without Cucumber.
- `mvn "-Dheadless=true" "-Dtest=tests.api.*Tests,tests.web.*Tests" test` - Run all headless tests without Cucumber.
- `mvn "-Dheadless=true" "-Djirareporter=true" "-Dtest=tests.web.UsersWebTests#shouldRegisterUserViaWeb" test` - Run a single headless test without Cucumber and with Jira Reporter.
- `mvn "-Dheadless=true" "-Djirareporter=true" "-Dtest=tests.web.UsersWebTests" test` - Run a single headless suite without Cucumber and with Jira Reporter.
- `mvn "-Dheadless=true" "-Djirareporter=true" "-Dtest=tests.api.*Tests,tests.web.*Tests" test` - Run all headless tests without Cucumber and with Jira Reporter.
- `mvn "-Dheadless=true" "-Dtest=runner.UsersWebRunner" test` - Run a single headless test suite with Cucumber.
- `mvn "-Dheadless=true" "-Dtest=runner.UsersApiRunner,runner.UsersWebRunner" test` - Run a single headless suite group with Cucumber.
- `mvn "-Dheadless=true" "-Dtest=runner.*Runner" test` - Run all headless tests with Cucumber.

- Notes:
    - target/surefire-report/index.html - Find the consolidated execution report for runs without Cucumber.
    - target/cucumber-reports/cucumber-html-reports/overview-features.html - Find the consolidated execution report for runs with Cucumber.
    - target/test-results/ - Find individual test failure reports, screenshots and logs.

# Support:

- [Selenium WebDriver Documentation](https://www.selenium.dev/documentation/webdriver/)
- [Selenium Java 4.40.0 Maven Repository](https://mvnrepository.com/artifact/org.seleniumhq.selenium/selenium-java/4.40.0)
- [Selenium Locating Elements](https://www.selenium.dev/documentation/webdriver/elements/locators/)
- [Selenium Waits](https://www.selenium.dev/documentation/webdriver/waits/)
- [Chrome DevTools Protocol](https://chromedevtools.github.io/devtools-protocol/)
- [ChromeDriver Capabilities](https://chromedriver.chromium.org/capabilities)
- [Cucumber Java 7.33.0 Maven Repository](https://mvnrepository.com/artifact/io.cucumber/cucumber-java/7.33.0)
- [Cucumber Core 7.33.0 Maven Repository](https://mvnrepository.com/artifact/io.cucumber/cucumber-core/7.33.0)
- [Cucumber JUnit 7.33.0 Maven Repository](https://mvnrepository.com/artifact/io.cucumber/cucumber-junit/7.33.0)
- [Gherkin](https://plugins.jetbrains.com/plugin/9164-gherkin)
- [Page Object Model Pattern](https://www.selenium.dev/documentation/test_practices/encouraged/page_object_models/)
- [Java Faker 1.0.2 Maven Repository](https://mvnrepository.com/artifact/com.github.javafaker/javafaker/1.0.2)
- [JUnit Jupiter 5.9.2 Maven Repository](https://mvnrepository.com/artifact/org.junit.jupiter/junit-jupiter/5.9.2)
- [JUnit Vintage Engine 5.9.2 Maven Repository](https://mvnrepository.com/artifact/org.junit.vintage/junit-vintage-engine/5.9.2)
- [JUnit Platform Launcher 1.9.2 Maven Repository](https://mvnrepository.com/artifact/org.junit.platform/junit-platform-launcher/1.9.2)
- [JSON In Java 20251224 Maven Repository](https://mvnrepository.com/artifact/org.json/json/20251224)
- [ChatGPT](https://chatgpt.com/)
- [Tag Expressions](https://github.com/cucumber/tag-expressions)
- [10-minute tutorial](https://cucumber.io/docs/guides/10-minute-tutorial)
- [Expected condition failed: waiting for element to be clickable in Selenium](https://stackoverflow.com/a/57069767)
- [org.openqa.selenium.TimeoutException: Expected condition failed: waiting for all conditions to be valid](https://stackoverflow.com/a/62832984)

# Tips:

- When needed, open pom.xml directory and execute ```mvn clean install```. It removes previous build files to ensure a clean environment, while compiles the source code and runs tests to compile the automation again.
- Make sure to have all same number versions for Cucumber JVM: Java, Cucumber JVM: Core and Cucumber JVM: JUnit 4 Maven dependencies.
- **Element Locator Priority for Selenium WebDriver (Use in this order):**
  1. **ID** - Fastest and most reliable. Use `By.id("element-id")` whenever possible.
  2. **CSS Selector** - Fast and flexible. Use `By.cssSelector("selector")` for complex queries.
  3. **Name** - Good for form elements. Use `By.name("element-name")`.
  4. **Data Attributes** - Stable and semantic. Use `By.cssSelector("[data-test='value']")`.
  5. **Class Name** - Returns multiple elements, not unique, use only for lists or collections.
  6. **XPath** - Slower than CSS, but powerful. Use `By.xpath("//tag[@attribute='value']")` only when necessary.
  
  **Best Practices:** 
  - Always prioritize ID → CSS Selector → Data Attributes → XPath
  - Avoid absolute XPath with indexes (fragile)
  - Use explicit waits (WebDriverWait) instead of Thread.sleep()
  - Create Page Objects to encapsulate locators
  - Use Chrome DevTools to inspect elements and test selectors
  - Prefer `data-test` attributes for automation-specific element identification
- **Chrome Options for Test Automation:**
  - Use `--incognito` mode to avoid saved passwords and cookies
  - Add `--disable-save-password-bubble` to prevent password save popups
  - Use `--start-maximized` to ensure consistent viewport
  - Consider `--headless` for CI/CD environments
- To check Maven version, run `mvn -version`.
- To compile the project without running tests, use `mvn clean compile`.
