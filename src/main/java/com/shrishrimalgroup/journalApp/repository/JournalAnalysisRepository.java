package com.shrishrimalgroup.journalApp.repository;

import com.shrishrimalgroup.journalApp.entity.JournalAnalysis;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface JournalAnalysisRepository
        extends MongoRepository<JournalAnalysis, String> {

    List<JournalAnalysis> findTop5ByUserIdOrderByCreatedAtDesc(ObjectId userId);
    List<JournalAnalysis> findTop6ByUserIdOrderByCreatedAtDesc(ObjectId userId);
    List<JournalAnalysis> findByUserIdOrderByCreatedAtDesc(ObjectId userId);
    Optional<JournalAnalysis> findFirstByUserIdOrderByCreatedAtDesc(ObjectId userId);
    boolean existsByUserIdAndCreatedAtBetween(
            ObjectId userId,
            LocalDateTime start,
            LocalDateTime end
    );
}
