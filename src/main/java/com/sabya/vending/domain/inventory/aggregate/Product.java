package com.sabya.vending.domain.inventory.aggregate;

import com.sabya.vending.domain.vending.valueobject.Money;
import com.sabya.vending.domain.vending.valueobject.ProductId;
import lombok.Getter;

@Getter
public class Product {
    private final ProductId id;
    private final String name;
    private final Money price;
    private final long version;

    private Product(ProductId id, String name, Money price, long version) {
        if (id == null) {
            throw new IllegalArgumentException("ProductId cannot be null");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be null or blank");
        }
        if (price == null) {
            throw new IllegalArgumentException("Product price cannot be null");
        }
        if (price.isLessThan(Money.ZERO) || price.equals(Money.ZERO)) {
            throw new IllegalArgumentException("Product price must be positive");
        }
        this.id = id;
        this.name = name;
        this.price = price;
        this.version = version;
    }

    public static Product create(ProductId id, String name, Money price) {
        return new Product(id, name, price, 0);
    }

    public static Product of(ProductId id, String name, Money price, long version) {
        return new Product(id, name, price, version);
    }

    public Product updatePrice(Money newPrice) {
        if (newPrice == null) {
            throw new IllegalArgumentException("Price cannot be null");
        }
        if (newPrice.isLessThan(Money.ZERO) || newPrice.equals(Money.ZERO)) {
            throw new IllegalArgumentException("Price must be positive");
        }
        return new Product(id, name, newPrice, version + 1);
    }

    public Product updateName(String newName) {
        if (newName == null || newName.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be null or blank");
        }
        return new Product(id, newName, price, version + 1);
    }
}