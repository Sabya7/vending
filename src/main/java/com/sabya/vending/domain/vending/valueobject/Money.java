package com.sabya.vending.domain.vending.valueobject;

import lombok.Value;

@Value
public class Money {
    long amountInPaise;

    public static final Money ZERO = new Money(0);

    private Money(long amountInPaise) {
        if(amountInPaise < 0)
            throw new IllegalArgumentException("Money amount can not be negative: " + amountInPaise);
        this.amountInPaise = amountInPaise;
    }

    public static Money of(long paise) {
        return new Money(paise);
    }

    public static Money ofRupees(double rupees) {
        return new Money(Math.round(rupees * 100));
    }

    public Money add(Money other) {
        return new Money(this.amountInPaise + other.amountInPaise);
    }

    public Money subtract(Money other) {
        long result = this.amountInPaise - other.amountInPaise;
        if(result < 0)
            throw new IllegalArgumentException("Cannot subtract - result would be negative");

        return new Money(result);
    }

    public boolean isGreaterThan(Money other) {
        return this.amountInPaise > other.amountInPaise;
    }

    public boolean isLessThan(Money other) {
        return this.amountInPaise < other.amountInPaise;
    }

    public boolean isGreaterThanOrEqual(Money other) {
        return this.amountInPaise >= other.amountInPaise;
    }

    public Money multiply(int factor) {
        if (factor < 0) {
            throw new IllegalArgumentException("Factor cannot be negative");
        }
        return new Money(this.amountInPaise * factor);
    }

    public double toRupees() {
        return amountInPaise / 100.0;
    }

    @Override
    public String toString() {
        return String.format("₹%.2f", toRupees());
    }
}
