    package com.shrishrimalgroup.journalApp.controller;

    import com.shrishrimalgroup.journalApp.dto.AnalysisDropdownDto;
    import com.shrishrimalgroup.journalApp.entity.JournalAnalysis;
    import com.shrishrimalgroup.journalApp.entity.User;
    import com.shrishrimalgroup.journalApp.repository.JournalAnalysisRepository;
    import com.shrishrimalgroup.journalApp.service.JournalAiService;
    import com.shrishrimalgroup.journalApp.service.UserService;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.http.ResponseEntity;
    import org.springframework.security.core.Authentication;
    import org.springframework.security.core.context.SecurityContextHolder;
    import org.springframework.web.bind.annotation.*;

    import java.util.List;
    import java.util.Map;

    @RestController
    @RequestMapping("/analysis")
    public class JournalAnalysisController {

        @Autowired
        private JournalAiService journalAiService;

        @Autowired
        private JournalAnalysisRepository analysisRepository;

        @Autowired
        private UserService userService;

        @GetMapping("/last-week")
        public JournalAnalysis getlastWeek() {
            User user = getLoggedInUser();
            List<JournalAnalysis> allAnalysis =  journalAiService.getAllAnalysis(user.getId());
            return allAnalysis.get(0);
        }

        @GetMapping("/all")
        public List<JournalAnalysis> getAll() {
            User user = getLoggedInUser();
            return journalAiService.getAllAnalysis(user.getId());
        }

        @GetMapping("/dropdown")
        public List<AnalysisDropdownDto> getDropdownData() {

            User user = getLoggedInUser();

            return journalAiService.getAnalysisDropdown(user.getId());
        }


        @GetMapping("/latest")
        public JournalAnalysis getLatest() {
            User user = getLoggedInUser();
            return journalAiService.getLatestAnalysis(user.getId());
        }
        @GetMapping("/history")
        public List<JournalAnalysis> getHistory() {
            User user = getLoggedInUser();
            return journalAiService.getRecentAnalysis(user.getId());
        }
        @PostMapping("/generate")
        public ResponseEntity<?> generate() {
            User user = getLoggedInUser();
            JournalAnalysis result = journalAiService.generateLastWeek(user.getId());

            if (result == null) {
                return ResponseEntity.ok(Map.of(
                        "analysisGenerated", false,
                        "message", "No journal entries found for last week"
                ));
            }

            return ResponseEntity.ok(result);
        }
        @GetMapping("/{id}")
        public JournalAnalysis getById(@PathVariable String id) {
            return analysisRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Analysis not found"));
        }

        @GetMapping("/status")
        public Map<String, Object> getStatus() {
            User user = getLoggedInUser();
            boolean exists = journalAiService.existsForLastWeek(user.getId());

            return Map.of(
                    "analysisExists", exists
            );
        }

        private User getLoggedInUser() {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userName = authentication.getName();
            return userService.findByUserName(userName);
        }
    }
