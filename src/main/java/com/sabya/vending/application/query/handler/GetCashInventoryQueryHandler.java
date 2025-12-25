package com.sabya.vending.application.query.handler;

import com.sabya.vending.application.query.GetCashInventoryQuery;
import com.sabya.vending.application.query.dto.CashInventoryDto;
import com.sabya.vending.domain.cash.aggregate.CashInventory;
import com.sabya.vending.domain.cash.repository.CashInventoryRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class GetCashInventoryQueryHandler {
    
    private final CashInventoryRepository cashInventoryRepository;
    
    public CashInventoryDto handle(GetCashInventoryQuery query) {
        log.debug("Handling GetCashInventoryQuery");
        
        CashInventory cashInventory = cashInventoryRepository.findCashInventory()
                .orElseThrow(() -> new EntityNotFoundException("Cash inventory not found"));
        
        return new CashInventoryDto(
                cashInventory.getDenominations(),
                cashInventory.getTotalValue()
        );
    }
}

