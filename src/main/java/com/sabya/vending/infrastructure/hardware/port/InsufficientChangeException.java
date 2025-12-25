package com.sabya.vending.infrastructure.hardware.port;


public class InsufficientChangeException extends HardwareException {
    
    public InsufficientChangeException(String message) {
        super(message);
    }
    
    public InsufficientChangeException(String message, Throwable cause) {
        super(message, cause);
    }
}

