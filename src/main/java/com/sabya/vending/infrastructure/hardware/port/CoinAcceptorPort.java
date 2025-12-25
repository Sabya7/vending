package com.sabya.vending.infrastructure.hardware.port;

import com.sabya.vending.domain.vending.valueobject.Denomination;
import com.sabya.vending.domain.vending.valueobject.Money;


public interface CoinAcceptorPort {

    Money acceptCoin(Denomination denomination) throws CoinRejectedException, HardwareException;

    boolean isOperational();

    void returnCoin() throws HardwareException;
}

