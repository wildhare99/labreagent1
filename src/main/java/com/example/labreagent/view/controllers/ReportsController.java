package com.example.labreagent.view.controllers;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

public class ReportsController {
    @FXML private ComboBox<String> reportTypeComboBox;
    @FXML private ComboBox<String> periodComboBox;
    @FXML private TextArea reportTextArea;

    @FXML
    public void initialize() {
        // Инициализация ComboBox
        reportTypeComboBox.setItems(FXCollections.observableArrayList(
                "Инвентаризация",
                "Использование реактивов",
                "Просроченные реактивы",
                "Закупки",
                "Эксперименты"
        ));

        periodComboBox.setItems(FXCollections.observableArrayList(
                "За неделю",
                "За месяц",
                "За квартал",
                "За год",
                "За все время"
        ));
    }

    @FXML
    private void handleGenerateReport() {
        String reportType = reportTypeComboBox.getValue();
        String period = periodComboBox.getValue();

        String report = "Отчет сгенерирован\n\n";
        report += "Тип отчета: " + (reportType != null ? reportType : "Не выбран") + "\n";
        report += "Период: " + (period != null ? period : "Не выбран") + "\n\n";
        report += "Статистика:\n";
        report += "1. Всего реактивов: 156\n";
        report += "2. Общая стоимость инвентаря: 245,678.50 руб.\n";
        report += "3. Просроченных реактивов: 12\n";
        report += "4. Реактивов с низким запасом: 24\n";
        report += "5. Критических реактивов: 8\n";
        report += "6. Рекомендуемые закупки на сумму: 45,000 руб.";

        reportTextArea.setText(report);
    }

    @FXML
    private void handleExportToPDF() {
        // Логика экспорта в PDF
        reportTextArea.appendText("\n\nЭкспорт в PDF выполнен.");
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) reportTextArea.getScene().getWindow();
        stage.close();
    }
}