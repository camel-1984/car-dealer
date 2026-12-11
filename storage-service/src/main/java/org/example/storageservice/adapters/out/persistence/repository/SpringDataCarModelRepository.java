package org.example.storageservice.adapters.out.persistence.repository;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import org.example.storageservice.adapters.out.persistence.entity.CarModelJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringDataCarModelRepository extends JpaRepository<CarModelJpa, UUID> {
}
