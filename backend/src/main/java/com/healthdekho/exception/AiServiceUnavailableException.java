package com.healthdekho.exception;

/**
 * Exception thrown when Spring AI service is unavailable.
 * This can be due to missing API key, service outage, or configuration issues.
 */
public class AiServiceUnavailableException extends RuntimeException {

    private final String serviceType;

    /**
     * Constructor with service type and message
     *
     * @param serviceType Type of AI service (e.g., "OpenAI")
     * @param message Description of the error
     */
    public AiServiceUnavailableException(String serviceType, String message) {
        super("AI service '%s' is unavailable: %s".formatted(serviceType, message));
        this.serviceType = serviceType;
    }

    /**
     * Constructor with cause
     *
     * @param serviceType Type of AI service
     * @param message Description of the error
     * @param cause Underlying exception
     */
    public AiServiceUnavailableException(String serviceType, String message, Throwable cause) {
        super("AI service '%s' is unavailable: %s".formatted(serviceType, message), cause);
        this.serviceType = serviceType;
    }

    /**
     * Get the service type
     *
     * @return Service type name
     */
    public String getServiceType() {
        return serviceType;
    }
}
