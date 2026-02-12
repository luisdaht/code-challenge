package com.challenge.bank.controller;

import com.challenge.bank.domain.Status;
import com.challenge.bank.dto.StudentDto;
import com.challenge.bank.exception.DuplicateStudentException;
import com.challenge.bank.service.StudentService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@WebFluxTest(controllers = StudentController.class)
public class StudentControllerTest {
    private static final String STUDENT_PATH = "/student";

    private static final String STUDENT_ALREADY_EXISTS_MESSAGE = "Student already exists";

    private static final String VALIDATION_FAILED_MESSAGE = "Validation failed";

    private static final String MISSING_FIELD_MESSAGE = "Name cannot be empty";

    private static final String INVALID_STATUS_MESSAGE = "Invalid status. Must be ACTIVE or INACTIVE";

    private static final String INVALID_REQUEST_MESSAGE = "Invalid request";

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private StudentService studentService;

    @Test
    void saveStudentOk() {
        StudentDto studentDto = new StudentDto(1L, "Luis David", "Huallpa Tapia", Status.ACTIVE, 30);
        Mockito.when(studentService.save(studentDto)).thenReturn(Mono.empty());
        webTestClient.post()
                .uri(STUDENT_PATH)
                .bodyValue(studentDto)
                .exchange()
                .expectStatus().isCreated()
                .expectBody().isEmpty();
        Mockito.verify(studentService).save(studentDto);
    }

    @Test
    void saveStudentDuplicated() {
        StudentDto studentDuplicate = new StudentDto(1L, "Luis David", "Huallpa Tapia", Status.ACTIVE, 30);
        Mockito.when(studentService.save(studentDuplicate))
                .thenReturn(Mono.error(new DuplicateStudentException(STUDENT_ALREADY_EXISTS_MESSAGE)));
        webTestClient.post()
                .uri(STUDENT_PATH)
                .bodyValue(studentDuplicate)
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.CONFLICT)
                .expectBody().jsonPath("$.message").isEqualTo(STUDENT_ALREADY_EXISTS_MESSAGE);
        Mockito.verify(studentService).save(studentDuplicate);
    }

    @Test
    void saveStudentMissingFields() {
        StudentDto student = new StudentDto(1L, null, "Test", Status.ACTIVE, 30);
        webTestClient.post()
                .uri(STUDENT_PATH)
                .bodyValue(student)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.message").isEqualTo(VALIDATION_FAILED_MESSAGE)
                .jsonPath("$.errors").isNotEmpty()
                .jsonPath("$.errors.name").isEqualTo(MISSING_FIELD_MESSAGE);
        Mockito.verifyNoInteractions(studentService);
    }

    @Test
    void saveStudentInvalidStatus() {
        String studentRequest = """
                {
                  "id": 1,
                  "name": "Test 2",
                  "surname": "Test 2",
                  "status": "aaa",
                  "age": 25
                }
                """;
        webTestClient.post()
                .uri(STUDENT_PATH)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .bodyValue(studentRequest)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.message").isEqualTo(INVALID_STATUS_MESSAGE);
        Mockito.verifyNoInteractions(studentService);
    }

    @Test
    void saveStudentInvalidRequest() {
        String studentRequest = """
                {
                  "id": "test",
                  "name": "Test 2",
                  "surname": "Test 2",
                  "status": "activo",
                  "age": 25
                }
                """;
        webTestClient.post()
                .uri(STUDENT_PATH)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .bodyValue(studentRequest)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.message").isEqualTo(INVALID_REQUEST_MESSAGE);
        Mockito.verifyNoInteractions(studentService);
    }


    @Test
    void getActiveStudents() {
        StudentDto student = new StudentDto(1L, "Luis David", "Huallpa Tapia",
                Status.ACTIVE, 30);
        StudentDto studentTest = new StudentDto(2L, "Test", "Test", Status.ACTIVE, 30);
        Mockito.when(studentService.findAllActive()).thenReturn(Flux.just(student, studentTest));
        webTestClient.get()
                .uri(STUDENT_PATH)
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(StudentDto.class)
                .hasSize(2)
                .contains(student, studentTest);
        Mockito.verify(studentService).findAllActive();
    }

}
