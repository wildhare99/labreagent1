package com.example.labreagent.view.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.chart.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.scene.Scene;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.text.DecimalFormat;
import java.util.Optional;
import java.util.Random;

public class AnalyticsController {
    @FXML private Label totalReagentsLabel;
    @FXML private Label totalValueLabel;
    @FXML private Label expiredCountLabel;
    @FXML private Label lowStockCountLabel;
    @FXML private Label avgQuantityLabel;

    @FXML private TableView<Reagent> criticalReagentsTable;
    @FXML private TableColumn<Reagent, String> reagentNameColumn;
    @FXML private TableColumn<Reagent, Double> quantityColumn;
    @FXML private TableColumn<Reagent, Double> scoreColumn;

    @FXML private PieChart reagentDistributionChart;
    @FXML private BarChart<String, Number> usageBarChart;
    @FXML private LineChart<String, Number> trendsLineChart;

    private final DecimalFormat df = new DecimalFormat("#.##");
    private final Random random = new Random();

    @FXML
    public void initialize() {
        loadStatistics();
        loadCriticalReagents();
        setupCharts();
    }

    @FXML
    private void handleRefresh() {
        loadStatistics();
        loadCriticalReagents();
        setupCharts();
        showAlert("Обновлено", "Данные аналитики обновлены");
    }

    @FXML
    private void handleGenerateReport() {
        try {
            // Создаем директорию reports если ее нет
            Path reportsDir = Paths.get("reports");
            Files.createDirectories(reportsDir);

            // Генерируем уникальное имя файла
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = "lab_report_" + timestamp + ".txt";
            Path reportPath = reportsDir.resolve(fileName);

            // Генерируем отчет
            String reportContent = generateComprehensiveReport();

            // Сохраняем файл
            Files.write(reportPath, reportContent.getBytes(), StandardOpenOption.CREATE);

            // Показываем информацию о сохранении
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Отчет сгенерирован");
            alert.setHeaderText("Отчет успешно сохранен");
            alert.setContentText("Путь: " + reportPath.toAbsolutePath() +
                    "\n\nПапка с отчетами: " + reportsDir.toAbsolutePath());

            alert.showAndWait();

        } catch (Exception e) {
            showAlert("Ошибка", "Не удалось сгенерировать отчет: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadStatistics() {
        // Временные динамические данные
        int totalReagents = 50 + random.nextInt(100);
        double totalValue = totalReagents * (100 + random.nextDouble() * 500);
        int expiredCount = random.nextInt(10);
        int lowStockCount = random.nextInt(15);
        double avgQuantity = 150 + random.nextDouble() * 350;

        totalReagentsLabel.setText(String.valueOf(totalReagents));
        totalValueLabel.setText(df.format(totalValue) + " руб.");
        expiredCountLabel.setText(String.valueOf(expiredCount));
        lowStockCountLabel.setText(String.valueOf(lowStockCount));
        avgQuantityLabel.setText(df.format(avgQuantity));
    }

    private void loadCriticalReagents() {
        // Временные данные для демонстрации
        ObservableList<Reagent> criticalReagents = FXCollections.observableArrayList();

        String[] reagentNames = {
                "Натрия гидроксид", "Соляная кислота", "Этанол",
                "Дистиллированная вода", "Серная кислота", "Хлорид натрия"
        };

        for (int i = 0; i < 5; i++) {
            Reagent reagent = new Reagent();
            reagent.setId((long) i);
            reagent.setName(reagentNames[i]);
            reagent.setQuantity(10 + random.nextDouble() * 50);
            criticalReagents.add(reagent);
        }

        reagentNameColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getName()));

        quantityColumn.setCellValueFactory(cellData ->
                new SimpleDoubleProperty(cellData.getValue().getQuantity()).asObject());

        scoreColumn.setCellValueFactory(cellData -> {
            double quantity = cellData.getValue().getQuantity();
            double score = 100 - (quantity * 1.5); // Простая логика оценки
            score = Math.max(0, Math.min(100, score)); // Ограничиваем 0-100
            return new SimpleDoubleProperty(score).asObject();
        });

        criticalReagentsTable.setItems(criticalReagents);
    }

    private void setupCharts() {
        setupDistributionChart();
        setupUsageChart();
        setupTrendsChart();
    }

    private void setupDistributionChart() {
        // Динамические данные для круговой диаграммы
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList(
                new PieChart.Data("Оптимальный запас", 60 + random.nextInt(20)),
                new PieChart.Data("Низкий запас", 15 + random.nextInt(10)),
                new PieChart.Data("Просрочено", 5 + random.nextInt(10)),
                new PieChart.Data("Критически мало", 5 + random.nextInt(5))
        );

        reagentDistributionChart.setData(pieChartData);
        reagentDistributionChart.setTitle("Распределение реактивов по состоянию");
    }

    private void setupUsageChart() {
        usageBarChart.setTitle("Использование реактивов по месяцам");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Использование (ед.)");

        String[] months = {"Янв", "Фев", "Мар", "Апр", "Май", "Июн"};
        for (String month : months) {
            series.getData().add(new XYChart.Data<>(month, 150 + random.nextInt(100)));
        }

        usageBarChart.getData().clear();
        usageBarChart.getData().add(series);
    }

    private void setupTrendsChart() {
        trendsLineChart.setTitle("Тренды использования");

        XYChart.Series<String, Number> usageSeries = new XYChart.Series<>();
        usageSeries.setName("Использование");

        XYChart.Series<String, Number> stockSeries = new XYChart.Series<>();
        stockSeries.setName("Остаток");

        String[] weeks = {"Неделя 1", "Неделя 2", "Неделя 3", "Неделя 4"};
        int usage = 50;
        int stock = 200;

        for (String week : weeks) {
            usage += random.nextInt(20);
            stock -= random.nextInt(30);

            usageSeries.getData().add(new XYChart.Data<>(week, usage));
            stockSeries.getData().add(new XYChart.Data<>(week, stock));
        }

        trendsLineChart.getData().clear();
        trendsLineChart.getData().addAll(usageSeries, stockSeries);
    }

    private String generateComprehensiveReport() {
        StringBuilder report = new StringBuilder();
        LocalDateTime now = LocalDateTime.now();

        report.append("=".repeat(60)).append("\n");
        report.append("АНАЛИТИЧЕСКИЙ ОТЧЕТ ЛАБОРАТОРИИ\n");
        report.append("=".repeat(60)).append("\n\n");

        report.append("Дата генерации: ").append(now.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"))).append("\n");
        report.append("Период анализа: последние 30 дней\n\n");

        // Статистика
        report.append("=== СВОДНАЯ СТАТИСТИКА ===\n");
        report.append(String.format("Всего реактивов: %s\n", totalReagentsLabel.getText()));
        report.append(String.format("Общая стоимость: %s\n", totalValueLabel.getText()));
        report.append(String.format("Просрочено реактивов: %s\n", expiredCountLabel.getText()));
        report.append(String.format("Низкий запас: %s\n", lowStockCountLabel.getText()));
        report.append(String.format("Среднее количество: %s\n\n", avgQuantityLabel.getText()));

        // Критические реактивы
        report.append("=== КРИТИЧЕСКИЕ РЕАКТИВЫ ===\n");
        for (Reagent reagent : criticalReagentsTable.getItems()) {
            report.append(String.format("• %s: количество=%.2f\n",
                    reagent.getName(), reagent.getQuantity()));
        }
        report.append("\n");

        // Диаграммы
        report.append("=== ДАННЫЕ ДИАГРАММ ===\n");
        report.append("Распределение реактивов:\n");
        for (PieChart.Data data : reagentDistributionChart.getData()) {
            report.append(String.format("  %s: %.1f%%\n", data.getName(), data.getPieValue()));
        }

        // Рекомендации
        report.append("\n=== РЕКОМЕНДАЦИИ ===\n");

        int expiredCount = Integer.parseInt(expiredCountLabel.getText());
        if (expiredCount > 0) {
            report.append("1. Утилизируйте ").append(expiredCount).append(" просроченных реактивов\n");
        }

        int lowStockCount = Integer.parseInt(lowStockCountLabel.getText());
        if (lowStockCount > 0) {
            report.append("2. Пополните ").append(lowStockCount).append(" позиций с низким запасом\n");
        }

        report.append("3. Проведите плановую инвентаризацию\n");
        report.append("4. Обновите базу поставщиков для лучших условий закупки\n\n");

        report.append("=".repeat(60)).append("\n");
        report.append("Отчет сгенерирован автоматически\n");
        report.append("Система лабораторного менеджмента v1.0\n");
        report.append("=".repeat(60));

        return report.toString();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Внутренний класс Reagent (временный)
    public static class Reagent {
        private Long id;
        private String name;
        private Double quantity;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public Double getQuantity() { return quantity; }
        public void setQuantity(Double quantity) { this.quantity = quantity; }
    }
}