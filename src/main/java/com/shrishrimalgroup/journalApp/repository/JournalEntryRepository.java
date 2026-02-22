package com.shrishrimalgroup.journalApp.repository;

import com.shrishrimalgroup.journalApp.entity.JournalEntry;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface JournalEntryRepository extends MongoRepository<JournalEntry, ObjectId> {
    List<JournalEntry> findByUserIdAndDateBetween(
            ObjectId userId,
            LocalDateTime start,
            LocalDateTime end
    );
}
