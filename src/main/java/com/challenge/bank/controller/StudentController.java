package com.challenge.bank.controller;

import com.challenge.bank.dto.StudentDto;
import com.challenge.bank.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/student")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Void> saveStudent(@Valid @RequestBody StudentDto studentDto) {
        return studentService.save(studentDto);
    }

    @GetMapping
    public Flux<StudentDto> findActiveStudents() {
        return studentService.findAllActive();
    }
}
