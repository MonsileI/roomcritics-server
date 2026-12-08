package com.cena.rcs.user.repository;

import com.cena.rcs.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, Long> {
    Boolean existsByEmail(String email);
    Boolean existsByNickName(String nickName);
    Optional<User> findByUuid(UUID uuid);
    Optional<User> findByEmail(String email);
}