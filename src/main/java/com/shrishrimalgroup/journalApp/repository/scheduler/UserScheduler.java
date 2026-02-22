package com.shrishrimalgroup.journalApp.repository.scheduler;

import com.shrishrimalgroup.journalApp.cache.AppCache;
import com.shrishrimalgroup.journalApp.entity.JournalAnalysis;
import com.shrishrimalgroup.journalApp.entity.User;
import com.shrishrimalgroup.journalApp.repository.JournalAnalysisRepository;
import com.shrishrimalgroup.journalApp.repository.UserRepositoryImpl;
import com.shrishrimalgroup.journalApp.service.EmailService;
import com.shrishrimalgroup.journalApp.service.JournalAiService;
import com.shrishrimalgroup.journalApp.service.UserService;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class UserScheduler {

    @Autowired
    private EmailService emailService;

    @Autowired
    private UserRepositoryImpl userRepository;

    @Autowired
    private JournalAnalysisRepository journalAnalysisRepository;

    @Autowired
    private AppCache appCache;

    @Autowired
    private JournalAiService journalAiService;
    @Autowired
    private UserService userService;


    // Sunday 11:00 PM
    @Scheduled(cron = "0 0 23 ? * SUN")
    public void generateWeeklyAnalysis() {
        for (ObjectId userId : userService.getAllUserIds()) {
            journalAiService.generateLastWeek(userId);
        }
    }

    @Scheduled(cron = "0 0 0 ? * SUN")
    public void sendWeeklyInsightEmail() {

        List<User> users = userRepository.getUserForSA();

        for (User user : users) {

            Optional<JournalAnalysis> latestOpt =
                    journalAnalysisRepository.findFirstByUserIdOrderByCreatedAtDesc(user.getId());

            if (latestOpt.isEmpty()) continue;

            JournalAnalysis analysis = latestOpt.get();

            if (analysis.getPatternsObserved() != null &&
                    analysis.getPatternsObserved().size() == 1 &&
                    "No journal entries for last week".equals(analysis.getPatternsObserved().get(0))) {

                String body = """
                    Hi %s 👋

                    You didn’t write any journal entries last week.
                    That’s completely okay — whenever you’re ready, your journal is here for you 🌿

                    Try writing even one small thought this week.

                    Warmly,
                    Your Journal Companion
                    """.formatted(user.getFirstName());

                emailService.sendSimpleMessage(
                        user.getEmail(),
                        "Your Weekly Journal Check-in",
                        body
                );

                continue;
            }

            // Normal analysis email
            String body = """
                Hi %s 👋

                Here is your Weekly Journal Insight:

                🧠 Personal Reflection:
                %s

                🔁 Patterns observed:
                %s

                ⚡ Emotional triggers:
                %s

                🌿 What helped you:
                %s

                🧪 Next week experiments:
                %s

                🌟 Overall Wellbeing Score: %d / 100

                Keep going, you're building self-awareness 🌱
                """.formatted(
                    user.getFirstName(),
                    safe(analysis.getPersonalReflection()),
                    join(analysis.getPatternsObserved()),
                    join(analysis.getEmotionalTriggers()),
                    join(analysis.getEmotionalRegulators()),
                    join(analysis.getNextWeekExperiments()),
                    analysis.getOverAllScore()
            );

            emailService.sendSimpleMessage(
                    user.getEmail(),
                    "Your Weekly Journal Insight",
                    body
            );
        }
    }

    @Scheduled(cron = "0 0 0 * * ?")
    public void clearAppCache() {
        appCache.init();
    }

    private String join(List<String> list) {
        return (list == null || list.isEmpty()) ? "—" : String.join("\n• ", list);
    }

    private String safe(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }
}
