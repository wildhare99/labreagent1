package com.example.labreagent.analysis;

import com.example.labreagent.model.entity.Reagent;
import com.example.labreagent.model.entity.Supplier;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class ReagentOptimizer {

    // Метод для идентификации критических реактивов
    public List<Reagent> identifyCriticalReagents(List<Reagent> reagents,
                                                  double criticalThreshold) {
        List<Reagent> critical = new ArrayList<>();

        for (Reagent reagent : reagents) {
            double criticalityScore = calculateCriticalityScore(reagent);
            if (criticalityScore >= criticalThreshold) {
                critical.add(reagent);
            }
        }

        // Сортировка по критичности (по убыванию)
        Collections.sort(critical, new Comparator<Reagent>() {
            @Override
            public int compare(Reagent r1, Reagent r2) {
                double score1 = calculateCriticalityScore(r1);
                double score2 = calculateCriticalityScore(r2);
                return Double.compare(score2, score1); // По убыванию
            }
        });

        return critical;
    }

    // Расчет оценки критичности для таблицы
    public double calculateCriticalityScore(Reagent reagent) {
        double score = 0.0;

        // 1. Срок годности (40%)
        if (reagent.isExpired()) {
            score += 40;
        } else if (reagent.getExpiryDate() != null) {
            long daysUntilExpiry = ChronoUnit.DAYS.between(
                    LocalDate.now(), reagent.getExpiryDate());
            if (daysUntilExpiry <= 7) score += 35;
            else if (daysUntilExpiry <= 30) score += 30;
            else if (daysUntilExpiry <= 90) score += 20;
            else if (daysUntilExpiry <= 180) score += 10;
        }

        // 2. Уровень запаса (40%)
        if (reagent.isLowStock()) {
            double minQuantity = reagent.getMinQuantity() != null ? reagent.getMinQuantity() : 0.0;
            double quantity = reagent.getQuantity() != null ? reagent.getQuantity() : 0.0;

            if (minQuantity > 0) {
                double stockRatio = quantity / minQuantity;
                if (stockRatio <= 0.5) score += 40;
                else if (stockRatio <= 0.75) score += 30;
                else score += 20;
            } else {
                score += 20; // Базовый балл, если нет minQuantity
            }
        }

        // 3. Критичность реактива (20%)
        if (reagent.getCriticality() != null) {
            score += reagent.getCriticality() * 20;
        } else {
            score += 10; // Средний балл по умолчанию
        }

        return Math.min(100, Math.max(0, score));
    }

    // Генерация рекомендаций для таблицы
    public String generateRecommendation(Reagent reagent) {
        if (reagent.isExpired()) {
            return "🚨 СРОЧНО УТИЛИЗИРОВАТЬ";
        }

        if (reagent.isLowStock()) {
            double minQuantity = reagent.getMinQuantity() != null ? reagent.getMinQuantity() : 0.0;
            double quantity = reagent.getQuantity() != null ? reagent.getQuantity() : 0.0;
            double required = minQuantity * 2 - quantity;

            if (required <= 0) {
                return "⚠️ МОНИТОРИТЬ ЗАПАС";
            }

            String unit = reagent.getUnit() != null ? reagent.getUnit() : "ед.";
            return String.format("📦 ПОПОЛНИТЬ НА %.1f %s", required, unit);
        }

        if (reagent.getExpiryDate() != null) {
            long daysUntilExpiry = ChronoUnit.DAYS.between(
                    LocalDate.now(), reagent.getExpiryDate());

            if (daysUntilExpiry <= 30) {
                return "⏰ ПРОВЕРИТЬ СРОК ГОДНОСТИ";
            }
        }

        return "✅ В НОРМЕ";
    }

    // Расчет времени до критической ситуации
    public int calculateDaysUntilCritical(Reagent reagent, double dailyUsage) {
        if (reagent.isExpired()) {
            return 0;
        }

        if (dailyUsage <= 0) {
            dailyUsage = 0.1; // Минимальное использование
        }

        double currentQuantity = reagent.getQuantity() != null ? reagent.getQuantity() : 0.0;
        double minQuantity = reagent.getMinQuantity() != null ? reagent.getMinQuantity() : 0.0;

        double daysUntilMin = (currentQuantity - minQuantity) / dailyUsage;
        return (int) Math.max(0, daysUntilMin);
    }

    // Генерация сводки по критическим реактивам
    public String generateCriticalSummary(List<Reagent> criticalReagents) {
        if (criticalReagents.isEmpty()) {
            return "Критических реактивов не обнаружено";
        }

        StringBuilder summary = new StringBuilder();
        summary.append("КРИТИЧЕСКИЕ РЕАКТИВЫ:\n");
        summary.append("=".repeat(50)).append("\n");

        int expiredCount = 0;
        int lowStockCount = 0;
        int criticalStockCount = 0;

        for (Reagent reagent : criticalReagents) {
            if (reagent.isExpired()) {
                expiredCount++;
                summary.append(String.format("• %s - ПРОСРОЧЕН\n", reagent.getName()));
            } else if (reagent.isLowStock()) {
                double minQuantity = reagent.getMinQuantity() != null ? reagent.getMinQuantity() : 0.0;
                double quantity = reagent.getQuantity() != null ? reagent.getQuantity() : 0.0;

                if (minQuantity > 0 && quantity <= (minQuantity * 0.5)) {
                    criticalStockCount++;
                    summary.append(String.format("• %s - КРИТИЧЕСКИ МАЛО (%.1f/%s)\n",
                            reagent.getName(), quantity, reagent.getUnit()));
                } else {
                    lowStockCount++;
                    summary.append(String.format("• %s - НИЗКИЙ ЗАПАС\n", reagent.getName()));
                }
            }
        }

        summary.append("\nИТОГО:\n");
        summary.append(String.format("• Просрочено: %d\n", expiredCount));
        summary.append(String.format("• Критически мало: %d\n", criticalStockCount));
        summary.append(String.format("• Низкий запас: %d\n", lowStockCount));

        return summary.toString();
    }

    // Оптимизация закупок (упрощенная версия)
    public Map<UUID, Double> optimizePurchases(List<Reagent> lowStockReagents,
                                               double budget) {

        Map<UUID, Double> purchasePlan = new HashMap<>();

        List<Reagent> sortedReagents = new ArrayList<>(lowStockReagents);
        Collections.sort(sortedReagents, new Comparator<Reagent>() {
            @Override
            public int compare(Reagent r1, Reagent r2) {
                // Сначала по сроку годности
                LocalDate expiry1 = r1.getExpiryDate() != null ? r1.getExpiryDate() : LocalDate.MAX;
                LocalDate expiry2 = r2.getExpiryDate() != null ? r2.getExpiryDate() : LocalDate.MAX;
                int expiryCompare = expiry1.compareTo(expiry2);
                if (expiryCompare != 0) return expiryCompare;

                // Затем по критичности
                Double criticality1 = r1.getCriticality() != null ? r1.getCriticality() : 0.5;
                Double criticality2 = r2.getCriticality() != null ? r2.getCriticality() : 0.5;
                int criticalityCompare = criticality1.compareTo(criticality2);
                if (criticalityCompare != 0) return criticalityCompare;

                // Затем по стоимости
                Double cost1 = r1.getCost() != null ? r1.getCost() : 0.0;
                Double cost2 = r2.getCost() != null ? r2.getCost() : 0.0;
                return cost1.compareTo(cost2);
            }
        });

        double remainingBudget = budget;

        for (Reagent reagent : sortedReagents) {
            if (remainingBudget <= 0) break;

            double minQuantity = reagent.getMinQuantity() != null ? reagent.getMinQuantity() : 0.0;
            double currentQuantity = reagent.getQuantity() != null ? reagent.getQuantity() : 0.0;
            double required = (minQuantity * 2) - currentQuantity;

            if (required <= 0) continue; // Уже достаточно

            double costPerUnit = reagent.getCost() != null ? reagent.getCost() : 1.0;
            double maxAffordable = remainingBudget / costPerUnit;

            double toPurchase = Math.min(required, maxAffordable);

            if (toPurchase > 0) {
                purchasePlan.put(reagent.getId(), toPurchase);
                remainingBudget -= toPurchase * costPerUnit;
            }
        }

        return purchasePlan;
    }

    // Группировка по категориям для закупок
    public Map<String, List<Reagent>> groupOrdersByCategory(List<Reagent> reagentsToOrder) {
        Map<String, List<Reagent>> groupedOrders = new HashMap<>();

        for (Reagent reagent : reagentsToOrder) {
            // Определяем категорию по имени или описанию
            String category = determineCategory(reagent);

            List<Reagent> categoryList = groupedOrders.get(category);
            if (categoryList == null) {
                categoryList = new ArrayList<>();
                groupedOrders.put(category, categoryList);
            }
            categoryList.add(reagent);
        }

        return groupedOrders;
    }

    // Вспомогательный метод для определения категории
    private String determineCategory(Reagent reagent) {
        String name = reagent.getName().toLowerCase();
        String description = reagent.getDescription() != null ?
                reagent.getDescription().toLowerCase() : "";

        if (name.contains("кислота") || description.contains("кислота")) {
            return "Кислоты";
        } else if (name.contains("основание") || name.contains("щелочь") ||
                description.contains("основание") || description.contains("щелочь")) {
            return "Основания";
        } else if (name.contains("соль") || description.contains("соль")) {
            return "Соли";
        } else if (name.contains("растворитель") || description.contains("растворитель")) {
            return "Растворители";
        } else if (name.contains("индикатор") || description.contains("индикатор")) {
            return "Индикаторы";
        } else if (name.contains("буфер") || description.contains("буфер")) {
            return "Буферные растворы";
        } else {
            return "Прочие реактивы";
        }
    }

    public double calculateOptimalOrderQuantity(Reagent reagent, double dailyUsage) {
        if (dailyUsage <= 0) {
            double minQuantity = reagent.getMinQuantity() != null ? reagent.getMinQuantity() : 0.0;
            return minQuantity * 2;
        }

        // Экономичный размер заказа (EOQ)
        double holdingCost = 0.1; // Стоимость хранения за единицу
        double orderCost = 50.0; // Стоимость заказа

        double eoq = Math.sqrt((2 * orderCost * dailyUsage) / holdingCost);
        double minQuantity = reagent.getMinQuantity() != null ? reagent.getMinQuantity() : 5.0;

        return Math.max(eoq, minQuantity);
    }

    // Расчет экономии от оптимизации
    public double calculatePotentialSavings(List<Reagent> reagents) {
        double totalSavings = 0.0;

        for (Reagent reagent : reagents) {
            if (reagent.isLowStock()) {
                double minQuantity = reagent.getMinQuantity() != null ? reagent.getMinQuantity() : 0.0;
                double quantity = reagent.getQuantity() != null ? reagent.getQuantity() : 0.0;
                double cost = reagent.getCost() != null ? reagent.getCost() : 1.0;

                // Экономия от предотвращения срочных закупок (скидка 20%)
                double required = minQuantity * 2 - quantity;
                if (required > 0) {
                    double emergencyCost = required * cost * 1.2; // +20% за срочность
                    double normalCost = required * cost;
                    totalSavings += (emergencyCost - normalCost) * 0.5; // 50% от потенциальной экономии
                }
            }
        }

        return totalSavings;
    }

    // Расчет рисков поставки (упрощенный)
    public Map<UUID, Double> calculateSupplyRisks(List<Reagent> reagents) {
        Map<UUID, Double> risks = new HashMap<>();

        for (Reagent reagent : reagents) {
            double risk = calculateReagentSupplyRisk(reagent);
            risks.put(reagent.getId(), risk);
        }

        return risks;
    }

    private double calculateReagentSupplyRisk(Reagent reagent) {
        double risk = 0.0;

        // Риск из-за низкого запаса
        if (reagent.isLowStock()) {
            double minQuantity = reagent.getMinQuantity() != null ? reagent.getMinQuantity() : 0.0;
            double quantity = reagent.getQuantity() != null ? reagent.getQuantity() : 0.0;

            if (minQuantity > 0) {
                double stockRatio = quantity / minQuantity;
                if (stockRatio <= 0.25) risk += 0.5;
                else if (stockRatio <= 0.5) risk += 0.3;
                else if (stockRatio <= 0.75) risk += 0.1;
            }
        }

        // Риск из-за просрочки
        if (reagent.isExpired()) {
            risk += 0.4;
        } else if (reagent.getExpiryDate() != null) {
            long daysUntilExpiry = ChronoUnit.DAYS.between(LocalDate.now(), reagent.getExpiryDate());
            if (daysUntilExpiry <= 7) risk += 0.3;
            else if (daysUntilExpiry <= 30) risk += 0.2;
        }

        // Риск из-за опасного класса
        if (reagent.getHazardClass() != null && !reagent.getHazardClass().isEmpty()) {
            risk += 0.1; // Дополнительный риск для опасных веществ
        }

        return Math.min(1.0, risk);
    }

    // Метод для генерации плана действий
    public String generateActionPlan(List<Reagent> criticalReagents, double budget) {
        StringBuilder plan = new StringBuilder();
        plan.append("ПЛАН ДЕЙСТВИЙ ПО ОПТИМИЗАЦИИ ЗАПАСОВ\n");
        plan.append("=".repeat(50)).append("\n\n");

        double totalCost = 0.0;
        int actionCount = 1;

        for (Reagent reagent : criticalReagents) {
            if (reagent.isExpired()) {
                plan.append(String.format("%d. %s - УТИЛИЗИРОВАТЬ (просрочен)\n",
                        actionCount++, reagent.getName()));
            } else if (reagent.isLowStock()) {
                double minQuantity = reagent.getMinQuantity() != null ? reagent.getMinQuantity() : 0.0;
                double quantity = reagent.getQuantity() != null ? reagent.getQuantity() : 0.0;
                double required = minQuantity * 2 - quantity;

                if (required > 0) {
                    double cost = reagent.getCost() != null ? reagent.getCost() : 1.0;
                    double reagentCost = required * cost;

                    if (totalCost + reagentCost <= budget) {
                        plan.append(String.format("%d. %s - ЗАКАЗАТЬ %.1f %s (%.2f руб.)\n",
                                actionCount++, reagent.getName(), required,
                                reagent.getUnit(), reagentCost));
                        totalCost += reagentCost;
                    } else {
                        plan.append(String.format("%d. %s - ЗАКАЗАТЬ МИНИМУМ (превышение бюджета)\n",
                                actionCount++, reagent.getName()));
                    }
                }
            }
        }

        plan.append("\nИТОГО:\n");
        plan.append(String.format("• Всего реактивов для действий: %d\n", criticalReagents.size()));
        plan.append(String.format("• Предполагаемая стоимость: %.2f руб.\n", totalCost));
        plan.append(String.format("• Остаток бюджета: %.2f руб.\n", budget - totalCost));

        return plan.toString();
    }

    // Метод для анализа эффективности закупок
    public Map<String, Object> analyzePurchaseEfficiency(List<Reagent> reagents) {
        Map<String, Object> analysis = new LinkedHashMap<>();

        int optimalCount = 0;
        int suboptimalCount = 0;
        double totalWaste = 0.0;

        for (Reagent reagent : reagents) {
            if (reagent.isExpired()) {
                double quantity = reagent.getQuantity() != null ? reagent.getQuantity() : 0.0;
                double cost = reagent.getCost() != null ? reagent.getCost() : 0.0;
                totalWaste += quantity * cost;
                suboptimalCount++;
            } else if (reagent.isLowStock()) {
                suboptimalCount++;
            } else {
                optimalCount++;
            }
        }

        int total = reagents.size();
        double optimalPercentage = total > 0 ? (optimalCount * 100.0 / total) : 0.0;

        analysis.put("totalReagents", total);
        analysis.put("optimalCount", optimalCount);
        analysis.put("suboptimalCount", suboptimalCount);
        analysis.put("optimalPercentage", Math.round(optimalPercentage));
        analysis.put("totalWaste", totalWaste);
        analysis.put("efficiencyScore", calculateEfficiencyScore(optimalCount, total));

        return analysis;
    }

    private double calculateEfficiencyScore(int optimalCount, int total) {
        if (total == 0) return 0.0;
        double ratio = (double) optimalCount / total;

        if (ratio >= 0.8) return 5.0;
        else if (ratio >= 0.6) return 4.0;
        else if (ratio >= 0.4) return 3.0;
        else if (ratio >= 0.2) return 2.0;
        else return 1.0;
    }

    // Дополнительные методы для работы с категориями

    public Map<String, Integer> analyzeCategoryDistribution(List<Reagent> reagents) {
        Map<String, Integer> distribution = new LinkedHashMap<>();

        for (Reagent reagent : reagents) {
            String category = determineCategory(reagent);
            Integer count = distribution.get(category);
            distribution.put(category, count != null ? count + 1 : 1);
        }

        return distribution;
    }

    public List<String> getReagentsByCategory(List<Reagent> reagents, String category) {
        List<String> reagentNames = new ArrayList<>();

        for (Reagent reagent : reagents) {
            if (determineCategory(reagent).equals(category)) {
                reagentNames.add(reagent.getName());
            }
        }

        return reagentNames;
    }

    // Метод для получения рекомендаций по хранению
    public Map<String, String> getStorageRecommendations(List<Reagent> reagents) {
        Map<String, String> recommendations = new LinkedHashMap<>();

        for (Reagent reagent : reagents) {
            String recommendation = generateStorageRecommendation(reagent);
            if (recommendation != null) {
                recommendations.put(reagent.getName(), recommendation);
            }
        }

        return recommendations;
    }

    private String generateStorageRecommendation(Reagent reagent) {
        if (reagent.getStorageConditions() != null && !reagent.getStorageConditions().isEmpty()) {
            return reagent.getStorageConditions();
        }

        // Генерация рекомендаций на основе категории
        String category = determineCategory(reagent);

        switch (category) {
            case "Кислоты":
                return "Хранить в отдельном кислотостойком шкафу, вдали от оснований";
            case "Основания":
                return "Хранить в герметичных контейнерах, защищать от влаги";
            case "Растворители":
                return "Хранить в пожаробезопасном шкафу с вентиляцией";
            case "Опасные вещества":
                if (reagent.getHazardClass() != null) {
                    return "Соблюдать меры предосторожности для класса опасности: " +
                            reagent.getHazardClass();
                }
                return "Хранить в специально отведенном месте";
            default:
                return "Хранить при комнатной температуре в сухом месте";
        }
    }
}