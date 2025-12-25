package com.sabya.vending.infrastructure.hardware.adapter;

import com.sabya.vending.domain.vending.valueobject.Denomination;
import com.sabya.vending.infrastructure.hardware.port.ChangeDispenserPort;
import com.sabya.vending.infrastructure.hardware.port.HardwareException;
import com.sabya.vending.infrastructure.hardware.port.InsufficientChangeException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Slf4j
public class MockChangeDispenserAdapter implements ChangeDispenserPort {
    
    private boolean operational = true;
    
    @Override
    public void dispenseChange(Map<Denomination, Integer> change) 
            throws InsufficientChangeException, HardwareException {
        if (!operational) {
            throw new HardwareException("Change dispenser is not operational");
        }
        
        if (change == null || change.isEmpty()) {
            log.debug("Mock: No change to dispense");
            return;
        }
        
        log.debug("Mock: Dispensing change - {}", change);
        
        for (Map.Entry<Denomination, Integer> entry : change.entrySet()) {
            if (entry.getValue() > 0) {
                log.debug("Mock: Dispensed {} x {}", entry.getValue(), entry.getKey());
            }
        }
    }
    
    @Override
    public boolean isOperational() {
        return operational;
    }
    
    @Override
    public boolean hasSufficientChange(Map<Denomination, Integer> change) {
        if (!operational) {
            return false;
        }
        
        if (change == null || change.isEmpty()) {
            return true;
        }
        
        return true;
    }
    
    public void setOperational(boolean operational) {
        this.operational = operational;
    }
}

