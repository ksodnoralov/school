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
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.repository.FacultyRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class FacultyControllerTestRestTemplateTest {
    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private FacultyRepository facultyRepository;

    private String baseUrl;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/faculty";
        facultyRepository.deleteAll();
    }

    @AfterEach
    void tearDown() {
        facultyRepository.deleteAll();
    }

    // ✅ 1. POST /faculty - создание факультета
    @Test
    void createFaculty_ShouldReturnCreatedFaculty() {
        // given
        Faculty faculty = new Faculty(null, "Gryffindor", "red");

        // when
        ResponseEntity<Faculty> response = restTemplate.postForEntity(baseUrl, faculty, Faculty.class);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Gryffindor");
        assertThat(response.getBody().getColor()).isEqualTo("red");
    }

    // ✅ 2. GET /faculty/{id} - позитивный кейс
    @Test
    void getFacultyById_WhenExists_ShouldReturnFaculty() {
        // given
        Faculty saved = facultyRepository.save(new Faculty(null, "Slytherin", "green"));

        // when
        ResponseEntity<Faculty> response = restTemplate.getForEntity(
                baseUrl + "/" + saved.getId(),
                Faculty.class
        );

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Slytherin");
    }

    // ✅ 3. GET /faculty/{id} - негативный кейс (404)
    @Test
    void getFacultyById_WhenNotExists_ShouldReturn404() {
        // when
        ResponseEntity<Faculty> response = restTemplate.getForEntity(baseUrl + "/999", Faculty.class);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNull();
    }

    // ✅ 4. PUT /faculty - обновление
    @Test
    void updateFaculty_ShouldReturnUpdatedFaculty() {
        // given
        Faculty saved = facultyRepository.save(new Faculty(null, "Hufflepuff", "yellow"));
        saved.setName("Hufflepuff Updated");
        saved.setColor("gold");
        HttpEntity<Faculty> request = new HttpEntity<>(saved);

        // when
        ResponseEntity<Faculty> response = restTemplate.exchange(
                baseUrl,
                HttpMethod.PUT,
                request,
                Faculty.class
        );

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Hufflepuff Updated");
        assertThat(response.getBody().getColor()).isEqualTo("gold");
    }

    // ✅ 5. DELETE /faculty/{id}
    @Test
    void deleteFaculty_ShouldRemoveFaculty() {
        // given
        Faculty saved = facultyRepository.save(new Faculty(null, "Ravenclaw", "blue"));

        // when
        ResponseEntity<Void> response = restTemplate.exchange(
                baseUrl + "/" + saved.getId(),
                HttpMethod.DELETE,
                null,
                Void.class
        );

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(facultyRepository.findById(saved.getId())).isEmpty();
    }

    // ✅ 6. GET /faculty/filter?color=
    @Test
    void getFacultiesByColor_ShouldReturnFiltered() {
        // given
        facultyRepository.save(new Faculty(null, "Gryffindor", "red"));
        facultyRepository.save(new Faculty(null, "Slytherin", "green"));
        facultyRepository.save(new Faculty(null, "Ravenclaw", "blue"));

        // when
        ResponseEntity<List<Faculty>> response = restTemplate.exchange(
                baseUrl + "/filter?color=red",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Faculty>>() {}
        );

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).getName()).isEqualTo("Gryffindor");
    }

    // ✅ 7. GET /faculty/search?name=&color=
    @Test
    void searchFacultiesByNameOrColor_ShouldReturnFiltered() {
        // given
        facultyRepository.save(new Faculty(null, "Gryffindor", "red"));
        facultyRepository.save(new Faculty(null, "Slytherin", "green"));

        // when
        ResponseEntity<List<Faculty>> response = restTemplate.exchange(
                baseUrl + "/search?name=Gryffindor&color=green",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Faculty>>() {}
        );

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).getName()).isEqualTo("Gryffindor");
    }
}
