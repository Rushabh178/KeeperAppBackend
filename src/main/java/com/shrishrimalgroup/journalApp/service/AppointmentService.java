package com.shrishrimalgroup.journalApp.service;

import com.shrishrimalgroup.journalApp.dto.AppointmentDTO;
import com.shrishrimalgroup.journalApp.entity.Appointment;
import com.shrishrimalgroup.journalApp.entity.Doctor;
import com.shrishrimalgroup.journalApp.entity.User;
import com.shrishrimalgroup.journalApp.enums.AppointmentStatus;
import com.shrishrimalgroup.journalApp.repository.AppointmentRepository;
import com.shrishrimalgroup.journalApp.repository.DoctorRepository;
import com.shrishrimalgroup.journalApp.repository.UserRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private UserRepository userRepository;

    public List<Map<String, Object>> getAvailableSlots(ObjectId doctorId, LocalDate date) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));

        DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("HH:mm:ss");

        LocalTime start = LocalTime.parse(doctor.getAvailableFrom(), timeFormat);
        LocalTime end = LocalTime.parse(doctor.getAvailableTo(), timeFormat);

        List<LocalDateTime> slots = new ArrayList<>();
        LocalDateTime current = LocalDateTime.of(date, start);

        while (current.toLocalTime().isBefore(end)) {
            slots.add(current);
            current = current.plusMinutes(30);
        }


        List<Appointment> booked = appointmentRepository.findByDoctor_IdAndAppointmentDateBetween(
                doctorId,
                LocalDateTime.of(date, start),
                LocalDateTime.of(date, end)
        );

        Set<LocalDateTime> bookedTimes = booked.stream()
                .map(Appointment::getAppointmentDate)
                .collect(Collectors.toSet());

        return slots.stream().map(slot -> {
            Map<String, Object> map = new HashMap<>();
            map.put("time", slot.toLocalTime().toString());
            map.put("isBooked", bookedTimes.contains(slot));
            return map;
        }).collect(Collectors.toList());
    }

    public Appointment bookAppointment(AppointmentDTO dto) {
        Doctor doctor = doctorRepository.findById(dto.getDoctorId())
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        if (userName == null) {
            throw new IllegalArgumentException("User not found");
        }
        User user = userRepository.findByUserName(userName);
        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm");

        LocalDate date = LocalDate.parse(dto.getDate(), dateFmt);
        LocalTime start = LocalTime.parse(dto.getStartTime(), timeFmt);
        LocalTime end = LocalTime.parse(dto.getEndTime(), timeFmt);

        LocalDateTime startDateTime = LocalDateTime.of(date, start);
        LocalDateTime endDateTime = LocalDateTime.of(date, end);

        DateTimeFormatter docTimeFmt = DateTimeFormatter.ofPattern("HH:mm:ss");
        LocalTime availableFrom = LocalTime.parse(doctor.getAvailableFrom(), docTimeFmt);
        LocalTime availableTo = LocalTime.parse(doctor.getAvailableTo(), docTimeFmt);

        if (start.isBefore(availableFrom) || end.isAfter(availableTo) || !start.isBefore(end)) {
            throw new IllegalArgumentException("Selected time is outside the doctor's available hours or invalid range.");
        }

        List<Appointment> existing = appointmentRepository.findByDoctor_Id(doctor.getId());
        boolean conflict = existing.stream().anyMatch(a ->
                a.getStatus() == AppointmentStatus.CONFIRMED &&
                        startDateTime.isBefore(a.getEndDateTime()) &&
                        endDateTime.isAfter(a.getStartDateTime())
        );

        if (conflict) {
            throw new IllegalStateException("Slot already booked. Please select another time.");
        }

        Appointment appointment = Appointment.builder()
                .doctor(doctor)
                .user(user)
                .appointmentDate(startDateTime.toLocalDate().atStartOfDay())
                .startDateTime(startDateTime)
                .endDateTime(endDateTime)
                .status(AppointmentStatus.CONFIRMED)
                .build();

        return appointmentRepository.save(appointment);
    }


    public List<Appointment> getDoctorSchedule(ObjectId doctorId) {
        return appointmentRepository.findByDoctor_Id(doctorId);
    }

    public List<Appointment> getUserAppointments(ObjectId userId) {
        return appointmentRepository.findByUser_Id(userId);
    }

    public Appointment cancelAppointment(ObjectId appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));
        appointment.setStatus(AppointmentStatus.CANCELLED);
        return appointmentRepository.save(appointment);
    }
}
