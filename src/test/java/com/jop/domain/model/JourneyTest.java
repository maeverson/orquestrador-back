package com.jop.domain.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Journey domain entity
 */
@DisplayName("Journey Entity Tests")
class JourneyTest {

    private Journey journey;
    private UUID journeyId;

    @BeforeEach
    void setUp() {
        journeyId = UUID.randomUUID();
        journey = Journey.builder()
            .id(journeyId)
            .code("ONBOARDING")
            .name("Customer Onboarding")
            .description("Complete customer onboarding journey")
            .version(1)
            .type(Journey.JourneyType.SEQUENTIAL)
            .status(Journey.JourneyStatus.DRAFT)
            .domains(Arrays.asList("CUSTOMER", "ACCOUNT"))
            .tags(Arrays.asList("onboarding", "customer"))
            .isActive(true)
            .build();
    }

    @Test
    @DisplayName("Should create journey with required fields")
    void shouldCreateJourneyWithRequiredFields() {
        assertNotNull(journey);
        assertEquals("ONBOARDING", journey.getCode());
        assertEquals("Customer Onboarding", journey.getName());
        assertEquals(1, journey.getVersion());
        assertEquals(Journey.JourneyType.SEQUENTIAL, journey.getType());
        assertEquals(Journey.JourneyStatus.DRAFT, journey.getStatus());
    }

    @Test
    @DisplayName("Should publish journey and update status")
    void shouldPublishJourney() {
        journey.publish();
        
        assertEquals(Journey.JourneyStatus.PUBLISHED, journey.getStatus());
        assertNotNull(journey.getPublishedAt());
        assertNotNull(journey.getUpdatedAt());
    }

    @Test
    @DisplayName("Should deprecate journey and update status")
    void shouldDeprecateJourney() {
        journey.publish();
        journey.deprecate();
        
        assertEquals(Journey.JourneyStatus.DEPRECATED, journey.getStatus());
        assertNotNull(journey.getUpdatedAt());
    }

    @Test
    @DisplayName("Should archive journey and update status")
    void shouldArchiveJourney() {
        journey.archive();
        
        assertEquals(Journey.JourneyStatus.ARCHIVED, journey.getStatus());
        assertFalse(journey.isActive());
        assertNotNull(journey.getUpdatedAt());
    }

    @Test
    @DisplayName("Should add domains to journey")
    void shouldAddDomains() {
        List<String> initialDomains = new ArrayList<>(journey.getDomains());
        int initialSize = initialDomains.size();
        
        journey.setDomains(Arrays.asList("CUSTOMER", "ACCOUNT", "PAYMENT"));
        
        assertEquals(initialSize + 1, journey.getDomains().size());
        assertTrue(journey.getDomains().contains("PAYMENT"));
    }

    @Test
    @DisplayName("Should add tags to journey")
    void shouldAddTags() {
        List<String> initialTags = new ArrayList<>(journey.getTags());
        int initialSize = initialTags.size();
        
        journey.setTags(Arrays.asList("onboarding", "customer", "priority"));
        
        assertEquals(initialSize + 1, journey.getTags().size());
        assertTrue(journey.getTags().contains("priority"));
    }

    @Test
    @DisplayName("Should increment version")
    void shouldIncrementVersion() {
        int currentVersion = journey.getVersion();
        journey.setVersion(currentVersion + 1);
        
        assertEquals(currentVersion + 1, journey.getVersion());
    }

    @Test
    @DisplayName("Should set and get flow definition")
    void shouldSetAndGetFlowDefinition() {
        Map<String, Object> flowDef = new HashMap<>();
        flowDef.put("startNode", "step1");
        flowDef.put("endNode", "step5");
        
        journey.setFlowDefinition(flowDef);
        
        assertNotNull(journey.getFlowDefinition());
        assertEquals("step1", journey.getFlowDefinition().get("startNode"));
        assertEquals("step5", journey.getFlowDefinition().get("endNode"));
    }

    @Test
    @DisplayName("Should validate journey status transitions")
    void shouldValidateStatusTransitions() {
        // DRAFT -> PUBLISHED
        journey.publish();
        assertEquals(Journey.JourneyStatus.PUBLISHED, journey.getStatus());
        
        // PUBLISHED -> DEPRECATED
        journey.deprecate();
        assertEquals(Journey.JourneyStatus.DEPRECATED, journey.getStatus());
        
        // DEPRECATED -> ARCHIVED
        journey.archive();
        assertEquals(Journey.JourneyStatus.ARCHIVED, journey.getStatus());
    }

    @Test
    @DisplayName("Should compare journeys by equals and hashCode")
    void shouldCompareJourneys() {
        Journey journey2 = Journey.builder()
            .id(journeyId)
            .code("ONBOARDING")
            .name("Customer Onboarding")
            .version(1)
            .build();
        
        assertEquals(journey, journey2);
        assertEquals(journey.hashCode(), journey2.hashCode());
    }

    @Test
    @DisplayName("Should return string representation")
    void shouldReturnStringRepresentation() {
        String journeyString = journey.toString();
        
        assertNotNull(journeyString);
        assertTrue(journeyString.contains("ONBOARDING"));
        assertTrue(journeyString.contains("Customer Onboarding"));
    }
}
