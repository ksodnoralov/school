package ru.hogwarts.school.controller;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.StudentRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class StudentControllerTestRestTemplateTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private StudentRepository studentRepository;

    private String baseUrl;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/student";
        studentRepository.deleteAll(); // Очищаем БД перед каждым тестом
    }

    @AfterEach
    void tearDown() {
        studentRepository.deleteAll();
    }

    // ✅ 1. POST /student - создание студента
    @Test
    void createStudent_ShouldReturnCreatedStudent() {
        // given
        Student student = new Student(null, "Harry Potter", 11);

        // when
        ResponseEntity<Student> response = restTemplate.postForEntity(
                baseUrl,
                student,
                Student.class
        );

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Harry Potter");
        assertThat(response.getBody().getAge()).isEqualTo(11);
    }

    // ✅ 2. GET /student/{id} - получение студента по ID (позитивный кейс)
    @Test
    void getStudentById_WhenStudentExists_ShouldReturnStudent() {
        // given
        Student saved = studentRepository.save(new Student(null, "Hermione Granger", 12));

        // when
        ResponseEntity<Student> response = restTemplate.getForEntity(
                baseUrl + "/" + saved.getId(),
                Student.class
        );

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Hermione Granger");
        assertThat(response.getBody().getAge()).isEqualTo(12);
    }

    // ✅ 3. GET /student/{id} - негативный кейс (404)
    @Test
    void getStudentById_WhenStudentDoesNotExist_ShouldReturn404() {
        // when
        ResponseEntity<Student> response = restTemplate.getForEntity(
                baseUrl + "/999",
                Student.class
        );

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNull();
    }

    // ✅ 4. PUT /student - обновление студента
    @Test
    void updateStudent_ShouldReturnUpdatedStudent() {
        // given
        Student saved = studentRepository.save(new Student(null, "Ron Weasley", 11));
        saved.setName("Ronald Weasley");
        saved.setAge(12);
        HttpEntity<Student> request = new HttpEntity<>(saved);

        // when
        ResponseEntity<Student> response = restTemplate.exchange(
                baseUrl,
                HttpMethod.PUT,
                request,
                Student.class
        );

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Ronald Weasley");
        assertThat(response.getBody().getAge()).isEqualTo(12);
    }

    // ✅ 5. DELETE /student/{id} - удаление студента
    @Test
    void deleteStudent_ShouldRemoveStudent() {
        // given
        Student saved = studentRepository.save(new Student(null, "Draco Malfoy", 11));

        // when
        ResponseEntity<Void> response = restTemplate.exchange(
                baseUrl + "/" + saved.getId(),
                HttpMethod.DELETE,
                null,
                Void.class
        );

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(studentRepository.findById(saved.getId())).isEmpty();
    }

    // ✅ 6. GET /student/filter?age= - фильтрация по возрасту
    @Test
    void getStudentsByAge_ShouldReturnFilteredStudents() {
        // given
        studentRepository.save(new Student(null, "Harry", 11));
        studentRepository.save(new Student(null, "Hermione", 12));
        studentRepository.save(new Student(null, "Ron", 11));

        // when
        ResponseEntity<List<Student>> response = restTemplate.exchange(
                baseUrl + "/filter?age=11",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Student>>() {}
        );

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(2);
        assertThat(response.getBody()).allMatch(s -> s.getAge() == 11);
    }

    // ✅ 7. GET /student/age-between - фильтрация по диапазону
    @Test
    void getStudentsByAgeBetween_ShouldReturnFilteredStudents() {
        // given
        studentRepository.save(new Student(null, "Harry", 10));
        studentRepository.save(new Student(null, "Hermione", 15));
        studentRepository.save(new Student(null, "Ron", 20));

        // when
        ResponseEntity<List<Student>> response = restTemplate.exchange(
                baseUrl + "/age-between?min=10&max=15",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Student>>() {}
        );

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(2);
        assertThat(response.getBody()).allMatch(s -> s.getAge() >= 10 && s.getAge() <= 15);
    }
}
