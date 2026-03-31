package com.enjoy.api.domain.comment.entity;

import com.enjoy.api.domain.trip.entity.Trip;
import com.enjoy.api.domain.user.entity.User;
import com.enjoy.api.global.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "trip_comments", indexes = {
        @Index(name = "idx_comments_trip_id", columnList = "trip_id"),
        @Index(name = "idx_comments_user_id", columnList = "user_id"),
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TripComment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, length = 1000)
    private String content;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private TripComment parent;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TripComment> replies = new ArrayList<>();

    @Builder
    public TripComment(String content, User user, Trip trip, TripComment parent) {
        this.content = content;
        this.user = user;
        this.trip = trip;
        this.parent = parent;
    }

    public void updateContent(String content) {
        this.content = content;
    }

    public boolean isAuthor(String userId) {
        return this.user.getId().equals(userId);
    }
}
