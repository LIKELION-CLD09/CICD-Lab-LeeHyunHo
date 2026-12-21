package com.lionreserve.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lionreserve.exception.ErrorResponse;
import com.lionreserve.repository.UserRepository;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.io.IOException;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(
            UserRepository userRepository) {

        return username -> userRepository.findByUsername(username)
                .map(user -> User.builder()
                        .username(user.getUsername())
                        .password(user.getPassword())
                        .roles(user.getRole().name())
                        .build())
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "존재하지 않는 사용자입니다."));
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {

        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            ObjectMapper objectMapper) throws Exception {

        http
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers(
                                "/api/auth/signup",
                                "/api/auth/login"
                        )
                )

                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)

                // 로그아웃 설정
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .logoutSuccessHandler(
                                (request, response, authentication) ->
                                        response.setStatus(
                                                HttpStatus.NO_CONTENT.value())
                        )
                )

                // 접근 권한 설정
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR).permitAll()

                        // 공통 화면 및 정적 파일 접근 허용
                        .requestMatchers(
                                HttpMethod.GET,
                                "/",
                                "/index.html",
                                "/signup.html",
                                "/css/**",
                                "/js/**",
                                "/favicon.ico",
                                "/api/version",
                                "/actuator/health"
                        ).permitAll()

                        // 일반 직원 화면
                        .requestMatchers("/user.html")
                        .hasRole("USER")

                        // 관리자 화면
                        .requestMatchers("/admin.html")
                        .hasRole("ADMIN")

                        // Swagger UI 접근 허용
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // 회원가입 및 로그인 허용
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/signup",
                                "/api/auth/login"
                        ).permitAll()

                        // 관리자 전용 API
                        .requestMatchers("/api/admin/**")
                        .hasRole("ADMIN")

                        // 자원 조회
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/resources",
                                "/api/resources/**"
                        ).hasAnyRole("USER", "ADMIN")

                        // 일반 직원 예약 API
                        .requestMatchers("/api/reservations/**")
                        .hasRole("USER")

                        // MinIO 파일 관리 API
                        .requestMatchers(
                                "/api/files",
                                "/api/files/**"
                        ).hasRole("ADMIN")

                        .anyRequest().denyAll()
                )

                // 인증 및 인가 예외 처리
                .exceptionHandling(exception -> exception

                        .authenticationEntryPoint(
                                (request, response, e) ->
                                        writeError(
                                                response,
                                                objectMapper,
                                                HttpStatus.UNAUTHORIZED,
                                                "로그인이 필요합니다."
                                        )
                        )

                        .accessDeniedHandler(
                                (request, response, e) -> {

                                    Authentication authentication =
                                            SecurityContextHolder
                                                    .getContext()
                                                    .getAuthentication();

                                    if (authentication == null
                                            || !authentication.isAuthenticated()
                                            || authentication instanceof AnonymousAuthenticationToken) {

                                        writeError(
                                                response,
                                                objectMapper,
                                                HttpStatus.UNAUTHORIZED,
                                                "로그인이 필요합니다."
                                        );

                                    } else {

                                        writeError(
                                                response,
                                                objectMapper,
                                                HttpStatus.FORBIDDEN,
                                                "접근 권한이 없거나 CSRF 토큰이 유효하지 않습니다."
                                        );
                                    }
                                }
                        )
                );

        return http.build();
    }

    // 공통 오류 응답
    private void writeError(
            HttpServletResponse response,
            ObjectMapper objectMapper,
            HttpStatus status,
            String message) throws IOException {

        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        objectMapper.writeValue(
                response.getOutputStream(),
                new ErrorResponse(status.name(), message)
        );
    }
}