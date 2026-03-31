package com.enjoy.api.domain.trip.dto;

import java.time.LocalDate;
import java.util.List;

public record TripUpdateRequest(
        String title,
        String description,
        String country,
        String city,
        Double latitude,
        Double longitude,
        LocalDate startDate,
        LocalDate endDate,
        Boolean isPublic,
        List<String> tags
) {}
