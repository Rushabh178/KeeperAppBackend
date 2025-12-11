package com.shrishrimalgroup.journalApp.entity;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;


import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DBRef;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "refresh_tokens")
public class RefreshToken {

    @Id
    private String id;

    @DBRef
    private User user;

    private String token;

    private Instant expiryDate;



}

