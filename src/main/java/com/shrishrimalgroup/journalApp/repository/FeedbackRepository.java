package com.shrishrimalgroup.journalApp.repository;

import com.shrishrimalgroup.journalApp.entity.UserContact;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FeedbackRepository extends MongoRepository<UserContact, ObjectId> {
}
