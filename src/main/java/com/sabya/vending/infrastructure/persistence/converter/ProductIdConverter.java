package com.sabya.vending.infrastructure.persistence.converter;

import com.sabya.vending.domain.vending.valueobject.ProductId;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.UUID;

@Converter(autoApply = true)
public class ProductIdConverter implements AttributeConverter<ProductId, UUID> {
    
    @Override
    public UUID convertToDatabaseColumn(ProductId productId) {
        return productId == null ? null : productId.getValue();
    }
    
    @Override
    public ProductId convertToEntityAttribute(UUID uuid) {
        return uuid == null ? null : ProductId.of(uuid);
    }
}
