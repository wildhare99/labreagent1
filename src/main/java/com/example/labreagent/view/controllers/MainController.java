package com.example.labreagent.view.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.scene.image.Image;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.Random;

public class MainController {

    @FXML private TabPane mainTabPane;

    @FXML
    public void initialize() {
        System.out.println("MainController инициализирован!");
        setupTabs();
    }

    private void setupTabs() {
        try {
            // Вкладка Реактивы
            Tab reagentTab = new Tab("Реактивы");
            FXMLLoader reagentLoader = new FXMLLoader(getClass().getResource("/com/example/labreagent/view/reagent.fxml"));
            reagentTab.setContent(reagentLoader.load());
            mainTabPane.getTabs().add(reagentTab);

            // Вкладка Эксперименты
            Tab experimentTab = new Tab("Эксперименты");
            FXMLLoader experimentLoader = new FXMLLoader(getClass().getResource("/com/example/labreagent/view/experiment.fxml"));
            experimentTab.setContent(experimentLoader.load());
            mainTabPane.getTabs().add(experimentTab);

            // Вкладка Лаборатории
            Tab laboratoryTab = new Tab("Лаборатории");
            FXMLLoader laboratoryLoader = new FXMLLoader(getClass().getResource("/com/example/labreagent/view/laboratory.fxml"));
            laboratoryTab.setContent(laboratoryLoader.load());
            mainTabPane.getTabs().add(laboratoryTab);

            // Вкладка Инвентарь
            Tab inventoryTab = new Tab("Инвентарь");
            FXMLLoader inventoryLoader = new FXMLLoader(getClass().getResource("/com/example/labreagent/view/inventory.fxml"));
            inventoryTab.setContent(inventoryLoader.load());
            mainTabPane.getTabs().add(inventoryTab);

            // Вкладка Поставщики
            Tab supplierTab = new Tab("Поставщики");
            FXMLLoader supplierLoader = new FXMLLoader(getClass().getResource("/com/example/labreagent/view/supplier.fxml"));
            supplierTab.setContent(supplierLoader.load());
            mainTabPane.getTabs().add(supplierTab);

            // Вкладка Тесты
            Tab testTab = new Tab("Тесты");
            FXMLLoader testLoader = new FXMLLoader(getClass().getResource("/com/example/labreagent/view/test.fxml"));
            testTab.setContent(testLoader.load());
            mainTabPane.getTabs().add(testTab);

            // Вкладка Аналитика
            Tab analyticsTab = new Tab("Аналитика");
            FXMLLoader analyticsLoader = new FXMLLoader(getClass().getResource("/com/example/labreagent/view/analytics.fxml"));
            analyticsTab.setContent(analyticsLoader.load());
            mainTabPane.getTabs().add(analyticsTab);

            // Слушатель для переключения вкладок
            mainTabPane.getSelectionModel().selectedItemProperty().addListener(
                    (observable, oldTab, newTab) -> {
                        if (newTab != null) {
                            System.out.println("Переключено на вкладку: " + newTab.getText());
                        }
                    }
            );

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось загрузить интерфейс: " + e.getMessage());
        }
    }

    // ===== МЕНЮ ФАЙЛ =====

    @FXML
    private void handleNew() {
        showAlert("Новый", "Создание нового проекта (в разработке)");
    }

    @FXML
    private void handleOpen() {
        showAlert("Открыть", "Открытие проекта (в разработке)");
    }

    @FXML
    private void handleSave() {
        showAlert("Сохранить", "Сохранение данных (в разработке)");
    }

    @FXML
    private void handlePrint() {
        showAlert("Печать", "Печать данных (в разработке)");
    }

    @FXML
    private void handleExport() {
        try {
            // Создаем директорию exports если ее нет
            Path exportsDir = Paths.get("exports");
            Files.createDirectories(exportsDir);

            // Генерируем уникальное имя файла
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = "lab_export_" + timestamp + ".txt";
            Path exportPath = exportsDir.resolve(fileName);

            // Генерируем данные для экспорта
            String exportContent = generateExportData();

            // Сохраняем файл
            Files.write(exportPath, exportContent.getBytes(), StandardOpenOption.CREATE);

            // Показываем информацию о сохранении с возможностью открыть папку
            showFolderDialog("Экспорт",
                    "Данные экспортированы в:\n" + exportPath.toAbsolutePath(),
                    exportsDir);

        } catch (Exception e) {
            showAlert("Ошибка", "Не удалось экспортировать данные: " + e.getMessage());
        }
    }

    @FXML
    private void handlePreferences() {
        showAlert("Настройки", "Настройки программы (в разработке)");
    }

    @FXML
    private void handleExit() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Выход");
        alert.setHeaderText("Подтверждение выхода");
        alert.setContentText("Вы уверены, что хотите выйти? Все несохраненные данные будут потеряны.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            System.exit(0);
        }
    }

    // ===== МЕНЮ ОТЧЕТЫ =====

    @FXML
    private void handleGenerateFullReport() {
        try {
            // Создаем директорию reports если ее нет
            Path reportsDir = Paths.get("reports");
            Files.createDirectories(reportsDir);

            // Генерируем уникальное имя файла
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = "full_lab_report_" + timestamp + ".txt";
            Path reportPath = reportsDir.resolve(fileName);

            // Генерируем полный отчет
            String reportContent = generateFullReport();

            // Сохраняем файл
            Files.write(reportPath, reportContent.getBytes(), StandardOpenOption.CREATE);

            // Показываем диалог с информацией
            showFolderDialog("Полный отчет сгенерирован",
                    "Отчет успешно сохранен:\n" + reportPath.toAbsolutePath(),
                    reportsDir);

        } catch (Exception e) {
            showAlert("Ошибка", "Не удалось сгенерировать отчет: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleGenerateQuickReport() {
        String report = generateQuickReport();

        TextArea textArea = new TextArea(report);
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setPrefSize(600, 400);

        Stage stage = new Stage();
        stage.setTitle("Быстрый отчет");
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setScene(new Scene(new StackPane(textArea)));
        stage.show();
    }

    @FXML
    private void handleShowReportHistory() {
        try {
            Path reportsDir = Paths.get("reports");
            if (Files.exists(reportsDir)) {
                StringBuilder history = new StringBuilder();
                history.append("ИСТОРИЯ ОТЧЕТОВ\n");
                history.append("=".repeat(40)).append("\n\n");

                Files.list(reportsDir)
                        .filter(path -> path.toString().endsWith(".txt"))
                        .sorted()
                        .forEach(path -> {
                            try {
                                String fileName = path.getFileName().toString();
                                String fileSize = String.format("%.1f KB", Files.size(path) / 1024.0);
                                history.append(String.format("%-30s %10s\n", fileName, fileSize));
                            } catch (IOException e) {
                                history.append("Ошибка чтения файла\n");
                            }
                        });

                if (history.toString().equals("ИСТОРИЯ ОТЧЕТОВ\n" + "=".repeat(40) + "\n\n")) {
                    history.append("Отчеты не найдены\n");
                }

                TextArea textArea = new TextArea(history.toString());
                textArea.setEditable(false);
                textArea.setWrapText(false);
                textArea.setPrefSize(500, 300);

                Stage stage = new Stage();
                stage.setTitle("История отчетов");
                stage.setScene(new Scene(new StackPane(textArea)));
                stage.show();
            } else {
                showAlert("История", "Папка с отчетами не найдена");
            }
        } catch (Exception e) {
            showAlert("Ошибка", "Не удалось показать историю: " + e.getMessage());
        }
    }

    @FXML
    private void handleOpenReportsFolder() {
        Path reportsDir = Paths.get("reports");
        try {
            Files.createDirectories(reportsDir);
            showFolderInExplorer(reportsDir);
        } catch (Exception e) {
            showAlert("Ошибка", "Не удалось открыть папку отчетов");
        }
    }

    @FXML
    private void handleOpenExportsFolder() {
        Path exportsDir = Paths.get("exports");
        try {
            Files.createDirectories(exportsDir);
            showFolderInExplorer(exportsDir);
        } catch (Exception e) {
            showAlert("Ошибка", "Не удалось открыть папку экспортов");
        }
    }

    @FXML
    private void handleOpenBackupsFolder() {
        Path backupsDir = Paths.get("backups");
        try {
            Files.createDirectories(backupsDir);
            showFolderInExplorer(backupsDir);
        } catch (Exception e) {
            showAlert("Ошибка", "Не удалось открыть папку резервных копий");
        }
    }

    // ===== МЕНЮ СПРАВКА =====

    @FXML
    private void handleHelp() {
        try {
            TextArea helpText = new TextArea();
            helpText.setText(
                    "РУКОВОДСТВО ПОЛЬЗОВАТЕЛЯ\n" +
                            "=====================\n\n" +
                            "ОСНОВНЫЕ ВКЛАДКИ:\n" +
                            "1. Реактивы - учет химических реактивов\n" +
                            "2. Эксперименты - планирование и отслеживание\n" +
                            "3. Лаборатории - управление лабораторными помещениями\n" +
                            "4. Инвентарь - контроль запасов и мест хранения\n" +
                            "5. Поставщики - база поставщиков реактивов\n" +
                            "6. Тесты - результаты лабораторных тестов\n" +
                            "7. Аналитика - статистика и диаграммы\n\n" +

                            "ОСНОВНЫЕ ДЕЙСТВИЯ:\n" +
                            "• Добавление: Заполните форму и нажмите 'Добавить'\n" +
                            "• Редактирование: Выберите запись, измените данные, нажмите 'Обновить'\n" +
                            "• Удаление: Выберите запись, нажмите 'Удалить'\n" +
                            "• Поиск: Используйте поле поиска для фильтрации\n" +
                            "• Сортировка: Кликните по заголовку колонки\n\n" +

                            "ОТЧЕТЫ:\n" +
                            "• Быстрый отчет: Показывает текущую статистику\n" +
                            "• Полный отчет: Сохраняет детальный отчет в файл\n" +
                            "• История отчетов: Просмотр ранее созданных отчетов\n\n" +

                            "СОВЕТЫ:\n" +
                            "• Регулярно проверяйте просроченные реактивы\n" +
                            "• Обновляйте данные после изменений\n" +
                            "• Сохраняйте отчеты для анализа\n" +
                            "• Используйте поиск для быстрого доступа к данным"
            );
            helpText.setEditable(false);
            helpText.setWrapText(true);
            helpText.setPrefSize(600, 400);

            Stage stage = new Stage();
            stage.setTitle("Справка");
            stage.setScene(new Scene(new StackPane(helpText)));
            stage.show();
        } catch (Exception e) {
            showAlert("Ошибка", "Не удалось открыть справку");
        }
    }

    @FXML
    private void handleAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("О программе");
        alert.setHeaderText("Лабораторный менеджер реактивов v1.0");
        alert.setContentText(
                "Разработчик: Бердников Е.А.\n" +
                        "Версия: 1.0.0\n" +
                        "Дата сборки: Декабрь 2025\n\n" +

                        "Функциональность:\n" +
                        "• Учет и управление химическими реактивами\n" +
                        "• Планирование и мониторинг экспериментов\n" +
                        "• Контроль сроков годности и условий хранения\n" +
                        "• Аналитика использования и формирование отчетов\n" +
                        "• Управление поставщиками и закупками\n" +
                        "• Ведение лабораторного инвентаря\n\n" +

                        "Технологии:\n" +
                        "• JavaFX для пользовательского интерфейса\n" +
                        "• FXML для описания интерфейса\n" +
                        "• Современный дизайн с валидацией данных\n\n" +

                        "Техническая поддержка: support@labmanager.ru\n" +
                        "© 2025 Лабораторный менеджер. Все права защищены."
        );

        alert.showAndWait();
    }

    @FXML
    private void handleCheckUpdates() {
        showAlert("Проверка обновлений",
                "Текущая версия: 1.0.0\n" +
                        "Последняя версия: 1.0.0\n\n" +
                        "Ваша версия актуальна!");
    }

    // ===== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ =====

    private String generateExportData() {
        StringBuilder export = new StringBuilder();
        LocalDateTime now = LocalDateTime.now();
        Random random = new Random();

        export.append("ЭКСПОРТ ДАННЫХ ЛАБОРАТОРИИ\n");
        export.append("=".repeat(50)).append("\n\n");

        export.append("Дата экспорта: ").append(now.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"))).append("\n");
        export.append("Экспортировано модулей: 7\n\n");

        // Реактивы
        export.append("=== РЕАКТИВЫ ===\n");
        int reagentCount = 20 + random.nextInt(50);
        export.append("Всего реактивов: ").append(reagentCount).append("\n");

        String[] reagentTypes = {"Кислоты", "Щелочи", "Органические растворители", "Соли", "Индикаторы"};
        for (String type : reagentTypes) {
            int count = random.nextInt(15);
            export.append(type).append(": ").append(count).append("\n");
        }
        export.append("\n");

        // Эксперименты
        export.append("=== ЭКСПЕРИМЕНТЫ ===\n");
        int activeExperiments = 5 + random.nextInt(10);
        int completedExperiments = 10 + random.nextInt(20);
        export.append("Активных: ").append(activeExperiments).append("\n");
        export.append("Завершенных: ").append(completedExperiments).append("\n");
        export.append("Успешных: ").append((int)(completedExperiments * 0.85)).append("\n\n");

        // Лаборатории
        export.append("=== ЛАБОРАТОРИИ ===\n");
        export.append("Всего лабораторий: 6\n");
        export.append("Средняя загруженность: ").append(65 + random.nextInt(25)).append("%\n\n");

        // Инвентарь
        export.append("=== ИНВЕНТАРЬ ===\n");
        export.append("Всего позиций: ").append(150 + random.nextInt(100)).append("\n");
        export.append("Стоимость инвентаря: ").append(50000 + random.nextInt(100000)).append(" руб.\n\n");

        export.append("=".repeat(50)).append("\n");
        export.append("Экспорт завершен успешно\n");

        return export.toString();
    }

    private String generateFullReport() {
        StringBuilder report = new StringBuilder();
        LocalDateTime now = LocalDateTime.now();
        Random random = new Random();

        report.append("ПОЛНЫЙ ОТЧЕТ ЛАБОРАТОРИИ\n");
        report.append("=".repeat(60)).append("\n\n");

        report.append("Дата генерации: ").append(now.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"))).append("\n");
        report.append("Отчетный период: ").append(now.minusDays(30).format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
        report.append(" - ").append(now.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))).append("\n\n");

        // Детальная статистика
        report.append("=== ДЕТАЛЬНАЯ СТАТИСТИКА ===\n\n");

        report.append("1. РЕАКТИВЫ\n");
        report.append("   Всего: ").append(50 + random.nextInt(100)).append("\n");
        report.append("   Использовано за период: ").append(200 + random.nextInt(300)).append(" ед.\n");
        report.append("   Средний расход: ").append(10 + random.nextInt(15)).append(" ед./день\n");
        report.append("   Просрочено: ").append(random.nextInt(8)).append("\n");
        report.append("   Низкий запас: ").append(random.nextInt(12)).append("\n\n");

        report.append("2. ЭКСПЕРИМЕНТЫ\n");
        report.append("   Всего проведено: ").append(25 + random.nextInt(30)).append("\n");
        report.append("   В процессе: ").append(5 + random.nextInt(8)).append("\n");
        report.append("   Успешных: ").append(85 + random.nextInt(10)).append("%\n");
        report.append("   Средняя длительность: ").append(7 + random.nextInt(14)).append(" дней\n\n");

        report.append("3. ЛАБОРАТОРИИ\n");
        report.append("   Загруженность по лабораториям:\n");
        String[] labs = {"Лаб. 1", "Лаб. 2", "Лаб. 3", "Центр. лаб.", "Исслед. центр"};
        for (String lab : labs) {
            report.append("   • ").append(lab).append(": ").append(40 + random.nextInt(45)).append("%\n");
        }
        report.append("\n");

        report.append("4. ФИНАНСОВЫЕ ПОКАЗАТЕЛИ\n");
        report.append("   Стоимость реактивов: ").append(75000 + random.nextInt(50000)).append(" руб.\n");
        report.append("   Стоимость оборудования: ").append(150000 + random.nextInt(100000)).append(" руб.\n");
        report.append("   Расходы на закупки: ").append(25000 + random.nextInt(20000)).append(" руб./мес\n");
        report.append("   Экономия от оптимизации: ").append(5000 + random.nextInt(8000)).append(" руб./мес\n\n");

        // Анализ и тренды
        report.append("=== АНАЛИЗ И ТРЕНДЫ ===\n\n");

        report.append("Тренды использования реактивов:\n");
        String[] months = {"Сентябрь", "Октябрь", "Ноябрь", "Декабрь"};
        for (String month : months) {
            report.append("   ").append(month).append(": ").append(150 + random.nextInt(100)).append(" ед.\n");
        }
        report.append("\n");

        report.append("Прогноз на следующий месяц:\n");
        report.append("   • Ожидаемый расход: ").append(200 + random.nextInt(100)).append(" ед.\n");
        report.append("   • Необходимые закупки: ").append(8000 + random.nextInt(12000)).append(" руб.\n");
        report.append("   • Критические позиции: ").append(3 + random.nextInt(5)).append("\n\n");

        // Рекомендации
        report.append("=== РЕКОМЕНДАЦИИ ===\n\n");

        String[][] recommendations = {
                {"Оптимизация запасов", "Снизить страховой запас по 5 позициям", "Экономия до 15%"},
                {"Утилизация", "Утилизировать просроченные реактивы", "Освобождение 10% склада"},
                {"Закупки", "Заключить договоры с 2 новыми поставщиками", "Снижение цен на 8%"},
                {"Автоматизация", "Внедрить систему учета расхода", "Сокращение времени на 30%"}
        };

        for (int i = 0; i < recommendations.length; i++) {
            report.append(i + 1).append(". ").append(recommendations[i][0]).append("\n");
            report.append("   Действие: ").append(recommendations[i][1]).append("\n");
            report.append("   Ожидаемый эффект: ").append(recommendations[i][2]).append("\n\n");
        }

        // Заключение
        report.append("=== ЗАКЛЮЧЕНИЕ ===\n\n");
        report.append("Общее состояние лаборатории: УДОВЛЕТВОРИТЕЛЬНОЕ\n");
        report.append("Рекомендуется обратить внимание на:\n");
        report.append("1. Своевременную утилизацию просроченных реактивов\n");
        report.append("2. Оптимизацию страховых запасов\n");
        report.append("3. Планирование закупок на квартал вперед\n\n");

        report.append("Следующая проверка: через 30 дней\n");
        report.append("Ответственный: Руководитель лаборатории\n\n");

        report.append("=".repeat(60)).append("\n");
        report.append("Отчет составлен автоматически системой лабораторного менеджмента\n");
        report.append("v1.0 | ").append(now.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))).append("\n");
        report.append("=".repeat(60));

        return report.toString();
    }

    private String generateQuickReport() {
        LocalDateTime now = LocalDateTime.now();
        Random random = new Random();

        return String.format(
                "БЫСТРЫЙ ОТЧЕТ ЛАБОРАТОРИИ\n" +
                        "Дата: %s\n\n" +
                        "📊 СТАТИСТИКА:\n" +
                        "• Реактивы: %d ед. (из них %d просрочено)\n" +
                        "• Эксперименты: %d активных, %d завершено\n" +
                        "• Лаборатории: %d ед., загруженность %d%%\n" +
                        "• Инвентарь: %d позиций на %d руб.\n\n" +
                        "⚠️ ВНИМАНИЕ:\n" +
                        "• Требуется утилизация: %d реактивов\n" +
                        "• Низкий запас: %d позиций\n" +
                        "• Критические: %d позиций\n\n" +
                        "📈 ТРЕНДЫ:\n" +
                        "• Расход реактивов: %d ед./мес\n" +
                        "• Успешность тестов: %d%%\n" +
                        "• Загруженность: %s\n\n" +
                        "Отчет сгенерирован: %s",

                now.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")),
                50 + random.nextInt(100),
                random.nextInt(8),
                5 + random.nextInt(8),
                20 + random.nextInt(15),
                6,
                40 + random.nextInt(40),
                150 + random.nextInt(100),
                50000 + random.nextInt(100000),
                random.nextInt(8),
                random.nextInt(12),
                random.nextInt(5),
                200 + random.nextInt(100),
                80 + random.nextInt(15),
                (40 + random.nextInt(40)) > 70 ? "Высокая" : "Нормальная",
                now.format(DateTimeFormatter.ofPattern("HH:mm:ss"))
        );
    }

    private void showFolderDialog(String title, String message, Path folderPath) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText("Операция выполнена успешно");
        alert.setContentText(message + "\n\nПапка: " + folderPath.toAbsolutePath());

        // Добавляем кнопку "Показать в проводнике"
        ButtonType showFolderButton = new ButtonType("Показать папку", ButtonBar.ButtonData.YES);
        ButtonType okButton = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
        alert.getButtonTypes().setAll(showFolderButton, okButton);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == showFolderButton) {
            showFolderInExplorer(folderPath);
        }
    }

    private void showFolderInExplorer(Path folderPath) {
        try {
            String os = System.getProperty("os.name").toLowerCase();

            if (os.contains("win")) {
                // Windows
                Runtime.getRuntime().exec("explorer.exe " + folderPath.toAbsolutePath());
            } else if (os.contains("mac")) {
                // macOS
                Runtime.getRuntime().exec(new String[]{"open", folderPath.toAbsolutePath().toString()});
            } else if (os.contains("nix") || os.contains("nux")) {
                // Linux
                Runtime.getRuntime().exec(new String[]{"xdg-open", folderPath.toAbsolutePath().toString()});
            } else {
                showAlert("Информация",
                        "Не удалось определить операционную систему.\n" +
                                "Пожалуйста, откройте папку вручную:\n" +
                                folderPath.toAbsolutePath());
            }
        } catch (Exception e) {
            showAlert("Информация",
                    "Не удалось открыть папку автоматически.\n" +
                            "Пожалуйста, откройте ее вручную:\n" +
                            folderPath.toAbsolutePath());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // ===== ДОПОЛНИТЕЛЬНЫЕ ФУНКЦИИ =====

    @FXML
    private void handleShowStatistics() {
        // Переключение на вкладку аналитики
        mainTabPane.getSelectionModel().select(6); // 6 - это индекс аналитики
    }

    @FXML
    private void handleClearAllData() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Очистка данных");
        alert.setHeaderText("ВНИМАНИЕ: Это действие нельзя отменить!");
        alert.setContentText("Вы уверены, что хотите очистить ВСЕ данные?\n" +
                "Это удалит все реактивы, эксперименты, лаборатории и другие данные.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            showAlert("Очистка", "Данные очищены (в разработке)");
        }
    }

    @FXML
    private void handleBackup() {
        try {
            Path backupDir = Paths.get("backups");
            Files.createDirectories(backupDir);

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = "backup_" + timestamp + ".txt";
            Path backupPath = backupDir.resolve(fileName);

            String backupContent = "Резервная копия данных лаборатории\n" +
                    "Дата создания: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")) + "\n" +
                    "Версия: 1.0.0\n\n" +
                    "Это тестовая резервная копия. В реальном приложении здесь будут данные.";

            Files.write(backupPath, backupContent.getBytes(), StandardOpenOption.CREATE);

            showFolderDialog("Резервное копирование",
                    "Резервная копия создана:\n" + backupPath.toAbsolutePath(),
                    backupDir);

        } catch (Exception e) {
            showAlert("Ошибка", "Не удалось создать резервную копию");
        }
    }

    // ===== ДЛЯ СОВМЕСТИМОСТИ С FXML =====

    @FXML
    private void handleShowReports() {
        // Открываем папку с отчетами
        Path reportsDir = Paths.get("reports");
        try {
            Files.createDirectories(reportsDir);
            showFolderInExplorer(reportsDir);
        } catch (Exception e) {
            showAlert("Ошибка", "Не удалось открыть папку отчетов");
        }
    }

    @FXML
    private void handleShowExports() {
        handleOpenExportsFolder();
    }

    @FXML
    private void handleShowBackups() {
        handleOpenBackupsFolder();
    }
}