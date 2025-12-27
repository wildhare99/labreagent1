package com.example.labreagent.repository.impl;

import com.example.labreagent.model.entity.Reagent;
import com.example.labreagent.repository.interfaces.CrudRepository;
import com.example.labreagent.repository.interfaces.SearchableRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class ReagentFileRepository extends FileRepository<Reagent>
        implements CrudRepository<Reagent>, SearchableRepository<Reagent> {

    public ReagentFileRepository() {
        super("reagents.dat");
    }

    @Override
    public List<Reagent> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }

        String lowerKeyword = keyword.toLowerCase();
        return getEntities().stream()
                .filter(reagent ->
                        (reagent.getName() != null && reagent.getName().toLowerCase().contains(lowerKeyword)) ||
                                (reagent.getDescription() != null && reagent.getDescription().toLowerCase().contains(lowerKeyword)) ||
                                (reagent.getChemicalFormula() != null && reagent.getChemicalFormula().toLowerCase().contains(lowerKeyword)))
                .collect(Collectors.toList());
    }

    @Override
    public List<Reagent> filterByCriteria(Object criteria) {
        if (criteria instanceof String) {
            return search((String) criteria);
        }
        return findAll();
    }

    public List<Reagent> findExpiringSoon(int days) {
        LocalDate threshold = LocalDate.now().plusDays(days);
        return getEntities().stream()
                .filter(reagent -> reagent.getExpiryDate() != null)
                .filter(reagent -> !reagent.getExpiryDate().isAfter(threshold))
                .filter(reagent -> !reagent.getExpiryDate().isBefore(LocalDate.now()))
                .collect(Collectors.toList());
    }

    public List<Reagent> findExpired() {
        return getEntities().stream()
                .filter(reagent -> reagent.getExpiryDate() != null)
                .filter(reagent -> reagent.getExpiryDate().isBefore(LocalDate.now()))
                .collect(Collectors.toList());
    }

    public List<Reagent> findLowStock() {
        return getEntities().stream()
                .filter(reagent -> reagent.getMinQuantity() != null && reagent.getQuantity() != null)
                .filter(reagent -> reagent.getQuantity() <= reagent.getMinQuantity())
                .collect(Collectors.toList());
    }
}