package com.eei6369_lab.studentapi;

import static org.hamcrest.Matchers.aMapWithSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * Checks that the public health endpoint shows ONLY the overall status and the
 * database component, with no details:
 * {"status":"UP","components":{"db":{"status":"UP"}}}
 */
@SpringBootTest
class HealthEndpointTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void healthShowsOnlyDbComponentWithoutDetails() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())                                    // HTTP 200
                .andExpect(jsonPath("$.status").value("UP"))                   // overall status
                .andExpect(jsonPath("$.components.db.status").value("UP"))     // database is reachable
                .andExpect(jsonPath("$.components", aMapWithSize(1)))          // db is the ONLY component
                .andExpect(jsonPath("$.groups").doesNotExist())                // no liveness/readiness groups
                .andExpect(jsonPath("$.components.db.details").doesNotExist()); // no DB product/version leak
    }
}
