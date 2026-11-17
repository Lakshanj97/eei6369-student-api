package com.eei6369_lab.studentapi;

import static org.hamcrest.Matchers.hasSize;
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
        // CREATE (client-sent id 999 must be ignored)
        String body = """
                {"id":999,"name":"Alice","email":"alice@example.com","course":"EEI6369"}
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

    // The /actuator/health checks live in HealthEndpointTest.
}
