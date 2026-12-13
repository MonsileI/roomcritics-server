package com.cena.rcs.board.entity;
import java.util.UUID;

import com.cena.rcs.user.entity.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@Entity
@Table(name = "board")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class Board {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // MySQL 기준 (PostgreSQL/Oracle이면 SEQUENCE)
    private Long boardId;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = true)
    private String contents;

    @Column(nullable = true)
    private String picture;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @Builder
    public Board(Long boardId, String title, String picture, String contents, User user, Category category, LocalDateTime createdAt) {
        this.boardId = boardId;
        this.title = title;
        this.contents = contents;
        this.picture = picture;
        this.user = user;
        this.category = category;
        this.createdAt = createdAt;
    }
    public void updateContent(String title, String contents) {
        this.title = title;
        this.contents = contents;
    }
    public void updatePicture(String picture) {
        this.picture = picture;
    }
}