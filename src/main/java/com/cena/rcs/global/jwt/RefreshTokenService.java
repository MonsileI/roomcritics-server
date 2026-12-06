package com.cena.rcs.global.jwt;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final StringRedisTemplate redisTemplate;

    @Value("${jwt.refresh-token-validity-in-seconds}")
    private long refreshTokenValiditySeconds;

    private static final String PREFIX = "RT:";

    // Redis에 저장
    public void saveRefreshToken(UUID uuid, String refreshToken) {
        redisTemplate.opsForValue().set(
                PREFIX + uuid.toString(),
                refreshToken,
                Duration.ofSeconds(refreshTokenValiditySeconds)
        );
    }

    // Redis에서 조회
    public String getRefreshToken(UUID uuid) {
        return redisTemplate.opsForValue().get(PREFIX + uuid.toString());
    }

    // Redis에서 삭제 (나중에 로그아웃용)
    public void deleteRefreshToken(UUID uuid) {
        redisTemplate.delete(PREFIX + uuid.toString());
    }
}