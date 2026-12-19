# UCRS v1.0 — Lab 6 API Reference

The Lab 6 Web UI uses the same clean service/API core introduced for Lab 5.

Base URL:

```text
http://localhost:8080
```

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/health` | Check server |
| POST | `/api/reset` | Reset lab data to baseline (teaching utility only) |
| POST | `/api/login` | Authenticate student |
| GET | `/api/courses` | Get all courses |
| GET | `/api/students/{id}` | Get student state |
| POST | `/api/students/{id}/register/{course}` | Register a course |
| DELETE | `/api/students/{id}/courses/{course}` | Drop a course |

The browser UI at `/` calls these endpoints using JavaScript `fetch()`.
