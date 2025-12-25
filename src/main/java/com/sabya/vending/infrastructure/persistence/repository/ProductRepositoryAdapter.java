package com.sabya.vending.infrastructure.persistence.repository;

import com.sabya.vending.domain.inventory.aggregate.Product;
import com.sabya.vending.domain.inventory.repository.ProductRepository;
import com.sabya.vending.domain.vending.valueobject.Money;
import com.sabya.vending.domain.vending.valueobject.ProductId;
import com.sabya.vending.infrastructure.persistence.entity.ProductEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProductRepositoryAdapter implements ProductRepository {

    private final JpaProductRepository jpaRepository;

    @Override
    @Cacheable(value = "products", key = "#id.value")
    public Optional<Product> findById(ProductId id) {
        return jpaRepository.findById(id.getValue())
                .map(this::toDomain);
    }

    @Override
    @CacheEvict(value = {"products", "productCatalog"}, 
                key = "#product.id.value",
                allEntries = true)
    public Product save(Product product) {
        try {
            ProductEntity entity = toEntity(product);
            ProductEntity saved = jpaRepository.save(entity);
            return toDomain(saved);
        } catch (org.springframework.dao.OptimisticLockingFailureException e) {
            throw new OptimisticLockingFailureException(
                    "Product was modified by another transaction", e);
        }
    }

    @Override
    @CacheEvict(value = {"products", "productCatalog"}, 
                key = "#id.value",
                allEntries = true)
    public void delete(ProductId id) {
        jpaRepository.deleteById(id.getValue());
    }

    private ProductEntity toEntity(Product aggregate) {
        return ProductEntity.builder()
                .id(aggregate.getId().getValue())
                .name(aggregate.getName())
                .priceInPaise(aggregate.getPrice().getAmountInPaise())
                .version(aggregate.getVersion())
                .build();
    }

    private Product toDomain(ProductEntity entity) {
        return Product.of(
                ProductId.of(entity.getId()),
                entity.getName(),
                Money.of(entity.getPriceInPaise()),
                entity.getVersion()
        );
    }
}