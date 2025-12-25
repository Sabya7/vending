package com.sabya.vending.infrastructure.persistence.converter;

import com.sabya.vending.domain.vending.valueobject.Money;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class MoneyConverter implements AttributeConverter<Money, Long> {
    
    @Override
    public Long convertToDatabaseColumn(Money money) {
        return money == null ? null : money.getAmountInPaise();
    }
    
    @Override
    public Money convertToEntityAttribute(Long paise) {
        return paise == null ? null : Money.of(paise);
    }
}
