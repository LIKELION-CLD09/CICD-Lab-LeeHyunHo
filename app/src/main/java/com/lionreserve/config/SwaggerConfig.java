package com.lionreserve.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("LionReserve API")
                        .description(
                                "사내 회의실 및 공용 장비 예약 관리 시스템")
                        .version("1.0.0"))
                .components(new Components()
                        .addSecuritySchemes(
                                "csrfToken",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.APIKEY)
                                        .in(SecurityScheme.In.HEADER)
                                        .name("X-CSRF-TOKEN")
                                        .description(
                                                "로그인 응답의 X-CSRF-TOKEN 입력")
                        ));
    }

    @Bean
    public OpenApiCustomizer csrfCustomizer() {

        return openApi -> {

            // Spring Security에서 처리하는 로그아웃 API 등록
            openApi.path("/api/auth/logout",
                    new PathItem().post(
                            new Operation()
                                    .summary("로그아웃")
                                    .addTagsItem("인증 및 회원")
                                    .responses(new ApiResponses()
                                            .addApiResponse("204",
                                                    new ApiResponse()
                                                            .description("로그아웃 성공")))
                    ));

            // 데이터 변경 요청에 CSRF 토큰 적용
            openApi.getPaths().forEach((path, item) -> {

                if (path.equals("/api/auth/signup")
                        || path.equals("/api/auth/login")) {
                    return;
                }

                item.readOperationsMap().forEach((method, operation) -> {

                    if (method == PathItem.HttpMethod.POST
                            || method == PathItem.HttpMethod.PUT
                            || method == PathItem.HttpMethod.PATCH
                            || method == PathItem.HttpMethod.DELETE) {

                        operation.addSecurityItem(
                                new SecurityRequirement()
                                        .addList("csrfToken")
                        );
                    }
                });
            });
        };
    }
}