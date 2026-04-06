package com.jop.domain.service;

import com.jop.domain.model.Journey;
import com.jop.domain.repository.JourneyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Serviço de domínio para gerenciar jornadas
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class JourneyService {

    private final JourneyRepository journeyRepository;

    @Transactional(readOnly = true)
    public Journey findById(UUID id) {
        return journeyRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Journey not found: " + id));
    }

    @Transactional(readOnly = true)
    public Journey findByCode(String code) {
        return journeyRepository.findByCode(code)
            .orElseThrow(() -> new RuntimeException("Journey not found: " + code));
    }

    @Transactional(readOnly = true)
    public List<Journey> findActivePublished() {
        return journeyRepository.findActivePublishedJourneys();
    }

    @Transactional
    public Journey create(Journey journey) {
        if (journeyRepository.existsByCode(journey.getCode())) {
            throw new RuntimeException("Journey already exists: " + journey.getCode());
        }
        
        journey.setStatus(Journey.JourneyStatus.DRAFT);
        journey.setActive(true);
        
        Journey saved = journeyRepository.save(journey);
        log.info("Journey created: code={}, id={}", saved.getCode(), saved.getId());
        
        return saved;
    }

    @Transactional
    public Journey update(UUID id, Journey journey) {
        Journey existing = findById(id);
        
        existing.setName(journey.getName());
        existing.setDescription(journey.getDescription());
        existing.setFlowDefinition(journey.getFlowDefinition());
        existing.setConfiguration(journey.getConfiguration());
        existing.setDomains(journey.getDomains());
        existing.setTags(journey.getTags());
        existing.setDefaultTimeoutSeconds(journey.getDefaultTimeoutSeconds());
        existing.setMaxRetries(journey.getMaxRetries());
        
        Journey updated = journeyRepository.save(existing);
        log.info("Journey updated: id={}", id);
        
        return updated;
    }

    @Transactional
    public void publish(UUID id) {
        Journey journey = findById(id);
        journey.setStatus(Journey.JourneyStatus.PUBLISHED);
        journeyRepository.save(journey);
        log.info("Journey published: id={}", id);
    }

    @Transactional
    public void deprecate(UUID id) {
        Journey journey = findById(id);
        journey.setStatus(Journey.JourneyStatus.DEPRECATED);
        journey.setActive(false);
        journeyRepository.save(journey);
        log.info("Journey deprecated: id={}", id);
    }

    @Transactional
    public void delete(UUID id) {
        Journey journey = findById(id);
        journey.setActive(false);
        journey.setStatus(Journey.JourneyStatus.ARCHIVED);
        journeyRepository.save(journey);
        log.info("Journey archived: id={}", id);
    }
}
