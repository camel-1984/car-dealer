package org.example.orderservice.application.port.out;

import java.util.UUID;

public interface CarPartRepository {

    boolean existsById(UUID id);
}
