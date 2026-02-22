package com.shrishrimalgroup.journalApp.api.response;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.shrishrimalgroup.journalApp.entity.DayAnalysis;
import com.shrishrimalgroup.journalApp.enums.Day;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Data
public class JournalAnalysisResponse {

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
}