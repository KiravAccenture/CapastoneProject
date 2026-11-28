package com.healthdekho.exception;

/**
 * Exception thrown when AI-based recommendation generation fails.
 * This can occur due to API errors, timeout, or malformed responses.
 */
public class RecommendationGenerationException extends RuntimeException {

    private final String errorCode;

    /**
     * Constructor with message and error code
     *
     * @param message Description of the error
     * @param errorCode Specific error code for logging/monitoring
     */
    public RecommendationGenerationException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    /**
     * Constructor with message, cause, and error code
     *
     * @param message Description of the error
     * @param cause The underlying exception
     * @param errorCode Specific error code for logging/monitoring
     */
    public RecommendationGenerationException(String message, Throwable cause, String errorCode) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    /**
     * Constructor with just message
     *
     * @param message Description of the error
     */
    public RecommendationGenerationException(String message) {
        super(message);
        this.errorCode = "RECOMMENDATION_GENERATION_ERROR";
    }

    /**
     * Get the error code for structured logging
     *
     * @return Error code
     */
    public String getErrorCode() {
        return errorCode;
    }
}
