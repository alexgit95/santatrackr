package com.alexgit95.santatrackr;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:santatrackr;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
})
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class AdminIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void adminPageIsOpenAndRendersThreeSlots() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Destination 3")));
    }

    @Test
    void validSubmissionIsSavedWithoutAuthenticationNorCsrf() throws Exception {
        mockMvc.perform(post("/admin")
                        .param("destinations[0].name", "Paris")
                        .param("destinations[0].country", "France")
                        .param("destinations[0].latitude", "48.86")
                        .param("destinations[0].longitude", "2.35")
                        .param("destinations[0].arrival", "2026-12-24T21:00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin?saved"));

        mockMvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("value=\"Paris\"")));

        mockMvc.perform(get("/api/tour"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("San Francisco")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("serverTime")));
    }

    @Test
    void publicPageIsServed() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("tracker.js")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("5QpMfUb51I0")));
    }
}
