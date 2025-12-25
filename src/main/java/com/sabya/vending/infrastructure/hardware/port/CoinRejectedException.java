package com.sabya.vending.infrastructure.hardware.port;

public class CoinRejectedException extends HardwareException {
    
    public CoinRejectedException(String message) {
        super(message);
    }
    
    public CoinRejectedException(String message, Throwable cause) {
        super(message, cause);
    }
}

