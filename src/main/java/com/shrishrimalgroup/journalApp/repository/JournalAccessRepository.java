package com.shrishrimalgroup.journalApp.repository;

import com.shrishrimalgroup.journalApp.entity.Doctor;
import com.shrishrimalgroup.journalApp.entity.JournalAccessRequest;
import org.apache.commons.lang3.ClassUtils;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface JournalAccessRepository extends MongoRepository<JournalAccessRequest, ObjectId> {
    JournalAccessRequest findByUser_IdAndDoctor_Id(ObjectId userId, ObjectId doctorId);
    List<JournalAccessRequest> findAllByUser_Id(ObjectId userId);
    List<JournalAccessRequest> findAllByDoctor_Id(ObjectId doctorId);
    List<JournalAccessRequest> findByStatus(String status);
}
