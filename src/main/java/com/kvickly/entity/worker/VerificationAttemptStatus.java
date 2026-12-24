package com.kvickly.entity.worker;

public enum VerificationAttemptStatus {
    INITIATED,
    AUTHENTICATED,
    VERIFIED,
    REJECTED,
    MANUAL_REVIEW,
    EXPIRED,
    FAILED
}
