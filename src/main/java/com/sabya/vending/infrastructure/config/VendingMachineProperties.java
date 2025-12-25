package com.sabya.vending.infrastructure.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;


@Configuration
@ConfigurationProperties(prefix = "vending.machine")
@Data
public class VendingMachineProperties {
    

    private int transactionTimeoutSeconds = 60;

    private int lowStockThreshold = 5;

    private long minChangeReserve = 1000;
}

