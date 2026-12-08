package com.cena.rcs.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Schema(description = "회원 가입 요청 DTO")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRequestDto {

    @Schema(description = "사용자 이메일", example = "cena@example.com")
    @NotBlank(message = "이메일은 필수 입력 값입니다.")
    @Email(message = "올바른 이메일 형식이 아닙니다.")
    private String email;

    @Schema(description = "비밀번호", example = "password1234!")
    @NotBlank(message = "비밀번호는 필수 입력 값입니다.")
    @Size(min = 8, max = 20, message = "비밀번호는 8자 이상 20자 이하로 입력해주세요.")
    private String password;

    @Schema(description = "생년월일", example = "1894-04-23")
    @NotBlank(message = "생년월일은 필수 입력 값입니다.")
    @Size(min = 8, max = 20, message = "유효하지 않은 값입니다.")
    private String birth;

    @Schema(description = "사용자 이름", example = "홍길동")
    @NotBlank(message = "이름은 필수 입력 값입니다.")
    private String name;

    @Schema(description = "사용자 닉네임", example = "존시나")
    @NotBlank(message = "닉네임은 필수 입력 값입니다.")
    private String nickName;

    @Schema(description = "성별 (true: 남성, false: 여성 등)", example = "true")
    @NotNull(message = "성별은 필수 입력 값입니다.")
    private Boolean gender;
}