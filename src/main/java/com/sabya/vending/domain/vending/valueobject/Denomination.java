package com.sabya.vending.domain.vending.valueobject;

public enum Denomination {
    ONE_PAISE(1),
    TWO_PAISE(2),
    FIVE_PAISE(5),
    TEN_PAISE(10),
    TWENTY_FIVE_PAISE(25),
    FIFTY_PAISE(50),
    ONE_RUPEE(100),
    TWO_RUPEES(200),
    FIVE_RUPEES(500),
    TEN_RUPEES(1000),

    TWENTY_RUPEES(2000),
    FIFTY_RUPEES(5000),
    ONE_HUNDRED_RUPEES(10000),
    TWO_HUNDRED_RUPEES(20000),
    FIVE_HUNDRED_RUPEES(50000),
    TWO_THOUSAND_RUPEES(200000);

    private final long valueInPaise;

    Denomination(long valueInPaise) {
        this.valueInPaise = valueInPaise;
    }

    public long getValueInPaise() {
        return valueInPaise;
    }

    public Money toMoney() {
        return Money.of(valueInPaise);
    }

    public boolean isCoin() {
        return valueInPaise <= 1000;
    }

    public boolean isNote() {
        return valueInPaise >= 2000;
    }
}
