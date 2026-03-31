package com.enjoy.api.domain.comment.repository;

import com.enjoy.api.domain.comment.entity.TripComment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TripCommentRepository extends JpaRepository<TripComment, String> {

    @Query("SELECT c FROM TripComment c JOIN FETCH c.user WHERE c.trip.id = :tripId AND c.parent IS NULL ORDER BY c.createdAt DESC")
    Page<TripComment> findByTripIdAndParentIsNull(@Param("tripId") String tripId, Pageable pageable);
}
