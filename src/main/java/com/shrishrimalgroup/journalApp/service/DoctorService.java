package com.shrishrimalgroup.journalApp.service;

import com.shrishrimalgroup.journalApp.entity.Doctor;
import com.shrishrimalgroup.journalApp.entity.User;
import com.shrishrimalgroup.journalApp.repository.DoctorRepository;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.print.Doc;
import java.util.Arrays;
import java.util.List;

@Service
@Slf4j
public class DoctorService {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<Doctor> getAll(){
        return doctorRepository.findAll();
    }

    public void saveDoctor(Doctor doctor){
        doctorRepository.save(doctor);
    }

    @Transactional
    public boolean saveNewEntry(Doctor doctor) {
        try {
            doctor.setPassword(passwordEncoder.encode(doctor.getPassword()));
            doctor.setRoles(Arrays.asList("DOCTOR"));
            doctorRepository.save(doctor);
            return true;
        }catch (Exception e){
            log.error("An error occurred while saving new journal entry for {}", doctor.getDoctorName(), e);
            return false;
        }
    }

    public Doctor findByDoctorName(String doctorName){
        return doctorRepository.findByDoctorName(doctorName);
    }


}
