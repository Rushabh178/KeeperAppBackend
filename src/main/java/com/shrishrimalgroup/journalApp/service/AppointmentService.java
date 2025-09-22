package com.shrishrimalgroup.journalApp.service;

import com.shrishrimalgroup.journalApp.entity.Appointment;
import com.shrishrimalgroup.journalApp.entity.Doctor;
import com.shrishrimalgroup.journalApp.repository.AppointmentRepository;
import com.shrishrimalgroup.journalApp.repository.DoctorRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    public List<LocalDateTime> getAvailableSlots(ObjectId doctorId, LocalDate date) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));

        LocalTime start = LocalTime.parse(doctor.getAvailableFrom());
        LocalTime end = LocalTime.parse(doctor.getAvailableTo());

        List<LocalDateTime> slots = new ArrayList<>();
        LocalDateTime current = LocalDateTime.of(date, start);

        while (current.toLocalTime().isBefore(end)) {
            slots.add(current);
            current = current.plusMinutes(30); // ⏱ Slot interval = 30 min
        }

        // Filter out already booked slots
        List<Appointment> booked = appointmentRepository.findByDoctor_IdAndAppointmentDateBetween(
                doctorId,
                LocalDateTime.of(date, start),
                LocalDateTime.of(date, end)
        );

        Set<LocalDateTime> bookedTimes = booked.stream()
                .map(Appointment::getAppointmentDate)
                .collect(Collectors.toSet());

        return slots.stream()
                .filter(slot -> !bookedTimes.contains(slot))
                .collect(Collectors.toList());
    }
}
