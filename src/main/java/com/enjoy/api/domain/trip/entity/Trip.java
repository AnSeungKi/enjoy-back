package com.enjoy.api.domain.trip.entity;

import com.enjoy.api.domain.user.entity.User;
import com.enjoy.api.global.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "trips", indexes = {
        @Index(name = "idx_trips_author_id", columnList = "author_id"),
        @Index(name = "idx_trips_country", columnList = "country"),
        @Index(name = "idx_trips_is_public", columnList = "isPublic"),
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Trip extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(length = 500)
    private String coverImage;

    @Column(nullable = false, length = 100)
    private String country;

    @Column(nullable = false, length = 100)
    private String city;

    private Double latitude;
    private Double longitude;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false)
    private boolean isPublic = true;

    @Column(nullable = false)
    private int likesCount = 0;

    @Column(nullable = false)
    private int viewsCount = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dayNumber ASC")
    private List<TripDay> days = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "trip_tags", joinColumns = @JoinColumn(name = "trip_id"))
    @Column(name = "tag", length = 50)
    private List<String> tags = new ArrayList<>();

    @Builder
    public Trip(String title, String description, String country, String city,
                Double latitude, Double longitude, LocalDate startDate, LocalDate endDate,
                boolean isPublic, User author, List<String> tags) {
        this.title = title;
        this.description = description;
        this.country = country;
        this.city = city;
        this.latitude = latitude;
        this.longitude = longitude;
        this.startDate = startDate;
        this.endDate = endDate;
        this.isPublic = isPublic;
        this.author = author;
        if (tags != null) this.tags = new ArrayList<>(tags);
    }

    public void update(String title, String description, String country, String city,
                       Double latitude, Double longitude,
                       LocalDate startDate, LocalDate endDate, Boolean isPublic, List<String> tags) {
        if (title != null) this.title = title;
        if (description != null) this.description = description;
        if (country != null) this.country = country;
        if (city != null) this.city = city;
        if (latitude != null) this.latitude = latitude;
        if (longitude != null) this.longitude = longitude;
        if (startDate != null) this.startDate = startDate;
        if (endDate != null) this.endDate = endDate;
        if (isPublic != null) this.isPublic = isPublic;
        if (tags != null) {
            this.tags.clear();
            this.tags.addAll(tags);
        }
    }

    public void increaseViews() { this.viewsCount++; }
    public void increaseLikes() { this.likesCount++; }
    public void decreaseLikes() { if (this.likesCount > 0) this.likesCount--; }

    public boolean isAuthor(String userId) {
        return this.author.getId().equals(userId);
    }
}
