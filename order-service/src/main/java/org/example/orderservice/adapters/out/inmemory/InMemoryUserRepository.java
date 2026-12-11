package org.example.orderservice.adapters.out.inmemory;

import org.example.orderservice.domain.exception.DomainValidationException;
import org.example.orderservice.domain.model.entity.User;
import org.example.orderservice.application.port.out.UserRepository;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class InMemoryUserRepository implements UserRepository {

    private final Map<UUID, User> storage = new HashMap<>();

    @Override
    public void save(User user) {
        if (user == null) {
            throw new DomainValidationException("User cannot be null");
        }
        storage.put(user.getId(), user);
    }

    @Override
    public Optional<User> findById(UUID id) {
        Objects.requireNonNull(id, "id is null");
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<User> findAll() {
        return storage.values().stream().toList();
    }

    @Override
    public void deleteById(UUID id) {
        if (id == null) {
            throw new DomainValidationException("User id cannot be null");
        }
        storage.remove(id);
    }
}
