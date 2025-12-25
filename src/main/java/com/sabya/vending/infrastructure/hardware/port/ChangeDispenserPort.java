package com.sabya.vending.infrastructure.hardware.port;

import com.sabya.vending.domain.vending.valueobject.Denomination;

import java.util.Map;


public interface ChangeDispenserPort {

    void dispenseChange(Map<Denomination, Integer> change) 
            throws InsufficientChangeException, HardwareException;

    boolean isOperational();

    boolean hasSufficientChange(Map<Denomination, Integer> change);
}

