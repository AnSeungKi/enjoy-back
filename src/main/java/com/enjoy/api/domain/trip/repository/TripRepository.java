package com.enjoy.api.domain.trip.repository;

import com.enjoy.api.domain.trip.entity.Trip;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TripRepository extends JpaRepository<Trip, String> {

    Page<Trip> findByIsPublicTrue(Pageable pageable);

    Page<Trip> findByAuthorId(String authorId, Pageable pageable);

    @Query("SELECT t FROM Trip t WHERE t.isPublic = true " +
            "AND (:search IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%',:search,'%')) " +
            "OR LOWER(t.city) LIKE LOWER(CONCAT('%',:search,'%')) " +
            "OR LOWER(t.country) LIKE LOWER(CONCAT('%',:search,'%'))) " +
            "AND (:country IS NULL OR t.country = :country)")
    Page<Trip> search(@Param("search") String search,
                      @Param("country") String country,
                      Pageable pageable);

    @Query("SELECT t FROM Trip t JOIN FETCH t.author WHERE t.id = :id")
    Optional<Trip> findByIdWithAuthor(@Param("id") String id);

    @Query("SELECT t FROM Trip t JOIN FETCH t.author LEFT JOIN FETCH t.days WHERE t.id = :id")
    Optional<Trip> findByIdWithDetails(@Param("id") String id);
}
