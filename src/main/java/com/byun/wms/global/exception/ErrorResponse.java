package com.byun.wms.global.exception;

public record ErrorResponse(
    int status,
    String message) {
}
