package com.shrishrimalgroup.journalApp.entity;

import com.shrishrimalgroup.journalApp.enums.AppointmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "appointments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Appointment {
    @Id
    private ObjectId id;

    @DBRef
    private User user;

    @DBRef
    private Doctor doctor;

    private LocalDateTime appointmentDate;

    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;

    private AppointmentStatus status;
}
