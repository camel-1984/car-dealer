package org.example.storageservice.adapters.out.inmemory;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import org.example.storageservice.application.port.out.CarPartRepository;
import org.example.storageservice.domain.exception.DomainValidationException;
import org.example.storageservice.domain.model.entity.CarPart;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class InMemoryPartRepository implements CarPartRepository {

    private final Map<UUID, CarPart> storage = new HashMap<>();

        @Override
        public void save(CarPart carPart) {
            if (carPart == null) {
                throw new DomainValidationException("CarPart cannot be null");
            }
            storage.put(carPart.getId(), carPart);
        }

        @Override
        public Optional<CarPart> findById(UUID id) {
            Objects.requireNonNull(id, "CarPart id cannot be null");
            return Optional.ofNullable(storage.get(id));
        }

        @Override
        public List<CarPart> findAll() {
            return storage.values().stream().toList();
        }

        @Override
        public void deleteById(UUID id) {
            if (id == null) {
                throw new DomainValidationException("CarPart id cannot be null");
            }
            storage.remove(id);
        }
}
