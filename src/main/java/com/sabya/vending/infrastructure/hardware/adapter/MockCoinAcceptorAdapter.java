package com.sabya.vending.infrastructure.hardware.adapter;

import com.sabya.vending.domain.vending.valueobject.Denomination;
import com.sabya.vending.domain.vending.valueobject.Money;
import com.sabya.vending.infrastructure.hardware.port.CoinAcceptorPort;
import com.sabya.vending.infrastructure.hardware.port.CoinRejectedException;
import com.sabya.vending.infrastructure.hardware.port.HardwareException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;


@Component
@Slf4j
public class MockCoinAcceptorAdapter implements CoinAcceptorPort {
    
    private boolean operational = true;
    
    @Override
    public Money acceptCoin(Denomination denomination) throws CoinRejectedException, HardwareException {
        if (!operational) {
            throw new HardwareException("Coin acceptor is not operational");
        }
        
        if (!denomination.isCoin()) {
            throw new CoinRejectedException("Invalid coin denomination: " + denomination);
        }
        
        log.debug("Mock: Coin accepted - {}", denomination);
        return denomination.toMoney();
    }
    
    @Override
    public boolean isOperational() {
        return operational;
    }
    
    @Override
    public void returnCoin() throws HardwareException {
        if (!operational) {
            throw new HardwareException("Coin acceptor is not operational");
        }
        log.debug("Mock: Coin returned");
    }
    
    public void setOperational(boolean operational) {
        this.operational = operational;
    }
}

