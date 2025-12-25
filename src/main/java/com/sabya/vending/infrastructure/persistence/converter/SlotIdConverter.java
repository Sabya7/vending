package com.sabya.vending.infrastructure.persistence.converter;

import com.sabya.vending.domain.vending.valueobject.SlotId;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class SlotIdConverter implements AttributeConverter<SlotId, String> {
    
    @Override
    public String convertToDatabaseColumn(SlotId slotId) {
        return slotId == null ? null : slotId.getValue();
    }
    
    @Override
    public SlotId convertToEntityAttribute(String value) {
        return value == null ? null : SlotId.of(value);
    }
}
