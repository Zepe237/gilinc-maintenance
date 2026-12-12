package com.feusap.gilinc.request.exception;

public class DependencyUnavailableException extends RuntimeException{
    private final String serviceName;
    public DependencyUnavailableException(String serviceName, Throwable cause) {
        super(serviceName + " is temporarily unavailable", cause);
        this.serviceName = serviceName;
    }
}
