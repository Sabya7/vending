package com.sabya.vending.infrastructure.hardware.adapter;

import com.sabya.vending.domain.vending.valueobject.Denomination;
import com.sabya.vending.domain.vending.valueobject.Money;
import com.sabya.vending.infrastructure.hardware.port.BillAcceptorPort;
import com.sabya.vending.infrastructure.hardware.port.BillRejectedException;
import com.sabya.vending.infrastructure.hardware.port.HardwareException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class MockBillAcceptorAdapter implements BillAcceptorPort {
    
    private boolean operational = true;
    
    @Override
    public Money acceptBill(Denomination denomination) throws BillRejectedException, HardwareException {
        if (!operational) {
            throw new HardwareException("Bill acceptor is not operational");
        }
        
        if (!denomination.isNote()) {
            throw new BillRejectedException("Invalid bill denomination: " + denomination);
        }
        
        log.debug("Mock: Bill accepted - {}", denomination);
        return denomination.toMoney();
    }
    
    @Override
    public boolean isOperational() {
        return operational;
    }
    
    @Override
    public void returnBill() throws HardwareException {
        if (!operational) {
            throw new HardwareException("Bill acceptor is not operational");
        }
        log.debug("Mock: Bill returned");
    }
    
    public void setOperational(boolean operational) {
        this.operational = operational;
    }
}

