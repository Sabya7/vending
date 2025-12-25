package com.sabya.vending.infrastructure.hardware.port;

public class ProductDispenseException extends HardwareException {
    
    public ProductDispenseException(String message) {
        super(message);
    }
    
    public ProductDispenseException(String message, Throwable cause) {
        super(message, cause);
    }
}

