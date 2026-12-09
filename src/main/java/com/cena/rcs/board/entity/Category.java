package com.cena.rcs.board.entity;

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
@Table(name = "category")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class Category {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // MySQL 기준 (PostgreSQL/Oracle이면 SEQUENCE)
    private Long categoryId;

    @Column(nullable = false, length = 100)
    private String name;

    @Builder
    public Category(Long categoryId, String name) {
        this.categoryId = categoryId;
        this.name = name;
    }
}