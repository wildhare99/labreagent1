package com.example.labreagent.service.interfaces;

import com.example.labreagent.model.dto.ReagentUsageDTO;
import com.example.labreagent.model.entity.Reagent;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface AnalysisService {
    Map<String, Double> getReagentUsageStatistics();
    List<ReagentUsageDTO> getReagentUsageHistory(UUID reagentId);
    double calculateReagentEfficiencyScore(Reagent reagent);
    List<Reagent> getReagentsNeedingRestock();
    Map<String, Object> getInventoryAnalysis();
    double predictReagentUsage(UUID reagentId, int days);
    Map<UUID, Double> optimizeInventory(double budget);
    List<Reagent> getCriticalReagents();
    Map<String, Double> getExpiryRiskAnalysis();
}