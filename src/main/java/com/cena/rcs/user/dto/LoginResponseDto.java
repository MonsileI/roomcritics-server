package com.cena.rcs.user.dto;

import com.cena.rcs.user.entity.User;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LoginResponseDto {
    private String grantType;
    private String accessToken;
    private String refreshToken;
    private UserResponseDto user;

    public static LoginResponseDto of(String accessToken, String refreshToken, User user) {
        return LoginResponseDto.builder()
                .grantType("Bearer")
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .user(UserResponseDto.from(user))
                .build();
    }
}