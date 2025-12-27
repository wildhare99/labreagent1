package com.example.labreagent.service.interfaces;

import com.example.labreagent.model.entity.Reagent;
import java.util.List;
import java.util.UUID;

public interface ReagentService {
    Reagent addReagent(Reagent reagent);
    Reagent updateReagent(Reagent reagent);
    boolean deleteReagent(UUID id);
    Reagent getReagentById(UUID id);
    List<Reagent> getAllReagents();
    List<Reagent> searchReagents(String criteria);
    List<Reagent> getExpiringReagents(int daysThreshold);
    List<Reagent> getLowStockReagents();
    List<Reagent> getExpiredReagents();

    boolean useReagent(UUID reagentId, Double amount);
    boolean validateQuantity(Reagent reagent, Double requiredAmount);

    Double calculateTotalInventoryValue();
    List<Reagent> getReagentsBySupplier(String supplierName);
}