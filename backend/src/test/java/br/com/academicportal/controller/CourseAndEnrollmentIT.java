package br.com.academicportal.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(roles = "ADMIN")
class CourseAndEnrollmentIT {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    void courseEnrollmentCapacityGradeAndDashboardFlow() throws Exception {
        // Create Professor
        String profJson = mockMvc.perform(post("/api/v1/professors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Dra. Helena",
                                "phoneNumber", "(11) 98888-1111",
                                "emailAddress", "helena.course@example.com",
                                "salary", 12000.00
                        ))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long profId = ((Number) objectMapper.readValue(profJson, Map.class).get("id")).longValue();

        // Create Course with capacity = 1
        String courseJson = mockMvc.perform(post("/api/v1/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "code", "CS-900",
                                "title", "Distributed Systems",
                                "description", "Consensus, Raft, Kafka",
                                "credits", 4,
                                "maxCapacity", 1,
                                "semester", "2026.2",
                                "professorId", profId
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("CS-900"))
                .andExpect(jsonPath("$.availableSeats").value(1))
                .andReturn().getResponse().getContentAsString();
        Long courseId = ((Number) objectMapper.readValue(courseJson, Map.class).get("id")).longValue();

        // Create 2 Students
        Long student1Id = createStudent("s1.enroll@example.com", "ENR-001", "Alice");
        Long student2Id = createStudent("s2.enroll@example.com", "ENR-002", "Bruno");

        // Enroll Student 1 -> 201
        String enrollJson = mockMvc.perform(post("/api/v1/enrollments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("studentId", student1Id, "courseId", courseId))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ENROLLED"))
                .andReturn().getResponse().getContentAsString();
        Long enrollmentId = ((Number) objectMapper.readValue(enrollJson, Map.class).get("id")).longValue();

        // Duplicate enrollment -> 409
        mockMvc.perform(post("/api/v1/enrollments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("studentId", student1Id, "courseId", courseId))))
                .andExpect(status().isConflict());

        // Enroll Student 2 when course is full -> 422
        mockMvc.perform(post("/api/v1/enrollments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("studentId", student2Id, "courseId", courseId))))
                .andExpect(status().isUnprocessableEntity());

        // Grade Student 1 -> 200
        mockMvc.perform(patch("/api/v1/enrollments/{id}/grade", enrollmentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("grade", 9.5, "status", "COMPLETED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grade").value(9.5))
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        // Dashboard summary reflects course & enrollments
        mockMvc.perform(get("/api/v1/dashboard/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeCourses").isNumber())
                .andExpect(jsonPath("$.activeEnrollments").isNumber());

        // Drop Student 1 frees seat so Student 2 can enroll
        mockMvc.perform(delete("/api/v1/enrollments/{id}", enrollmentId))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/enrollments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("studentId", student2Id, "courseId", courseId))))
                .andExpect(status().isCreated());

        // Search filter on courses
        mockMvc.perform(get("/api/v1/courses").param("search", "Distributed"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].code").value("CS-900"));
    }

    private Long createStudent(String email, String number, String name) throws Exception {
        String json = mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", name,
                                "phoneNumber", "(11) 97777-0000",
                                "emailAddress", email,
                                "studentNumber", number
                        ))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) objectMapper.readValue(json, Map.class).get("id")).longValue();
    }
}
