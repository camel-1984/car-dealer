package org.example.orderservice.adapters.out.persistence.repository;

import org.example.orderservice.adapters.out.persistence.entity.UserJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringDataUserRepository extends JpaRepository<UserJpa, UUID> {
}
