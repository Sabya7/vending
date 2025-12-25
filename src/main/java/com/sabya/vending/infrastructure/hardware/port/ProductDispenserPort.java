package com.sabya.vending.infrastructure.hardware.port;

import com.sabya.vending.domain.vending.valueobject.SlotId;

public interface ProductDispenserPort {

    void dispenseProduct(SlotId slotId) throws ProductDispenseException, HardwareException;

    boolean isOperational();

    boolean isSlotOperational(SlotId slotId);
}

