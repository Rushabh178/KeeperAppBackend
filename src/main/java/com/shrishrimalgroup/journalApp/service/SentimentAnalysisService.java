package com.shrishrimalgroup.journalApp.service;

import com.shrishrimalgroup.journalApp.api.response.WeatherResponse;
import com.shrishrimalgroup.journalApp.cache.AppCache;
import com.shrishrimalgroup.journalApp.constans.Placeholder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class SentimentAnalysisService {
    @Autowired
    private RestTemplate restTemplate;

    @Value("${sentiment.api.url}")
    private String sentimentApiUrl;

    @Value("${sentiment.api.token}")
    private String sentimentApiToken;

    public String getSentiment(String paragraph){
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(sentimentApiToken);

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("paragraph", paragraph);

        HttpEntity<Map<String, String>> entity = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(sentimentApiUrl, entity, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                String sentiment = (String) response.getBody().get("sentiment");
                Double score = (Double) response.getBody().get("score");
                return "Sentiment: " + sentiment + ", Score: " + score;
            } else {
                return "Error: Unable to get sentiment";
            }
        } catch (Exception e) {
            return "Error during sentiment analysis: " + e.getMessage();
        }
    }
}
