package com.sabya.vending.presentation.rest;

import com.sabya.vending.application.command.dto.CreateTransactionCommand;
import com.sabya.vending.application.command.dto.InsertMoneyCommand;
import com.sabya.vending.application.command.dto.SelectProductCommand;
import com.sabya.vending.application.command.dto.CancelTransactionCommand;
import com.sabya.vending.application.command.dto.ProcessTransactionCommand;
import com.sabya.vending.application.command.handler.*;
import com.sabya.vending.application.query.GetProductCatalogQuery;
import com.sabya.vending.application.query.handler.GetProductCatalogQueryHandler;
import com.sabya.vending.application.query.handler.GetProductBySlotQueryHandler;
import com.sabya.vending.domain.vending.aggregate.Transaction;
import com.sabya.vending.domain.vending.valueobject.Denomination;
import com.sabya.vending.domain.vending.valueobject.Money;
import com.sabya.vending.domain.vending.valueobject.SlotId;
import com.sabya.vending.domain.vending.valueobject.TransactionId;
import com.sabya.vending.presentation.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api")
@Tag(name = "Customer API", description = "Customer-facing endpoints for vending machine operations")
@RequiredArgsConstructor
@Slf4j
public class CustomerController {
    
    private final GetProductCatalogQueryHandler getProductCatalogQueryHandler;
    private final GetProductBySlotQueryHandler getProductBySlotQueryHandler;
    private final CreateTransactionCommandHandler createTransactionCommandHandler;
    private final InsertMoneyCommandHandler insertMoneyCommandHandler;
    private final SelectProductCommandHandler selectProductCommandHandler;
    private final ProcessTransactionCommandHandler processTransactionCommandHandler;
    private final CancelTransactionCommandHandler cancelTransactionCommandHandler;
    private final com.sabya.vending.domain.vending.repository.TransactionRepository transactionRepository;
    
    @GetMapping("/products")
    @Operation(summary = "Get product catalog", description = "Returns the complete product catalog with availability")
    public ResponseEntity<ApiResponse<com.sabya.vending.application.query.dto.ProductCatalogDto>> getProductCatalog() {
        log.debug("GET /api/products");
        com.sabya.vending.application.query.dto.ProductCatalogDto catalog = 
                getProductCatalogQueryHandler.handle(new com.sabya.vending.application.query.GetProductCatalogQuery());
        return ResponseEntity.ok(ApiResponse.success(catalog));
    }
    
    @GetMapping("/products/{slotId}")
    @Operation(summary = "Get product by slot", description = "Returns product information for a specific slot")
    public ResponseEntity<ApiResponse<com.sabya.vending.application.query.dto.ProductCatalogDto.ProductCatalogItemDto>> 
            getProductBySlot(@PathVariable String slotId) {
        log.debug("GET /api/products/{}", slotId);
        com.sabya.vending.application.query.dto.ProductCatalogDto.ProductCatalogItemDto product = 
                getProductBySlotQueryHandler.handle(
                        new com.sabya.vending.application.query.GetProductBySlotQuery(SlotId.of(slotId)));
        return ResponseEntity.ok(ApiResponse.success(product));
    }
    
    @PostMapping("/transactions")
    @Operation(summary = "Create transaction", description = "Creates a new transaction and optionally inserts initial money")
    public ResponseEntity<ApiResponse<TransactionResponse>> createTransaction(
            @Valid @RequestBody(required = false) CreateTransactionRequest request) {
        log.debug("POST /api/transactions");
        
        TransactionId transactionId = TransactionId.generate();
        Transaction transaction = createTransactionCommandHandler.handle(
                new CreateTransactionCommand(transactionId));
        
        if (request != null && request.denomination() != null && request.quantity() > 0) {
            Denomination denomination = Denomination.valueOf(request.denomination());
            Money amount = denomination.toMoney().multiply(request.quantity());
            insertMoneyCommandHandler.handle(
                    new InsertMoneyCommand(transactionId, amount, denomination));
            transaction = transactionRepository.findById(transactionId)
                    .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException(
                            "Transaction not found: " + transactionId));
        }
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Transaction created", toTransactionResponse(transaction)));
    }
    
    @PostMapping("/transactions/{id}/money")
    @Operation(summary = "Insert money", description = "Inserts money into an existing transaction")
    public ResponseEntity<ApiResponse<TransactionResponse>> insertMoney(
            @PathVariable String id,
            @Valid @RequestBody InsertMoneyRequest request) {
        log.debug("POST /api/transactions/{}/money", id);
        
        TransactionId transactionId = TransactionId.of(UUID.fromString(id));
        Denomination denomination = Denomination.valueOf(request.denomination());
        Money amount = denomination.toMoney().multiply(request.quantity());
        
        insertMoneyCommandHandler.handle(
                new InsertMoneyCommand(transactionId, amount, denomination));
        
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException(
                        "Transaction not found: " + transactionId));
        
        return ResponseEntity.ok(ApiResponse.success("Money inserted", toTransactionResponse(transaction)));
    }
    
    @PostMapping("/transactions/{id}/select-product")
    @Operation(summary = "Select product", description = "Selects a product for the transaction")
    public ResponseEntity<ApiResponse<TransactionResponse>> selectProduct(
            @PathVariable String id,
            @Valid @RequestBody SelectProductRequest request) {
        log.debug("POST /api/transactions/{}/select-product", id);
        
        TransactionId transactionId = TransactionId.of(UUID.fromString(id));
        SlotId slotId = SlotId.of(request.slotId());
        
        selectProductCommandHandler.handle(
                new SelectProductCommand(transactionId, slotId));
        
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException(
                        "Transaction not found: " + transactionId));
        
        return ResponseEntity.ok(ApiResponse.success("Product selected", toTransactionResponse(transaction)));
    }
    
    @PostMapping("/transactions/{id}/process")
    @Operation(summary = "Process transaction", description = "Processes the transaction (validates, dispenses, returns change)")
    public ResponseEntity<ApiResponse<TransactionResponse>> processTransaction(
            @PathVariable String id) {
        log.debug("POST /api/transactions/{}/process", id);
        
        TransactionId transactionId = TransactionId.of(UUID.fromString(id));
        processTransactionCommandHandler.handle(
                new ProcessTransactionCommand(transactionId));
        
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException(
                        "Transaction not found: " + transactionId));
        
        return ResponseEntity.ok(ApiResponse.success("Transaction processed", toTransactionResponse(transaction)));
    }
    
    @PostMapping("/transactions/{id}/cancel")
    @Operation(summary = "Cancel transaction", description = "Cancels the transaction and returns all inserted money")
    public ResponseEntity<ApiResponse<Void>> cancelTransaction(
            @PathVariable String id) {
        log.debug("POST /api/transactions/{}/cancel", id);
        
        TransactionId transactionId = TransactionId.of(UUID.fromString(id));
        cancelTransactionCommandHandler.handle(
                new CancelTransactionCommand(transactionId));
        
        return ResponseEntity.ok(ApiResponse.success("Transaction cancelled", null));
    }
    
    @GetMapping("/transactions/{id}")
    @Operation(summary = "Get transaction status", description = "Returns the current status of a transaction")
    public ResponseEntity<ApiResponse<TransactionResponse>> getTransaction(
            @PathVariable String id) {
        log.debug("GET /api/transactions/{}", id);
        
        TransactionId transactionId = TransactionId.of(UUID.fromString(id));
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException(
                        "Transaction not found: " + transactionId));
        
        return ResponseEntity.ok(ApiResponse.success("Transaction status retrieved", toTransactionResponse(transaction)));
    }
    
    private TransactionResponse toTransactionResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId().getValue().toString(),
                transaction.getAmountInserted(),
                transaction.getAmountRequired(),
                transaction.getChangeAmount(),
                transaction.getProductId() != null ? transaction.getProductId().getValue().toString() : null,
                transaction.getSlotId() != null ? transaction.getSlotId().getValue() : null,
                transaction.getStatus(),
                transaction.getFailureReason(),
                transaction.getCreatedAt(),
                transaction.getUpdatedAt()
        );
    }
}

