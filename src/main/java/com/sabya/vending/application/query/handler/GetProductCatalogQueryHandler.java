package com.sabya.vending.application.query.handler;

import com.sabya.vending.application.query.GetProductCatalogQuery;
import com.sabya.vending.application.query.dto.ProductCatalogDto;
import com.sabya.vending.domain.inventory.aggregate.Product;
import com.sabya.vending.domain.inventory.aggregate.SlotInventory;
import com.sabya.vending.domain.inventory.repository.ProductRepository;
import com.sabya.vending.domain.inventory.repository.SlotInventoryRepository;
import com.sabya.vending.domain.vending.valueobject.ProductId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class GetProductCatalogQueryHandler {
    
    private final SlotInventoryRepository slotInventoryRepository;
    private final ProductRepository productRepository;
    
    @Cacheable(value = "productCatalog", key = "'catalog'")
    public ProductCatalogDto handle(GetProductCatalogQuery query) {
        log.debug("Handling GetProductCatalogQuery");
        
        List<SlotInventory> slots = slotInventoryRepository.findAll();
        
        Map<ProductId, Product> productMap = slots.stream()
                .map(SlotInventory::getProductId)
                .distinct()
                .map(productRepository::findById)
                .filter(java.util.Optional::isPresent)
                .map(java.util.Optional::get)
                .collect(Collectors.toMap(
                        com.sabya.vending.domain.inventory.aggregate.Product::getId,
                        product -> product
                ));
        
        List<ProductCatalogDto.ProductCatalogItemDto> items = slots.stream()
                .filter(slot -> productMap.containsKey(slot.getProductId()))
                .map(slot -> {
                    com.sabya.vending.domain.inventory.aggregate.Product product = productMap.get(slot.getProductId());
                    return new ProductCatalogDto.ProductCatalogItemDto(
                            slot.getSlotId(),
                            slot.getProductId(),
                            product.getName(),
                            product.getPrice(),
                            slot.getAvailableQuantity(),
                            slot.getStatus()
                    );
                })
                .collect(Collectors.toList());
        
        log.debug("Returning product catalog with {} items", items.size());
        return new ProductCatalogDto(items);
    }
}

