# UCRS v1.1.1 — SENG364 Lab 7

**Build:** Corrected Build

This package is one of the controlled UCRS builds used in Laboratory 7: Regression Testing and Continuous Integration.

## Purpose
- Provide the corrected **UCRS v1.1.1** patch build after the v1.1 release-candidate regression is addressed.
- Retest the failed scenario, then rerun the complete regression suite.
- New waitlist behavior remains available.

## Run in Eclipse

1. File → Import → Maven → Existing Maven Projects.
2. Select this folder (the folder containing `pom.xml`).
3. Run `src/main/java/edu/uoh/ucrs/web/WebMain.java` as **Java Application**.
4. Open `http://localhost:8080`.

## Run JUnit regression tests

In Eclipse, right-click `RegressionTest.java` → **Run As → JUnit Test**.
Also run `WaitlistServiceTest.java` for R11–R14.

If Maven is installed, the suite can also be run with:

```text
mvn test
```

## Baseline data

Students: S1001–S1005. Courses: SWE301, SWE302, SWE303, SWE401, SWE499.
Use `POST /api/reset` or restart `WebMain` to restore the in-memory baseline.
