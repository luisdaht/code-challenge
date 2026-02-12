package com.challenge.bank.repository;

import com.challenge.bank.domain.Student;
import com.challenge.bank.domain.Status;
import com.challenge.bank.exception.DuplicateStudentException;
import com.challenge.bank.repository.impl.StudentRepositoryImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

public class StudentRepositoryImplTest {
    private StudentRepositoryImpl studentRepository;

    @BeforeEach
    void setUp() {
        studentRepository = new StudentRepositoryImpl();
    }

    @Test
    void saveStudent() {
        Student student = createDefaultStudent();
        StepVerifier.create(studentRepository.save(student))
                .verifyComplete();
    }

    @Test
    void saveStudentDuplicated() {
        Student student = createDefaultStudent();
        StepVerifier.create(studentRepository.save(student)
                        .then(studentRepository.save(student)))
                .expectError(DuplicateStudentException.class)
                .verify();
    }

    @Test
    void getAllStudents() {
        Student student = createDefaultStudent();
        Student student2 = new Student(2L, "Test", "Test", Status.ACTIVE, 25);
        StepVerifier.create(studentRepository.save(student)
                        .then(studentRepository.save(student2))
                        .thenMany(studentRepository.findAll()))
                .expectNextCount(2)
                .verifyComplete();

    }

    private Student createDefaultStudent() {
        return new Student(
                1L,
                "Luis David",
                "Huallpa Tapia",
                Status.ACTIVE,
                30
        );
    }
}
