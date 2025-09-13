package com.shrishrimalgroup.journalApp.api.response;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Service;

@Getter
@Setter
public class SentimentResponse {
    @JsonProperty("sentiment")
    private String sentiment;
    @JsonProperty("score")
    private double score;
}
