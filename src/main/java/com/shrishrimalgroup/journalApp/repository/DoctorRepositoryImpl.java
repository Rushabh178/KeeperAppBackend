package com.shrishrimalgroup.journalApp.repository;

import com.shrishrimalgroup.journalApp.entity.Doctor;
import com.shrishrimalgroup.journalApp.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class DoctorRepositoryImpl implements DoctorRepositoryCustom{
    @Autowired
    private MongoTemplate mongoTemplate;

    @Override
    public Doctor findByDoctorNameOrEmail(String input) {
        Query query = new Query();
        query.addCriteria(new Criteria().orOperator(
                Criteria.where("doctorName").is(input),
                Criteria.where("email").is(input)
        ));
        return mongoTemplate.findOne(query, Doctor.class);
    }

}
