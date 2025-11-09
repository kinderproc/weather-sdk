package com.example.weather.sdk.exceptions;

/**
 * Top-level runtime exception thrown by the SDK in case of failures.
 */
public class WeatherSdkException extends RuntimeException {

    private final ErrorCode code;
    private final int upstreamStatus;

    public WeatherSdkException(ErrorCode code, String message) {
        super(message);
        this.code = code;
        this.upstreamStatus = 0;
    }

    public WeatherSdkException(ErrorCode code, String message, int upstreamStatus) {
        super(message);
        this.code = code;
        this.upstreamStatus = upstreamStatus;
    }

    public WeatherSdkException(ErrorCode code, String message, int upstreamStatus, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.upstreamStatus = upstreamStatus;
    }

    public ErrorCode getCode() {
        return code;
    }

    public int getUpstreamStatus() {
        return upstreamStatus;
    }
}

