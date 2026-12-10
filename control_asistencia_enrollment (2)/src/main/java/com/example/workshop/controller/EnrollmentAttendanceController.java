package com.example.workshop.controller;

import com.example.workshop.dto.AttendanceRequest;
import com.example.workshop.dto.EnrollmentResponse;
import com.example.workshop.service.EnrollmentAttendanceService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/workshops")
public class EnrollmentAttendanceController {

    private final EnrollmentAttendanceService enrollmentAttendanceService;

    public EnrollmentAttendanceController(
            EnrollmentAttendanceService enrollmentAttendanceService) {
        this.enrollmentAttendanceService = enrollmentAttendanceService;
    }

    @PatchMapping("/{workshopId}/enrollments/{userId}/attendance")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EnrollmentResponse> updateAttendance(
            @PathVariable Long workshopId,
            @PathVariable Long userId,
            @Valid @RequestBody AttendanceRequest request) {

        return ResponseEntity.ok(
                enrollmentAttendanceService.updateAttendance(
                        workshopId, userId, request
                )
        );
    }
}
