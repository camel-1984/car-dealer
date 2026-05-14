package org.example.orderservice.integration;

import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.example.grpc.*;
import org.example.orderservice.application.dto.Result.CarResult;
import org.example.orderservice.application.port.in.CarCatalogUseCase;
import org.example.orderservice.domain.enums.UserRole;
import org.example.orderservice.domain.model.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = {
        "grpc.server.in-process-name=test",
        "grpc.client.storage-service.address=in-process:test"
})
@Testcontainers
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public class CarCatalogGrpcIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("order_db")
            .withUsername("order_user")
            .withPassword("order_password");

    @Container
    static RabbitMQContainer rabbitMQ = new RabbitMQContainer("rabbitmq:3.13-management")
            .withUser("camel", "camel");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.rabbitmq.host", rabbitMQ::getHost);
        registry.add("spring.rabbitmq.port", rabbitMQ::getAmqpPort);
        registry.add("spring.rabbitmq.username", rabbitMQ::getAdminUsername);
        registry.add("spring.rabbitmq.password", rabbitMQ::getAdminPassword);
    }

    @Autowired
    private CarCatalogUseCase carCatalogUseCase;

    private final User testUser = new User(UUID.randomUUID(), Set.of(UserRole.USER));

    @org.springframework.boot.test.context.TestConfiguration
    public static class TestConfig {
        @org.springframework.context.annotation.Bean
        public MockInventoryService mockInventoryService() {
            return new MockInventoryService();
        }
    }

    @Test
    void testGetAvailableCars() {
        List<CarResult> cars = carCatalogUseCase.getAvailableCars(testUser);
        assertThat(cars).isNotEmpty();
        assertThat(cars.get(0).brand()).isEqualTo("TestBrand");
    }

    @Test
    void testGetCarById() {
        UUID id = UUID.randomUUID();
        var car = carCatalogUseCase.getCarById(testUser, id);
        assertThat(car).isPresent();
        assertThat(car.get().brand()).isEqualTo("TestBrand");
    }

    @Test
    void testGetCarByIdNotFound() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000000");
        var car = carCatalogUseCase.getCarById(testUser, id);
        assertThat(car).isEmpty();
    }

    @GrpcService
    public static class MockInventoryService extends InventoryServiceGrpc.InventoryServiceImplBase {
        @Override
        public void getAvailableCars(com.google.protobuf.Empty request, StreamObserver<CarListResponse> responseObserver) {
            CarListResponse response = CarListResponse.newBuilder()
                    .addCars(CarResponse.newBuilder()
                            .setId(UUID.randomUUID().toString())
                            .setBrand("TestBrand")
                            .setModelName("TestModel")
                            .setPrice(1000.0)
                            .setBody("SUV")
                            .setFuel("GASOLINE")
                            .setEnginePower(200)
                            .setEngineVolume(2.0)
                            .setGearbox("AUTOMATIC")
                            .setDrive("AWD")
                            .setColor("Red")
                            .setTestDriveAvailability("AVAILABLE")
                            .build())
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        }

        @Override
        public void getCarById(GetCarRequest request, StreamObserver<CarResponse> responseObserver) {
            if (request.getId().equals("00000000-0000-0000-0000-000000000000")) {
                responseObserver.onError(io.grpc.Status.NOT_FOUND.asRuntimeException());
                return;
            }
            CarResponse response = CarResponse.newBuilder()
                    .setId(request.getId())
                    .setBrand("TestBrand")
                    .setModelName("TestModel")
                    .setPrice(1000.0)
                    .setBody("SUV")
                    .setFuel("GASOLINE")
                    .setEnginePower(200)
                    .setEngineVolume(2.0)
                    .setGearbox("AUTOMATIC")
                    .setDrive("AWD")
                    .setColor("Red")
                    .setTestDriveAvailability("AVAILABLE")
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        }
    }
}
