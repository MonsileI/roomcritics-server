package com.cena.rcs.user.entity;
import java.util.UUID;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "users") // PostgreSQL에서 'user'는 예약어이므로 'users' 사용 권장
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class User {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // MySQL 기준 (PostgreSQL/Oracle이면 SEQUENCE)
    private Long pk; // DB 내부 조인용 진짜 PK

    @Column(unique = true, nullable = false, updatable = false)
    private UUID uuid = UUID.randomUUID(); // 엔티티 생성 시 자동 할당 (토큰용)

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(nullable = false, length = 50)
    private String birth;

    @Column(nullable = false, length = 50)
    private String nickName;

    @Column(nullable = false, length = 50)
    private Boolean gender;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Builder
    public User(String email, String password, String birth, String name,String nickName, Boolean gender, LocalDateTime createdAt) {
        this.email = email;
        this.password = password;
        this.name = name;
        this.nickName = nickName;
        this.birth = birth;
        this.gender = gender;
        this.createdAt = createdAt;
    }
}