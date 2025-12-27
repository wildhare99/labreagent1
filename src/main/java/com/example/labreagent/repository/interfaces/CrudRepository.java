package com.example.labreagent.repository.interfaces;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CrudRepository<T> {
    T save(T entity);
    Optional<T> findById(UUID id);
    List<T> findAll();
    T update(T entity);
    boolean delete(UUID id);
}