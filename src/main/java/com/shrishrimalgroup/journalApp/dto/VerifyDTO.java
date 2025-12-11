package com.shrishrimalgroup.journalApp.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VerifyDTO {
    private String email;
    private String otp;
}
