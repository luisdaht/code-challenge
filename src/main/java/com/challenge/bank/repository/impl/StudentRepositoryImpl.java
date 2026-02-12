package com.challenge.bank.repository.impl;

import com.challenge.bank.domain.Student;
import com.challenge.bank.exception.DuplicateStudentException;
import com.challenge.bank.repository.StudentRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
@Profile("inmem")
public class StudentRepositoryImpl implements StudentRepository {

    private static final String STUDENT_ALREADY_EXISTS_MESSAGE = "Student with ID %d already exists";

    private final Map<Long, Student> students = new ConcurrentHashMap<>();

    public Mono<Void> save(Student student) {
        Student newStudent = students.putIfAbsent(student.id(), student);
        if (newStudent != null) {
            return Mono.error(new DuplicateStudentException(String.format(STUDENT_ALREADY_EXISTS_MESSAGE, student.id())));
        }
        return Mono.empty();
    }

    public Flux<Student> findAll() {
        return Flux.fromIterable(students.values());
    }
}
