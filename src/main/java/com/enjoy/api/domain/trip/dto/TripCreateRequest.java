package com.enjoy.api.domain.trip.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

public record TripCreateRequest(
        @NotBlank(message = "제목은 필수입니다")
        @Size(min = 2, max = 100) String title,

        @NotBlank(message = "설명은 필수입니다")
        @Size(max = 2000) String description,

        @NotBlank String country,
        @NotBlank String city,
        Double latitude,
        Double longitude,

        @NotNull(message = "출발일은 필수입니다") LocalDate startDate,
        @NotNull(message = "도착일은 필수입니다") LocalDate endDate,

        List<String> tags,
        Boolean isPublic
) {}
