package com.shrishrimalgroup.journalApp.service;

import com.shrishrimalgroup.journalApp.entity.User;
import com.shrishrimalgroup.journalApp.repository.UserRepository;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ArgumentsSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
public class UserServiceTest {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserService userService;


    @Test
    @Disabled
    public void testFindByUserName() {
        userRepository.findByUserName("John");
        assertNotNull(userRepository.findByUserName("Rushabh"));

    }

    @ParameterizedTest
    @ArgumentsSource(UserArgumentsProvider.class)
    @Disabled
    public void testFindByUserNameAndPassword(User user) {
        assertTrue(userService.saveNewEntry(user));
    }
}
