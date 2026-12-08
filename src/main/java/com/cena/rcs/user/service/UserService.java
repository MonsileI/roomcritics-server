package com.cena.rcs.user.service;

import com.cena.rcs.user.dto.*;
import com.cena.rcs.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserService {
    UserResponseDto createUser(UserRequestDto userRequestDto);
    LoginResponseDto login(LoginRequestDto requestDto);
    Void logout(LogoutRequestDto requestDto);
    LoginResponseDto reissue(String refreshToken);
    UserResponseDto getUserInfo(UserInfoRequestDto requestDto);
}