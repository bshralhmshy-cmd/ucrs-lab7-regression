package edu.uoh.ucrs.api;

import edu.uoh.ucrs.model.Course;
import edu.uoh.ucrs.model.Student;
import edu.uoh.ucrs.service.RegistrationResult;

import java.util.Collection;
import java.util.Iterator;

final class JsonUtil {
    private JsonUtil() {}

    static String escape(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    static String student(Student student) {
        return "{" +
                "\"id\":\"" + escape(student.getId()) + "\"," +
                "\"registeredCreditHours\":" + student.getRegisteredCreditHours() + "," +
                "\"completedCourses\":" + stringCollection(student.getCompletedCourses()) + "," +
                "\"registeredCourses\":" + stringCollection(student.getRegisteredCourses()) + "," +
                "\"waitlistedCourses\":" + stringCollection(student.getWaitlistedCourses()) +
                "}";
    }

    static String course(Course course) {
        String prereq = course.getPrerequisite() == null
                ? "null"
                : "\"" + escape(course.getPrerequisite()) + "\"";
        return "{" +
                "\"code\":\"" + escape(course.getCode()) + "\"," +
                "\"name\":\"" + escape(course.getName()) + "\"," +
                "\"creditHours\":" + course.getCreditHours() + "," +
                "\"prerequisite\":" + prereq + "," +
                "\"availableSeats\":" + course.getAvailableSeats() +
                "}";
    }

    static String courses(Collection<Course> courses) {
        StringBuilder json = new StringBuilder("[");
        Iterator<Course> iterator = courses.iterator();
        while (iterator.hasNext()) {
            json.append(course(iterator.next()));
            if (iterator.hasNext()) json.append(',');
        }
        return json.append(']').toString();
    }

    static String registrationResult(RegistrationResult result) {
        return "{" +
                "\"success\":" + result.isSuccess() + "," +
                "\"message\":\"" + escape(result.getMessage()) + "\"" +
                "}";
    }

    static String waitlistResult(edu.uoh.ucrs.service.WaitlistResult result) {
        return "{" +
                "\"success\":" + result.isSuccess() + "," +
                "\"message\":\"" + escape(result.getMessage()) + "\"" +
                "}";
    }

    static String message(boolean success, String message) {
        return "{" +
                "\"success\":" + success + "," +
                "\"message\":\"" + escape(message) + "\"" +
                "}";
    }

    private static String stringCollection(Collection<String> values) {
        StringBuilder json = new StringBuilder("[");
        Iterator<String> iterator = values.iterator();
        while (iterator.hasNext()) {
            json.append('\"').append(escape(iterator.next())).append('\"');
            if (iterator.hasNext()) json.append(',');
        }
        return json.append(']').toString();
    }
}
