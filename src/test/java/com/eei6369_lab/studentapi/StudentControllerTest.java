package com.eei6369_lab.studentapi;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * Integration tests: start the full Spring context (with H2) and call the
 * REST endpoints through MockMvc, without opening a real network port.
 */
@SpringBootTest
class StudentControllerTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private StudentRepository repository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        // Build MockMvc directly from the web context, and start each test with an empty table.
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        repository.deleteAll();
    }

    @Test
    void fullCrudFlow() throws Exception {
        // CREATE
        String body = """
                {"name":"Alice","email":"alice@example.com","course":"EEI6369"}
                """;
        String response = mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Alice"))
                .andReturn().getResponse().getContentAsString();
        long id = ((Number) JsonPath.read(response, "$.id")).longValue();

        // READ ALL
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // READ ONE
        mockMvc.perform(get("/api/students/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("alice@example.com"));

        // UPDATE
        String updated = """
                {"name":"Alice Smith","email":"alice@example.com","course":"EEI6370"}
                """;
        mockMvc.perform(put("/api/students/" + id)
                        .contentType(MediaType.APPLICATION_JSON).content(updated))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice Smith"))
                .andExpect(jsonPath("$.course").value("EEI6370"));

        // DELETE
        mockMvc.perform(delete("/api/students/" + id))
                .andExpect(status().isNoContent());

        // 404 after delete
        mockMvc.perform(get("/api/students/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateMissingStudentReturns404() throws Exception {
        String body = """
                {"name":"Bob","email":"bob@example.com","course":"EEI6369"}
                """;
        mockMvc.perform(put("/api/students/12345")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteMissingStudentReturns404() throws Exception {
        mockMvc.perform(delete("/api/students/12345"))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidStudentReturns400() throws Exception {
        // Blank name and invalid email break the validation rules.
        String body = """
                {"name":"","email":"not-an-email","course":"EEI6369"}
                """;
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getMissingStudentReturns404() throws Exception {
        mockMvc.perform(get("/api/students/12345"))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidUpdateReturns400() throws Exception {
        // Create a valid student first, then send an update with a blank course.
        long id = createStudent("Carol", "carol@example.com");
        String body = """
                {"name":"Carol","email":"carol@example.com","course":""}
                """;
        mockMvc.perform(put("/api/students/" + id)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void tooLongNameReturns400() throws Exception {
        // @Size(max = 100) on StudentRequest.name rejects a 101-character name.
        String body = """
                {"name":"%s","email":"long@example.com","course":"EEI6369"}
                """.formatted("a".repeat(101));
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    // ---- Mass assignment (CWE-915 / Sonar java:S4684) ----

    @Test
    void createIgnoresClientSuppliedId() throws Exception {
        // The client tries to choose its own id; StudentRequest has no id field,
        // so the value is ignored and the database generates the id.
        String body = """
                {"id":999,"name":"Mallory","email":"mallory@example.com","course":"EEI6369"}
                """;
        String response = mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = ((Number) JsonPath.read(response, "$.id")).longValue();

        assertNotEquals(999L, id);
        assertFalse(repository.existsById(999L));
    }

    @Test
    void updateCannotChangeId() throws Exception {
        long id = createStudent("Dave", "dave@example.com");

        // The body tries to change the id to 999; only name/email/course are copied.
        String body = """
                {"id":999,"name":"Dave Updated","email":"dave@example.com","course":"EEI6370"}
                """;
        mockMvc.perform(put("/api/students/" + id)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Dave Updated"));

        // The student still exists under its original id, and no row 999 was created.
        mockMvc.perform(get("/api/students/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.course").value("EEI6370"));
        assertFalse(repository.existsById(999L));
        assertEquals(1, repository.count());
    }

    // Helper: create a student through the API and return its generated id.
    private long createStudent(String name, String email) throws Exception {
        String body = """
                {"name":"%s","email":"%s","course":"EEI6369"}
                """.formatted(name, email);
        String response = mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(response, "$.id")).longValue();
    }

    // The /actuator/health checks live in HealthEndpointTest.
}
