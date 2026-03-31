package com.enjoy.api.domain.trip.entity;

import com.enjoy.api.global.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "trip_days",
        uniqueConstraints = @UniqueConstraint(columnNames = {"trip_id", "dayNumber"}),
        indexes = @Index(name = "idx_trip_days_trip_id", columnList = "trip_id"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TripDay extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private int dayNumber;

    @Column(nullable = false)
    private LocalDate date;

    @Column(length = 100)
    private String title;

    @Column(length = 1000)
    private String memo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @OneToMany(mappedBy = "tripDay", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orderIndex ASC")
    private List<TripPlace> places = new ArrayList<>();

    @Builder
    public TripDay(int dayNumber, LocalDate date, String title, String memo, Trip trip) {
        this.dayNumber = dayNumber;
        this.date = date;
        this.title = title;
        this.memo = memo;
        this.trip = trip;
    }
}
