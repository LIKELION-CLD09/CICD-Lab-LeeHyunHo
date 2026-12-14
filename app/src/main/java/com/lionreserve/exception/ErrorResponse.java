package com.lionreserve.exception;

public record ErrorResponse(
        String code,
        String message
) {
}