package edu.uoh.ucrs.service;

import edu.uoh.ucrs.model.Student;
import edu.uoh.ucrs.repository.DataRepository;

public class LoginService {
    private final DataRepository repository;

    public LoginService(DataRepository repository) {
        this.repository = repository;
    }

    public Student login(String studentId, String password) {
        if (studentId == null || studentId.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return null;
        }

        Student student = repository.findStudent(studentId.trim());
        if (student == null) {
            return null;
        }

        return student.getPassword().equals(password) ? student : null;
    }
}
