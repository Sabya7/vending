package com.sabya.vending.domain.inventory.repository;

import com.sabya.vending.domain.inventory.aggregate.Product;
import com.sabya.vending.domain.vending.valueobject.ProductId;

import java.util.Optional;

public interface ProductRepository {
    Optional<Product> findById(ProductId id);
    Product save(Product product);
    void delete(ProductId id);
}
