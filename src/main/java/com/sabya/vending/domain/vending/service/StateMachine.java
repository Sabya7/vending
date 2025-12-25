package com.sabya.vending.domain.vending.service;

import com.sabya.vending.domain.vending.aggregate.TransactionStatus;
import com.sabya.vending.domain.vending.aggregate.VendingMachineState;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.Set;

@Component
public class StateMachine {
    

    public boolean canTransitionMachineState(VendingMachineState currentState, 
                                             VendingMachineState newState, 
                                             String reason) {
        if (currentState == null || newState == null) {
            return false;
        }
        
        if (currentState == newState) {
            return true;
        }
        
        if (newState == VendingMachineState.OUT_OF_SERVICE && 
            (reason == null || reason.isBlank())) {
            return false;
        }
        
        return switch (currentState) {
            case IDLE -> newState == VendingMachineState.OUT_OF_SERVICE
                    || newState == VendingMachineState.MAINTENANCE;
            case OUT_OF_SERVICE -> newState == VendingMachineState.IDLE
                    || newState == VendingMachineState.MAINTENANCE;
            case MAINTENANCE -> newState == VendingMachineState.IDLE
                    || newState == VendingMachineState.OUT_OF_SERVICE;
        };
    }
    

    public boolean canTransitionTransactionStatus(TransactionStatus currentStatus, 
                                                  TransactionStatus newStatus) {
        if (currentStatus == null || newStatus == null) {
            return false;
        }
        
        if (currentStatus == newStatus) {
            return true;
        }
        
        Set<TransactionStatus> finalStates = EnumSet.of(
                TransactionStatus.COMPLETED, 
                TransactionStatus.FAILED, 
                TransactionStatus.CANCELLED
        );
        
        if (finalStates.contains(currentStatus)) {
            return false;
        }
        
        return switch (currentStatus) {
            case PENDING -> newStatus == TransactionStatus.MONEY_INSERTED
                    || newStatus == TransactionStatus.CANCELLED;
            case MONEY_INSERTED -> newStatus == TransactionStatus.PRODUCT_SELECTED
                    || newStatus == TransactionStatus.CANCELLED;
            case PRODUCT_SELECTED -> newStatus == TransactionStatus.VALIDATING
                    || newStatus == TransactionStatus.CANCELLED;
            case VALIDATING -> newStatus == TransactionStatus.DISPENSING
                    || newStatus == TransactionStatus.FAILED;
            case DISPENSING -> newStatus == TransactionStatus.RETURNING_CHANGE
                    || newStatus == TransactionStatus.COMPLETED
                    || newStatus == TransactionStatus.FAILED;
            case RETURNING_CHANGE -> newStatus == TransactionStatus.COMPLETED
                    || newStatus == TransactionStatus.FAILED;
            default -> false;
        };
    }
    

    public Set<VendingMachineState> getValidMachineStateTransitions(VendingMachineState currentState) {
        if (currentState == null) {
            return Set.of();
        }
        
        return switch (currentState) {
            case IDLE -> EnumSet.of(VendingMachineState.OUT_OF_SERVICE, VendingMachineState.MAINTENANCE);
            case OUT_OF_SERVICE -> EnumSet.of(VendingMachineState.IDLE, VendingMachineState.MAINTENANCE);
            case MAINTENANCE -> EnumSet.of(VendingMachineState.IDLE, VendingMachineState.OUT_OF_SERVICE);
        };
    }
    

    public Set<TransactionStatus> getValidTransactionStatusTransitions(TransactionStatus currentStatus) {
        if (currentStatus == null) {
            return Set.of();
        }
        
        Set<TransactionStatus> finalStates = EnumSet.of(
                TransactionStatus.COMPLETED, 
                TransactionStatus.FAILED, 
                TransactionStatus.CANCELLED
        );
        
        if (finalStates.contains(currentStatus)) {
            return Set.of();
        }
        
        return switch (currentStatus) {
            case PENDING -> EnumSet.of(TransactionStatus.MONEY_INSERTED, TransactionStatus.CANCELLED);
            case MONEY_INSERTED -> EnumSet.of(TransactionStatus.PRODUCT_SELECTED, TransactionStatus.CANCELLED);
            case PRODUCT_SELECTED -> EnumSet.of(TransactionStatus.VALIDATING, TransactionStatus.CANCELLED);
            case VALIDATING -> EnumSet.of(TransactionStatus.DISPENSING, TransactionStatus.FAILED);
            case DISPENSING -> EnumSet.of(TransactionStatus.RETURNING_CHANGE, TransactionStatus.COMPLETED, TransactionStatus.FAILED);
            case RETURNING_CHANGE -> EnumSet.of(TransactionStatus.COMPLETED, TransactionStatus.FAILED);
            default -> Set.of();
        };
    }
    

    public boolean canAcceptTransactions(VendingMachineState state) {
        return state == VendingMachineState.IDLE;
    }
    

    public boolean canCancelTransaction(TransactionStatus status) {
        return status == TransactionStatus.PENDING
                || status == TransactionStatus.MONEY_INSERTED
                || status == TransactionStatus.PRODUCT_SELECTED
                || status == TransactionStatus.VALIDATING;
    }
}

