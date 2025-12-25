package com.sabya.vending.application.query.handler;

import com.sabya.vending.application.query.GetTransactionHistoryQuery;
import com.sabya.vending.application.query.dto.TransactionHistoryDto;
import com.sabya.vending.domain.vending.valueobject.ProductId;
import com.sabya.vending.domain.vending.valueobject.SlotId;
import com.sabya.vending.domain.vending.valueobject.TransactionId;
import com.sabya.vending.infrastructure.persistence.entity.TransactionEntity;
import com.sabya.vending.infrastructure.persistence.repository.JpaTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class GetTransactionHistoryQueryHandler {
    
    private final JpaTransactionRepository jpaRepository;
    
    public TransactionHistoryDto handle(GetTransactionHistoryQuery query) {
        log.debug("Handling GetTransactionHistoryQuery: page={}, size={}, statusFilter={}", 
                query.pageNumber(), query.pageSize(), query.statusFilter());
        
        Pageable pageable = PageRequest.of(
                query.pageNumber(), 
                query.pageSize(), 
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        
        Page<TransactionEntity> page;
        if (query.statusFilter().isPresent()) {
            List<TransactionEntity> allByStatus = jpaRepository.findByStatus(query.statusFilter().get());
            int start = query.pageNumber() * query.pageSize();
            List<TransactionEntity> pagedList = allByStatus.stream()
                    .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                    .skip(start)
                    .limit(query.pageSize())
                    .collect(Collectors.toList());
            
            page = new org.springframework.data.domain.PageImpl<>(
                    pagedList, 
                    pageable, 
                    allByStatus.size()
            );
        } else {
            page = jpaRepository.findAll(pageable);
        }
        
        List<TransactionHistoryDto.TransactionItemDto> transactions = page.getContent().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
        
        return new TransactionHistoryDto(
                transactions,
                (int) page.getTotalElements(),
                query.pageNumber(),
                query.pageSize(),
                page.hasNext()
        );
    }
    
    private TransactionHistoryDto.TransactionItemDto toDto(TransactionEntity entity) {
        return new TransactionHistoryDto.TransactionItemDto(
                TransactionId.of(entity.getId()),
                com.sabya.vending.domain.vending.valueobject.Money.of(entity.getAmountInsertedPaise()),
                entity.getAmountRequiredPaise() != null
                        ? com.sabya.vending.domain.vending.valueobject.Money.of(entity.getAmountRequiredPaise())
                        : null,
                entity.getChangeAmountPaise() != null
                        ? com.sabya.vending.domain.vending.valueobject.Money.of(entity.getChangeAmountPaise())
                        : null,
                entity.getProductId() != null ? ProductId.of(entity.getProductId()) : null,
                entity.getSlotId() != null ? SlotId.of(entity.getSlotId()) : null,
                entity.getStatus(),
                entity.getFailureReason(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}

