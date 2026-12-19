# Stable Selenium Element IDs

The Lab 6 UI deliberately uses stable IDs so students can focus on Selenium concepts rather than fragile locators.

| UI Element | ID |
|---|---|
| Student ID field | `studentId` |
| Password field | `password` |
| Login button | `loginButton` |
| Login result/error | `loginMessage` |
| Welcome text | `welcomeMessage` |
| Registered credit value | `creditValue` |
| Dashboard button | `dashboardButton` |
| View Courses button | `viewCoursesButton` |
| My Registration button | `myRegistrationButton` |
| Logout button | `logoutButton` |
| Course table | `courseTable` |
| Course table body | `courseTableBody` |
| Registration result | `registrationMessage` |
| Register SWE301 | `register-SWE301` |
| Register SWE302 | `register-SWE302` |
| Register SWE303 | `register-SWE303` |
| Register SWE401 | `register-SWE401` |
| Register SWE499 | `register-SWE499` |
| SWE301 seats | `seats-SWE301` |
| SWE302 seats | `seats-SWE302` |
| SWE303 seats | `seats-SWE303` |
| SWE401 seats | `seats-SWE401` |
| SWE499 seats | `seats-SWE499` |
| Registration table | `registrationTable` |
| Drop buttons | `drop-<COURSE_CODE>` e.g. `drop-SWE303` |
| Drop result | `dropMessage` |

Prefer `By.id(...)` when the ID is available.
