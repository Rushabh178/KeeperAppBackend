package com.shrishrimalgroup.journalApp.repository;

import com.shrishrimalgroup.journalApp.entity.Appointment;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends MongoRepository<Appointment, ObjectId> {
    List<Appointment> findByDoctor_IdAndAppointmentDateBetween(
            ObjectId doctorId,
            LocalDateTime start,
            LocalDateTime end
    );
    Optional<Appointment> findByUser_IdAndDoctor_Id(ObjectId userId, ObjectId doctorId);
}
