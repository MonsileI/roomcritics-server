package com.cena.rcs.user.dto;

import com.cena.rcs.user.entity.User;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class LogoutRequestDto {
    private String refreshToken;
}