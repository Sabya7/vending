package com.sabya.vending.infrastructure.persistence.converter;

import com.sabya.vending.domain.vending.valueobject.TransactionId;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.UUID;

@Converter(autoApply = true)
public class TransactionIdConverter implements AttributeConverter<TransactionId, UUID> {
    
    @Override
    public UUID convertToDatabaseColumn(TransactionId transactionId) {
        return transactionId == null ? null : transactionId.getValue();
    }
    
    @Override
    public TransactionId convertToEntityAttribute(UUID uuid) {
        return uuid == null ? null : TransactionId.of(uuid);
    }
}
