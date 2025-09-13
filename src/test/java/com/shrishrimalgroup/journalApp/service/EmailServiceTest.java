package com.shrishrimalgroup.journalApp.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class EmailServiceTest {

    @Autowired
    private EmailService emailService;

    @Test
    void sendSimpleMessageTest(){
        emailService.sendSimpleMessage("suyashnpande@gmail.com","Testing Email Service","Testing Email Service");
    }

}
