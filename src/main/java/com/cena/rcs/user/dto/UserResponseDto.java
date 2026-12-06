package com.cena.rcs.user.dto;

import com.cena.rcs.user.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Schema(description = "회원 정보 응답 DTO")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDto {

    @Schema(description = "이메일", example = "user@example.com")
    private String email;

    @Schema(description = "닉네임", example = "코딩왕")
    private String nickName; // User 엔티티 필드명(nickName)과 통일

    @Schema(description = "이름", example = "홍길동")
    private String name;


    // Entity -> DTO 변환 메서드
    public static UserResponseDto from(User user) {
        return UserResponseDto.builder()
                .email(user.getEmail())
                .nickName(user.getNickName())
                .name(user.getName())
                .build();
    }
}