package com.shrishrimalgroup.journalApp.repository;
import com.shrishrimalgroup.journalApp.entity.Doctor;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DoctorRepository extends MongoRepository<Doctor, ObjectId>, DoctorRepositoryCustom{
    Doctor findByDoctorName(String doctorName);
    Doctor findByEmail(String email);
    void deleteByDoctorName(String doctorName);
}
