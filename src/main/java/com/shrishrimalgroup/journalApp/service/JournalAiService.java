package com.shrishrimalgroup.journalApp.service;
import java.util.stream.Collectors;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shrishrimalgroup.journalApp.api.response.JournalAnalysisResponse;
import com.shrishrimalgroup.journalApp.dto.AnalysisDropdownDto;
import com.shrishrimalgroup.journalApp.entity.JournalAnalysis;
import com.shrishrimalgroup.journalApp.entity.JournalEntry;
import com.shrishrimalgroup.journalApp.enums.Day;
import com.shrishrimalgroup.journalApp.repository.JournalAnalysisRepository;
import com.shrishrimalgroup.journalApp.repository.JournalEntryRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.*;
import java.util.*;

@Service
public class JournalAiService {

    @Autowired
    private JournalEntryRepository entryRepository;

    @Autowired
    private JournalAnalysisRepository analysisRepository;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${ai.service.url}")
    private String aiUrl;

    @Value("${ai.service.token}")
    private String aiToken;

    public JournalAnalysis generateLastWeek(ObjectId userId) {

        LocalDate today = LocalDate.now();
        LocalDate lastMonday = today.with(DayOfWeek.MONDAY);
        LocalDate lastSunday = lastMonday.plusDays(6);

        LocalDateTime start = lastMonday.atStartOfDay();
        LocalDateTime end = lastSunday.atTime(23, 59, 59);

        List<JournalEntry> entries =
                entryRepository.findByUserIdAndDateBetween(userId, start, end);

        if (entries.isEmpty()) {
            return null;
        }

        Map<Day, String> journal = new EnumMap<>(Day.class);

        for (JournalEntry e : entries) {
            Day day = Day.valueOf(e.getDate().getDayOfWeek().name());

            journal.merge(
                    day,
                    e.getTitle() + ". " + e.getContent(),
                    (a, b) -> a + "\n" + b
            );
        }

        // ✅ SEND LOWERCASE KEYS TO FASTAPI
        Map<String, Object> payload = new HashMap<>();
        for (Day d : Day.values()) {
            payload.put(d.name().toLowerCase(), journal.getOrDefault(d, ""));
        }

        analysisRepository.findFirstByUserIdOrderByCreatedAtDesc(userId)
                .ifPresent(prev -> payload.put("previous_analysis", prev));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(aiToken);

        HttpEntity<Map<String, Object>> request =
                new HttpEntity<>(payload, headers);

        ResponseEntity<Map> response =
                restTemplate.postForEntity(aiUrl + "/analyze-journal", request, Map.class);

        Map body = response.getBody();

        if (!"success".equals(body.get("status"))) {
            throw new RuntimeException("AI failed: " + body);
        }

        JournalAnalysisResponse dto =
                mapper.convertValue(body.get("analysis"), JournalAnalysisResponse.class);

        JournalAnalysis entity = toEntity(dto, userId);

        return analysisRepository.save(entity);
    }

    private JournalAnalysis toEntity(JournalAnalysisResponse dto, ObjectId userId) {
        JournalAnalysis e = new JournalAnalysis();

        e.setUserId(userId);
        e.setOverAllScore(dto.getOverAllScore());
        e.setDaily(dto.getDaily());  // ✅ no enum conversion
        e.setDominantEmotion(dto.getDominantEmotion());
        e.setEmotionalTriggers(dto.getEmotionalTriggers());
        e.setEmotionalRegulators(dto.getEmotionalRegulators());
        e.setPatternsObserved(dto.getPatternsObserved());
        e.setPersonalReflection(dto.getPersonalReflection());
        e.setNextWeekExperiments(dto.getNextWeekExperiments());
        e.setCreatedAt(LocalDateTime.now());

        return e;
    }

    public List<JournalAnalysis> getAllAnalysis(ObjectId userId) {
        return analysisRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public JournalAnalysis getLatestAnalysis(ObjectId userId) {
        return analysisRepository
                .findFirstByUserIdOrderByCreatedAtDesc(userId)
                .orElse(null);
    }

    public List<JournalAnalysis> getRecentAnalysis(ObjectId userId) {
        return analysisRepository
                .findTop5ByUserIdOrderByCreatedAtDesc(userId);
    }

    public boolean existsForLastWeek(ObjectId userId) {
        LocalDate today = LocalDate.now();
        LocalDate lastMonday = today.with(DayOfWeek.MONDAY).minusWeeks(1);
        LocalDate lastSunday = lastMonday.plusDays(6);

        LocalDateTime start = lastMonday.atStartOfDay();
        LocalDateTime end = lastSunday.atTime(23, 59, 59);

        return analysisRepository
                .existsByUserIdAndCreatedAtBetween(userId, start, end);
    }

    public List<AnalysisDropdownDto> getAnalysisDropdown(ObjectId userId) {

        List<JournalAnalysis> analyses =
                analysisRepository.findByUserIdOrderByCreatedAtDesc(userId);

        return analyses.stream()
                .map(a -> new AnalysisDropdownDto(
                        a.getId(),
                        a.getCreatedAt(),
                        a.getOverAllScore(),
                        a.getDominantEmotion()
                ))
                .collect(Collectors.toList());
    }

}
