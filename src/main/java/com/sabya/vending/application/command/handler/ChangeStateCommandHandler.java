package com.sabya.vending.application.command.handler;

import com.sabya.vending.application.command.dto.ChangeStateCommand;
import com.sabya.vending.domain.vending.aggregate.MachineState;
import com.sabya.vending.domain.vending.aggregate.VendingMachineState;
import com.sabya.vending.domain.vending.event.StateChanged;
import com.sabya.vending.domain.vending.repository.MachineStateRepository;
import com.sabya.vending.infrastructure.event.OutboxEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class ChangeStateCommandHandler {
    
    private final MachineStateRepository machineStateRepository;
    private final OutboxEventPublisher outboxEventPublisher;
    
    @Transactional
    public void handle(ChangeStateCommand command) {
        log.debug("Handling ChangeStateCommand: {}", command.newState());
        
        MachineState currentState = machineStateRepository.findMachineState()
                .orElseGet(() -> {
                    UUID defaultId = UUID.fromString("00000000-0000-0000-0000-000000000002");
                    MachineState initialState = MachineState.create(defaultId);
                    machineStateRepository.save(initialState);
                    log.info("Created initial machine state: {}", initialState.getCurrentState());
                    return initialState;
                });
        
        String oldStateName = currentState.getCurrentState().name();
        String reason = command.reason();
        
        MachineState newState;
        if (command.newState() == VendingMachineState.OUT_OF_SERVICE) {
            if (reason == null || reason.isBlank()) {
                throw new IllegalArgumentException(
                        "Reason is required when transitioning to OUT_OF_SERVICE");
            }
            newState = currentState.transitionTo(command.newState(), reason);
        } else {
            newState = currentState.transitionTo(command.newState(), reason);
        }
        
        machineStateRepository.save(newState);
        
        StateChanged event = new StateChanged(
                newState.getId().toString(),
                oldStateName,
                newState.getCurrentState().name(),
                newState.getId().toString()
        );
        outboxEventPublisher.saveToOutbox(event);
        
        log.info("Machine state changed from {} to {}: {}", 
                oldStateName, newState.getCurrentState().name(), reason);
    }
}

