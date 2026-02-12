package com.challenge.bank.service;

import com.challenge.bank.domain.Status;
import com.challenge.bank.domain.Student;
import com.challenge.bank.dto.StudentDto;
import com.challenge.bank.exception.DuplicateStudentException;
import com.challenge.bank.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

public class StudentServiceTest {
    private static final String STUDENT_ALREADY_EXISTS_MESSAGE = "Student already exists";

    private final StudentRepository studentRepository = Mockito.mock(StudentRepository.class);

    private final StudentService studentService = new StudentService(studentRepository);

    @Test
    void saveStudent() {
        StudentDto studentDto = createDefaultDto();
        Student student = createEntityFromDto(studentDto);
        Mockito.when(studentRepository.save(student)).thenReturn(Mono.empty());

        StepVerifier.create(studentService.save(studentDto))
                .verifyComplete();
    }

    @Test
    void saveStudentDuplicated() {
        StudentDto studentDto = createDefaultDto();
        Student student = createEntityFromDto(studentDto);
        Mockito.when(studentRepository.save(student))
                .thenReturn(Mono.error(new DuplicateStudentException(STUDENT_ALREADY_EXISTS_MESSAGE)));

        StepVerifier.create(studentService.save(studentDto))
                .expectErrorMatches(throwable -> throwable instanceof DuplicateStudentException
                        && STUDENT_ALREADY_EXISTS_MESSAGE.equals(throwable.getMessage()))
                .verify();
    }

    @Test
    void findActiveStudents() {
        Student student = createEntityFromDto(createDefaultDto());
        Student studentInactivo = new Student(2L, "Test", "Test", Status.INACTIVE, 25);
        Mockito.when(studentRepository.findAll()).thenReturn(Flux.just(student, studentInactivo));
        StepVerifier.create(studentService.findAllActive())
                .expectNextMatches(studentDto -> studentDto.id().equals(1L)
                        && studentDto.status().equals(Status.ACTIVE))
                .verifyComplete();
    }

    private StudentDto createDefaultDto() {
        return new StudentDto(1L, "Luis David", "Huallpa Tapia", Status.ACTIVE, 30);
    }

    private Student createEntityFromDto(StudentDto dto) {
        return new Student(dto.id(), dto.name(), dto.surname(), dto.status(), dto.age());
    }
}
