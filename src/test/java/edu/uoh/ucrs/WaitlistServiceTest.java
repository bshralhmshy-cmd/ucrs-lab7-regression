package edu.uoh.ucrs;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;

import edu.uoh.ucrs.model.Course;
import edu.uoh.ucrs.model.Student;
import edu.uoh.ucrs.repository.DataRepository;
import edu.uoh.ucrs.service.WaitlistResult;
import edu.uoh.ucrs.service.WaitlistService;

/**
 * SENG364 Lab 7 - New-feature tests for CR-01 Course Waitlist (R11 - R14), UCRS v1.1+.
 * Student: Besher (s202304088)
 */
@TestMethodOrder(MethodOrderer.DisplayName.class)
class WaitlistServiceTest {
    private DataRepository repository;
    private WaitlistService waitlistService;

    @BeforeEach
    void setup() {
        repository = new DataRepository();
        waitlistService = new WaitlistService(repository);
    }

    // Task 4 - NEW01 (R11, R12, R13)
    @Test
    @DisplayName("NEW01 - Join full course waitlist (R11-R13)")
    void studentCanJoinFullCourseWaitlist() {
        Student student = repository.findStudent("S1003");
        Course course = repository.findCourse("SWE499");

        WaitlistResult result = waitlistService.join(student, "SWE499");

        assertTrue(result.isSuccess());
        assertTrue(student.getWaitlistedCourses().contains("SWE499"));   // R11
        assertEquals(12, student.getRegisteredCreditHours());              // R12
        assertEquals(0, course.getAvailableSeats());                       // R13
        assertFalse(student.getRegisteredCourses().contains("SWE499"));
    }

    // Task 5 - NEW02 (R14)
    @Test
    @DisplayName("NEW02 - Duplicate waitlist entry rejected (R14)")
    void duplicateWaitlistIsRejected() {
        // Arrange
        Student student = repository.findStudent("S1003");
        Course course = repository.findCourse("SWE499");

        // Act
        WaitlistResult first = waitlistService.join(student, "SWE499");
        WaitlistResult second = waitlistService.join(student, "SWE499");

        // Assert
        assertTrue(first.isSuccess());
        assertFalse(second.isSuccess());
        assertEquals("Student is already on this course waitlist.", second.getMessage());
        assertEquals(1, student.getWaitlistedCourses().size());
        assertEquals(12, student.getRegisteredCreditHours());
        assertEquals(0, course.getAvailableSeats());
    }

    // Extra boundary check: waitlist is only for FULL courses
    @Test
    @DisplayName("NEW03 - Waitlist rejected when seats are available")
    void waitlistRejectedWhenSeatsAvailable() {
        Student student = repository.findStudent("S1004");
        WaitlistResult result = waitlistService.join(student, "SWE303");
        assertFalse(result.isSuccess());
        assertTrue(student.getWaitlistedCourses().isEmpty());
        assertEquals(10, repository.findCourse("SWE303").getAvailableSeats());
    }
}
