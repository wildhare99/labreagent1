package com.example.labreagent.repository.interfaces;

import com.example.labreagent.model.entity.Reagent;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ReagentRepository extends CrudRepository<Reagent> {
    List<Reagent> findByName(String name);
    List<Reagent> findByExpiryDateBefore(LocalDate date);
    List<Reagent> findByQuantityLessThan(double quantity);
    List<Reagent> findByChemicalFormula(String formula);
    List<Reagent> findExpiringSoon(int days);
    List<Reagent> findLowStock();
    List<Reagent> search(String keyword);
}