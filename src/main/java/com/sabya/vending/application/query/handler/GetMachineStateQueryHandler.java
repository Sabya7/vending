package com.sabya.vending.application.query.handler;

import com.sabya.vending.application.query.GetMachineStateQuery;
import com.sabya.vending.application.query.dto.MachineStateDto;
import com.sabya.vending.domain.vending.aggregate.MachineState;
import com.sabya.vending.domain.vending.repository.MachineStateRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class GetMachineStateQueryHandler {
    
    private final MachineStateRepository machineStateRepository;
    
    public MachineStateDto handle(GetMachineStateQuery query) {
        log.debug("Handling GetMachineStateQuery");
        
        MachineState machineState = machineStateRepository.findMachineState()
                .orElseThrow(() -> new EntityNotFoundException("Machine state not found"));
        
        return new MachineStateDto(
                machineState.getCurrentState(),
                machineState.getPreviousState(),
                machineState.getReason(),
                machineState.getLastStateChange()
        );
    }
}

