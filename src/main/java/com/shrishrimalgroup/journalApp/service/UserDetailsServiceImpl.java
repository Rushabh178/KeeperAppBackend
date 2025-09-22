package com.shrishrimalgroup.journalApp.service;

import com.shrishrimalgroup.journalApp.entity.Doctor;
import com.shrishrimalgroup.journalApp.entity.User;
import com.shrishrimalgroup.journalApp.repository.DoctorRepository;
import com.shrishrimalgroup.journalApp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import javax.print.Doc;

@Component
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Override
    public UserDetails loadUserByUsername(String input) throws UsernameNotFoundException {
        User user = userRepository.findByUsernameOrEmail(input);
        if (user != null) {
            return org.springframework.security.core.userdetails.User.builder()
                    .username(user.getUserName())
                    .password(user.getPassword())
                    .roles(user.getRoles().toArray(new String[0]))
                    .build();
        }

        Doctor doctor = doctorRepository.findByDoctorNameOrEmail(input);
        if (doctor != null) {
            return org.springframework.security.core.userdetails.User.builder()
                    .username(doctor.getDoctorName())
                    .password(doctor.getPassword())
                    .roles(doctor.getRoles().toArray(new String[0]))
                    .build();
        }

        throw new UsernameNotFoundException("User/Doctor not found: " + input);
    }


}
