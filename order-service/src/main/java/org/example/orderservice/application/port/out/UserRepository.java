package org.example.orderservice.application.port.out;

import org.example.orderservice.domain.model.entity.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

    void save(User user);

    Optional<User> findById(UUID id);

    List<User> findAll();

    void deleteById(UUID id);
}

