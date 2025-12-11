package com.shrishrimalgroup.journalApp.repository;

import com.shrishrimalgroup.journalApp.entity.Appointment;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends MongoRepository<Appointment, ObjectId> {
    Optional<Appointment> findByUser_IdAndDoctor_Id(ObjectId userId, ObjectId doctorId);

    @Query("{ 'doctor._id': ?0 }")
    List<Appointment> findByDoctor_Id(ObjectId doctorId);

    @Query("{ 'user._id': ?0 }")
    List<Appointment> findByUser_Id(ObjectId userId);

    @Query("{ 'doctor._id': ?0, 'appointmentDate': { $gte: ?1, $lt: ?2 } }")
    List<Appointment> findByDoctor_IdAndAppointmentDateBetween(
            ObjectId doctorId, LocalDateTime start, LocalDateTime end
    );
}
