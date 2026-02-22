package com.shrishrimalgroup.journalApp.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class AiAnalysisResponse {
    private String status;
    private Analysis analysis;

    @Data
    public static class Analysis {
        private int overall_score;
        private Map<String, Integer> daily_scores;
        private List<String> emotions;
        private String summary;
        private List<String> suggestions;
    }
}
