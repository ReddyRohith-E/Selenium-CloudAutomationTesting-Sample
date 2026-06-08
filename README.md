# Selenium Cloud Automation Testing Sample

This is a small sample project demonstrating how to run Selenium tests on a cloud provider (BrowserStack) using Java, Maven and TestNG.

## Contents

- Project: [pom.xml](pom.xml)
- TestNG config: [testng.xml](testng.xml)
- Example test: [src/test/java/com/browserstack/BrowserStackTest.java](src/test/java/com/browserstack/BrowserStackTest.java)
- Configuration: [src/test/resources/config.properties](src/test/resources/config.properties "jjienddd")

## Prerequisites

- Java JDK 8+ installed
- Apache Maven installed
- A BrowserStack account (username and access key)

## Setup

1. Clone the repository.
2. Provide your BrowserStack credentials either by editing `src/test/resources/config.properties` or by setting the environment variables `BROWSERSTACK_USERNAME` and `BROWSERSTACK_ACCESS_KEY`.

Example `config.properties` entries:

```
browserstack.username=YOUR_USERNAME
browserstack.accessKey=YOUR_ACCESS_KEY
```

3. (Optional) Review the test in `src/test/java/com/browserstack/BrowserStackTest.java` to see which capabilities and URLs are used.

## Run tests

Run the full test suite with Maven:

```bash
mvn test
```

Or run a specific TestNG suite:

```bash
mvn test -Dsurefire.suiteXmlFiles=testng.xml
```

If you prefer environment variables instead of editing files:

On Windows PowerShell:

```powershell
$env:BROWSERSTACK_USERNAME = "your_username"
$env:BROWSERSTACK_ACCESS_KEY = "your_access_key"
mvn test
```

## Troubleshooting

- Ensure network access to BrowserStack endpoints is available.
- Check `target/surefire-reports` and `target/test-classes/config.properties` for runtime outputs and the effective config used by tests.

## Configuration

- Copy `src/test/resources/config.properties.example` to `src/test/resources/config.properties` and fill in your values (especially `browserstack.username` and `browserstack.accessKey`).
- Keep real credentials out of version control. This repository's `.gitignore` now excludes `src/test/resources/config.properties` so your local file won't be accidentally committed.
- Alternatively, set environment variables `BROWSERSTACK_USERNAME` and `BROWSERSTACK_ACCESS_KEY` instead of editing files.

---
