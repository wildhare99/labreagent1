package com.example.labreagent.service.impl;

import com.example.labreagent.model.entity.Inventory;
import com.example.labreagent.repository.impl.RepositoryFactory;
import com.example.labreagent.repository.interfaces.CrudRepository;
import com.example.labreagent.service.interfaces.InventoryService;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class InventoryServiceImpl implements InventoryService {
    private final CrudRepository<Inventory> repository;

    public InventoryServiceImpl() {
        this.repository = RepositoryFactory.getInstance().getInventoryRepository();
    }

    @Override
    public Inventory addInventory(Inventory inventory) {
        return repository.save(inventory);
    }

    @Override
    public Inventory updateInventory(Inventory inventory) {
        return repository.update(inventory);
    }

    @Override
    public boolean deleteInventory(UUID id) {
        return repository.delete(id);
    }

    @Override
    public Inventory getInventoryById(UUID id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public List<Inventory> getAllInventory() {
        return repository.findAll();
    }

    @Override
    public List<Inventory> searchInventory(String criteria) {
        if (criteria == null || criteria.trim().isEmpty()) {
            return getAllInventory();
        }

        String lowerCriteria = criteria.toLowerCase();
        return repository.findAll().stream()
                .filter(inv -> inv.getStorageLocation() != null &&
                        inv.getStorageLocation().toLowerCase().contains(lowerCriteria))
                .collect(Collectors.toList());
    }

    @Override
    public List<Inventory> getLowStockInventory() {
        return repository.findAll().stream()
                .filter(Inventory::needsRestock)
                .collect(Collectors.toList());
    }

    @Override
    public List<Inventory> getInventoryByReagent(UUID reagentId) {
        return repository.findAll().stream()
                .filter(inv -> inv.getReagentId().equals(reagentId))
                .collect(Collectors.toList());
    }
}