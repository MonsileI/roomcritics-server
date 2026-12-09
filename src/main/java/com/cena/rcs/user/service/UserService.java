package com.cena.rcs.user.service;

import com.cena.rcs.user.dto.*;
import com.cena.rcs.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UserService {
    UserResponseDto createUser(UserRequestDto userRequestDto);
    LoginResponseDto login(LoginRequestDto requestDto);
    Void logout(UUID uuid);
    LoginResponseDto reissue(String refreshToken);
    UserResponseDto getUserInfo(UUID uuid);
}