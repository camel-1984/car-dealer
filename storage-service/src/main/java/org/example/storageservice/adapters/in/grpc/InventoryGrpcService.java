package org.example.storageservice.adapters.in.grpc;

import com.google.protobuf.Empty;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;
import org.example.grpc.*;
import org.example.storageservice.application.port.out.CarRepository;
import org.example.storageservice.domain.model.entity.Car;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@GrpcService
@RequiredArgsConstructor
@lombok.extern.slf4j.Slf4j
public class InventoryGrpcService extends InventoryServiceGrpc.InventoryServiceImplBase {

    private final CarRepository carRepository;

    @Override
    @jakarta.transaction.Transactional
    public void getAvailableCars(Empty request, StreamObserver<CarListResponse> responseObserver) {
        log.info("Received gRPC request to get all available cars");
        List<Car> cars = carRepository.findAll();
        
        CarListResponse response = CarListResponse.newBuilder()
                .addAllCars(cars.stream()
                        .map(this::mapToCarResponse)
                        .collect(Collectors.toList()))
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    @jakarta.transaction.Transactional
    public void getCarById(GetCarRequest request, StreamObserver<CarResponse> responseObserver) {
        log.info("Received gRPC request to get car by id: {}", request.getId());
        try {
            carRepository.findById(UUID.fromString(request.getId()))
                    .map(this::mapToCarResponse)
                    .ifPresentOrElse(
                            carResponse -> {
                                responseObserver.onNext(carResponse);
                                responseObserver.onCompleted();
                            },
                            () -> responseObserver.onError(io.grpc.Status.NOT_FOUND
                                    .withDescription("Car with id " + request.getId() + " not found")
                                    .asRuntimeException())
                    );
        } catch (IllegalArgumentException e) {
            responseObserver.onError(io.grpc.Status.INVALID_ARGUMENT
                    .withDescription("Invalid UUID format: " + request.getId())
                    .asRuntimeException());
        }
    }

    private CarResponse mapToCarResponse(Car car) {
        return CarResponse.newBuilder()
                .setId(car.getId().toString())
                .setBrand(car.getModel().getBrand())
                .setModelName(car.getModel().getName())
                .setPrice(car.getPrice().amount().doubleValue())
                .setBody(car.getBody().name())
                .setFuel(car.getFuel().name())
                .setEnginePower((int) car.getEnginePower().power())
                .setEngineVolume(car.getEngineVolume().volume())
                .setGearbox(car.getGearbox().name())
                .setDrive(car.getDrive().name())
                .setColor(car.getColor().name())
                .setTestDriveAvailability(car.getTestDriveAvailability().name())
                .build();
    }
}
