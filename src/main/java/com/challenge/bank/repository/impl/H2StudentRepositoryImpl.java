package com.challenge.bank.repository.impl;

import com.challenge.bank.domain.Status;
import com.challenge.bank.domain.Student;
import com.challenge.bank.exception.DuplicateStudentException;
import com.challenge.bank.repository.StudentRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
@Profile("h2")
public class H2StudentRepositoryImpl implements StudentRepository {
    private static final String STUDENT_ALREADY_EXISTS_MESSAGE = "Student with ID %d already exists";

    private static final String INSERT_QUERY = """
            INSERT INTO
              student (
                id,
                name,
                surname,
                status,
                age
              )
            VALUES
              (
                :id,
                :name,
                :surname,
                :status,
                :age
              )
            """;

    private static final String FIND_STUDENTS_QUERY = """
            SELECT
              id,
              name,
              surname,
              status,
              age
            FROM
              student
            """;

    private final DatabaseClient databaseClient;

    public H2StudentRepositoryImpl(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    @Override
    public Mono<Void> save(Student student) {
        return databaseClient.sql(INSERT_QUERY)
                .bind("id", student.id())
                .bind("name", student.name())
                .bind("surname", student.surname())
                .bind("status", student.status().name())
                .bind("age", student.age())
                .then()
                .onErrorMap(DataIntegrityViolationException.class, ex ->
                        new DuplicateStudentException(String.format(STUDENT_ALREADY_EXISTS_MESSAGE, student.id())));
    }

    @Override
    public Flux<Student> findAll() {
        return databaseClient.sql(FIND_STUDENTS_QUERY)
                .map((row, meta) -> new Student(
                        row.get("id", Long.class),
                        row.get("name", String.class),
                        row.get("surname", String.class),
                        Status.valueOf(row.get("status", String.class)),
                        row.get("age", Integer.class)
                ))
                .all();
    }
}
