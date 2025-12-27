package com.example.labreagent.service.impl;

import com.example.labreagent.model.entity.Supplier;
import com.example.labreagent.repository.impl.RepositoryFactory;
import com.example.labreagent.repository.interfaces.CrudRepository;
import com.example.labreagent.service.interfaces.SupplierService;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class SupplierServiceImpl implements SupplierService {
    private final CrudRepository<Supplier> repository;

    public SupplierServiceImpl() {
        this.repository = RepositoryFactory.getInstance().getSupplierRepository();
    }

    @Override
    public Supplier addSupplier(Supplier supplier) {
        return repository.save(supplier);
    }

    @Override
    public Supplier updateSupplier(Supplier supplier) {
        return repository.update(supplier);
    }

    @Override
    public boolean deleteSupplier(UUID id) {
        return repository.delete(id);
    }

    @Override
    public Supplier getSupplierById(UUID id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public List<Supplier> getAllSuppliers() {
        return repository.findAll();
    }

    @Override
    public List<Supplier> searchSuppliers(String criteria) {
        if (criteria == null || criteria.trim().isEmpty()) {
            return getAllSuppliers();
        }

        String lowerCriteria = criteria.toLowerCase();
        return repository.findAll().stream()
                .filter(supplier -> supplier.getName().toLowerCase().contains(lowerCriteria) ||
                        supplier.getContactPerson().toLowerCase().contains(lowerCriteria) ||
                        supplier.getPhone().toLowerCase().contains(lowerCriteria))
                .collect(Collectors.toList());
    }

    @Override
    public List<Supplier> getSuppliersByRating(double minRating) {
        return repository.findAll().stream()
                .filter(supplier -> supplier.getRating() != null && supplier.getRating() >= minRating)
                .collect(Collectors.toList());
    }
}