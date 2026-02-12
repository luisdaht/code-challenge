package com.challenge.bank.repository;


import com.challenge.bank.domain.Student;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface StudentRepository {
    Mono<Void> save(Student student);

    Flux<Student> findAll();

}
