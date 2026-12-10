package com.example.workshop.dto;

import jakarta.validation.constraints.NotNull;

public record AttendanceRequest(
    @NotNull Boolean attended
) {}
