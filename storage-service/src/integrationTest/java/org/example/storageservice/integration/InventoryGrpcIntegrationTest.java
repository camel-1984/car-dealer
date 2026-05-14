package org.example.storageservice.integration;

import com.google.protobuf.Empty;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.example.grpc.CarListResponse;
import org.example.grpc.CarResponse;
import org.example.grpc.GetCarRequest;
import org.example.grpc.InventoryServiceGrpc;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "grpc.server.in-process-name=storage-test",
        "grpc.client.storage-service.address=in-process:storage-test",
        "grpc.client.storage-service.negotiation-type=plaintext",
        "grpc.server.security.enabled=false"
})
@Testcontainers
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public class InventoryGrpcIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("storage_db")
            .withUsername("storage_user")
            .withPassword("storage_password");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @GrpcClient("storage-service")
    private InventoryServiceGrpc.InventoryServiceBlockingStub inventoryServiceStub;

    @Test
    void testGetAvailableCars() {
        try {
            CarListResponse response = inventoryServiceStub.getAvailableCars(Empty.getDefaultInstance());
            assertThat(response.getCarsCount()).isGreaterThanOrEqualTo(3);

            // Find Mercedes-Benz GLE in the list
            CarResponse gle = response.getCarsList().stream()
                    .filter(c -> c.getBrand().equals("Mercedes-Benz"))
                    .findFirst()
                    .orElseThrow();

            assertThat(gle.getModelName()).isEqualTo("GLE");
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }

    @Test
    void testGetCarById() {
        String carId = "30000000-0000-0000-0000-000000000001";
        CarResponse response = inventoryServiceStub.getCarById(GetCarRequest.newBuilder().setId(carId).build());
        
        assertThat(response.getId()).isEqualTo(carId);
        assertThat(response.getBrand()).isEqualTo("Mercedes-Benz");
        assertThat(response.getModelName()).isEqualTo("GLE");
    }

    @Test
    void testGetCarByIdNotFound() {
        String carId = UUID.randomUUID().toString();
        try {
            inventoryServiceStub.getCarById(GetCarRequest.newBuilder().setId(carId).build());
        } catch (io.grpc.StatusRuntimeException e) {
            assertThat(e.getStatus().getCode()).isEqualTo(io.grpc.Status.Code.NOT_FOUND);
        }
    }
}
