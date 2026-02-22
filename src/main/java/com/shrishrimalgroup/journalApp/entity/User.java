package com.shrishrimalgroup.journalApp.entity;

import com.shrishrimalgroup.journalApp.enums.Gender;
import lombok.*;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    private ObjectId id;

    @Indexed(unique = true)
    @NonNull
    private String userName;
    @NonNull
    private String firstName;
    private String lastName;

    private String email;
    @NonNull
    private String mobile;
    private boolean sentimentAnalysis;
    @NonNull
    private String password;

    private Gender gender;

    private String Country;

    private String State;

    private String profilePhotoUrl;

    private String status;

    private String otp;

    @DBRef
    private List<JournalEntry> journalEntryList = new ArrayList<>();

    private List<String> roles;
}
