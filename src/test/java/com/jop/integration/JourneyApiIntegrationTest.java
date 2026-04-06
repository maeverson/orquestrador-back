package com.jop.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jop.domain.model.Journey;
import com.jop.domain.repository.JourneyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for Journey API endpoints
 * Uses TestContainers for PostgreSQL
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@Testcontainers
@DisplayName("Journey API Integration Tests")
class JourneyApiIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
        .withDatabaseName("testdb")
        .withUsername("test")
        .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private JourneyRepository journeyRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        journeyRepository.deleteAll();
    }

    @Test
    @DisplayName("Should create a new journey")
    void shouldCreateNewJourney() throws Exception {
        // Given
        Map<String, Object> journeyRequest = new HashMap<>();
        journeyRequest.put("code", "ONBOARDING");
        journeyRequest.put("name", "Customer Onboarding");
        journeyRequest.put("description", "Complete customer onboarding process");
        journeyRequest.put("type", "SEQUENTIAL");
        journeyRequest.put("domains", Arrays.asList("CUSTOMER", "ACCOUNT"));
        journeyRequest.put("tags", Arrays.asList("onboarding", "customer"));
        
        Map<String, Object> flowDef = new HashMap<>();
        flowDef.put("startNode", "step1");
        flowDef.put("endNode", "step3");
        journeyRequest.put("flowDefinition", flowDef);

        // When & Then
        webTestClient.post()
            .uri("/api/journeys")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(journeyRequest)
            .exchange()
            .expectStatus().isCreated()
            .expectHeader().exists("Location")
            .expectBody()
            .jsonPath("$.code").isEqualTo("ONBOARDING")
            .jsonPath("$.name").isEqualTo("Customer Onboarding")
            .jsonPath("$.status").isEqualTo("DRAFT")
            .jsonPath("$.isActive").isEqualTo(true);
    }

    @Test
    @DisplayName("Should get journey by ID")
    void shouldGetJourneyById() {
        // Given
        Journey journey = createTestJourney("TEST_001", "Test Journey 1");
        Journey saved = journeyRepository.save(journey);

        // When & Then
        webTestClient.get()
            .uri("/api/journeys/{id}", saved.getId())
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.id").isEqualTo(saved.getId().toString())
            .jsonPath("$.code").isEqualTo("TEST_001")
            .jsonPath("$.name").isEqualTo("Test Journey 1");
    }

    @Test
    @DisplayName("Should list all journeys")
    void shouldListAllJourneys() {
        // Given
        journeyRepository.save(createTestJourney("TEST_001", "Test Journey 1"));
        journeyRepository.save(createTestJourney("TEST_002", "Test Journey 2"));
        journeyRepository.save(createTestJourney("TEST_003", "Test Journey 3"));

        // When & Then
        webTestClient.get()
            .uri("/api/journeys")
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.length()").isEqualTo(3);
    }

    @Test
    @DisplayName("Should update existing journey")
    void shouldUpdateExistingJourney() throws Exception {
        // Given
        Journey journey = createTestJourney("TEST_UPDATE", "Original Name");
        Journey saved = journeyRepository.save(journey);

        Map<String, Object> updateRequest = new HashMap<>();
        updateRequest.put("name", "Updated Name");
        updateRequest.put("description", "Updated description");

        // When & Then
        webTestClient.put()
            .uri("/api/journeys/{id}", saved.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(updateRequest)
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.name").isEqualTo("Updated Name")
            .jsonPath("$.description").isEqualTo("Updated description");
    }

    @Test
    @DisplayName("Should publish journey")
    void shouldPublishJourney() {
        // Given
        Journey journey = createTestJourney("TEST_PUBLISH", "Journey to Publish");
        Journey saved = journeyRepository.save(journey);

        // When & Then
        webTestClient.post()
            .uri("/api/journeys/{id}/publish", saved.getId())
            .exchange()
            .expectStatus().isOk();

        // Verify status changed
        Journey updated = journeyRepository.findById(saved.getId()).orElseThrow();
        assertEquals(Journey.JourneyStatus.PUBLISHED, updated.getStatus());
        assertNotNull(updated.getPublishedAt());
    }

    @Test
    @DisplayName("Should deprecate journey")
    void shouldDeprecateJourney() {
        // Given
        Journey journey = createTestJourney("TEST_DEPRECATE", "Journey to Deprecate");
        journey.setStatus(Journey.JourneyStatus.PUBLISHED);
        Journey saved = journeyRepository.save(journey);

        // When & Then
        webTestClient.post()
            .uri("/api/journeys/{id}/deprecate", saved.getId())
            .exchange()
            .expectStatus().isOk();

        // Verify status changed
        Journey updated = journeyRepository.findById(saved.getId()).orElseThrow();
        assertEquals(Journey.JourneyStatus.DEPRECATED, updated.getStatus());
    }

    @Test
    @DisplayName("Should delete journey")
    void shouldDeleteJourney() {
        // Given
        Journey journey = createTestJourney("TEST_DELETE", "Journey to Delete");
        Journey saved = journeyRepository.save(journey);

        // When & Then
        webTestClient.delete()
            .uri("/api/journeys/{id}", saved.getId())
            .exchange()
            .expectStatus().isNoContent();

        // Verify deleted
        assertFalse(journeyRepository.findById(saved.getId()).isPresent());
    }

    @Test
    @DisplayName("Should return 404 when journey not found")
    void shouldReturn404WhenJourneyNotFound() {
        webTestClient.get()
            .uri("/api/journeys/{id}", java.util.UUID.randomUUID())
            .exchange()
            .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("Should validate required fields")
    void shouldValidateRequiredFields() throws Exception {
        // Given - missing required fields
        Map<String, Object> invalidRequest = new HashMap<>();
        invalidRequest.put("description", "Missing code and name");

        // When & Then
        webTestClient.post()
            .uri("/api/journeys")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(invalidRequest)
            .exchange()
            .expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("Should filter journeys by status")
    void shouldFilterJourneysByStatus() {
        // Given
        Journey draft = createTestJourney("DRAFT_001", "Draft Journey");
        draft.setStatus(Journey.JourneyStatus.DRAFT);
        journeyRepository.save(draft);

        Journey published = createTestJourney("PUB_001", "Published Journey");
        published.setStatus(Journey.JourneyStatus.PUBLISHED);
        journeyRepository.save(published);

        // When & Then
        webTestClient.get()
            .uri("/api/journeys?status=PUBLISHED")
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.length()").isEqualTo(1)
            .jsonPath("$[0].status").isEqualTo("PUBLISHED");
    }

    private Journey createTestJourney(String code, String name) {
        return Journey.builder()
            .code(code)
            .name(name)
            .description("Test journey description")
            .version(1)
            .type(Journey.JourneyType.SEQUENTIAL)
            .status(Journey.JourneyStatus.DRAFT)
            .domains(Arrays.asList("TEST"))
            .tags(Arrays.asList("test"))
            .isActive(true)
            .build();
    }
}
