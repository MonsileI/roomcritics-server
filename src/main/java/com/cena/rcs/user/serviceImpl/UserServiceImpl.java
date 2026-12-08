package com.cena.rcs.user.serviceImpl;

import com.cena.rcs.global.jwt.JwtTokenProvider; // JwtTokenProvider 위치에 맞게 import 수정
import com.cena.rcs.global.jwt.RefreshTokenService;
import com.cena.rcs.user.dto.*;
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
        // 1. 이메일 중복 검증 || 닉네임 중복검사
        validateDuplicateUser(requestDto.getEmail(),requestDto.getNickName());

        // createUser 내부도 이렇게 되어 있는지 꼭 확인해 주세요!
        String encodedPassword = passwordEncoder.encode(requestDto.getPassword());

        User user = User.builder()
                .email(requestDto.getEmail())
                .password(encodedPassword) // 암호화된 비밀번호로 저장
                .nickName(requestDto.getNickName())
                .name(requestDto.getName())
                .gender(requestDto.getGender())
                .birth(requestDto.getBirth())
                .build();

        // 3. DB 저장 및 응답 DTO 반환
        User savedUser = userRepository.save(user);
        return UserResponseDto.from(savedUser);
    }
    // 1. 검증 실패 시 바로 예외를 던지는 용도 -> void
    private void validateDuplicateUser(String email, String nickName) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("이미 사용 중인 이메일입니다: " + email);
        }
        if (userRepository.existsByNickName(nickName)) {
            throw new IllegalArgumentException("이미 사용 중인 닉네임입니다: " + nickName);
        }
    }

    @Override
    public LoginResponseDto login(LoginRequestDto requestDto) {
        User user = userRepository.findByEmail(requestDto.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("이메일을 확인해주세요."));
        if (!passwordEncoder.matches(requestDto.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("비밀번호를 확인해주세요.");
        }

        String accessToken = jwtTokenProvider.createAccessToken(user.getUuid(), "ROLE_USER");
        String refreshToken = jwtTokenProvider.createRefreshToken(user.getUuid());

        // ★ 이 한 줄이 있어야 Redis에 저장됩니다!
        refreshTokenService.saveRefreshToken(user.getUuid(), refreshToken);

        return LoginResponseDto.of(accessToken, refreshToken, user);
    }

    @Override
    public Void logout(LogoutRequestDto requestDto) {
        String refreshToken = requestDto.getRefreshToken();
        // 1. 토큰이 비어있거나 유효하지 않으면 예외 처리 (프로젝트 예외 스타일에 맞게 조정)
        if (refreshToken == null || !jwtTokenProvider.validateToken(refreshToken)) {
            throw new IllegalArgumentException("유효하지 않은 리프레시 토큰입니다.");
        }
        // 2. 토큰에서 UUID 추출 후 Redis의 Refresh Token 삭제
        UUID uuid = jwtTokenProvider.getUuidFromToken(refreshToken);
        refreshTokenService.deleteRefreshToken(uuid); // 메서드명은 실제 구현에 맞게 수정
        System.out.println("logout uuid={}"+ uuid);
        return null;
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

        // 4. UUID로 회원 조회
        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        String newAccessToken = jwtTokenProvider.createAccessToken(uuid, "ROLE_USER");
        String newRefreshToken = jwtTokenProvider.createRefreshToken(uuid);

        // ★ 새로 발급한 Refresh Token으로 Redis 갱신
        refreshTokenService.saveRefreshToken(uuid, newRefreshToken);

        return LoginResponseDto.of(newAccessToken, newRefreshToken, user);
    }




    @Override
    @Transactional(readOnly = true)
    public UserResponseDto getUserInfo(UserInfoRequestDto requestDto) {
        // 1. 토큰 유효성 검증 (jwtTokenProvider에 있는 검증/파싱 메서드명에 맞게 수정)
        if (!jwtTokenProvider.validateToken(requestDto.getAccessToken())) {
            throw new IllegalArgumentException("유효하지 않은 Access Token입니다.");
        }

        // 2. 토큰에서 UUID 추출 (createAccessToken(user.getUuid(), ...)로 넣었으므로 subject 또는 claim에서 꺼냄)
        UUID uuid = jwtTokenProvider.getUuidFromToken(requestDto.getAccessToken()); // 실제 메서드명으로 변경

        // 4. UUID로 회원 조회
        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        // 5. 응답 DTO 변환 (비밀번호 등 민감 정보 제외된 DTO)
        return UserResponseDto.from(user);
    }
}