package com.shrishrimalgroup.journalApp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.bson.types.ObjectId;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
public class AnalysisDropdownDto {

    private ObjectId id;
    private LocalDateTime createdAt;
    private Integer overallScore;
    private List<String> dominantEmotion;
}

