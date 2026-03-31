package com.enjoy.api.domain.trip.entity;

import com.enjoy.api.global.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalTime;

@Entity
@Table(name = "trip_places",
        indexes = @Index(name = "idx_trip_places_trip_day_id", columnList = "trip_day_id"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TripPlace extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(length = 500)
    private String address;

    private Double latitude;
    private Double longitude;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Category category;

    @Column(nullable = false)
    private int orderIndex = 0;

    private LocalTime startTime;
    private LocalTime endTime;

    @Column(precision = 12, scale = 2)
    private BigDecimal cost;

    @Column(length = 10)
    private String currency = "KRW";

    @Column(length = 500)
    private String photoUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_day_id", nullable = false)
    private TripDay tripDay;

    @Builder
    public TripPlace(String name, String description, String address,
                     Double latitude, Double longitude, Category category,
                     int orderIndex, LocalTime startTime, LocalTime endTime,
                     BigDecimal cost, String currency, String photoUrl, TripDay tripDay) {
        this.name = name;
        this.description = description;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.category = category;
        this.orderIndex = orderIndex;
        this.startTime = startTime;
        this.endTime = endTime;
        this.cost = cost;
        this.currency = currency != null ? currency : "KRW";
        this.photoUrl = photoUrl;
        this.tripDay = tripDay;
    }

    public enum Category {
        ACCOMMODATION, RESTAURANT, ATTRACTION, TRANSPORT, SHOPPING, ACTIVITY, OTHER
    }
}
