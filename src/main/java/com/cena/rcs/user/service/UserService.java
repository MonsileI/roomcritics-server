package com.cena.rcs.user.service;

import com.cena.rcs.user.dto.LoginRequestDto;
import com.cena.rcs.user.dto.LoginResponseDto;
import com.cena.rcs.user.dto.UserRequestDto;
import com.cena.rcs.user.dto.UserResponseDto;
import com.cena.rcs.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserService {
    UserResponseDto createUser(UserRequestDto userRequestDto);
    LoginResponseDto login(LoginRequestDto requestDto);

    LoginResponseDto reissue(String refreshToken);
}