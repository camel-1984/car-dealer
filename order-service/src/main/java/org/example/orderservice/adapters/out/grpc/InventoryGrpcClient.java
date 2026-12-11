package org.example.orderservice.adapters.out.grpc;

import com.google.protobuf.Empty;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.example.grpc.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@lombok.extern.slf4j.Slf4j
public class InventoryGrpcClient {

    @GrpcClient("storage-service")
    private InventoryServiceGrpc.InventoryServiceBlockingStub inventoryServiceStub;

    public List<CarResponse> getAvailableCars() {
        log.info("Sending gRPC request to get all available cars from storage-service");
        CarListResponse response = inventoryServiceStub.getAvailableCars(Empty.newBuilder().build());
        return response.getCarsList();
    }

    public Optional<CarResponse> getCarById(String id) {
        log.info("Sending gRPC request to get car by id: {} from storage-service", id);
        try {
            CarResponse response = inventoryServiceStub.getCarById(GetCarRequest.newBuilder().setId(id).build());
            return Optional.of(response);
        } catch (io.grpc.StatusRuntimeException e) {
            if (e.getStatus().getCode() == io.grpc.Status.Code.NOT_FOUND) {
                log.warn("Car with id {} not found in storage-service", id);
                return Optional.empty();
            }
            log.error("Error calling storage-service gRPC: {}", e.getStatus());
            throw e;
        }
    }
}
