package com.enjoy.api.domain.trip.entity;

import com.enjoy.api.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "trip_likes",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "trip_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class TripLike {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    public TripLike(User user, Trip trip) {
        this.user = user;
        this.trip = trip;
    }
}
