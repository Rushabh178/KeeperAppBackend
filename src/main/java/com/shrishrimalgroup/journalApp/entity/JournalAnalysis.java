package com.shrishrimalgroup.journalApp.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Document(collection = "journal_analysis")
public class JournalAnalysis {

    @Id
    private ObjectId id;

    private ObjectId userId;

    @JsonProperty("overall_score")
    private int overAllScore;

    @JsonProperty("daily_scores")
    private Map<String, Integer> daily;

    @JsonProperty("dominant_emotions")
    private List<String> dominantEmotion;

    @JsonProperty("emotional_triggers")
    private List<String> emotionalTriggers;

    @JsonProperty("emotional_regulators")
    private List<String> emotionalRegulators;

    @JsonProperty("patterns_observed")
    private List<String> patternsObserved;

    @JsonProperty("personal_reflection")
    private String personalReflection;

    @JsonProperty("next_week_experiments")
    private List<String> nextWeekExperiments;

    private LocalDateTime createdAt;
}