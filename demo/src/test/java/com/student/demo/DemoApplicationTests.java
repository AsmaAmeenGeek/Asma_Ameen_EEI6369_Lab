package com.student.demo;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
class DemoApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentRepository studentRepository;

    @Test
    void getAllStudentsTest() throws Exception {
        when(studentRepository.findAll()).thenReturn(List.of(
                new Student("Asma", "asma@example.com", "Software Engineering"),
                new Student("John", "john@example.com", "Computer Science")
        ));

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Asma"))
                .andExpect(jsonPath("$[1].name").value("John"));
    }

    @Test
    void getStudentByIdTest() throws Exception {
        when(studentRepository.findById(1L)).thenReturn(
                Optional.of(new Student("Asma", "asma@example.com", "Software Engineering"))
        );

        mockMvc.perform(get("/api/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Asma"))
                .andExpect(jsonPath("$.email").value("asma@example.com"));
    }

    @Test
    void getStudentByIdNotFoundTest() throws Exception {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/students/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void addStudentTest() throws Exception {
        when(studentRepository.save(any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Afrah",
                                    "email": "afrah@example.com",
                                    "course": "Software Engineering"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Afrah"))
                .andExpect(jsonPath("$.email").value("afrah@example.com"));
    }

    @Test
    void updateStudentTest() throws Exception {
        Student student = new Student(
                "John",
                "john@example.com",
                "Computer Science"
        );

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentRepository.save(any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(put("/api/students/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "John Updated",
                                    "email": "john.updated@example.com",
                                    "course": "Information Technology"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John Updated"))
                .andExpect(jsonPath("$.email").value("john.updated@example.com"))
                .andExpect(jsonPath("$.course").value("Information Technology"));
    }

    @Test
    void updateStudentNotFoundTest() throws Exception {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/students/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Test",
                                    "email": "test@example.com",
                                    "course": "IT"
                                }
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteStudentTest() throws Exception {
        when(studentRepository.existsById(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/students/1"))
                .andExpect(status().isNoContent());

        verify(studentRepository).deleteById(1L);
    }

    @Test
    void deleteStudentNotFoundTest() throws Exception {
        when(studentRepository.existsById(99L)).thenReturn(false);

        mockMvc.perform(delete("/api/students/99"))
                .andExpect(status().isNotFound());

        verify(studentRepository, never()).deleteById(99L);
    }

    @Test
    void studentEntityMethodsTest() {
        Student student = new Student();

        student.setName("Asma");
        student.setEmail("asma@example.com");
        student.setCourse("Software Engineering");

        org.junit.jupiter.api.Assertions.assertEquals("Asma", student.getName());
        org.junit.jupiter.api.Assertions.assertEquals("asma@example.com", student.getEmail());
        org.junit.jupiter.api.Assertions.assertEquals(
                "Software Engineering", student.getCourse()
        );

        Student anotherStudent = new Student(
                "John", "john@example.com", "Computer Science"
        );

        org.junit.jupiter.api.Assertions.assertEquals("John", anotherStudent.getName());
        org.junit.jupiter.api.Assertions.assertEquals(
                "john@example.com", anotherStudent.getEmail()
        );
        org.junit.jupiter.api.Assertions.assertEquals(
                "Computer Science", anotherStudent.getCourse()
        );
        org.junit.jupiter.api.Assertions.assertNull(student.getId());
    }

    @Test
    void studentRequestMethodsTest() {
        StudentRequest request = new StudentRequest();

        request.setName("Afrah");
        request.setEmail("afrah@example.com");
        request.setCourse("Software Engineering");

        org.junit.jupiter.api.Assertions.assertEquals("Afrah", request.getName());
        org.junit.jupiter.api.Assertions.assertEquals(
                "afrah@example.com", request.getEmail()
        );
        org.junit.jupiter.api.Assertions.assertEquals(
                "Software Engineering", request.getCourse()
        );
    }

    @Test
    void studentResponseMethodsTest() {
        StudentResponse response = new StudentResponse(
                1L, "Asma", "asma@example.com", "Software Engineering"
        );

        org.junit.jupiter.api.Assertions.assertEquals(1L, response.getId());
        org.junit.jupiter.api.Assertions.assertEquals("Asma", response.getName());
        org.junit.jupiter.api.Assertions.assertEquals(
                "asma@example.com", response.getEmail()
        );
        org.junit.jupiter.api.Assertions.assertEquals(
                "Software Engineering", response.getCourse()
        );
    }
}

