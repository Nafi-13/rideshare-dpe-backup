package com.technonext.driver_priority_engine.util;

import com.technonext.driver_priority_engine.common.enums.response.InternalResponseStatus;
import com.technonext.driver_priority_engine.model.common.ApiResponse;
import com.technonext.driver_priority_engine.model.common.ErrorResponse;
import com.technonext.driver_priority_engine.model.common.MetaData;

import java.time.Instant;

public class ApiResponseUtil {

    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .status(InternalResponseStatus.SUCCESS.name())
                .message(message)
                .data(data)
                .meta(buildMeta())
                .build();
    }

    public static <T> ApiResponse<T> failure(String message, T data) {
        return ApiResponse.<T>builder()
                .status(InternalResponseStatus.FAILED.name())
                .message(message)
                .data(data)
                .meta(buildMeta())
                .build();
    }

    public static <T> ApiResponse<T> failure(String message, T data, ErrorResponse errors) {
        return ApiResponse.<T>builder()
                .status(InternalResponseStatus.FAILED.name())
                .message(message)
                .data(data)
                .errors(errors)
                .meta(buildMeta())
                .build();
    }

    public static <T> ApiResponse<T> error(String message, T data, ErrorResponse errors) {
        return ApiResponse.<T>builder()
                .status(InternalResponseStatus.ERROR.name())
                .message(message)
                .data(data)
                .errors(errors)
                .meta(buildMeta())
                .build();
    }

    private static MetaData buildMeta() {
        return MetaData.builder()
                .timestamp(Instant.now().toString())
                .build();
    }
}