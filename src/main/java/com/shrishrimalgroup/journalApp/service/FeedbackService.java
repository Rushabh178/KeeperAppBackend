package com.shrishrimalgroup.journalApp.service;

import com.shrishrimalgroup.journalApp.entity.UserContact;
import com.shrishrimalgroup.journalApp.repository.FeedbackRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class FeedbackService {
    @Autowired
    private FeedbackRepository feedbackRepository;

    @Transactional
    public void saveNewEntry(UserContact user){
        try {
            feedbackRepository.save(user);
        }catch (Exception e){
            log.error("An error occurred while saving a feedback for {}", user.getUsername(), e);
        }
    }
}
