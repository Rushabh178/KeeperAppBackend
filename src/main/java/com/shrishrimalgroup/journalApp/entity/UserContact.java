package com.shrishrimalgroup.journalApp.entity;


import lombok.*;
import org.bson.types.ObjectId;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;


@Document(collection = "userFeedback")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserContact {
    @Id
    private ObjectId id;
    @NotNull
    private String username;
    @NonNull
    private String email;

    private String message;
}
