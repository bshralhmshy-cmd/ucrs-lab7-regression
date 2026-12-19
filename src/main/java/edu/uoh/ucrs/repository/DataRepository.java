package edu.uoh.ucrs.repository;

import edu.uoh.ucrs.model.Course;
import edu.uoh.ucrs.model.Student;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class DataRepository {
    private final Map<String, Student> students = new LinkedHashMap<>();
    private final Map<String, Course> courses = new LinkedHashMap<>();

    public DataRepository() {
        reset();
    }

    /**
     * Restores the fixed UCRS v1.0 lab dataset.
     * This method exists to make repeated classroom automation reliable.
     */
    public synchronized void reset() {
        students.clear();
        courses.clear();
        seed();
    }

    private void seed() {
        Student s1001 = new Student("S1001", "Test@123", 15);
        s1001.addCompletedCourse("CS101");

        Student s1002 = new Student("S1002", "Student@22", 18);
        s1002.addCompletedCourse("CS101");

        Student s1003 = new Student("S1003", "Welcome@3", 12);
        Student s1004 = new Student("S1004", "Test@456", 14);
        Student s1005 = new Student("S1005", "Test@789", 16);

        students.put(s1001.getId(), s1001);
        students.put(s1002.getId(), s1002);
        students.put(s1003.getId(), s1003);
        students.put(s1004.getId(), s1004);
        students.put(s1005.getId(), s1005);

        courses.put("SWE301", new Course("SWE301", "Software Design", 3, "CS101", 2));
        courses.put("SWE302", new Course("SWE302", "Software Testing", 4, null, 3));
        courses.put("SWE303", new Course("SWE303", "Software Verification", 3, null, 10));
        courses.put("SWE401", new Course("SWE401", "Advanced Software Engineering", 3, "SWE301", 2));
        courses.put("SWE499", new Course("SWE499", "Graduation Project", 3, null, 0));
    }

    public synchronized Student findStudent(String id) {
        if (id == null) return null;
        return students.get(id.trim());
    }

    public synchronized Course findCourse(String code) {
        if (code == null) return null;
        return courses.get(code.trim().toUpperCase());
    }

    public synchronized Collection<Student> getAllStudents() {
        return students.values();
    }

    public synchronized Collection<Course> getAllCourses() {
        return courses.values();
    }
}
