package com.enjoy.api.domain.trip.repository;

import com.enjoy.api.domain.trip.entity.TripLike;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TripLikeRepository extends JpaRepository<TripLike, String> {
    Optional<TripLike> findByUserIdAndTripId(String userId, String tripId);
    boolean existsByUserIdAndTripId(String userId, String tripId);
}
