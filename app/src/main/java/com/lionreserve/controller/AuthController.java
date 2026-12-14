package com.lionreserve.controller;

import com.lionreserve.dto.SignupRequest;
import com.lionreserve.dto.LoginRequest;
import com.lionreserve.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;

@Tag(name = "인증 및 회원", description = "회원가입 및 Session 인증 API")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;

    private final HttpSessionSecurityContextRepository
            securityContextRepository =
            new HttpSessionSecurityContextRepository();

    // 회원가입
    @Operation(summary = "회원가입",
            description = "일반 직원 계정을 등록합니다.")
    @ApiResponse(responseCode = "201", description = "회원가입 성공")
    @PostMapping("/signup")
    public ResponseEntity<Void> signup(
            @Valid @RequestBody SignupRequest request) {

        userService.signup(request);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // 로그인
    @Operation(summary = "로그인",
            description = "Session을 생성하고 CSRF 토큰을 발급합니다.")
    @ApiResponse(
            responseCode = "200",
            description = "로그인 성공",
            headers = {
                    @Header(
                            name = "X-CSRF-TOKEN",
                            description = "CSRF 토큰",
                            schema = @Schema(type = "string")
                    ),
                    @Header(
                            name = "X-USER-ROLE",
                            description = "사용자 접근 권한",
                            schema = @Schema(type = "string")
                    )
            }
    )
    @PostMapping("/login")
    public ResponseEntity<Void> login(
            @Valid @RequestBody LoginRequest loginRequest,
            HttpServletRequest request,
            HttpServletResponse response) {

        if (loginRequest.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "비밀번호는 72바이트를 초과할 수 없습니다."
            );
        }

        try {
            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    loginRequest.getUsername(),
                                    loginRequest.getPassword()
                            )
                    );

            if (request.getSession(false) != null) {
                request.getSession(false).invalidate();
            }

            SecurityContext context =
                    SecurityContextHolder.createEmptyContext();

            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);

            securityContextRepository.saveContext(
                    context, request, response);

            HttpSessionCsrfTokenRepository csrfRepository =
                    new HttpSessionCsrfTokenRepository();

            CsrfToken csrfToken =
                    csrfRepository.generateToken(request);

            csrfRepository.saveToken(
                    csrfToken, request, response);

            new XorCsrfTokenRequestAttributeHandler()
                    .handle(request, response, () -> csrfToken);

            CsrfToken maskedToken =
                    (CsrfToken) request.getAttribute(
                            CsrfToken.class.getName());

            response.setHeader(
                    maskedToken.getHeaderName(),
                    maskedToken.getToken());

            // 사용자 권한 반환
            response.setHeader(
                    "X-USER-ROLE",
                    authentication.getAuthorities()
                            .iterator()
                            .next()
                            .getAuthority()
            );

            return ResponseEntity.ok().build();

        } catch (AuthenticationException e) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "아이디 또는 비밀번호가 올바르지 않습니다."
            );
        }
    }
}