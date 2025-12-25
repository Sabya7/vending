package com.sabya.vending.application.query.handler;

import com.sabya.vending.application.query.GetProductBySlotQuery;
import com.sabya.vending.application.query.dto.ProductCatalogDto;
import com.sabya.vending.domain.inventory.aggregate.SlotInventory;
import com.sabya.vending.domain.inventory.repository.ProductRepository;
import com.sabya.vending.domain.inventory.repository.SlotInventoryRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class GetProductBySlotQueryHandler {
    
    private final SlotInventoryRepository slotInventoryRepository;
    private final ProductRepository productRepository;
    
    @Cacheable(value = "slotInventory", key = "#query.slotId().value")
    public ProductCatalogDto.ProductCatalogItemDto handle(GetProductBySlotQuery query) {
        log.debug("Handling GetProductBySlotQuery for slot: {}", query.slotId());
        
        SlotInventory slot = slotInventoryRepository.findBySlotId(query.slotId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Slot not found: " + query.slotId()));
        
        String productName = productRepository.findById(slot.getProductId())
                .map(product -> product.getName())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Product not found: " + slot.getProductId()));
        
        return new ProductCatalogDto.ProductCatalogItemDto(
                slot.getSlotId(),
                slot.getProductId(),
                productName,
                productRepository.findById(slot.getProductId())
                        .map(product -> product.getPrice())
                        .orElseThrow(() -> new EntityNotFoundException(
                                "Product not found: " + slot.getProductId())),
                slot.getAvailableQuantity(),
                slot.getStatus()
        );
    }
}

