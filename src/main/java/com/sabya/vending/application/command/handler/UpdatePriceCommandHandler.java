package com.sabya.vending.application.command.handler;

import com.sabya.vending.application.command.dto.UpdatePriceCommand;
import com.sabya.vending.domain.inventory.aggregate.Product;
import com.sabya.vending.domain.inventory.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class UpdatePriceCommandHandler {
    
    private final ProductRepository productRepository;
    
    @Transactional
    public void handle(UpdatePriceCommand command) {
        log.debug("Handling UpdatePriceCommand for product: {}, new price: {}", 
                command.productId(), command.newPrice());
        
        Product product = productRepository.findById(command.productId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Product not found: " + command.productId()));
        
        Product updatedProduct = product.updatePrice(command.newPrice());
        
        productRepository.save(updatedProduct);
        
        log.info("Price updated for product: {} from {} to {}", 
                product.getName(), product.getPrice(), updatedProduct.getPrice());
    }
}

