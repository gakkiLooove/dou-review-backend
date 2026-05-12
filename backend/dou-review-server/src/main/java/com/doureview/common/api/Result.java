package com.doureview.common.api;

import java.time.OffsetDateTime;

public class Result<T> {

    private int code;
    private String message;
    private T data;
    private String traceId;
    private OffsetDateTime timestamp;

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.code = 0;
        result.message = "OK";
        result.data = data;
        result.traceId = "N/A";
        result.timestamp = OffsetDateTime.now();
        return result;
    }

    public static <T> Result<T> failure(int code, String message) {
        Result<T> result = new Result<>();
        result.code = code;
        result.message = message;
        result.traceId = "N/A";
        result.timestamp = OffsetDateTime.now();
        return result;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }

    public String getTraceId() {
        return traceId;
    }

    public OffsetDateTime getTimestamp() {
        return timestamp;
    }
}
