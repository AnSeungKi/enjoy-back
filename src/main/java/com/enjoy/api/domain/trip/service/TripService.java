package com.enjoy.api.domain.trip.service;

import com.enjoy.api.domain.trip.dto.*;
import com.enjoy.api.domain.trip.entity.Trip;
import com.enjoy.api.domain.trip.entity.TripLike;
import com.enjoy.api.domain.trip.repository.TripLikeRepository;
import com.enjoy.api.domain.trip.repository.TripRepository;
import com.enjoy.api.domain.user.entity.User;
import com.enjoy.api.domain.user.repository.UserRepository;
import com.enjoy.api.global.common.PageResponse;
import com.enjoy.api.global.exception.BusinessException;
import com.enjoy.api.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TripService {

    private final TripRepository tripRepository;
    private final TripLikeRepository tripLikeRepository;
    private final UserRepository userRepository;

    @Transactional
    public TripResponse create(TripCreateRequest request, String userId) {
        User author = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        Trip trip = Trip.builder()
                .title(request.title())
                .description(request.description())
                .country(request.country())
                .city(request.city())
                .latitude(request.latitude())
                .longitude(request.longitude())
                .startDate(request.startDate())
                .endDate(request.endDate())
                .isPublic(request.isPublic() != null ? request.isPublic() : true)
                .author(author)
                .tags(request.tags())
                .build();

        return TripResponse.from(tripRepository.save(trip));
    }

    public PageResponse<TripResponse> findAll(TripSearchCondition condition, Pageable pageable) {
        var page = tripRepository.search(condition.search(), condition.country(), pageable);
        return PageResponse.from(page.map(TripResponse::from));
    }

    public PageResponse<TripResponse> findMyTrips(String userId, Pageable pageable) {
        var page = tripRepository.findByAuthorId(userId, pageable);
        return PageResponse.from(page.map(TripResponse::from));
    }

    @Transactional
    public TripResponse findOne(String id) {
        Trip trip = tripRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRIP_NOT_FOUND));
        trip.increaseViews();
        return TripResponse.from(trip);
    }

    @Transactional
    public TripResponse update(String id, TripUpdateRequest request, String userId) {
        Trip trip = tripRepository.findByIdWithAuthor(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRIP_NOT_FOUND));

        if (!trip.isAuthor(userId)) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }

        trip.update(request.title(), request.description(), request.country(), request.city(),
                request.latitude(), request.longitude(),
                request.startDate(), request.endDate(), request.isPublic(), request.tags());
        return TripResponse.from(trip);
    }

    @Transactional
    public void delete(String id, String userId) {
        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRIP_NOT_FOUND));

        if (!trip.isAuthor(userId)) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }

        tripRepository.delete(trip);
    }

    @Transactional
    public void toggleLike(String tripId, String userId) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRIP_NOT_FOUND));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        tripLikeRepository.findByUserIdAndTripId(userId, tripId).ifPresentOrElse(
                like -> {
                    tripLikeRepository.delete(like);
                    trip.decreaseLikes();
                },
                () -> {
                    tripLikeRepository.save(new TripLike(user, trip));
                    trip.increaseLikes();
                }
        );
    }
}
