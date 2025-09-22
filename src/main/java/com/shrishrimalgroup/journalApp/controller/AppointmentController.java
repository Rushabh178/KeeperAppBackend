package com.shrishrimalgroup.journalApp.controller;

import com.shrishrimalgroup.journalApp.dto.AppointmentDTO;
import com.shrishrimalgroup.journalApp.service.AppointmentService;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @GetMapping("/available")
    public ResponseEntity<?> getAvailableSlots(
            @RequestBody AppointmentDTO appointmentDTO
            ) {
        ObjectId doctorId = appointmentDTO.getDoctorId();
        String date = appointmentDTO.getDate();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        LocalDate localDate = LocalDate.parse(date, formatter);
        return ResponseEntity.ok(appointmentService.getAvailableSlots(doctorId, localDate));
    }
}
