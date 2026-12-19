# UCRS v1.0 Lab 6 Web UI Reference

## Purpose

The Web UI is a teaching interface for Selenium. It does not introduce new UCRS business requirements.

## Screens / views

1. **Login** — enter student ID and password.
2. **Dashboard** — shows authenticated student and current registered credits.
3. **Available Courses** — displays course data and Register buttons.
4. **My Registration** — displays courses registered during the lab session and Drop buttons.

## Expected examples

### Successful registration

- Login as S1004 / Test@456.
- Register SWE303.
- Credits change 14 → 17.
- SWE303 seats change 10 → 9.

### Credit limit rejection

- Login as S1005 / Test@789.
- Attempt SWE303.
- Registration is rejected because 16 + 3 = 19.
- Credits remain 16.
- Seats remain unchanged.

### Full course rejection

- Login as S1003 / Welcome@3.
- Attempt SWE499.
- Registration is rejected because seats = 0.

### Prerequisite rejection

- Login as S1003 / Welcome@3.
- Attempt SWE301.
- Registration is rejected because CS101 is not completed.
