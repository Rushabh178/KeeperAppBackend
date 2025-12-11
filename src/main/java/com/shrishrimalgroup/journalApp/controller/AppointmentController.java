package com.shrishrimalgroup.journalApp.controller;

import com.shrishrimalgroup.journalApp.dto.AppointmentDTO;
import com.shrishrimalgroup.journalApp.entity.Appointment;
import com.shrishrimalgroup.journalApp.entity.User;
import com.shrishrimalgroup.journalApp.service.AppointmentService;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    // ✅ 1. Get Available Slots for a Doctor
    @PostMapping("/available")
    public ResponseEntity<?> getAvailableSlots(@RequestBody AppointmentDTO appointmentDTO) {
        ObjectId doctorId = appointmentDTO.getDoctorId();
        String date = appointmentDTO.getDate();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        LocalDate localDate = LocalDate.parse(date, formatter);

        return ResponseEntity.ok(appointmentService.getAvailableSlots(doctorId, localDate));
    }

    @PostMapping("/book")
    public ResponseEntity<?> bookAppointment(@RequestBody AppointmentDTO appointmentDTO) {
        return ResponseEntity.ok(appointmentService.bookAppointment(appointmentDTO));
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<?> getDoctorSchedule(@PathVariable ObjectId doctorId) {
        List<Appointment> schedule = appointmentService.getDoctorSchedule(doctorId);
        return ResponseEntity.ok(schedule);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserAppointments(@PathVariable ObjectId userId) {
        List<Appointment> appointments = appointmentService.getUserAppointments(userId);
        return ResponseEntity.ok(appointments);
    }

    @PutMapping("/{appointmentId}/cancel")
    public ResponseEntity<?> cancelAppointment(@PathVariable ObjectId appointmentId) {
        Appointment cancelled = appointmentService.cancelAppointment(appointmentId);
        return ResponseEntity.ok(cancelled);
    }
}
