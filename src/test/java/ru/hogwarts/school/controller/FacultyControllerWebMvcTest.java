package ru.hogwarts.school.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.service.FacultyService;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FacultyController.class)
public class FacultyControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private FacultyService facultyService;


    @Test
    void createFaculty_ShouldReturnCreatedFaculty() throws Exception {
        Faculty input = new Faculty(null, "Gryffindor", "red");
        Faculty saved = new Faculty(1L, "Gryffindor", "red");
        when(facultyService.createFaculty(any(Faculty.class))).thenReturn(saved);

        mockMvc.perform(post("/faculty")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Gryffindor"));

        verify(facultyService, times(1)).createFaculty(any(Faculty.class));
    }


    @Test
    void getFacultyById_WhenExists_ShouldReturnFaculty() throws Exception {
        Faculty faculty = new Faculty(1L, "Slytherin", "green");
        when(facultyService.getFaculty(1L)).thenReturn(faculty);

        mockMvc.perform(get("/faculty/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Slytherin"));
    }


    @Test
    void getFacultyById_WhenNotExists_ShouldReturn404() throws Exception {
        when(facultyService.getFaculty(999L)).thenReturn(null);

        mockMvc.perform(get("/faculty/999"))
                .andExpect(status().isNotFound());
    }


    @Test
    void updateFaculty_ShouldReturnUpdated() throws Exception {
        Faculty updated = new Faculty(1L, "Hufflepuff Updated", "gold");
        when(facultyService.updateFaculty(any(Faculty.class))).thenReturn(updated);

        mockMvc.perform(put("/faculty")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Hufflepuff Updated"));
    }


    @Test
    void deleteFaculty_ShouldRemove() throws Exception {
        doNothing().when(facultyService).deleteFaculty(1L);

        mockMvc.perform(delete("/faculty/1"))
                .andExpect(status().isOk());

        verify(facultyService, times(1)).deleteFaculty(1L);
    }


    @Test
    void getFacultiesByColor_ShouldReturnFiltered() throws Exception {
        List<Faculty> faculties = List.of(new Faculty(1L, "Gryffindor", "red"));
        when(facultyService.getFacultiesByColor("red")).thenReturn(faculties);

        mockMvc.perform(get("/faculty/filter?color=red"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }


    @Test
    void searchFaculties_ShouldReturnFiltered() throws Exception {
        List<Faculty> faculties = List.of(new Faculty(1L, "Gryffindor", "red"));
        when(facultyService.getFacultiesByNameOrColor("Gryffindor", "green")).thenReturn(faculties);

        mockMvc.perform(get("/faculty/search?name=Gryffindor&color=green"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }
}
