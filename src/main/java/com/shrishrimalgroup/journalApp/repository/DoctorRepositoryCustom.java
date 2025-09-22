package com.shrishrimalgroup.journalApp.repository;

import com.shrishrimalgroup.journalApp.entity.Doctor;

public interface DoctorRepositoryCustom {
    Doctor findByDoctorNameOrEmail(String input);
}
