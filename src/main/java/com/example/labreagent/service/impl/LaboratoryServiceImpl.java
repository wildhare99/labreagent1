package com.example.labreagent.service.impl;

import com.example.labreagent.model.entity.Laboratory;
import com.example.labreagent.repository.impl.RepositoryFactory;
import com.example.labreagent.repository.interfaces.CrudRepository;
import com.example.labreagent.service.interfaces.LaboratoryService;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class LaboratoryServiceImpl implements LaboratoryService {
    private final CrudRepository<Laboratory> repository;

    public LaboratoryServiceImpl() {
        this.repository = RepositoryFactory.getInstance().getLaboratoryRepository();
    }

    @Override
    public Laboratory addLaboratory(Laboratory laboratory) {
        return repository.save(laboratory);
    }

    @Override
    public Laboratory updateLaboratory(Laboratory laboratory) {
        return repository.update(laboratory);
    }

    @Override
    public boolean deleteLaboratory(UUID id) {
        return repository.delete(id);
    }

    @Override
    public Laboratory getLaboratoryById(UUID id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public List<Laboratory> getAllLaboratories() {
        return repository.findAll();
    }

    @Override
    public List<Laboratory> searchLaboratories(String criteria) {
        if (criteria == null || criteria.trim().isEmpty()) {
            return getAllLaboratories();
        }

        String lowerCriteria = criteria.toLowerCase();
        return repository.findAll().stream()
                .filter(lab -> lab.getName().toLowerCase().contains(lowerCriteria) ||
                        lab.getLocation().toLowerCase().contains(lowerCriteria) ||
                        lab.getManager().toLowerCase().contains(lowerCriteria))
                .collect(Collectors.toList());
    }
}