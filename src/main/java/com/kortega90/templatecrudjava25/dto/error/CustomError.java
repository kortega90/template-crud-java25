package com.kortega90.templatecrudjava25.dto.error;

import java.time.Instant;

public class CustomError {

    private final Instant timestamp;
    private final Integer status;
    private final String error;
    private final String path;
    private final String errorDetails;

    public CustomError(Instant timestamp, Integer status, String error, String path) {
        this(timestamp, status, error, path, null);
    }

    public CustomError(Instant timestamp, Integer status, String error, String path, String errorDetails) {
        this.timestamp = timestamp;
        this.status = status;
        this.error = error;
        this.path = path;
        this.errorDetails = errorDetails;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public Integer getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public String getPath() {
        return path;
    }

    public String getErrorDetails() {
        return errorDetails;
    }
}
