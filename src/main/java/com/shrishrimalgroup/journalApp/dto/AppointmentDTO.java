package com.shrishrimalgroup.journalApp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppointmentDTO {
    private ObjectId doctorId;
    private ObjectId userId;
    private String date;
    private String startTime;
    private String endTime;
}
