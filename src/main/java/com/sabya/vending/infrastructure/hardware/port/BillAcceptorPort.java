package com.sabya.vending.infrastructure.hardware.port;

import com.sabya.vending.domain.vending.valueobject.Denomination;
import com.sabya.vending.domain.vending.valueobject.Money;


public interface BillAcceptorPort {

    Money acceptBill(Denomination denomination) throws BillRejectedException, HardwareException;

    boolean isOperational();

    void returnBill() throws HardwareException;
}

