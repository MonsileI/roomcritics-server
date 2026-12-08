package com.cena.rcs.user.dto;

import com.cena.rcs.user.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Schema(description = "회원가입 후 정보 응답 DTO")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDto {

    @Schema(description = "이메일", example = "user@example.com")
    private String email;
    @Schema(description = "생년월일", example = "850423")
    private String birth;
    @Schema(description = "성별", example = "true")
    private Boolean gender;
    @Schema(description = "닉네임", example = "코딩왕")
    private String nickName; // User 엔티티 필드명(nickName)과 통일
    @Schema(description = "이름", example = "홍길동")
    private String name;
    @Schema(description = "가입일자", example = "2026-12-08")
    private String joinDate;

    // Entity -> DTO 변환 메서드
    public static UserResponseDto from(User user) {
        return UserResponseDto.builder()
                .email(user.getEmail())
                .birth(user.getBirth())
                .gender(user.getGender())
                .nickName(user.getNickName())
                .name(user.getName())
                .joinDate(user.getCreatedAt().toString())
                .build();
    }
}