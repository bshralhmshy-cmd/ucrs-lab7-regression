package edu.uoh.ucrs.model;

import java.util.LinkedHashSet;
import java.util.Set;

public class Student {
    private final String id;
    private final String password;
    private final Set<String> completedCourses = new LinkedHashSet<>();
    private final Set<String> registeredCourses = new LinkedHashSet<>();
    private final Set<String> waitlistedCourses = new LinkedHashSet<>();
    private int registeredCreditHours;

    public Student(String id, String password, int registeredCreditHours) {
        this.id = id;
        this.password = password;
        this.registeredCreditHours = registeredCreditHours;
    }

    public String getId() { return id; }
    public String getPassword() { return password; }
    public int getRegisteredCreditHours() { return registeredCreditHours; }
    public Set<String> getCompletedCourses() { return completedCourses; }
    public Set<String> getRegisteredCourses() { return registeredCourses; }
    public Set<String> getWaitlistedCourses() { return waitlistedCourses; }

    public void addCompletedCourse(String courseCode) { completedCourses.add(courseCode); }
    public void registerCourse(String courseCode, int credits) {
        registeredCourses.add(courseCode);
        registeredCreditHours += credits;
    }
    public void dropCourse(String courseCode, int credits) {
        registeredCourses.remove(courseCode);
        registeredCreditHours -= credits;
    }
    public boolean addToWaitlist(String courseCode) { return waitlistedCourses.add(courseCode); }
}
