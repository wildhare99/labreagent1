package com.example.labreagent.service.interfaces;

import com.example.labreagent.model.entity.Supplier;
import java.util.List;
import java.util.UUID;

public interface SupplierService {
    Supplier addSupplier(Supplier supplier);
    Supplier updateSupplier(Supplier supplier);
    boolean deleteSupplier(UUID id);
    Supplier getSupplierById(UUID id);
    List<Supplier> getAllSuppliers();
    List<Supplier> searchSuppliers(String criteria);
    List<Supplier> getSuppliersByRating(double minRating);
}