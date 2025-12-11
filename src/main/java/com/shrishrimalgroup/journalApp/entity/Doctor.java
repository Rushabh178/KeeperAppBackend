package com.shrishrimalgroup.journalApp.entity;

import lombok.*;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "doctor")
public class Doctor{

    @Id
    private ObjectId id;

    @NonNull
    private String doctorName;

    @NonNull
    private String firstName;

    @NonNull
    private String lastName;

    @NonNull
    private String RegNum;

    @NonNull
    private String AutheticationURL;

    @NonNull
    private String degree;
    @NonNull
    private String email;
    @NonNull
    private String mobile;

    private String password;

    private String Country;

    private String State;

    private String profilePhotoUrl;

    private String status;

    private String description;

    private Float rating;

    private List<String> roles;

    private String availableFrom;
    private String availableTo;

}
