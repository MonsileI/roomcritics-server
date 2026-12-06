package com.cena.rcs.user.serviceImpl;

import com.cena.rcs.global.jwt.JwtTokenProvider; // JwtTokenProvider 위치에 맞게 import 수정
import com.cena.rcs.global.jwt.RefreshTokenService;
import com.cena.rcs.user.dto.LoginRequestDto;
import com.cena.rcs.user.dto.LoginResponseDto;
import com.cena.rcs.user.dto.UserRequestDto;
import com.cena.rcs.user.dto.UserResponseDto;
import com.cena.rcs.user.entity.User;
import com.cena.rcs.user.repository.UserRepository;
import com.cena.rcs.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.UUID;
// 필드 주입에 추가


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final RefreshTokenService refreshTokenService;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserResponseDto createUser(UserRequestDto requestDto) {
        // 1. 이메일 중복 검증
        if (userRepository.existsByEmail(requestDto.getEmail())) {
            throw new IllegalArgumentException("이미 사용 중인 이메일입니다: " + requestDto.getEmail());
        }

        // createUser 내부도 이렇게 되어 있는지 꼭 확인해 주세요!
        String encodedPassword = passwordEncoder.encode(requestDto.getPassword());

        User user = User.builder()
                .email(requestDto.getEmail())
                .password(encodedPassword) // 암호화된 비밀번호로 저장
                .nickName(requestDto.getNickName())
                .name(requestDto.getName())
                .gender(requestDto.getGender())
                .build();

        // 3. DB 저장 및 응답 DTO 반환
        User savedUser = userRepository.save(user);
        return UserResponseDto.from(savedUser);
    }

    @Override
    public LoginResponseDto login(LoginRequestDto requestDto) {
        User user = userRepository.findByEmail(requestDto.getEmail());
        if (user == null || !passwordEncoder.matches(requestDto.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("이메일 또는 비밀번호가 올바르지 않습니다.");
        }

        String accessToken = jwtTokenProvider.createAccessToken(user.getUuid(), "ROLE_USER");
        String refreshToken = jwtTokenProvider.createRefreshToken(user.getUuid());

        // ★ 이 한 줄이 있어야 Redis에 저장됩니다!
        refreshTokenService.saveRefreshToken(user.getUuid(), refreshToken);

        return LoginResponseDto.of(accessToken, refreshToken, user);
    }

    // 2) 새로 추가하는 reissue 메서드 (Redis에서 꺼내 검증 후 재발급)
    @Override
    public LoginResponseDto reissue(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new IllegalArgumentException("유효하지 않거나 만료된 Refresh Token입니다.");
        }

        UUID uuid = jwtTokenProvider.getUuidFromToken(refreshToken);

        // ★ Redis에서 꺼내서 비교!
        String savedRefreshToken = refreshTokenService.getRefreshToken(uuid);
        if (savedRefreshToken == null || !savedRefreshToken.equals(refreshToken)) {
            throw new IllegalArgumentException("토큰 정보가 일치하지 않습니다. 다시 로그인해 주세요.");
        }

        User user = userRepository.findByUuid(uuid);
        if (user == null) {
            throw new IllegalArgumentException("존재하지 않는 사용자입니다.");
        }

        String newAccessToken = jwtTokenProvider.createAccessToken(uuid, "ROLE_USER");
        String newRefreshToken = jwtTokenProvider.createRefreshToken(uuid);

        // ★ 새로 발급한 Refresh Token으로 Redis 갱신
        refreshTokenService.saveRefreshToken(uuid, newRefreshToken);

        return LoginResponseDto.of(newAccessToken, newRefreshToken, user);
    }
}