package com.example.weather.sdk.exceptions;

/**
 * Canonical error categories produced by the SDK when calling the provider.
 */
public enum ErrorCode {
    /** Authentication/authorization failure (401/403). */
    AUTH,

    /** Client input error (400) or invalid request parameters. */
    BAD_REQUEST,

    /** City or resource not found at provider (404). */
    NOT_FOUND,

    /** Transient network/IO issues or thread interruption. */
    NETWORK,

    /** Upstream provider internal/server-side error (5xx). */
    SERVER,

    /** Fallback for uncategorized errors. */
    UNKNOWN
}
