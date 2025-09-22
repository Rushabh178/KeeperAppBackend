package com.shrishrimalgroup.journalApp.controller;

import com.shrishrimalgroup.journalApp.entity.Doctor;
import com.shrishrimalgroup.journalApp.entity.JournalAccessRequest;
import com.shrishrimalgroup.journalApp.entity.User;
import com.shrishrimalgroup.journalApp.repository.DoctorRepository;
import com.shrishrimalgroup.journalApp.repository.UserRepository;
import com.shrishrimalgroup.journalApp.service.JournalAccessService;
import com.shrishrimalgroup.journalApp.service.UserService;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/journalAccess")
public class JournalAccessController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JournalAccessService journalAccessService;

    @Autowired
    private DoctorRepository doctorRepository;

    // User fetches all requests
    @GetMapping
    public ResponseEntity<?> getAllJournalAccessRequest() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userName = authentication.getName();
            User user = userRepository.findByUserName(userName);

            if (user == null) {
                return new ResponseEntity<>("User not found", HttpStatus.NOT_FOUND);
            }

            return new ResponseEntity<>(journalAccessService.getAllRequestForUser(user.getId()), HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Doctor requests access
    @PostMapping("/request/{userId}")
    public ResponseEntity<?> makeRequest(@PathVariable ObjectId userId) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String doctorName = authentication.getName();

            Doctor doctor = doctorRepository.findByDoctorName(doctorName);
            if (doctor == null) {
                return new ResponseEntity<>("Doctor not found", HttpStatus.NOT_FOUND);
            }

            return new ResponseEntity<>(journalAccessService.addNewRequest(userId, doctor.getId()), HttpStatus.CREATED);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // User approves request
    @PostMapping("/approve/{requestId}")
    public ResponseEntity<?> approveRequest(
            @PathVariable ObjectId requestId,
            @RequestParam(required = false) Long hours,
            @RequestBody(required = false) List<ObjectId> entryIds) {
        return ResponseEntity.ok(journalAccessService.approveRequest(requestId, hours, entryIds));
    }


    // User rejects request
    @PostMapping("/reject/{requestId}")
    public ResponseEntity<?> rejectRequest(@PathVariable ObjectId requestId) {
        return ResponseEntity.ok(journalAccessService.rejectRequest(requestId));
    }

    // User revokes request
    @PostMapping("/revoke/{requestId}")
    public ResponseEntity<?> revokeRequest(@PathVariable ObjectId requestId) {
        return ResponseEntity.ok(journalAccessService.revokeAccess(requestId));
    }
}
