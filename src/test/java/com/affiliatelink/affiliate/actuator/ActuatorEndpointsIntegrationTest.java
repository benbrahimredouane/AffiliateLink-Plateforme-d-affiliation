package com.affiliatelink.affiliate.actuator;

import com.affiliatelink.AffiliatelinkApplication;
import org.junit.jupiter.api.Test;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = AffiliatelinkApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Testcontainers
class ActuatorEndpointsIntegrationTest {

    @Container
    static final PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:16-alpine");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MeterRegistry meterRegistry;
    @org.springframework.test.context.DynamicPropertySource
    static void configureDatabase(org.springframework.test.context.DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);

        // a valid Base64 secret, for tests only
        registry.add("security.jwt.secret",
                () -> "dGVzdC1vbmx5LXNlY3JldC1rZXktZm9yLWp3dC10ZXN0cy0zMmJ5dGVz");
    }

    @Test
    void shouldExposeGlobalHealthWithoutSensitiveDetails() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.components").doesNotExist());
    }

    @Test
    void shouldExposeLivenessAndReadinessProbes() throws Exception {
        mockMvc.perform(get("/actuator/health/liveness"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/actuator/health/readiness"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void shouldRequireAdminRoleToReadApplicationInfo() throws Exception {
        mockMvc.perform(get("/actuator/info"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/actuator/info").with(
                        org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("admin").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldExposeExpectedInfoToAdmin() throws Exception {
        mockMvc.perform(get("/actuator/info").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.app.name").value("affiliatelink"))
                .andExpect(jsonPath("$.app.description", containsString("AffiliateLink")))
                .andExpect(jsonPath("$.app.contact").exists())
                .andExpect(jsonPath("$.app.developer").exists())
                .andExpect(jsonPath("$.build.version").exists());
    }

    @Test
    void shouldExposeBusinessMetricsOnlyToAdmin() throws Exception {
        meterRegistry.counter("affiliate.clics", "facturable", "true").increment();

        mockMvc.perform(get("/actuator/metrics/affiliate.clics"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/actuator/metrics/affiliate.clics")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("publisher").roles("PUBLISHER")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/actuator/metrics/affiliate.clics")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("affiliate.clics"))
                .andExpect(jsonPath("$.measurements[0].value").value(1.0));
    }

    @Test
    void shouldNotExposeOtherActuatorEndpoints() throws Exception {
        mockMvc.perform(get("/actuator/env")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors
                                .user("admin").roles("ADMIN")))
                .andExpect(status().isForbidden());
    }
}
