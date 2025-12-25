package com.sabya.vending.infrastructure.hardware.adapter;

import com.sabya.vending.domain.vending.valueobject.SlotId;
import com.sabya.vending.infrastructure.hardware.port.HardwareException;
import com.sabya.vending.infrastructure.hardware.port.ProductDispenseException;
import com.sabya.vending.infrastructure.hardware.port.ProductDispenserPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
@Slf4j
public class MockProductDispenserAdapter implements ProductDispenserPort {
    
    private boolean operational = true;
    private final Set<SlotId> faultySlots = new HashSet<>();
    
    @Override
    public void dispenseProduct(SlotId slotId) throws ProductDispenseException, HardwareException {
        if (!operational) {
            throw new HardwareException("Product dispenser is not operational");
        }
        
        if (faultySlots.contains(slotId)) {
            throw new ProductDispenseException("Slot is faulty: " + slotId);
        }
        
        log.debug("Mock: Product dispensed from slot - {}", slotId);
    }
    
    @Override
    public boolean isOperational() {
        return operational;
    }
    
    @Override
    public boolean isSlotOperational(SlotId slotId) {
        return operational && !faultySlots.contains(slotId);
    }
    
    public void setOperational(boolean operational) {
        this.operational = operational;
    }
    
    public void markSlotFaulty(SlotId slotId) {
        faultySlots.add(slotId);
    }
    
    public void markSlotOperational(SlotId slotId) {
        faultySlots.remove(slotId);
    }
}

