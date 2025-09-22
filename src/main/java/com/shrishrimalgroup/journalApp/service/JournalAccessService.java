package com.shrishrimalgroup.journalApp.service;

import com.shrishrimalgroup.journalApp.entity.Doctor;
import com.shrishrimalgroup.journalApp.entity.JournalAccessRequest;
import com.shrishrimalgroup.journalApp.entity.JournalEntry;
import com.shrishrimalgroup.journalApp.entity.User;
import com.shrishrimalgroup.journalApp.repository.AppointmentRepository;
import com.shrishrimalgroup.journalApp.repository.DoctorRepository;
import com.shrishrimalgroup.journalApp.repository.JournalAccessRepository;
import com.shrishrimalgroup.journalApp.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j

public class JournalAccessService {

    @Autowired
    private JournalAccessRepository journalAccessRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private UserRepository userRepository;

    // Doctor makes request (only if appointment exists)
    public JournalAccessRequest addNewRequest(ObjectId userId, ObjectId doctorId) {
        var appointment = appointmentRepository.findByUser_IdAndDoctor_Id(userId, doctorId);
        if (appointment.isEmpty()) {
            throw new IllegalStateException("Doctor can only request access for users with an appointment");
        }

        JournalAccessRequest existing = journalAccessRepository.findByUser_IdAndDoctor_Id(userId, doctorId);
        if (existing != null) return existing;

        Doctor doctor = doctorRepository.findById(doctorId).orElseThrow();
        User user = userRepository.findById(userId).orElseThrow();

        JournalAccessRequest request = JournalAccessRequest.builder()
                .doctor(doctor)
                .user(user)
                .status("PENDING")
                .requestedAt(LocalDateTime.now())
                .build();

        return journalAccessRepository.save(request);
    }

    // User approves (with expiry and optional journal selection)
    public JournalAccessRequest approveRequest(ObjectId requestId, Long hours, List<ObjectId> entryIds) {
        JournalAccessRequest request = journalAccessRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found"));

        request.setStatus("APPROVED");
        request.setRespondedAt(LocalDateTime.now());
        if (hours != null) {
            request.setExpiryAt(LocalDateTime.now().plusHours(hours));
        }

        if (entryIds != null && !entryIds.isEmpty()) {
            List<JournalEntry> entries = userRepository.findById(request.getUser().getId())
                    .map(User::getJournalEntryList)
                    .orElse(new ArrayList<>())
                    .stream()
                    .filter(entry -> entryIds.contains(entry.getId()))
                    .collect(Collectors.toList());
            request.setSharedEntries(entries);
        }

        return journalAccessRepository.save(request);
    }

    // User rejects
    public JournalAccessRequest rejectRequest(ObjectId requestId) {
        JournalAccessRequest request = journalAccessRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found"));
        request.setStatus("REJECTED");
        request.setRespondedAt(LocalDateTime.now());
        return journalAccessRepository.save(request);
    }

    // User revokes (anytime)
    public JournalAccessRequest revokeAccess(ObjectId requestId) {
        JournalAccessRequest request = journalAccessRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found"));
        request.setStatus("REVOKED");
        request.setRevoked(true);
        request.setRespondedAt(LocalDateTime.now());
        return journalAccessRepository.save(request);
    }

    // Auto-expiry check
    public void expireOldRequests() {
        List<JournalAccessRequest> activeRequests = journalAccessRepository.findByStatus("APPROVED");
        LocalDateTime now = LocalDateTime.now();

        activeRequests.forEach(req -> {
            if (req.getExpiryAt() != null && req.getExpiryAt().isBefore(now)) {
                req.setStatus("EXPIRED");
                journalAccessRepository.save(req);
            }
        });
    }

    // Fetch all for a user
    public List<JournalAccessRequest> getAllRequestForUser(ObjectId userId) {
        return journalAccessRepository.findAllByUser_Id(userId);
    }

    // Fetch all for a doctor
    public List<JournalAccessRequest> getAllRequestForDoctor(ObjectId doctorId) {
        return journalAccessRepository.findAllByDoctor_Id(doctorId);
    }
}
