package com.lionreserve.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 기존 Service에서 발생하는 예외 처리
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleResponseStatus(
            ResponseStatusException e) {

        HttpStatus status =
                HttpStatus.valueOf(e.getStatusCode().value());

        ErrorResponse response = new ErrorResponse(
                status.name(),
                e.getReason()
        );

        return ResponseEntity.status(status).body(response);
    }

    // @Valid 입력값 검증 실패
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException e) {

        FieldError fieldError =
                e.getBindingResult().getFieldError();

        String message = "입력값이 올바르지 않습니다.";

        if (fieldError != null) {
            message = fieldError.getField() + ": "
                    + fieldError.getDefaultMessage();
        }

        ErrorResponse response = new ErrorResponse(
                "BAD_REQUEST",
                message
        );

        return ResponseEntity.badRequest().body(response);
    }

    // 잘못된 JSON, 날짜 형식, Enum 값, 요청 파라미터
    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class
    })
    public ResponseEntity<ErrorResponse> handleBadRequest(
            Exception e) {

        ErrorResponse response = new ErrorResponse(
                "BAD_REQUEST",
                "요청 데이터 형식이 올바르지 않습니다."
        );

        return ResponseEntity.badRequest().body(response);
    }

    // DB 중복 및 데이터 제약조건 충돌
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(
            DataIntegrityViolationException e) {

        ErrorResponse response = new ErrorResponse(
                "CONFLICT",
                "데이터가 중복되었거나 저장 조건과 충돌합니다."
        );

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(response);
    }

    // 기타 예외 처리
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(
            Exception e) {

        // Spring에서 정의한 HTTP 오류 코드 유지
        if (e instanceof org.springframework.web.ErrorResponse webError) {

            HttpStatus status =
                    HttpStatus.valueOf(webError.getStatusCode().value());

            return ResponseEntity.status(status).body(
                    new ErrorResponse(
                            status.name(),
                            status.getReasonPhrase()
                    )
            );
        }

        log.error("서버 내부 오류 발생", e);

        ErrorResponse response = new ErrorResponse(
                "INTERNAL_SERVER_ERROR",
                "서버 내부 오류가 발생했습니다."
        );

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }
}