package com.challenge.bank.service;

import com.challenge.bank.domain.Status;
import com.challenge.bank.domain.Student;
import com.challenge.bank.dto.StudentDto;
import com.challenge.bank.repository.StudentRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class StudentService {
    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Mono<Void> save(StudentDto studentDto) {
        return Mono.just(studentDto)
                .map(this::mapToStudent)
                .flatMap(studentRepository::save);
    }

    public Flux<StudentDto> findAllActive() {
        return studentRepository.findAll()
                .filter(student -> Status.ACTIVE.equals(student.status()))
                .map(this::mapToDto);
    }

    private Student mapToStudent(StudentDto studentDto) {
        return new Student(
                studentDto.id(),
                studentDto.name(),
                studentDto.surname(),
                studentDto.status(),
                studentDto.age()
        );
    }

    private StudentDto mapToDto(Student student) {
        return new StudentDto(
                student.id(),
                student.name(),
                student.surname(),
                student.status(),
                student.age()
        );
    }
}
