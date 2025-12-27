package com.example.labreagent.analysis;

import com.example.labreagent.model.entity.Reagent;
import com.example.labreagent.model.dto.ReagentUsageDTO;

import java.time.LocalDate;
import java.time.Month;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class WeightedScoreAnalyzer {

    // Словарь для перевода месяцев
    private static final Map<Month, String> MONTH_TRANSLATIONS;

    static {
        MONTH_TRANSLATIONS = new HashMap<>();
        MONTH_TRANSLATIONS.put(Month.JANUARY, "Январь");
        MONTH_TRANSLATIONS.put(Month.FEBRUARY, "Февраль");
        MONTH_TRANSLATIONS.put(Month.MARCH, "Март");
        MONTH_TRANSLATIONS.put(Month.APRIL, "Апрель");
        MONTH_TRANSLATIONS.put(Month.MAY, "Май");
        MONTH_TRANSLATIONS.put(Month.JUNE, "Июнь");
        MONTH_TRANSLATIONS.put(Month.JULY, "Июль");
        MONTH_TRANSLATIONS.put(Month.AUGUST, "Август");
        MONTH_TRANSLATIONS.put(Month.SEPTEMBER, "Сентябрь");
        MONTH_TRANSLATIONS.put(Month.OCTOBER, "Октябрь");
        MONTH_TRANSLATIONS.put(Month.NOVEMBER, "Ноябрь");
        MONTH_TRANSLATIONS.put(Month.DECEMBER, "Декабрь");
    }

    // Анализ использования по месяцам
    public Map<Month, Double> analyzeMonthlyUsage(List<ReagentUsageDTO> usageHistory) {
        Map<Month, Double> monthlyUsage = new TreeMap<>(new Comparator<Month>() {
            @Override
            public int compare(Month m1, Month m2) {
                return Integer.compare(m1.getValue(), m2.getValue());
            }
        });

        if (usageHistory == null || usageHistory.isEmpty()) {
            // Заполняем нулями для всех месяцев
            for (Month month : Month.values()) {
                monthlyUsage.put(month, 0.0);
            }
            return monthlyUsage;
        }

        // Группируем по месяцам
        for (ReagentUsageDTO usage : usageHistory) {
            if (usage.getLastUsage() != null) {
                Month month = usage.getLastUsage().getMonth();
                Double current = monthlyUsage.get(month);
                if (current == null) {
                    monthlyUsage.put(month, usage.getTotalUsed());
                } else {
                    monthlyUsage.put(month, current + usage.getTotalUsed());
                }
            }
        }

        // Заполняем пропущенные месяцы нулями
        for (Month month : Month.values()) {
            if (!monthlyUsage.containsKey(month)) {
                monthlyUsage.put(month, 0.0);
            }
        }

        return monthlyUsage;
    }

    // Сравнение месяцев
    public String compareMonthlyPerformance(Map<Month, Double> monthlyUsage) {
        if (monthlyUsage.isEmpty()) {
            return "Нет данных за месяцы";
        }

        Month bestMonth = null;
        Month worstMonth = null;
        double bestValue = Double.MIN_VALUE;
        double worstValue = Double.MAX_VALUE;

        for (Map.Entry<Month, Double> entry : monthlyUsage.entrySet()) {
            if (entry.getValue() > bestValue) {
                bestValue = entry.getValue();
                bestMonth = entry.getKey();
            }
            if (entry.getValue() < worstValue) {
                worstValue = entry.getValue();
                worstMonth = entry.getKey();
            }
        }

        return String.format("Лучший месяц: %s (%.1f ед.), Худший: %s (%.1f ед.)",
                translateMonth(bestMonth), bestValue, translateMonth(worstMonth), worstValue);
    }

    // Метод для распределения по состояниям
    public Map<String, Long> analyzeStockDistribution(List<Reagent> reagents) {
        Map<String, Long> distribution = new LinkedHashMap<>();

        // Устанавливаем порядок категорий
        distribution.put("Оптимальный запас", 0L);
        distribution.put("Низкий запас", 0L);
        distribution.put("Просрочено", 0L);
        distribution.put("Критически мало", 0L);

        for (Reagent reagent : reagents) {
            String status = getStockStatus(reagent);
            Long current = distribution.get(status);
            distribution.put(status, current + 1);
        }

        return distribution;
    }

    // Получение статуса для распределения
    public String getStockStatus(Reagent reagent) {
        if (reagent.isExpired()) {
            return "Просрочено";
        }

        if (reagent.isLowStock()) {
            double minQuantity = reagent.getMinQuantity() != null ? reagent.getMinQuantity() : 0.0;
            double quantity = reagent.getQuantity() != null ? reagent.getQuantity() : 0.0;

            if (minQuantity > 0 && quantity <= (minQuantity * 0.5)) {
                return "Критически мало";
            } else {
                return "Низкий запас";
            }
        }

        return "Оптимальный запас";
    }

    // Расчет эффективности по месяцам
    public Map<Month, Double> calculateMonthlyEfficiency(List<ReagentUsageDTO> usageHistory) {
        Map<Month, Double> monthlyEfficiency = new TreeMap<>(new Comparator<Month>() {
            @Override
            public int compare(Month m1, Month m2) {
                return Integer.compare(m1.getValue(), m2.getValue());
            }
        });

        if (usageHistory == null || usageHistory.isEmpty()) {
            for (Month month : Month.values()) {
                monthlyEfficiency.put(month, 0.5); // Средняя эффективность
            }
            return monthlyEfficiency;
        }

        // Группируем по месяцам
        Map<Month, List<ReagentUsageDTO>> monthlyData = new HashMap<>();
        for (ReagentUsageDTO usage : usageHistory) {
            if (usage.getLastUsage() != null) {
                Month month = usage.getLastUsage().getMonth();
                List<ReagentUsageDTO> list = monthlyData.get(month);
                if (list == null) {
                    list = new ArrayList<>();
                    monthlyData.put(month, list);
                }
                list.add(usage);
            }
        }

        for (Month month : Month.values()) {
            List<ReagentUsageDTO> monthData = monthlyData.get(month);
            if (monthData != null && !monthData.isEmpty()) {
                double totalScore = 0.0;
                for (ReagentUsageDTO usage : monthData) {
                    totalScore += calculateUsageEfficiency(usage);
                }
                monthlyEfficiency.put(month, totalScore / monthData.size());
            } else {
                monthlyEfficiency.put(month, 0.0);
            }
        }

        return monthlyEfficiency;
    }

    // Генерация подписей для диаграмм
    public String generateDistributionSummary(Map<String, Long> distribution) {
        StringBuilder summary = new StringBuilder();
        summary.append("Распределение реактивов:\n");

        long total = 0;
        for (Long count : distribution.values()) {
            total += count;
        }

        for (Map.Entry<String, Long> entry : distribution.entrySet()) {
            double percentage = total > 0 ? (entry.getValue() * 100.0 / total) : 0.0;
            summary.append(String.format("• %s: %d (%.1f%%)\n",
                    entry.getKey(), entry.getValue(), percentage));
        }

        return summary.toString();
    }

    // Расчет оценки эффективности
    public double calculateEfficiencyScore(Reagent reagent, ReagentUsageDTO usage) {
        final double WEIGHT_QUANTITY = 0.4;
        final double WEIGHT_EXPIRY = 0.3;
        final double WEIGHT_USAGE = 0.3;

        double quantityScore = calculateQuantityScore(reagent);
        double expiryScore = calculateExpiryScore(reagent);
        double usageScore = calculateUsageScore(usage);

        return (quantityScore * WEIGHT_QUANTITY) +
                (expiryScore * WEIGHT_EXPIRY) +
                (usageScore * WEIGHT_USAGE);
    }

    private double calculateQuantityScore(Reagent reagent) {
        if (reagent.getMinQuantity() == null || reagent.getMinQuantity() == 0) {
            return 1.0;
        }

        double quantity = reagent.getQuantity() != null ? reagent.getQuantity() : 0.0;
        double ratio = quantity / (reagent.getMinQuantity() * 2);
        return Math.min(1.0, Math.max(0.0, ratio));
    }

    private double calculateExpiryScore(Reagent reagent) {
        if (reagent.getExpiryDate() == null) {
            return 1.0;
        }

        long daysUntilExpiry = ChronoUnit.DAYS.between(LocalDate.now(), reagent.getExpiryDate());
        if (daysUntilExpiry > 365) return 1.0;
        if (daysUntilExpiry <= 0) return 0.0;

        return daysUntilExpiry / 365.0;
    }

    private double calculateUsageScore(ReagentUsageDTO usage) {
        if (usage == null) {
            return 0.5; // Средний балл, если данных нет
        }

        double usageFrequency = usage.getUsageFrequency();
        return Math.min(1.0, usageFrequency / 30.0);
    }

    // Эффективность использования
    private double calculateUsageEfficiency(ReagentUsageDTO usage) {
        if (usage == null || usage.getAverageUsagePerDay() <= 0) {
            return 0.5;
        }

        double efficiency = usage.getAverageUsagePerDay() /
                Math.max(1.0, usage.getTotalUsed() / 30.0);
        return Math.min(1.0, Math.max(0.0, efficiency));
    }

    public List<Reagent> prioritizeReagents(List<Reagent> reagents) {
        List<Reagent> sorted = new ArrayList<>(reagents);
        Collections.sort(sorted, new Comparator<Reagent>() {
            @Override
            public int compare(Reagent r1, Reagent r2) {
                double score1 = calculateEfficiencyScore(r1, getMockUsageData(r1));
                double score2 = calculateEfficiencyScore(r2, getMockUsageData(r2));
                return Double.compare(score2, score1); // По убыванию
            }
        });
        return sorted;
    }

    // Мок-данные
    private ReagentUsageDTO getMockUsageData(Reagent reagent) {
        ReagentUsageDTO usage = new ReagentUsageDTO();
        usage.setReagentId(reagent.getId());
        usage.setReagentName(reagent.getName());

        double quantity = reagent.getQuantity() != null ? reagent.getQuantity() : 0.0;
        usage.setTotalUsed(quantity * 0.1); // 10% от текущего количества

        usage.setAverageUsagePerDay(quantity * 0.01);
        usage.setUsageCount(10);
        usage.setFirstUsage(LocalDate.now().minusDays(30));
        usage.setLastUsage(LocalDate.now());

        return usage;
    }

    public String getRecommendation(Reagent reagent, ReagentUsageDTO usage) {
        double score = calculateEfficiencyScore(reagent, usage);

        if (score >= 0.8) {
            return "Оптимальное состояние";
        } else if (score >= 0.6) {
            return "Требуется мониторинг";
        } else if (score >= 0.4) {
            return "Рекомендуется пополнение";
        } else {
            return "Срочно требуется пополнение";
        }
    }

    // Перевод месяцев на русский
    private String translateMonth(Month month) {
        if (month == null) return "Нет данных";
        String translation = MONTH_TRANSLATIONS.get(month);
        return translation != null ? translation : month.toString();
    }
}