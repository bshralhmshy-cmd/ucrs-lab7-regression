package edu.uoh.ucrs;

import static org.junit.jupiter.api.Assertions.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import edu.uoh.ucrs.api.ApiServer;
import edu.uoh.ucrs.model.Course;
import edu.uoh.ucrs.model.Student;
import edu.uoh.ucrs.repository.DataRepository;
import edu.uoh.ucrs.service.LoginService;
import edu.uoh.ucrs.service.RegistrationResult;
import edu.uoh.ucrs.service.RegistrationService;

/**
 * SENG364 Lab 7 - UCRS Regression Suite (REG01 - REG10, UI-REG01 - UI-REG03).
 * Student: Besher (s202304088)
 *
 * The same class is executed unchanged against v1.0, v1.1 and v1.1.1.
 * REG01-REG08 reuse the JUnit tests from Labs 3-5 (service level).
 * REG09-REG10 and UI-REG01-03 reuse the Selenium workflows from Lab 6. They start the
 * UCRS server in-process, so "mvn test" (and CI) needs no manually started WebMain.
 */
@TestMethodOrder(MethodOrderer.DisplayName.class)
class RegressionTest {
    private DataRepository repository;
    private LoginService loginService;
    private RegistrationService registrationService;

    @BeforeEach
    void setup() {
        repository = new DataRepository();
        loginService = new LoginService(repository);
        registrationService = new RegistrationService(repository);
    }

    @Test
    @DisplayName("REG01 - Valid login")
    void validLoginStillWorks() {
        assertNotNull(loginService.login("S1001", "Test@123"));
    }

    @Test
    @DisplayName("REG02 - Invalid password")
    void invalidPasswordStillRejected() {
        assertNull(loginService.login("S1001", "wrong"));
    }

    @Test
    @DisplayName("REG03 - Exactly 18 credits accepted")
    void exactly18CreditsStillAllowed() {
        Student s = repository.findStudent("S1001");
        RegistrationResult r = registrationService.register(s, "SWE301");
        assertTrue(r.isSuccess());
        assertEquals(18, s.getRegisteredCreditHours());
    }

    @Test
    @DisplayName("REG04 - More than 18 credits rejected")
    void above18CreditsStillRejected() {
        Student s = repository.findStudent("S1005");
        Course c = repository.findCourse("SWE303");
        int seats = c.getAvailableSeats();
        RegistrationResult r = registrationService.register(s, "SWE303");
        assertFalse(r.isSuccess());
        assertEquals(16, s.getRegisteredCreditHours());
        assertEquals(seats, c.getAvailableSeats());
    }

    @Test
    @DisplayName("REG05 - Missing prerequisite rejected")
    void missingPrerequisiteStillRejected() {
        Student s = repository.findStudent("S1003");
        RegistrationResult r = registrationService.register(s, "SWE301");
        assertFalse(r.isSuccess());
        assertFalse(s.getRegisteredCourses().contains("SWE301"));
    }

    @Test
    @DisplayName("REG06 - Duplicate registration rejected")
    void duplicateRegistrationStillRejected() {
        Student s = repository.findStudent("S1003");
        assertTrue(registrationService.register(s, "SWE302").isSuccess());
        int creditsAfterFirst = s.getRegisteredCreditHours();
        assertFalse(registrationService.register(s, "SWE302").isSuccess());
        assertEquals(creditsAfterFirst, s.getRegisteredCreditHours());
    }

    @Test
    @DisplayName("REG07 - Successful registration updates student and course")
    void successfulRegistrationStillUpdatesStudentAndCourse() {
        Student s = repository.findStudent("S1004");
        Course c = repository.findCourse("SWE303");
        assertTrue(registrationService.register(s, "SWE303").isSuccess());
        assertEquals(17, s.getRegisteredCreditHours());
        assertTrue(s.getRegisteredCourses().contains("SWE303"));
        assertEquals(9, c.getAvailableSeats());
    }

    @Test
    @DisplayName("REG08 - Drop restores credits and seat")
    void dropStillRestoresCreditsAndSeat() {
        Student s = repository.findStudent("S1004");
        Course c = repository.findCourse("SWE303");
        int originalCredits = s.getRegisteredCreditHours();
        int originalSeats = c.getAvailableSeats();
        assertTrue(registrationService.register(s, "SWE303").isSuccess());
        assertTrue(registrationService.drop(s, "SWE303").isSuccess());
        assertEquals(originalCredits, s.getRegisteredCreditHours(), "credits after drop");
        assertEquals(originalSeats, c.getAvailableSeats(), "SWE303 seats after drop");
    }

    // =====================================================================
    // Selenium regression tests reused from Lab 6 (REG09, REG10, UI-REG01..03)
    // =====================================================================
    @Nested
    @DisplayName("Web UI regression (Selenium)")
    @TestMethodOrder(MethodOrderer.DisplayName.class)
    class WebUiRegression {
        private static final int PORT = 8091;
        private static final String BASE_URL = "http://localhost:" + PORT;
        private ApiServer server;
        private WebDriver driver;
        private WebDriverWait wait;

        @BeforeEach
        void startUi() throws Exception {
            server = new ApiServer();
            server.start(PORT);
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--window-size=1280,900");
            // CI runners (GitHub Actions sets CI=true) have no display -> headless
            if (System.getenv("CI") != null || Boolean.getBoolean("headless")) {
                options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
            }
            driver = new ChromeDriver(options);
            wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            driver.get(BASE_URL);
        }

        @AfterEach
        void stopUi() {
            if (driver != null) driver.quit();
            if (server != null) server.stop();
        }

        private void login(String id, String pw) {
            driver.findElement(By.id("studentId")).sendKeys(id);
            driver.findElement(By.id("password")).sendKeys(pw);
            driver.findElement(By.id("loginButton")).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("welcomeMessage")));
        }

        private void openCourses() {
            wait.until(ExpectedConditions.elementToBeClickable(By.id("viewCoursesButton"))).click();
            wait.until(ExpectedConditions.elementToBeClickable(By.id("register-SWE303")));
        }

        private void registerSWE303() {
            driver.findElement(By.id("register-SWE303")).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("registrationMessage")));
            wait.until(ExpectedConditions.textToBe(By.id("creditValue"), "17"));
        }

        private int seatsFromApi(String code) throws Exception {
            String json = HttpClient.newHttpClient().send(
                    HttpRequest.newBuilder(URI.create(BASE_URL + "/api/courses")).build(),
                    HttpResponse.BodyHandlers.ofString()).body();
            int i = json.indexOf("\"code\":\"" + code + "\"");
            int s = json.indexOf("\"availableSeats\":", i) + "\"availableSeats\":".length();
            int e = s;
            while (e < json.length() && Character.isDigit(json.charAt(e))) e++;
            return Integer.parseInt(json.substring(s, e));
        }

        @Test
        @DisplayName("REG09 / UI-REG01 - Web login")
        void webLogin() {
            login("S1004", "Test@456");
            assertTrue(driver.findElement(By.id("welcomeMessage")).getText().contains("S1004"));
            assertEquals("14", driver.findElement(By.id("creditValue")).getText());
        }

        @Test
        @DisplayName("REG10 / UI-REG02 - Web registration")
        void webRegistration() {
            login("S1004", "Test@456");
            openCourses();
            registerSWE303();
            assertTrue(driver.findElement(By.id("registrationMessage")).getText().contains("successful"));
            wait.until(ExpectedConditions.textToBe(By.id("seats-SWE303"), "9"));
            assertEquals("17", driver.findElement(By.id("creditValue")).getText());
        }

        @Test
        @DisplayName("UI-REG03 - Web register then drop")
        void webRegisterThenDrop() throws Exception {
            login("S1004", "Test@456");
            openCourses();
            registerSWE303();
            driver.findElement(By.id("myRegistrationButton")).click();
            wait.until(ExpectedConditions.elementToBeClickable(By.id("drop-SWE303"))).click();
            wait.until(ExpectedConditions.textToBe(By.id("creditValue"), "14"));
            assertEquals("14", driver.findElement(By.id("creditValue")).getText());
            assertEquals(10, seatsFromApi("SWE303"), "SWE303 seats after web drop");
        }
    }
}
