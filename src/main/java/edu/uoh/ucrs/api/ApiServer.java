package edu.uoh.ucrs.api;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import edu.uoh.ucrs.model.Course;
import edu.uoh.ucrs.model.Student;
import edu.uoh.ucrs.repository.DataRepository;
import edu.uoh.ucrs.service.LoginService;
import edu.uoh.ucrs.service.RegistrationResult;
import edu.uoh.ucrs.service.RegistrationService;
import edu.uoh.ucrs.service.WaitlistResult;
import edu.uoh.ucrs.service.WaitlistService;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ApiServer {
    private static final Pattern STUDENT_PATH = Pattern.compile("^/api/students/([^/]+)$");
    private static final Pattern REGISTER_PATH = Pattern.compile("^/api/students/([^/]+)/register/([^/]+)$");
    private static final Pattern DROP_PATH = Pattern.compile("^/api/students/([^/]+)/courses/([^/]+)$");
    private static final Pattern WAITLIST_PATH = Pattern.compile("^/api/students/([^/]+)/waitlist/([^/]+)$");
    private static final Pattern JSON_FIELD = Pattern.compile("\\\"([^\\\"]+)\\\"\\s*:\\s*\\\"([^\\\"]*)\\\"");

    private final DataRepository repository;
    private final LoginService loginService;
    private final RegistrationService registrationService;
    private final WaitlistService waitlistService;
    private HttpServer server;

    public ApiServer() {
        this(new DataRepository());
    }

    public ApiServer(DataRepository repository) {
        this.repository = repository;
        this.loginService = new LoginService(repository);
        this.registrationService = new RegistrationService(repository);
        this.waitlistService = new WaitlistService(repository);
    }

    public void start(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api", this::handleApi);
        server.createContext("/", this::handleWeb);
        server.setExecutor(null);
        server.start();
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    private void handleApi(HttpExchange exchange) throws IOException {
        addApiHeaders(exchange);

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendBytes(exchange, 204, "application/json; charset=UTF-8", new byte[0]);
            return;
        }

        String method = exchange.getRequestMethod().toUpperCase();
        String path = exchange.getRequestURI().getPath();

        try {
            if (method.equals("GET") && path.equals("/api/health")) {
                sendJson(exchange, 200, JsonUtil.message(true, "UCRS API is running."));
                return;
            }

            // Classroom-only utility: restores the fixed v1.0 baseline for repeatable tests.
            if (method.equals("POST") && path.equals("/api/reset")) {
                repository.reset();
                sendJson(exchange, 200, JsonUtil.message(true, "UCRS lab data reset successfully."));
                return;
            }

            if (method.equals("POST") && path.equals("/api/login")) {
                handleLogin(exchange);
                return;
            }

            if (method.equals("GET") && path.equals("/api/courses")) {
                sendJson(exchange, 200, JsonUtil.courses(repository.getAllCourses()));
                return;
            }

            Matcher studentMatcher = STUDENT_PATH.matcher(path);
            if (method.equals("GET") && studentMatcher.matches()) {
                handleGetStudent(exchange, studentMatcher.group(1));
                return;
            }

            Matcher registerMatcher = REGISTER_PATH.matcher(path);
            if (method.equals("POST") && registerMatcher.matches()) {
                handleRegister(exchange, registerMatcher.group(1), registerMatcher.group(2));
                return;
            }


            Matcher waitlistMatcher = WAITLIST_PATH.matcher(path);
            if (method.equals("POST") && waitlistMatcher.matches()) {
                handleWaitlist(exchange, waitlistMatcher.group(1), waitlistMatcher.group(2));
                return;
            }

            Matcher dropMatcher = DROP_PATH.matcher(path);
            if (method.equals("DELETE") && dropMatcher.matches()) {
                handleDrop(exchange, dropMatcher.group(1), dropMatcher.group(2));
                return;
            }

            sendJson(exchange, 404, JsonUtil.message(false, "Endpoint not found."));
        } catch (Exception ex) {
            sendJson(exchange, 500, JsonUtil.message(false, "Internal server error."));
        }
    }

    private void handleLogin(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        String studentId = findJsonString(body, "studentId");
        String password = findJsonString(body, "password");

        Student student = loginService.login(studentId, password);
        if (student == null) {
            sendJson(exchange, 401, JsonUtil.message(false, "Invalid credentials."));
            return;
        }

        sendJson(exchange, 200,
                "{\"success\":true,\"message\":\"Login successful.\",\"student\":"
                        + JsonUtil.student(student) + "}");
    }

    private void handleGetStudent(HttpExchange exchange, String studentId) throws IOException {
        Student student = repository.findStudent(studentId);
        if (student == null) {
            sendJson(exchange, 404, JsonUtil.message(false, "Student not found."));
            return;
        }
        sendJson(exchange, 200, JsonUtil.student(student));
    }

    private void handleRegister(HttpExchange exchange, String studentId, String courseCode) throws IOException {
        Student student = repository.findStudent(studentId);
        if (student == null) {
            sendJson(exchange, 404, JsonUtil.message(false, "Student not found."));
            return;
        }

        Course course = repository.findCourse(courseCode);
        if (course == null) {
            sendJson(exchange, 404, JsonUtil.message(false, "Course not found."));
            return;
        }

        RegistrationResult result = registrationService.register(student, courseCode);
        sendJson(exchange, result.isSuccess() ? 200 : 409, JsonUtil.registrationResult(result));
    }

    private void handleWaitlist(HttpExchange exchange, String studentId, String courseCode) throws IOException {
        Student student = repository.findStudent(studentId);
        if (student == null) {
            sendJson(exchange, 404, JsonUtil.message(false, "Student not found."));
            return;
        }
        Course course = repository.findCourse(courseCode);
        if (course == null) {
            sendJson(exchange, 404, JsonUtil.message(false, "Course not found."));
            return;
        }
        WaitlistResult result = waitlistService.join(student, courseCode);
        sendJson(exchange, result.isSuccess() ? 200 : 409, JsonUtil.waitlistResult(result));
    }

    private void handleDrop(HttpExchange exchange, String studentId, String courseCode) throws IOException {
        Student student = repository.findStudent(studentId);
        if (student == null) {
            sendJson(exchange, 404, JsonUtil.message(false, "Student not found."));
            return;
        }

        Course course = repository.findCourse(courseCode);
        if (course == null) {
            sendJson(exchange, 404, JsonUtil.message(false, "Course not found."));
            return;
        }

        RegistrationResult result = registrationService.drop(student, courseCode);
        sendJson(exchange, result.isSuccess() ? 200 : 409, JsonUtil.registrationResult(result));
    }

    private void handleWeb(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod().toUpperCase();
        if (!method.equals("GET") && !method.equals("HEAD")) {
            sendBytes(exchange, 405, "text/plain; charset=UTF-8",
                    "Method not allowed".getBytes(StandardCharsets.UTF_8));
            return;
        }

        String path = exchange.getRequestURI().getPath();
        String resource;
        if (path.equals("/") || path.equals("/index.html")) {
            resource = "/web/index.html";
        } else if (path.equals("/styles.css")) {
            resource = "/web/styles.css";
        } else if (path.equals("/app.js")) {
            resource = "/web/app.js";
        } else {
            sendBytes(exchange, 404, "text/plain; charset=UTF-8",
                    "Not found".getBytes(StandardCharsets.UTF_8));
            return;
        }

        try (InputStream input = ApiServer.class.getResourceAsStream(resource)) {
            if (input == null) {
                sendBytes(exchange, 500, "text/plain; charset=UTF-8",
                        "Web resource missing".getBytes(StandardCharsets.UTF_8));
                return;
            }

            byte[] bytes = input.readAllBytes();
            exchange.getResponseHeaders().set("Cache-Control", "no-store");
            if (method.equals("HEAD")) {
                exchange.getResponseHeaders().set("Content-Type", contentType(path));
                exchange.sendResponseHeaders(200, -1);
                exchange.close();
                return;
            }
            sendBytes(exchange, 200, contentType(path), bytes);
        }
    }

    private static String contentType(String path) {
        if (path.endsWith(".css")) return "text/css; charset=UTF-8";
        if (path.endsWith(".js")) return "application/javascript; charset=UTF-8";
        return "text/html; charset=UTF-8";
    }

    private static String findJsonString(String json, String wantedField) {
        Matcher matcher = JSON_FIELD.matcher(json == null ? "" : json);
        while (matcher.find()) {
            if (wantedField.equals(matcher.group(1))) {
                return matcher.group(2);
            }
        }
        return null;
    }

    private static void addApiHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
    }

    private static void sendJson(HttpExchange exchange, int statusCode, String body) throws IOException {
        sendBytes(exchange, statusCode, "application/json; charset=UTF-8",
                body.getBytes(StandardCharsets.UTF_8));
    }

    private static void sendBytes(HttpExchange exchange, int statusCode, String contentType, byte[] bytes)
            throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        if (statusCode == 204) {
            exchange.sendResponseHeaders(statusCode, -1);
            exchange.close();
            return;
        }
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }
}
