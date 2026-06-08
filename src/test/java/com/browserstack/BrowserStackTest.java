package com.browserstack;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import java.time.Duration;

public class BrowserStackTest {
    private WebDriver driver;

    @BeforeClass
    @Deprecated
    public void setUp() throws Exception {
        Properties properties = loadProperties();

        String username = resolveConfigValue(properties, "BROWSERSTACK_USERNAME", "browserstack.username");
        String accessKey = resolveConfigValue(properties, "BROWSERSTACK_ACCESS_KEY", "browserstack.accessKey",
                "browserstack.accesskey");
        String hubUrl = "http://" + username + ":" + accessKey + "@hub.browserstack.com/wd/hub";
        ChromeOptions options = new ChromeOptions();
        options.setBrowserVersion("latest");
        options.setPlatformName("Windows 10");

        // Add stealth options to avoid bot detection
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.setExperimentalOption("excludeSwitches", new String[] { "enable-automation" });
        options.setExperimentalOption("useAutomationExtension", false);
        options.addArguments(
                "user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");

        Map<String, Object> browserstackOptions = new HashMap<>();
        browserstackOptions.put("os", "Windows");
        browserstackOptions.put("osVersion", "10");
        String profilingProp = properties.getProperty("browser.profiling");
        if (profilingProp != null && profilingProp.equalsIgnoreCase("true")) {
            browserstackOptions.put("browserProfiling", true);
        }
        options.setCapability("bstack:options", browserstackOptions);

        driver = new RemoteWebDriver(new URL(hubUrl), options);
        // driver = new ChromeDriver();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(20));
        driver.manage().deleteAllCookies();
        driver.manage().window().maximize();
    }

    @Test
    public void testGoogleSearch() {
        driver.get("https://google.com");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement searchBox = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.name("q")));
        Assert.assertEquals(driver.getTitle(), "Google");
        searchBox.sendKeys("Selenium");
        searchBox.submit();
        wait.until(ExpectedConditions.urlContains("search"));
    }

    private String resolveConfigValue(Properties properties, String envName, String propertyName,
            String... alternatePropertyNames) {
        String envValue = System.getenv(envName);
        if (envValue != null && !envValue.isBlank()) {
            return envValue;
        }

        String propertyValue = properties.getProperty(propertyName);
        if (propertyValue != null && !propertyValue.isBlank()) {
            return propertyValue;
        }

        if (alternatePropertyNames != null) {
            for (String alternatePropertyName : alternatePropertyNames) {
                String alternateValue = properties.getProperty(alternatePropertyName);
                if (alternateValue != null && !alternateValue.isBlank()) {
                    return alternateValue;
                }
            }
        }

        throw new IllegalStateException("Missing BrowserStack configuration: " + envName + " or " + propertyName);
    }

    private Properties loadProperties() throws IOException {
        Properties properties = new Properties();
        try (InputStream inputStream = BrowserStackTest.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (inputStream != null) {
                properties.load(inputStream);
            }
        }
        return properties;
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
