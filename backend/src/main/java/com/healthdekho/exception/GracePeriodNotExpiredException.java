package com.healthdekho.exception;

import java.time.LocalDate;

/**
 * Exception thrown when attempting to apply penalty before grace period expires.
 * Grace period is 1 month after the due date.
 */
public class GracePeriodNotExpiredException extends RuntimeException {

    private LocalDate gracePeriodEndDate;

    public GracePeriodNotExpiredException(LocalDate gracePeriodEndDate) {
        super("Grace period has not expired yet. Grace period ends on: " + gracePeriodEndDate);
        this.gracePeriodEndDate = gracePeriodEndDate;
    }

    public LocalDate getGracePeriodEndDate() {
        return gracePeriodEndDate;
    }
}
