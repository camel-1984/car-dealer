package org.example.orderservice.adapters.out.persistence.adapter;

import org.example.orderservice.adapters.out.persistence.mapper.UserPersistenceMapper;
import org.example.orderservice.adapters.out.persistence.repository.SpringDataUserRepository;
import org.example.orderservice.application.port.out.UserRepository;
import org.example.orderservice.domain.model.entity.User;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Primary
public class UserPersistenceAdapter implements UserRepository {

    private final SpringDataUserRepository springDataUserRepository;

    public UserPersistenceAdapter(SpringDataUserRepository springDataUserRepository) {
        this.springDataUserRepository = springDataUserRepository;
    }

    @Override
    public void save(User user) {
        springDataUserRepository.save(UserPersistenceMapper.toJpa(user));
    }

    @Override
    public Optional<User> findById(UUID id) {
        return springDataUserRepository.findById(id).map(UserPersistenceMapper::toDomain);
    }

    @Override
    public List<User> findAll() {
        return springDataUserRepository.findAll().stream().map(UserPersistenceMapper::toDomain).toList();
    }

    @Override
    public void deleteById(UUID id) {
        springDataUserRepository.deleteById(id);
    }
}