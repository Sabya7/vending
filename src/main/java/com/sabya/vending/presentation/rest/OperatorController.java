package com.sabya.vending.presentation.rest;

import com.sabya.vending.application.command.dto.*;
import com.sabya.vending.application.command.handler.*;
import com.sabya.vending.application.query.GetCashInventoryQuery;
import com.sabya.vending.application.query.GetProductCatalogQuery;
import com.sabya.vending.application.query.handler.GetCashInventoryQueryHandler;
import com.sabya.vending.application.query.handler.GetProductCatalogQueryHandler;
import com.sabya.vending.domain.vending.valueobject.Denomination;
import com.sabya.vending.domain.vending.valueobject.Money;
import com.sabya.vending.domain.vending.valueobject.ProductId;
import com.sabya.vending.domain.vending.valueobject.SlotId;
import com.sabya.vending.presentation.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/operator")
@Tag(name = "Operator API", description = "Operator endpoints for inventory, cash, and maintenance operations")
@RequiredArgsConstructor
@Slf4j
public class OperatorController {
    
    private final GetProductCatalogQueryHandler getProductCatalogQueryHandler;
    private final GetCashInventoryQueryHandler getCashInventoryQueryHandler;
    private final RestockProductCommandHandler restockProductCommandHandler;
    private final UpdatePriceCommandHandler updatePriceCommandHandler;
    private final AddCashCommandHandler addCashCommandHandler;
    private final RemoveCashCommandHandler removeCashCommandHandler;
    private final MarkSlotFaultyCommandHandler markSlotFaultyCommandHandler;
    private final ResetFaultCommandHandler resetFaultCommandHandler;
    
    @GetMapping("/products")
    @Operation(summary = "Get inventory", description = "Returns the complete product inventory with quantities")
    public ResponseEntity<ApiResponse<com.sabya.vending.application.query.dto.ProductCatalogDto>> getInventory() {
        log.debug("GET /api/operator/products");
        com.sabya.vending.application.query.dto.ProductCatalogDto catalog = 
                getProductCatalogQueryHandler.handle(new GetProductCatalogQuery());
        return ResponseEntity.ok(ApiResponse.success(catalog));
    }
    
    @PostMapping("/products/{slotId}/restock")
    @Operation(summary = "Restock product", description = "Adds quantity to a product in a specific slot")
    public ResponseEntity<ApiResponse<Void>> restockProduct(
            @PathVariable String slotId,
            @Valid @RequestBody RestockProductRequest request) {
        log.debug("POST /api/operator/products/{}/restock", slotId);
        
        restockProductCommandHandler.handle(new RestockProductCommand(
                SlotId.of(slotId),
                ProductId.of(UUID.fromString(request.productId())),
                request.quantity()
        ));
        
        return ResponseEntity.ok(ApiResponse.success("Product restocked successfully", null));
    }
    
    @PutMapping("/products/{productId}/price")
    @Operation(summary = "Update product price", description = "Updates the price of a product")
    public ResponseEntity<ApiResponse<Void>> updatePrice(
            @PathVariable String productId,
            @Valid @RequestBody UpdatePriceRequest request) {
        log.debug("PUT /api/operator/products/{}/price", productId);
        
        updatePriceCommandHandler.handle(new UpdatePriceCommand(
                ProductId.of(UUID.fromString(productId)),
                Money.of(request.priceInPaise())
        ));
        
        return ResponseEntity.ok(ApiResponse.success("Price updated successfully", null));
    }
    
    @GetMapping("/cash")
    @Operation(summary = "Get cash inventory", description = "Returns the current cash inventory by denomination")
    public ResponseEntity<ApiResponse<com.sabya.vending.application.query.dto.CashInventoryDto>> getCashInventory() {
        log.debug("GET /api/operator/cash");
        com.sabya.vending.application.query.dto.CashInventoryDto cashInventory = 
                getCashInventoryQueryHandler.handle(new GetCashInventoryQuery());
        return ResponseEntity.ok(ApiResponse.success(cashInventory));
    }
    
    @PostMapping("/cash")
    @Operation(summary = "Add cash", description = "Adds cash to the inventory")
    public ResponseEntity<ApiResponse<Void>> addCash(
            @Valid @RequestBody AddCashRequest request) {
        log.debug("POST /api/operator/cash");
        
        Denomination denomination = Denomination.valueOf(request.denomination());
        addCashCommandHandler.handle(new AddCashCommand(
                denomination,
                request.quantity()
        ));
        
        return ResponseEntity.ok(ApiResponse.success("Cash added successfully", null));
    }
    
    @DeleteMapping("/cash")
    @Operation(summary = "Remove cash", description = "Removes cash from the inventory")
    public ResponseEntity<ApiResponse<Void>> removeCash(
            @Valid @RequestBody RemoveCashRequest request) {
        log.debug("DELETE /api/operator/cash");
        
        Denomination denomination = Denomination.valueOf(request.denomination());
        removeCashCommandHandler.handle(new RemoveCashCommand(
                denomination,
                request.quantity()
        ));
        
        return ResponseEntity.ok(ApiResponse.success("Cash removed successfully", null));
    }
    
    @PostMapping("/slots/{slotId}/mark-faulty")
    @Operation(summary = "Mark slot faulty", description = "Marks a slot as faulty with a reason")
    public ResponseEntity<ApiResponse<Void>> markSlotFaulty(
            @PathVariable String slotId,
            @Valid @RequestBody MarkSlotFaultyRequest request) {
        log.debug("POST /api/operator/slots/{}/mark-faulty", slotId);
        
        markSlotFaultyCommandHandler.handle(new MarkSlotFaultyCommand(
                SlotId.of(slotId),
                request.reason()
        ));
        
        return ResponseEntity.ok(ApiResponse.success("Slot marked as faulty", null));
    }
    
    @PostMapping("/slots/{slotId}/reset")
    @Operation(summary = "Reset slot fault", description = "Resets a slot from faulty status to active")
    public ResponseEntity<ApiResponse<Void>> resetFault(
            @PathVariable String slotId) {
        log.debug("POST /api/operator/slots/{}/reset", slotId);
        
        resetFaultCommandHandler.handle(new ResetFaultCommand(
                SlotId.of(slotId)
        ));
        
        return ResponseEntity.ok(ApiResponse.success("Slot fault reset successfully", null));
    }
}

