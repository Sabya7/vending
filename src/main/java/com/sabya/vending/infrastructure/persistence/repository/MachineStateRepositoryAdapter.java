package com.sabya.vending.infrastructure.persistence.repository;

import com.sabya.vending.domain.vending.aggregate.MachineState;
import com.sabya.vending.domain.vending.repository.MachineStateRepository;
import com.sabya.vending.infrastructure.persistence.entity.MachineStateEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class MachineStateRepositoryAdapter implements MachineStateRepository {

    private final JpaMachineStateRepository jpaRepository;

    @Override
    public Optional<MachineState> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(this::toDomain);
    }

    @Override
    public MachineState save(MachineState machineState) {
        try {
            MachineStateEntity entity = toEntity(machineState);
            MachineStateEntity saved = jpaRepository.save(entity);
            return toDomain(saved);
        } catch (org.springframework.dao.OptimisticLockingFailureException e) {
            throw new OptimisticLockingFailureException(
                    "Machine state was modified by another transaction", e);
        }
    }

    @Override
    public void delete(UUID id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public Optional<MachineState> findMachineState() {
        UUID defaultId = UUID.fromString("00000000-0000-0000-0000-000000000002");
        return findById(defaultId);
    }

    private MachineStateEntity toEntity(MachineState aggregate) {
        return MachineStateEntity.builder()
                .id(aggregate.getId())
                .currentState(aggregate.getCurrentState())
                .previousState(aggregate.getPreviousState())
                .reason(aggregate.getReason())
                .version(aggregate.getVersion())
                .build();
    }

    private MachineState toDomain(MachineStateEntity entity) {
        return MachineState.of(
                entity.getId(),
                entity.getCurrentState(),
                entity.getPreviousState(),
                entity.getReason(),
                entity.getVersion(),
                entity.getLastStateChange()
        );
    }
}