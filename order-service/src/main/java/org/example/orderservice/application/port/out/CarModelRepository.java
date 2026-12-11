package org.example.orderservice.application.port.out;

import java.util.UUID;

public interface CarModelRepository {

    boolean existsById(UUID id);
}
