package com.sabya.vending.infrastructure.hardware.port;


public class BillRejectedException extends HardwareException {
    
    public BillRejectedException(String message) {
        super(message);
    }
    
    public BillRejectedException(String message, Throwable cause) {
        super(message, cause);
    }
}

