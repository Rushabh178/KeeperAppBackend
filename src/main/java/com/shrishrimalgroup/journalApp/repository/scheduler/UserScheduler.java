package com.shrishrimalgroup.journalApp.repository.scheduler;

import com.shrishrimalgroup.journalApp.cache.AppCache;
import com.shrishrimalgroup.journalApp.entity.JournalEntry;
import com.shrishrimalgroup.journalApp.entity.User;
import com.shrishrimalgroup.journalApp.repository.UserRepositoryImpl;
import com.shrishrimalgroup.journalApp.service.EmailService;
import com.shrishrimalgroup.journalApp.service.SentimentAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class UserScheduler {

    @Autowired
    private EmailService emailService;

    @Autowired
    private UserRepositoryImpl userRepository;

    @Autowired
    private SentimentAnalysisService sentimentAnalysisService;

    @Autowired
    private AppCache appCache;

    //@Scheduled(cron = "0 * * ? * *")
    @Scheduled(cron = "0 0 9 * * SUN")
    public void fetchUserAndSendMail() {
        List<User> users = userRepository.getUserForSA();
        for (User user : users) {
            List<JournalEntry> journalEntries = user.getJournalEntryList();
            if (journalEntries == null || journalEntries.isEmpty()) continue;

            // Filter journal entries for the last 7 days and extract content
            List<String> recentContents = journalEntries.stream()
                    .filter(entry -> entry.getDate().isAfter(LocalDateTime.now().minus(7, ChronoUnit.DAYS)))
                    .map(JournalEntry::getContent)
                    .collect(Collectors.toList());

            if (recentContents.isEmpty()) continue;

            String combinedEntry = String.join("; ", recentContents);
            String sentiment = sentimentAnalysisService.getSentiment(combinedEntry);

            emailService.sendSimpleMessage(user.getEmail(), "Sentiment for Last 7 Days", sentiment);
        }
    }

    @Scheduled(cron = "0/10 0 0 ? * * ")
    public void clearAppCache(){
        appCache.init();
    }
}
