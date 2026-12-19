# Waitlist API (UCRS v1.1+)

## Join a full course waitlist

`POST /api/students/{studentId}/waitlist/{courseCode}`

Example:

`POST /api/students/S1003/waitlist/SWE499`

Expected success: student waitlist contains `SWE499`; registered credits and course seats remain unchanged.

The student JSON returned by `GET /api/students/{id}` contains `waitlistedCourses`.
