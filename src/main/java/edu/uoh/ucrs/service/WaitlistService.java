package edu.uoh.ucrs.service;

import edu.uoh.ucrs.model.Course;
import edu.uoh.ucrs.model.Student;
import edu.uoh.ucrs.repository.DataRepository;

public class WaitlistService {
    private final DataRepository repository;
    public WaitlistService(DataRepository repository) { this.repository = repository; }

    public WaitlistResult join(Student student, String courseCode) {
        Course course = repository.findCourse(courseCode);
        if (course == null) return WaitlistResult.failure("Course not found.");
        if (student.getRegisteredCourses().contains(course.getCode()))
            return WaitlistResult.failure("Student is already registered in this course.");
        if (course.getAvailableSeats() > 0)
            return WaitlistResult.failure("Seats are available; register for the course instead.");
        if (student.getWaitlistedCourses().contains(course.getCode()))
            return WaitlistResult.failure("Student is already on this course waitlist.");
        student.addToWaitlist(course.getCode());
        return WaitlistResult.success("Added to waitlist successfully.");
    }
}
