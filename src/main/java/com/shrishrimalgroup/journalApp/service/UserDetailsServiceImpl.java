package com.shrishrimalgroup.journalApp.service;

import com.shrishrimalgroup.journalApp.entity.User;
import com.shrishrimalgroup.journalApp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@Component
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String input) throws UsernameNotFoundException {
        // Modified to allow login by username or email
        User user = userRepository.findByUsernameOrEmail(input);

        if (user != null) {
            return org.springframework.security.core.userdetails.User.builder()
                    .username(user.getUserName()) // you may keep this as .getEmail() if preferred
                    .password(user.getPassword())
                    .roles(user.getRoles().toArray(new String[0]))
                    .build();
        }

        throw new UsernameNotFoundException("User not found with username or email: " + input);
    }
}
