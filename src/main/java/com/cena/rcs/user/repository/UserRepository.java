package com.cena.rcs.user.repository;

import com.cena.rcs.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);
    User findByEmail(String email);

    User findByUuid(UUID uuid);
}