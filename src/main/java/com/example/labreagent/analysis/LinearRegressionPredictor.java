package com.example.labreagent.analysis;

import com.example.labreagent.model.entity.Reagent;
import com.example.labreagent.model.dto.ReagentUsageDTO;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class LinearRegressionPredictor {

    // Метод для генерации точек тренда для графика
    public Map<String, Double> generateTrendPoints(Reagent reagent,
                                                   List<ReagentUsageDTO> usageHistory,
                                                   int numberOfPoints) {
        Map<String, Double> trendPoints = new LinkedHashMap<>();

        if (usageHistory == null || usageHistory.isEmpty()) {
            // Если нет истории, генерируем линейный рост
            for (int i = 1; i <= numberOfPoints; i++) {
                trendPoints.put("Неделя " + i, reagent.getQuantity() * (1 - i * 0.05));
            }
            return trendPoints;
        }

        // Группируем по неделям
        Map<String, Double> weeklyUsage = new HashMap<>();
        for (ReagentUsageDTO usage : usageHistory) {
            String weekLabel = getWeekLabel(usage.getLastUsage());
            double current = weeklyUsage.getOrDefault(weekLabel, 0.0);
            weeklyUsage.put(weekLabel, current + usage.getTotalUsed());
        }

        // Сортируем по неделям
        List<String> weeks = new ArrayList<>(weeklyUsage.keySet());
        Collections.sort(weeks);

        List<Double> usageValues = new ArrayList<>();
        for (String week : weeks) {
            usageValues.add(weeklyUsage.get(week));
        }

        // Линейная регрессия
        List<Double> xValues = new ArrayList<>();
        for (int i = 0; i < weeks.size(); i++) {
            xValues.add((double) i);
        }

        double[] coefficients = calculateLinearRegression(xValues, usageValues);

        // Генерируем прогноз
        for (int i = 0; i < numberOfPoints; i++) {
            double predicted = coefficients[0] * (usageValues.size() + i) + coefficients[1];
            trendPoints.put("Прогноз " + (i + 1), Math.max(0, predicted));
        }

        return trendPoints;
    }

    // Метод для расчета тренда
    public String analyzeTrend(List<ReagentUsageDTO> usageHistory) {
        if (usageHistory == null || usageHistory.size() < 2) {
            return "Недостаточно данных";
        }

        // Сортируем по дате
        List<ReagentUsageDTO> sortedHistory = new ArrayList<>(usageHistory);
        sortedHistory.sort(Comparator.comparing(ReagentUsageDTO::getLastUsage));

        List<Double> usages = new ArrayList<>();
        for (ReagentUsageDTO usage : sortedHistory) {
            usages.add(usage.getTotalUsed());
        }

        List<Double> xValues = new ArrayList<>();
        for (int i = 0; i < usages.size(); i++) {
            xValues.add((double) i);
        }

        double[] coefficients = calculateLinearRegression(xValues, usages);
        double slope = coefficients[0];

        if (slope > 0.1) return "📈 Возрастающий тренд";
        if (slope < -0.1) return "📉 Убывающий тренд";
        return "➡️ Стабильный тренд";
    }

    // Метод для получения категории состояния
    public String getStockStatus(Reagent reagent, double dailyUsage) {
        if (reagent.isExpired()) {
            return "ПРОСРОЧЕНО";
        }

        if (dailyUsage <= 0) {
            dailyUsage = 0.1; // Защита от деления на 0
        }

        double daysSupply = reagent.getQuantity() / dailyUsage;

        if (daysSupply <= 7) {
            return "КРИТИЧЕСКИ МАЛО";
        } else if (daysSupply <= 30) {
            return "НИЗКИЙ ЗАПАС";
        } else {
            return "ОПТИМАЛЬНЫЙ";
        }
    }

    // Метод для прогноза на следующие месяцы
    public Map<String, Double> predictMonthlyUsage(List<ReagentUsageDTO> usageHistory, int monthsToPredict) {
        Map<String, Double> predictions = new LinkedHashMap<>();

        if (usageHistory == null || usageHistory.isEmpty()) {
            LocalDate now = LocalDate.now();
            for (int i = 1; i <= monthsToPredict; i++) {
                LocalDate future = now.plusMonths(i);
                predictions.put(future.getMonth().toString(), 100.0 + i * 10);
            }
            return predictions;
        }

        // Группируем по месяцам
        Map<String, List<Double>> monthlyData = new HashMap<>();
        for (ReagentUsageDTO usage : usageHistory) {
            if (usage.getLastUsage() != null) {
                String month = usage.getLastUsage().getMonth().toString();
                List<Double> list = monthlyData.get(month);
                if (list == null) {
                    list = new ArrayList<>();
                    monthlyData.put(month, list);
                }
                list.add(usage.getTotalUsed());
            }
        }

        // Считаем среднее по месяцам
        Map<String, Double> monthlyAverages = new HashMap<>();
        for (Map.Entry<String, List<Double>> entry : monthlyData.entrySet()) {
            double sum = 0.0;
            for (Double value : entry.getValue()) {
                sum += value;
            }
            monthlyAverages.put(entry.getKey(), sum / entry.getValue().size());
        }

        // Сортируем месяцы
        List<String> months = new ArrayList<>(monthlyAverages.keySet());
        Collections.sort(months);

        List<Double> averages = new ArrayList<>();
        for (String month : months) {
            averages.add(monthlyAverages.get(month));
        }

        // Линейная регрессия для прогноза
        if (averages.size() > 1) {
            List<Double> xValues = new ArrayList<>();
            for (int i = 0; i < months.size(); i++) {
                xValues.add((double) i);
            }

            double[] coefficients = calculateLinearRegression(xValues, averages);

            LocalDate now = LocalDate.now();
            for (int i = 1; i <= monthsToPredict; i++) {
                double predicted = coefficients[0] * (averages.size() + i) + coefficients[1];
                LocalDate future = now.plusMonths(i);
                predictions.put(future.getMonth().toString(), Math.max(0, predicted));
            }
        }

        return predictions;
    }

    private String getWeekLabel(LocalDate date) {
        if (date == null) return "Неизвестно";
        int weekNumber = date.get(java.time.temporal.WeekFields.of(Locale.getDefault()).weekOfYear());
        return "Неделя " + weekNumber;
    }

    // Прогноз требуемого количества
    public double predictRequiredQuantity(Reagent reagent, List<ReagentUsageDTO> usageHistory, int daysToPredict) {
        if (usageHistory == null || usageHistory.isEmpty()) {
            return reagent.getMinQuantity() != null ? reagent.getMinQuantity() * 1.5 : 10.0;
        }

        List<Double> x = new ArrayList<>();
        List<Double> y = new ArrayList<>();

        for (int i = 0; i < usageHistory.size(); i++) {
            x.add((double) i);
            y.add(usageHistory.get(i).getAverageUsagePerDay());
        }

        double[] coefficients = calculateLinearRegression(x, y);
        double slope = coefficients[0];
        double intercept = coefficients[1];

        double predictedDailyUsage = slope * (x.size() + daysToPredict) + intercept;
        double totalNeeded = predictedDailyUsage * daysToPredict;
        double currentQuantity = reagent.getQuantity() != null ? reagent.getQuantity() : 0.0;
        double required = totalNeeded - currentQuantity;

        double minQuantity = reagent.getMinQuantity() != null ? reagent.getMinQuantity() : 0.0;
        return Math.max(required, minQuantity);
    }

    public int calculateOptimalOrderTime(Reagent reagent, double dailyUsage) {
        if (dailyUsage <= 0 || reagent.getQuantity() == null) {
            return 30; // Стандартный срок
        }

        double daysUntilReorder = reagent.getQuantity() / dailyUsage;
        double leadTime = 7; // Стандартное время поставки

        return (int) Math.max(1, daysUntilReorder - leadTime);
    }

    public double predictExpiryRisk(Reagent reagent) {
        if (reagent.getExpiryDate() == null) {
            return 0.0;
        }

        LocalDate today = LocalDate.now();
        long daysUntilExpiry = ChronoUnit.DAYS.between(today, reagent.getExpiryDate());

        if (daysUntilExpiry <= 0) return 1.0;
        if (daysUntilExpiry <= 7) return 0.9;
        if (daysUntilExpiry <= 30) return 0.7;
        if (daysUntilExpiry <= 90) return 0.3;
        return 0.0;
    }

    // Метод для оценки срочности пополнения
    public String getUrgencyLevel(Reagent reagent, double dailyUsage) {
        if (reagent.isExpired()) {
            return "КРИТИЧЕСКИЙ";
        }

        double daysRemaining = reagent.getQuantity() / dailyUsage;

        if (daysRemaining <= 3) return "ОЧЕНЬ ВЫСОКИЙ";
        if (daysRemaining <= 7) return "ВЫСОКИЙ";
        if (daysRemaining <= 14) return "СРЕДНИЙ";
        if (daysRemaining <= 30) return "НИЗКИЙ";
        return "ОТСУТСТВУЕТ";
    }

    private double[] calculateLinearRegression(List<Double> x, List<Double> y) {
        int n = x.size();
        if (n < 2) {
            return new double[]{0.0, y.get(0)};
        }

        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;
        for (int i = 0; i < n; i++) {
            sumX += x.get(i);
            sumY += y.get(i);
            sumXY += x.get(i) * y.get(i);
            sumX2 += x.get(i) * x.get(i);
        }

        double denominator = n * sumX2 - sumX * sumX;
        if (Math.abs(denominator) < 0.0001) {
            return new double[]{0.0, sumY / n};
        }

        double slope = (n * sumXY - sumX * sumY) / denominator;
        double intercept = (sumY - slope * sumX) / n;

        return new double[]{slope, intercept};
    }
}