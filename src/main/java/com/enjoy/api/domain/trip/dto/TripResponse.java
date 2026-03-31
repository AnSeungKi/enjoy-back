package com.enjoy.api.domain.trip.dto;

import com.enjoy.api.domain.trip.entity.Trip;
import java.time.LocalDate;
import java.util.List;

public record TripResponse(
        String id,
        String title,
        String description,
        String coverImage,
        String country,
        String city,
        Double latitude,
        Double longitude,
        LocalDate startDate,
        LocalDate endDate,
        List<String> tags,
        boolean isPublic,
        int likesCount,
        int viewsCount,
        AuthorInfo author,
        int dayCount
) {
    public record AuthorInfo(String id, String name, String avatar) {}

    public static TripResponse from(Trip trip) {
        return new TripResponse(
                trip.getId(), trip.getTitle(), trip.getDescription(), trip.getCoverImage(),
                trip.getCountry(), trip.getCity(), trip.getLatitude(), trip.getLongitude(),
                trip.getStartDate(), trip.getEndDate(), trip.getTags(),
                trip.isPublic(), trip.getLikesCount(), trip.getViewsCount(),
                new AuthorInfo(trip.getAuthor().getId(), trip.getAuthor().getName(), trip.getAuthor().getAvatar()),
                trip.getDays().size()
        );
    }
}
