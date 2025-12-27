package com.example.labreagent.service.impl;

import com.example.labreagent.analysis.LinearRegressionPredictor;
import com.example.labreagent.analysis.ReagentOptimizer;
import com.example.labreagent.analysis.WeightedScoreAnalyzer;
import com.example.labreagent.model.dto.ReagentUsageDTO;
import com.example.labreagent.model.entity.Reagent;
import com.example.labreagent.model.entity.Supplier;
import com.example.labreagent.repository.impl.RepositoryFactory;
import com.example.labreagent.service.interfaces.AnalysisService;
import com.example.labreagent.service.interfaces.ReagentService;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class AnalysisServiceImpl implements AnalysisService {
    private final ReagentService reagentService;
    private final WeightedScoreAnalyzer scoreAnalyzer;
    private final LinearRegressionPredictor regressionPredictor;
    private final ReagentOptimizer optimizer;

    public AnalysisServiceImpl() {
        this.reagentService = new ReagentServiceImpl();
        this.scoreAnalyzer = new WeightedScoreAnalyzer();
        this.regressionPredictor = new LinearRegressionPredictor();
        this.optimizer = new ReagentOptimizer();
    }

    @Override
    public Map<String, Double> getReagentUsageStatistics() {
        List<Reagent> reagents = reagentService.getAllReagents();

        Map<String, Double> stats = new HashMap<>();
        stats.put("totalReagents", (double) reagents.size());
        stats.put("totalValue", reagentService.calculateTotalInventoryValue());
        stats.put("expiredCount", (double) reagentService.getExpiredReagents().size());
        stats.put("lowStockCount", (double) reagentService.getLowStockReagents().size());

        double avgQuantity = reagents.stream()
                .filter(r -> r.getQuantity() != null)
                .mapToDouble(Reagent::getQuantity)
                .average()
                .orElse(0.0);
        stats.put("averageQuantity", avgQuantity);

        return stats;
    }

    @Override
    public List<ReagentUsageDTO> getReagentUsageHistory(UUID reagentId) {
        List<ReagentUsageDTO> usageHistory = new ArrayList<>();

        Reagent reagent = reagentService.getReagentById(reagentId);
        if (reagent != null) {
            ReagentUsageDTO dto = new ReagentUsageDTO();
            dto.setReagentId(reagent.getId());
            dto.setReagentName(reagent.getName());
            dto.setTotalUsed(reagent.getQuantity() * 0.3);
            dto.setAverageUsagePerDay(reagent.getQuantity() * 0.01);
            dto.setFirstUsage(LocalDate.now().minusDays(60));
            dto.setLastUsage(LocalDate.now());
            dto.setUsageCount(15);
            dto.setCostPerUnit(reagent.getCost());

            usageHistory.add(dto);
        }

        return usageHistory;
    }

    @Override
    public double calculateReagentEfficiencyScore(Reagent reagent) {
        ReagentUsageDTO usageData = getMockUsageData(reagent);
        return scoreAnalyzer.calculateEfficiencyScore(reagent, usageData);
    }

    @Override
    public List<Reagent> getReagentsNeedingRestock() {
        return reagentService.getLowStockReagents().stream()
                .sorted((r1, r2) -> {
                    double score1 = calculateReagentEfficiencyScore(r1);
                    double score2 = calculateReagentEfficiencyScore(r2);
                    return Double.compare(score1, score2);
                })
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getInventoryAnalysis() {
        Map<String, Object> analysis = new HashMap<>();

        List<Reagent> reagents = reagentService.getAllReagents();

        analysis.put("totalItems", reagents.size());
        analysis.put("totalValue", reagentService.calculateTotalInventoryValue());
        analysis.put("expiredCount", reagentService.getExpiredReagents().size());
        analysis.put("lowStockCount", reagentService.getLowStockReagents().size());

        Map<String, Long> byUnit = reagents.stream()
                .filter(r -> r.getUnit() != null)
                .collect(Collectors.groupingBy(Reagent::getUnit, Collectors.counting()));
        analysis.put("distributionByUnit", byUnit);

        List<Map<String, Object>> criticalReagents = reagents.stream()
                .filter(r -> calculateReagentEfficiencyScore(r) < 0.4)
                .map(r -> {
                    Map<String, Object> data = new HashMap<>();
                    data.put("name", r.getName());
                    data.put("quantity", r.getQuantity());
                    data.put("score", calculateReagentEfficiencyScore(r));
                    return data;
                })
                .collect(Collectors.toList());
        analysis.put("criticalReagents", criticalReagents);

        return analysis;
    }

    @Override
    public double predictReagentUsage(UUID reagentId, int days) {
        Reagent reagent = reagentService.getReagentById(reagentId);
        if (reagent == null) return 0.0;

        List<ReagentUsageDTO> usageHistory = getReagentUsageHistory(reagentId);
        return regressionPredictor.predictRequiredQuantity(reagent, usageHistory, days);
    }

    @Override
    public Map<UUID, Double> optimizeInventory(double budget) {
        List<Reagent> lowStockReagents = reagentService.getLowStockReagents();

        // Исправленный вызов - теперь передается только 2 аргумента
        return optimizer.optimizePurchases(lowStockReagents, budget);
    }

    @Override
    public List<Reagent> getCriticalReagents() {
        return reagentService.getAllReagents().stream()
                .filter(r -> {
                    double score = calculateReagentEfficiencyScore(r);
                    return score < 0.3 ||
                            (r.getExpiryDate() != null &&
                                    r.getExpiryDate().isBefore(LocalDate.now().plusDays(7)));
                })
                .sorted(Comparator.comparing(this::calculateReagentEfficiencyScore))
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Double> getExpiryRiskAnalysis() {
        Map<String, Double> risks = new HashMap<>();

        List<Reagent> reagents = reagentService.getAllReagents();

        long expiringInWeek = reagents.stream()
                .filter(r -> r.getExpiryDate() != null)
                .filter(r -> r.getExpiryDate().isBefore(LocalDate.now().plusDays(7)))
                .filter(r -> !r.getExpiryDate().isBefore(LocalDate.now()))
                .count();

        long expiringInMonth = reagents.stream()
                .filter(r -> r.getExpiryDate() != null)
                .filter(r -> r.getExpiryDate().isBefore(LocalDate.now().plusDays(30)))
                .filter(r -> !r.getExpiryDate().isBefore(LocalDate.now()))
                .count();

        risks.put("expiringInWeek", (double) expiringInWeek);
        risks.put("expiringInMonth", (double) expiringInMonth);
        risks.put("totalAtRisk", (double) (expiringInWeek + expiringInMonth));

        double totalValueAtRisk = reagents.stream()
                .filter(r -> r.getExpiryDate() != null)
                .filter(r -> r.getExpiryDate().isBefore(LocalDate.now().plusDays(30)))
                .filter(r -> !r.getExpiryDate().isBefore(LocalDate.now()))
                .mapToDouble(r -> r.getQuantity() * (r.getCost() != null ? r.getCost() : 0))
                .sum();
        risks.put("valueAtRisk", totalValueAtRisk);

        return risks;
    }

    // Новый метод для получения группированных заказов
    public Map<String, List<Reagent>> getGroupedOrders(double budget) {
        List<Reagent> lowStockReagents = reagentService.getLowStockReagents();
        return optimizer.groupOrdersByCategory(lowStockReagents);
    }

    // Новый метод для получения анализа эффективности закупок
    public Map<String, Object> getPurchaseEfficiencyAnalysis() {
        List<Reagent> reagents = reagentService.getAllReagents();
        return optimizer.analyzePurchaseEfficiency(reagents);
    }

    // Новый метод для получения плана действий
    public String getActionPlan(double budget) {
        List<Reagent> criticalReagents = getCriticalReagents();
        return optimizer.generateActionPlan(criticalReagents, budget);
    }

    // Новый метод для расчета потенциальной экономии
    public double getPotentialSavings() {
        List<Reagent> reagents = reagentService.getAllReagents();
        return optimizer.calculatePotentialSavings(reagents);
    }

    // Новый метод для анализа распределения по категориям
    public Map<String, Integer> getCategoryDistribution() {
        List<Reagent> reagents = reagentService.getAllReagents();
        return optimizer.analyzeCategoryDistribution(reagents);
    }

    // Новый метод для получения рекомендаций по хранению
    public Map<String, String> getStorageRecommendations() {
        List<Reagent> reagents = reagentService.getAllReagents();
        return optimizer.getStorageRecommendations(reagents);
    }

    // Новый метод для расчета рисков поставки
    public Map<UUID, Double> getSupplyRisks() {
        List<Reagent> reagents = reagentService.getAllReagents();
        return optimizer.calculateSupplyRisks(reagents);
    }

    // Новый метод для анализа критичности реактивов
    public List<Reagent> getCriticalReagentsByThreshold(double threshold) {
        List<Reagent> reagents = reagentService.getAllReagents();
        return optimizer.identifyCriticalReagents(reagents, threshold);
    }

    // Новый метод для получения сводки по критическим реактивам
    public String getCriticalSummary() {
        List<Reagent> criticalReagents = getCriticalReagents();
        return optimizer.generateCriticalSummary(criticalReagents);
    }

    // Новый метод для расчета оптимального количества заказа
    public Map<UUID, Double> calculateOptimalOrderQuantities() {
        List<Reagent> reagents = reagentService.getAllReagents();
        Map<UUID, Double> optimalQuantities = new HashMap<>();

        for (Reagent reagent : reagents) {
            // Используем предполагаемое дневное использование
            List<ReagentUsageDTO> usageHistory = getReagentUsageHistory(reagent.getId());
            double dailyUsage = usageHistory.isEmpty() ? 1.0 :
                    usageHistory.get(0).getAverageUsagePerDay();

            double optimalQuantity = optimizer.calculateOptimalOrderQuantity(reagent, dailyUsage);
            optimalQuantities.put(reagent.getId(), optimalQuantity);
        }

        return optimalQuantities;
    }

    // Новый метод для прогнозирования времени до критической ситуации
    public Map<UUID, Integer> predictCriticalTimeline() {
        List<Reagent> reagents = reagentService.getAllReagents();
        Map<UUID, Integer> timeline = new HashMap<>();

        for (Reagent reagent : reagents) {
            List<ReagentUsageDTO> usageHistory = getReagentUsageHistory(reagent.getId());
            double dailyUsage = usageHistory.isEmpty() ? 1.0 :
                    usageHistory.get(0).getAverageUsagePerDay();

            int daysUntilCritical = optimizer.calculateDaysUntilCritical(reagent, dailyUsage);
            timeline.put(reagent.getId(), daysUntilCritical);
        }

        return timeline;
    }

    private ReagentUsageDTO getMockUsageData(Reagent reagent) {
        ReagentUsageDTO dto = new ReagentUsageDTO();
        dto.setReagentId(reagent.getId());
        dto.setReagentName(reagent.getName());
        dto.setTotalUsed(reagent.getQuantity() * 0.2);
        dto.setAverageUsagePerDay(reagent.getQuantity() * 0.005);
        dto.setFirstUsage(LocalDate.now().minusDays(90));
        dto.setLastUsage(LocalDate.now());
        dto.setUsageCount(25);
        dto.setCostPerUnit(reagent.getCost());
        return dto;
    }
}