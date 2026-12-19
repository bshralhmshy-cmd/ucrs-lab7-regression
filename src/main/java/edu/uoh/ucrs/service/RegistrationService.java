package edu.uoh.ucrs.service;

import edu.uoh.ucrs.model.Course;
import edu.uoh.ucrs.model.Student;
import edu.uoh.ucrs.repository.DataRepository;

public class RegistrationService {
    private static final int MAX_CREDITS = 20;

    private final DataRepository repository;

    public RegistrationService(DataRepository repository) {
        this.repository = repository;
    }

    public RegistrationResult register(Student student, String courseCode) {
        Course course = repository.findCourse(courseCode);
        if (course == null) {
            return RegistrationResult.failure("Course not found.");
        }

        if (student.getRegisteredCourses().contains(course.getCode())) {
            return RegistrationResult.failure("Student is already registered in this course.");
        }

        if (course.getAvailableSeats() <= 0) {
            return RegistrationResult.failure("Course is full.");
        }

        String prerequisite = course.getPrerequisite();
        if (prerequisite != null && !student.getCompletedCourses().contains(prerequisite)) {
            return RegistrationResult.failure("Prerequisite not satisfied: " + prerequisite);
        }

        int newTotal = student.getRegisteredCreditHours() + course.getCreditHours();
        if (newTotal > MAX_CREDITS) {
            return RegistrationResult.failure("Credit-hour limit exceeded.");
        }

        student.registerCourse(course.getCode(), course.getCreditHours());
        course.decreaseSeat();
        return RegistrationResult.success("Registration successful.");
    }

    public RegistrationResult drop(Student student, String courseCode) {
        Course course = repository.findCourse(courseCode);
        if (course == null) {
            return RegistrationResult.failure("Course not found.");
        }

        if (!student.getRegisteredCourses().contains(course.getCode())) {
            return RegistrationResult.failure("Student is not registered in this course.");
        }

        student.dropCourse(course.getCode(), course.getCreditHours());
        course.increaseSeat();
        return RegistrationResult.success("Course dropped successfully.");
    }
}
