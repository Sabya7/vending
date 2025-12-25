package com.sabya.vending.domain.vending.aggregate;

import com.sabya.vending.domain.vending.event.ChangeReturned;
import com.sabya.vending.domain.vending.event.DomainEvent;
import com.sabya.vending.domain.vending.event.MoneyInserted;
import com.sabya.vending.domain.vending.event.ProductDispensed;
import com.sabya.vending.domain.vending.event.ProductSelected;
import com.sabya.vending.domain.vending.event.TransactionCompleted;
import com.sabya.vending.domain.vending.valueobject.Money;
import com.sabya.vending.domain.vending.valueobject.ProductId;
import com.sabya.vending.domain.vending.valueobject.SlotId;
import com.sabya.vending.domain.vending.valueobject.TransactionId;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
public class Transaction {
    private final TransactionId id;
    private final Money amountInserted;
    private final Money amountRequired;
    private final Money changeAmount;
    private final ProductId productId;
    private final SlotId slotId;
    private final TransactionStatus status;
    private final String failureReason;
    private final long version;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final List<DomainEvent> domainEvents;

    private Transaction(TransactionId id, Money amountInserted, Money amountRequired,
                        Money changeAmount, ProductId productId, SlotId slotId,
                        TransactionStatus status, String failureReason, long version,
                        Instant createdAt, Instant updatedAt, List<DomainEvent> domainEvents) {
        if (id == null) {
            throw new IllegalArgumentException("TransactionId cannot be null");
        }
        if (amountInserted == null) {
            throw new IllegalArgumentException("Amount inserted cannot be null");
        }
        if (status == null) {
            throw new IllegalArgumentException("Transaction status cannot be null");
        }
        this.id = id;
        this.amountInserted = amountInserted;
        this.amountRequired = amountRequired;
        this.changeAmount = changeAmount;
        this.productId = productId;
        this.slotId = slotId;
        this.status = status;
        this.failureReason = failureReason;
        this.version = version;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.domainEvents = domainEvents != null ? new ArrayList<>(domainEvents) : new ArrayList<>();
    }

    public static Transaction create(TransactionId id) {
        Instant now = Instant.now();
        return new Transaction(id, Money.ZERO, null, null, null, null,
                TransactionStatus.PENDING, null, 0, now, now, null);
    }

    public static Transaction of(TransactionId id, Money amountInserted, Money amountRequired,
                                 Money changeAmount, ProductId productId, SlotId slotId,
                                 TransactionStatus status, String failureReason, long version,
                                 Instant createdAt, Instant updatedAt) {
        return new Transaction(id, amountInserted, amountRequired, changeAmount,
                productId, slotId, status, failureReason, version,
                createdAt, updatedAt, null);
    }

    public List<DomainEvent> getDomainEvents() {
        return Collections.unmodifiableList(domainEvents);
    }

    public void clearDomainEvents() {
        domainEvents.clear();
    }

    public void addDomainEvent(DomainEvent event) {
        domainEvents.add(event);
    }

    public Transaction insertMoney(Money amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Amount cannot be null");
        }
        if (amount.isLessThan(Money.ZERO) || amount.equals(Money.ZERO)) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (status != TransactionStatus.PENDING && status != TransactionStatus.MONEY_INSERTED) {
            throw new IllegalStateException(
                    "Cannot insert money: transaction is in " + status + " state");
        }

        Money newAmountInserted = amountInserted.add(amount);
        TransactionStatus newStatus = newAmountInserted.isGreaterThan(Money.ZERO)
                ? TransactionStatus.MONEY_INSERTED
                : TransactionStatus.PENDING;

        Transaction updated = new Transaction(id, newAmountInserted, amountRequired, changeAmount,
                productId, slotId, newStatus, failureReason, version + 1,
                createdAt, Instant.now(), new ArrayList<>());
        
        updated.domainEvents.add(new MoneyInserted(
                id.getValue().toString(),
                amount,
                id
        ));
        
        return updated;
    }

    public Transaction selectProduct(ProductId productId, SlotId slotId, Money price) {
        if (productId == null) {
            throw new IllegalArgumentException("ProductId cannot be null");
        }
        if (slotId == null) {
            throw new IllegalArgumentException("SlotId cannot be null");
        }
        if (price == null) {
            throw new IllegalArgumentException("Price cannot be null");
        }
        if (price.isLessThan(Money.ZERO) || price.equals(Money.ZERO)) {
            throw new IllegalArgumentException("Price must be positive");
        }
        if (status != TransactionStatus.MONEY_INSERTED) {
            throw new IllegalStateException(
                    "Cannot select product: transaction is in " + status + " state");
        }
        if (amountInserted.equals(Money.ZERO)) {
            throw new IllegalStateException("Cannot select product: no money inserted");
        }

        Transaction updated = new Transaction(id, amountInserted, price, null, productId, slotId,
                TransactionStatus.PRODUCT_SELECTED, failureReason, version + 1,
                createdAt, Instant.now(), new ArrayList<>());
        
        updated.domainEvents.add(new ProductSelected(
                id.getValue().toString(),
                id,
                productId,
                slotId,
                price
        ));
        
        return updated;
    }

    public Transaction markValidating() {
        if (status != TransactionStatus.PRODUCT_SELECTED) {
            throw new IllegalStateException(
                    "Cannot mark validating: transaction is in " + status + " state");
        }

        return new Transaction(id, amountInserted, amountRequired, changeAmount,
                productId, slotId, TransactionStatus.VALIDATING, failureReason,
                version + 1, createdAt, Instant.now(), new ArrayList<>());
    }

    public Transaction markDispensing() {
        if (status != TransactionStatus.VALIDATING) {
            throw new IllegalStateException(
                    "Cannot mark dispensing: transaction is in " + status + " state");
        }
        if (!isAmountSufficient()) {
            throw new IllegalStateException("Cannot dispense: insufficient amount");
        }

        Transaction updated = new Transaction(id, amountInserted, amountRequired, changeAmount,
                productId, slotId, TransactionStatus.DISPENSING, failureReason,
                version + 1, createdAt, Instant.now(), new ArrayList<>());
        
        updated.domainEvents.add(new ProductDispensed(
                id.getValue().toString(),
                id,
                productId,
                slotId
        ));
        
        return updated;
    }

    public Transaction complete(Money changeAmount) {
        if (changeAmount == null) {
            throw new IllegalArgumentException("Change amount cannot be null");
        }
        if (changeAmount.isLessThan(Money.ZERO)) {
            throw new IllegalArgumentException("Change amount cannot be negative");
        }
        if (status != TransactionStatus.DISPENSING && status != TransactionStatus.RETURNING_CHANGE) {
            throw new IllegalStateException(
                    "Cannot complete: transaction is in " + status + " state");
        }

        Transaction updated = new Transaction(id, amountInserted, amountRequired, changeAmount,
                productId, slotId, TransactionStatus.COMPLETED, null,
                version + 1, createdAt, Instant.now(), new ArrayList<>());
        
        updated.domainEvents.add(new TransactionCompleted(
                id.getValue().toString(),
                id,
                productId,
                slotId,
                amountInserted,
                changeAmount
        ));
        
        return updated;
    }

    public Transaction cancel() {
        if (!canCancel()) {
            throw new IllegalStateException(
                    "Cannot cancel: transaction is in " + status + " state");
        }

        return new Transaction(id, amountInserted, amountRequired, null,
                productId, slotId, TransactionStatus.CANCELLED, null,
                version + 1, createdAt, Instant.now(), new ArrayList<>());
    }

    public Transaction fail(String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Failure reason cannot be null or blank");
        }
        if (status == TransactionStatus.COMPLETED || status == TransactionStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Cannot fail: transaction is already " + status);
        }

        return new Transaction(id, amountInserted, amountRequired, changeAmount,
                productId, slotId, TransactionStatus.FAILED, reason,
                version + 1, createdAt, Instant.now(), new ArrayList<>());
    }

    public Transaction markReturningChange() {
        if (status != TransactionStatus.DISPENSING) {
            throw new IllegalStateException(
                    "Cannot mark returning change: transaction is in " + status + " state");
        }

        Money calculatedChange = amountInserted.subtract(amountRequired);

        Transaction updated = new Transaction(id, amountInserted, amountRequired, calculatedChange,
                productId, slotId, TransactionStatus.RETURNING_CHANGE, failureReason,
                version + 1, createdAt, Instant.now(), new ArrayList<>());
        
        return updated;
    }

    public boolean canCancel() {
        return status == TransactionStatus.PENDING
                || status == TransactionStatus.MONEY_INSERTED
                || status == TransactionStatus.PRODUCT_SELECTED
                || status == TransactionStatus.VALIDATING;
    }

    public boolean isAmountSufficient() {
        if (amountRequired == null) {
            return false;
        }
        return amountInserted.isGreaterThanOrEqual(amountRequired);
    }

    public Money getRemainingAmountNeeded() {
        if (amountRequired == null) {
            return null;
        }
        if (isAmountSufficient()) {
            return Money.ZERO;
        }
        return amountRequired.subtract(amountInserted);
    }

    public boolean isCompleted() {
        return status == TransactionStatus.COMPLETED;
    }

    public boolean isFailed() {
        return status == TransactionStatus.FAILED;
    }

    public boolean isCancelled() {
        return status == TransactionStatus.CANCELLED;
    }
}