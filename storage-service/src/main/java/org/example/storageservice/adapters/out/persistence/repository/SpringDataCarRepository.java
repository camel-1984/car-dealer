package org.example.storageservice.adapters.out.persistence.repository;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import org.example.storageservice.adapters.out.persistence.entity.CarJpa;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataCarRepository extends JpaRepository<CarJpa, UUID>, JpaSpecificationExecutor<CarJpa> {

     @EntityGraph(attributePaths = {"model", "parts"})
     Optional<CarJpa> findByIdAndRemovedFalse(UUID id);

     @EntityGraph(attributePaths = {"model", "parts"})
     @Query("select distinct c from CarJpa c where c.removed = false")
     List<CarJpa> findAllByRemovedFalse();

     @Override
     @EntityGraph(attributePaths = {"model", "parts"})
     List<CarJpa> findAll(Specification<CarJpa> spec);

}

