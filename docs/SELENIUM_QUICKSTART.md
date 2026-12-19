# Selenium Quick Start — Eclipse

## 1. Start UCRS

Run:

```text
edu.uoh.ucrs.web.WebMain
```

Then confirm `http://localhost:8080` opens in Chrome.

## 2. Create the test class

Under `src/test/java`, create package:

```text
edu.uoh.ucrs.web
```

Create `UCRSWebTest.java`.

A minimal first test is:

```java
package edu.uoh.ucrs.web;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

class UCRSWebTest {
    private WebDriver driver;

    @BeforeEach
    void setup() {
        driver = new ChromeDriver();
        driver.get("http://localhost:8080");
    }

    @AfterEach
    void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    void ucrsLoginPageOpens() {
        assertEquals("UCRS Login", driver.getTitle());
    }
}
```

Run the test with:

```text
Right-click → Run As → JUnit Test
```

## ChromeDriver note

Modern Selenium uses Selenium Manager to locate or obtain a compatible browser driver automatically in many environments. Lab computers should have Google Chrome installed. If a managed lab network blocks driver resolution, the instructor can preinstall the compatible ChromeDriver and add it to PATH.

## Repeatable test data

Automation changes the in-memory UCRS state. Before an independent test, either restart `WebMain` or use the classroom reset endpoint:

```text
POST http://localhost:8080/api/reset
```

The Lab 6 handout can decide whether students reset manually or automate the reset in test setup.
