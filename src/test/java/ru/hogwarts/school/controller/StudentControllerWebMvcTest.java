package ru.hogwarts.school.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.service.StudentService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
public class StudentControllerWebMvcTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private StudentService studentService;


    @Test
    void createStudent_ShouldReturnCreatedStudent() throws Exception {
        // given
        Student inputStudent = new Student(null, "Harry Potter", 11);
        Student savedStudent = new Student(1L, "Harry Potter", 11);

        when(studentService.createStudent(any(Student.class))).thenReturn(savedStudent);

        // when & then
        mockMvc.perform(post("/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputStudent)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Harry Potter"))
                .andExpect(jsonPath("$.age").value(11));

        verify(studentService, times(1)).createStudent(any(Student.class));
    }


    @Test
    void getStudentById_WhenExists_ShouldReturnStudent() throws Exception {
        // given
        Student student = new Student(1L, "Hermione Granger", 12);
        when(studentService.getStudent(1L)).thenReturn(student);

        // when & then
        mockMvc.perform(get("/student/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Hermione Granger"))
                .andExpect(jsonPath("$.age").value(12));

        verify(studentService, times(1)).getStudent(1L);
    }


    @Test
    void getStudentById_WhenNotExists_ShouldReturn404() throws Exception {
        // given
        when(studentService.getStudent(999L)).thenReturn(null);

        // when & then
        mockMvc.perform(get("/student/999"))
                .andExpect(status().isNotFound());

        verify(studentService, times(1)).getStudent(999L);
    }


    @Test
    void updateStudent_ShouldReturnUpdatedStudent() throws Exception {
        // given
        Student updatedStudent = new Student(1L, "Ronald Weasley", 12);
        when(studentService.updateStudent(any(Student.class))).thenReturn(updatedStudent);

        // when & then
        mockMvc.perform(put("/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedStudent)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ronald Weasley"))
                .andExpect(jsonPath("$.age").value(12));

        verify(studentService, times(1)).updateStudent(any(Student.class));
    }


    @Test
    void deleteStudent_ShouldRemoveStudent() throws Exception {
        // given
        doNothing().when(studentService).deleteStudent(1L);

        // when & then
        mockMvc.perform(delete("/student/1"))
                .andExpect(status().isOk());

        verify(studentService, times(1)).deleteStudent(1L);
    }


    @Test
    void getStudentsByAge_ShouldReturnFiltered() throws Exception {
        // given
        List<Student> students = List.of(
                new Student(1L, "Harry", 11),
                new Student(2L, "Ron", 11)
        );
        when(studentService.getStudentsByAge(11)).thenReturn(students);

        // when & then
        mockMvc.perform(get("/student/filter?age=11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].age").value(11));

        verify(studentService, times(1)).getStudentsByAge(11);
    }


    @Test
    void getStudentsByAgeBetween_ShouldReturnFiltered() throws Exception {
        // given
        List<Student> students = List.of(
                new Student(1L, "Harry", 10),
                new Student(2L, "Hermione", 15)
        );
        when(studentService.getStudentsByAgeBetween(10, 15)).thenReturn(students);

        // when & then
        mockMvc.perform(get("/student/age-between?min=10&max=15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        verify(studentService, times(1)).getStudentsByAgeBetween(10, 15);
    }
}
