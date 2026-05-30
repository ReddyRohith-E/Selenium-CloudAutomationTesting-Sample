package com.browserstack;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class BrowserStackTest {
    private WebDriver driver;
 
    @BeforeClass
    @Deprecated
    public void setUp() throws Exception {
        Properties properties = loadProperties();

        String username = resolveConfigValue(properties, "BROWSERSTACK_USERNAME", "browserstack.username");
        String accessKey = resolveConfigValue(properties, "BROWSERSTACK_ACCESS_KEY", "browserstack.accessKey");
        String hubUrl = "http://" + username + ":" + accessKey + "@hub.browserstack.com/wd/hub";
        ChromeOptions options = new ChromeOptions();
        options.setBrowserVersion("latest");
        options.setPlatformName("Windows 10");

        Map<String, Object> browserstackOptions = new HashMap<>();
        browserstackOptions.put("os", "Windows");
        browserstackOptions.put("osVersion", "10");
        options.setCapability("bstack:options", browserstackOptions);

        driver = new RemoteWebDriver(new URL(hubUrl), options);
        // driver = new ChromeDriver();
    }

    @Test
    public void testGoogleSearch() {
        driver.get("https://google.com");
        Assert.assertEquals(driver.getTitle(), "Google");
    }

    private String resolveConfigValue(Properties properties, String envName, String propertyName) {
        String envValue = System.getenv(envName);
        if (envValue != null && !envValue.isBlank()) {
            return envValue;
        }
    
        String propertyValue = properties.getProperty(propertyName);
        if (propertyValue != null && !propertyValue.isBlank()) {
            return propertyValue;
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
