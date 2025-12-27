package com.example.labreagent.repository.impl;

import com.example.labreagent.model.entity.BaseEntity;
import com.example.labreagent.repository.interfaces.CrudRepository;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public abstract class FileRepository<T extends BaseEntity> implements CrudRepository<T> {
    private List<T> entities;
    private final String fileName;

    protected FileRepository(String fileName) {
        this.fileName = fileName;
        loadFromFile();
    }

    @Override
    public T save(T entity) {
        entities.add(entity);
        saveToFile();
        return entity;
    }

    @Override
    public Optional<T> findById(UUID id) {
        return entities.stream()
                .filter(entity -> entity.getId().equals(id))
                .findFirst();
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(entities);
    }

    @Override
    public T update(T entity) {
        delete(entity.getId());
        entities.add(entity);
        saveToFile();
        return entity;
    }

    @Override
    public boolean delete(UUID id) {
        boolean removed = entities.removeIf(entity -> entity.getId().equals(id));
        if (removed) {
            saveToFile();
        }
        return removed;
    }

    @SuppressWarnings("unchecked")
    private void loadFromFile() {
        File file = new File(fileName);
        if (!file.exists()) {
            entities = new ArrayList<>();
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            entities = (List<T>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading data from file: " + e.getMessage());
            entities = new ArrayList<>();
        }
    }

    private void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName))) {
            oos.writeObject(entities);
        } catch (IOException e) {
            System.err.println("Error saving data to file: " + e.getMessage());
        }
    }

    protected List<T> getEntities() {
        return entities;
    }
}