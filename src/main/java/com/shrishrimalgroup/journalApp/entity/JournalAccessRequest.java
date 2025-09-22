package com.shrishrimalgroup.journalApp.entity;

import lombok.*;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "journal_access_requests")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JournalAccessRequest {

    @Id
    private ObjectId id;

    @DBRef
    private Doctor doctor;

    @DBRef
    private User user;

    //private ObjectId journalEntryId;

    private String status; // PENDING, APPROVED, REJECTED, REVOKED, EXPIRED

    private LocalDateTime requestedAt;
    private LocalDateTime respondedAt;

    private LocalDateTime expiryAt;
    private boolean revoked;

    @DBRef
    private List<JournalEntry> sharedEntries = new ArrayList<>();
}
