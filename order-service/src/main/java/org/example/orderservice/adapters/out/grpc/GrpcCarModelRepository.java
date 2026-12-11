package org.example.orderservice.adapters.out.grpc;

import org.example.orderservice.application.port.out.CarModelRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public class GrpcCarModelRepository implements CarModelRepository {

    @Override
    public boolean existsById(UUID id) {
        // TODO: Implement proper check via gRPC when storage-service supports it
        return true;
    }
}
