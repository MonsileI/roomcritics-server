package com.cena.rcs.review.entity;

import com.cena.rcs.board.entity.Board;
import com.cena.rcs.user.entity.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "review")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // MySQL 기준 (PostgreSQL/Oracle이면 SEQUENCE)
    private Long reviewId;

    @Column(nullable = false)
    private String shortContent;

    @Column(nullable = true)
    private String longContent;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "board_id", nullable = false)
    private Board board;
    @Builder
    public Review(Long reviewId, String shortContent, String longContent, User user, Board board, LocalDateTime createdAt) {
        this.reviewId = reviewId;
        this.shortContent = shortContent;
        this.longContent = longContent;
        this.user = user;
        this.board = board;
        this.createdAt = createdAt;
    }

    public void updateContent(String shortContent, String longContent) {
        this.shortContent = shortContent;
        this.longContent = longContent;
    }
}