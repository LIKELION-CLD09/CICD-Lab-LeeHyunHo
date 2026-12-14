package com.lionreserve.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class SignupRequest {

    @NotBlank(message = "아이디를 입력해주세요.")
    @Size(max = 50)
    private String username;

    @NotBlank(message = "비밀번호를 입력해주세요.")
    @Size(max = 72)
    private String password;

    @NotBlank(message = "이름을 입력해주세요.")
    @Size(max = 50)
    private String name;

    @NotBlank(message = "부서를 입력해주세요.")
    @Size(max = 100)
    private String department;
}