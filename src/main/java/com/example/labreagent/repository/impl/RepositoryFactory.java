package com.example.labreagent.repository.impl;

import com.example.labreagent.model.entity.*;
import com.example.labreagent.repository.interfaces.CrudRepository;

public class RepositoryFactory {
    private static RepositoryFactory instance;

    private RepositoryFactory() {}

    public static RepositoryFactory getInstance() {
        if (instance == null) {
            instance = new RepositoryFactory();
        }
        return instance;
    }

    public CrudRepository<Reagent> getReagentRepository() {
        return new ReagentFileRepository();
    }

    public CrudRepository<Experiment> getExperimentRepository() {
        return new FileRepository<Experiment>("experiments.dat") {};
    }

    public CrudRepository<Laboratory> getLaboratoryRepository() {
        return new FileRepository<Laboratory>("laboratories.dat") {};
    }

    public CrudRepository<Inventory> getInventoryRepository() {
        return new FileRepository<Inventory>("inventory.dat") {};
    }

    public CrudRepository<Supplier> getSupplierRepository() {
        return new FileRepository<Supplier>("suppliers.dat") {};
    }

    public CrudRepository<Test> getTestRepository() {
        return new FileRepository<Test>("tests.dat") {};
    }
}