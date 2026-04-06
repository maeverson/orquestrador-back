package com.jop.domain.service;

import com.jop.domain.model.Journey;
import com.jop.domain.repository.JourneyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for JourneyService
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("JourneyService Tests")
class JourneyServiceTest {

    @Mock
    private JourneyRepository journeyRepository;

    @InjectMocks
    private JourneyService journeyService;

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
    @DisplayName("Should find journey by ID")
    void shouldFindJourneyById() {
        // Given
        when(journeyRepository.findById(journeyId)).thenReturn(Optional.of(journey));
        
        // When
        Journey found = journeyService.findById(journeyId);
        
        // Then
        assertNotNull(found);
        assertEquals(journeyId, found.getId());
        assertEquals("ONBOARDING", found.getCode());
        verify(journeyRepository, times(1)).findById(journeyId);
    }

    @Test
    @DisplayName("Should throw exception when journey not found by ID")
    void shouldThrowExceptionWhenJourneyNotFoundById() {
        // Given
        when(journeyRepository.findById(journeyId)).thenReturn(Optional.empty());
        
        // When & Then
        assertThrows(RuntimeException.class, () -> journeyService.findById(journeyId));
        verify(journeyRepository, times(1)).findById(journeyId);
    }

    @Test
    @DisplayName("Should find journey by code")
    void shouldFindJourneyByCode() {
        // Given
        when(journeyRepository.findByCode("ONBOARDING")).thenReturn(Optional.of(journey));
        
        // When
        Journey found = journeyService.findByCode("ONBOARDING");
        
        // Then
        assertNotNull(found);
        assertEquals("ONBOARDING", found.getCode());
        verify(journeyRepository, times(1)).findByCode("ONBOARDING");
    }

    @Test
    @DisplayName("Should find active published journeys")
    void shouldFindActivePublishedJourneys() {
        // Given
        journey.setStatus(Journey.JourneyStatus.PUBLISHED);
        List<Journey> journeys = Arrays.asList(journey);
        when(journeyRepository.findActivePublishedJourneys()).thenReturn(journeys);
        
        // When
        List<Journey> found = journeyService.findActivePublished();
        
        // Then
        assertNotNull(found);
        assertEquals(1, found.size());
        assertEquals(Journey.JourneyStatus.PUBLISHED, found.get(0).getStatus());
        verify(journeyRepository, times(1)).findActivePublishedJourneys();
    }

    @Test
    @DisplayName("Should create new journey")
    void shouldCreateNewJourney() {
        // Given
        when(journeyRepository.existsByCode("ONBOARDING")).thenReturn(false);
        when(journeyRepository.save(any(Journey.class))).thenReturn(journey);
        
        // When
        Journey created = journeyService.create(journey);
        
        // Then
        assertNotNull(created);
        assertEquals("ONBOARDING", created.getCode());
        assertEquals(Journey.JourneyStatus.DRAFT, created.getStatus());
        assertTrue(created.isActive());
        verify(journeyRepository, times(1)).existsByCode("ONBOARDING");
        verify(journeyRepository, times(1)).save(any(Journey.class));
    }

    @Test
    @DisplayName("Should throw exception when creating duplicate journey")
    void shouldThrowExceptionWhenCreatingDuplicateJourney() {
        // Given
        when(journeyRepository.existsByCode("ONBOARDING")).thenReturn(true);
        
        // When & Then
        assertThrows(RuntimeException.class, () -> journeyService.create(journey));
        verify(journeyRepository, times(1)).existsByCode("ONBOARDING");
        verify(journeyRepository, never()).save(any(Journey.class));
    }

    @Test
    @DisplayName("Should update existing journey")
    void shouldUpdateExistingJourney() {
        // Given
        Journey updatedJourney = Journey.builder()
            .name("Updated Onboarding")
            .description("Updated description")
            .domains(Arrays.asList("CUSTOMER", "ACCOUNT", "PAYMENT"))
            .tags(Arrays.asList("onboarding", "updated"))
            .build();
        
        when(journeyRepository.findById(journeyId)).thenReturn(Optional.of(journey));
        when(journeyRepository.save(any(Journey.class))).thenReturn(journey);
        
        // When
        Journey result = journeyService.update(journeyId, updatedJourney);
        
        // Then
        assertNotNull(result);
        verify(journeyRepository, times(1)).findById(journeyId);
        verify(journeyRepository, times(1)).save(any(Journey.class));
    }

    @Test
    @DisplayName("Should publish journey")
    void shouldPublishJourney() {
        // Given
        when(journeyRepository.findById(journeyId)).thenReturn(Optional.of(journey));
        when(journeyRepository.save(any(Journey.class))).thenReturn(journey);
        
        // When
        journeyService.publish(journeyId);
        
        // Then
        verify(journeyRepository, times(1)).findById(journeyId);
        verify(journeyRepository, times(1)).save(any(Journey.class));
    }

    @Test
    @DisplayName("Should handle repository exceptions")
    void shouldHandleRepositoryExceptions() {
        // Given
        when(journeyRepository.findById(journeyId))
            .thenThrow(new RuntimeException("Database error"));
        
        // When & Then
        assertThrows(RuntimeException.class, () -> journeyService.findById(journeyId));
    }
}
