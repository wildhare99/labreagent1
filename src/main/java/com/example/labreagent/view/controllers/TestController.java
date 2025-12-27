package com.example.labreagent.view.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class TestController {

    @FXML private TableView<Test> testTable;
    @FXML private TableColumn<Test, String> experimentColumn;
    @FXML private TableColumn<Test, String> reagentColumn;
    @FXML private TableColumn<Test, Double> quantityColumn;
    @FXML private TableColumn<Test, String> resultColumn;
    @FXML private TableColumn<Test, String> statusColumn;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> experimentComboBox;
    @FXML private ComboBox<String> reagentComboBox;
    @FXML private TextField quantityField;
    @FXML private ComboBox<String> statusComboBox;
    @FXML private TextField technicianField;
    @FXML private TextField temperatureField;
    @FXML private TextField humidityField;
    @FXML private TextArea resultField;
    @FXML private TextArea notesField;

    private ObservableList<Test> testList = FXCollections.observableArrayList();
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    @FXML
    private void initialize() {
        System.out.println("TestController инициализирован!");

        experimentColumn.setCellValueFactory(new PropertyValueFactory<>("experiment"));
        reagentColumn.setCellValueFactory(new PropertyValueFactory<>("reagent"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        resultColumn.setCellValueFactory(new PropertyValueFactory<>("result"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        experimentComboBox.setItems(FXCollections.observableArrayList(
                "Тест pH раствора", "Хроматография", "Спектрометрия", "Титрование"
        ));
        reagentComboBox.setItems(FXCollections.observableArrayList(
                "Натрия гидроксид", "Соляная кислота", "Этанол", "Дистиллированная вода"
        ));
        statusComboBox.setItems(FXCollections.observableArrayList(
                "Запланирован", "В процессе", "Завершен", "Отменен", "Неудачно"
        ));

        loadTestData();

        testTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> showTestDetails(newValue));
    }

    @FXML
    private void handleAddTest() {
        try {
            // Валидация обязательных полей
            if (experimentComboBox.getValue() == null) {
                showAlert("Ошибка", "Выберите эксперимент");
                return;
            }

            if (reagentComboBox.getValue() == null) {
                showAlert("Ошибка", "Выберите реактив");
                return;
            }

            if (quantityField.getText().trim().isEmpty()) {
                showAlert("Ошибка", "Введите количество");
                return;
            }

            if (technicianField.getText().trim().isEmpty()) {
                showAlert("Ошибка", "Введите техника");
                return;
            }

            // Валидация числовых полей
            double quantity = validateAndGetDouble("Количество", quantityField.getText(), false);
            if (quantity <= 0) {
                showAlert("Ошибка", "Количество должно быть больше 0");
                return;
            }

            double temperature = validateAndGetDouble("Температура", temperatureField.getText(), true);
            if (temperature < -273) {
                showAlert("Ошибка", "Температура не может быть ниже абсолютного нуля (-273°C)");
                return;
            }

            double humidity = validateAndGetDouble("Влажность", humidityField.getText(), true);
            if (humidity < 0 || humidity > 100) {
                showAlert("Ошибка", "Влажность должна быть от 0% до 100%");
                return;
            }

            Test test = new Test(
                    experimentComboBox.getValue(),
                    reagentComboBox.getValue(),
                    quantity,
                    resultField.getText().trim(),
                    statusComboBox.getValue() != null ? statusComboBox.getValue() : "Запланирован",
                    technicianField.getText().trim(),
                    temperatureField.getText().trim(),
                    humidityField.getText().trim(),
                    notesField.getText().trim()
            );

            testList.add(test);
            clearFields();
            showAlert("Успех", "Тест добавлен: " + test.getExperiment());

        } catch (Exception e) {
            showAlert("Ошибка", "Ошибка при добавлении: " + e.getMessage());
        }
    }

    @FXML
    private void handleUpdateTest() {
        int selectedIndex = testTable.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            try {
                // Валидация обязательных полей
                if (experimentComboBox.getValue() == null) {
                    showAlert("Ошибка", "Выберите эксперимент");
                    return;
                }

                if (reagentComboBox.getValue() == null) {
                    showAlert("Ошибка", "Выберите реактив");
                    return;
                }

                if (quantityField.getText().trim().isEmpty()) {
                    showAlert("Ошибка", "Введите количество");
                    return;
                }

                if (technicianField.getText().trim().isEmpty()) {
                    showAlert("Ошибка", "Введите техника");
                    return;
                }

                // Валидация числовых полей
                double quantity = validateAndGetDouble("Количество", quantityField.getText(), false);
                if (quantity <= 0) {
                    showAlert("Ошибка", "Количество должно быть больше 0");
                    return;
                }

                double temperature = validateAndGetDouble("Температура", temperatureField.getText(), true);
                if (temperature < -273) {
                    showAlert("Ошибка", "Температура не может быть ниже абсолютного нуля (-273°C)");
                    return;
                }

                double humidity = validateAndGetDouble("Влажность", humidityField.getText(), true);
                if (humidity < 0 || humidity > 100) {
                    showAlert("Ошибка", "Влажность должна быть от 0% до 100%");
                    return;
                }

                Test test = testList.get(selectedIndex);

                test.setExperiment(experimentComboBox.getValue());
                test.setReagent(reagentComboBox.getValue());
                test.setQuantity(quantity);
                test.setResult(resultField.getText().trim());
                test.setStatus(statusComboBox.getValue());
                test.setTechnician(technicianField.getText().trim());
                test.setTemperature(temperatureField.getText().trim());
                test.setHumidity(humidityField.getText().trim());
                test.setNotes(notesField.getText().trim());

                testTable.refresh();
                showAlert("Успех", "Тест обновлен: " + test.getExperiment());

            } catch (Exception e) {
                showAlert("Ошибка", "Ошибка при обновлении: " + e.getMessage());
            }
        } else {
            showAlert("Ошибка", "Выберите тест для обновления");
        }
    }

    @FXML
    private void handleDeleteTest() {
        int selectedIndex = testTable.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            Test test = testList.get(selectedIndex);
            testList.remove(selectedIndex);
            clearFields();
            showAlert("Успех", "Тест удален: " + test.getExperiment());
        } else {
            showAlert("Ошибка", "Выберите тест для удаления");
        }
    }

    @FXML
    private void handleSearch() {
        String searchText = searchField.getText().toLowerCase().trim();
        if (searchText.isEmpty()) {
            testTable.setItems(testList);
            return;
        }

        ObservableList<Test> filteredList = FXCollections.observableArrayList();
        for (Test test : testList) {
            if (test.getExperiment().toLowerCase().contains(searchText) ||
                    test.getReagent().toLowerCase().contains(searchText) ||
                    test.getResult().toLowerCase().contains(searchText) ||
                    test.getStatus().toLowerCase().contains(searchText) ||
                    test.getTechnician().toLowerCase().contains(searchText)) {
                filteredList.add(test);
            }
        }
        testTable.setItems(filteredList);
    }

    @FXML
    private void handleMarkCompleted() {
        int selectedIndex = testTable.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            Test test = testList.get(selectedIndex);
            test.setStatus("Завершен");
            testTable.refresh();
            showAlert("Статус", "Тест отмечен как завершенный: " + test.getExperiment());
        } else {
            showAlert("Ошибка", "Выберите тест");
        }
    }

    @FXML
    private void handleMarkFailed() {
        int selectedIndex = testTable.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            Test test = testList.get(selectedIndex);
            test.setStatus("Неудачно");
            testTable.refresh();
            showAlert("Статус", "Тест отмечен как неудачный: " + test.getExperiment());
        } else {
            showAlert("Ошибка", "Выберите тест");
        }
    }

    private double validateAndGetDouble(String fieldName, String value, boolean allowEmpty) {
        if (allowEmpty && (value == null || value.trim().isEmpty())) {
            return 0.0;
        }

        try {
            double number = Double.parseDouble(value.trim());
            return number;
        } catch (NumberFormatException e) {
            showAlert("Ошибка", "Некорректное значение в поле '" + fieldName + "'. Введите число.");
            throw new IllegalArgumentException("Некорректное число: " + fieldName);
        }
    }

    private void loadTestData() {
        testList.addAll(
                new Test("Тест pH раствора", "Натрия гидроксид", 10.5, "pH = 7.2", "Завершен",
                        "Иванов И.И.", "25.0", "45", "Результат в пределах нормы"),
                new Test("Хроматография", "Этанол", 50.0, "Пик при 240нм", "В процессе",
                        "Петрова А.С.", "22.5", "50", "Требуется повторный анализ")
        );

        testTable.setItems(testList);
    }

    private void showTestDetails(Test test) {
        if (test != null) {
            experimentComboBox.setValue(test.getExperiment());
            reagentComboBox.setValue(test.getReagent());
            quantityField.setText(String.valueOf(test.getQuantity()));
            statusComboBox.setValue(test.getStatus());
            technicianField.setText(test.getTechnician());
            temperatureField.setText(test.getTemperature());
            humidityField.setText(test.getHumidity());
            resultField.setText(test.getResult());
            notesField.setText(test.getNotes());
        } else {
            clearFields();
        }
    }

    private void clearFields() {
        experimentComboBox.setValue(null);
        reagentComboBox.setValue(null);
        quantityField.clear();
        statusComboBox.setValue(null);
        technicianField.clear();
        temperatureField.clear();
        humidityField.clear();
        resultField.clear();
        notesField.clear();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class Test {
        private String experiment;
        private String reagent;
        private Double quantity;
        private String result;
        private String status;
        private String technician;
        private String temperature;
        private String humidity;
        private String notes;
        private LocalDate testDate;

        public Test() {
            this.testDate = LocalDate.now();
        }

        public Test(String experiment, String reagent, Double quantity,
                    String result, String status, String technician,
                    String temperature, String humidity, String notes) {
            this();
            this.experiment = experiment;
            this.reagent = reagent;
            this.quantity = quantity;
            this.result = result;
            this.status = status;
            this.technician = technician;
            this.temperature = temperature;
            this.humidity = humidity;
            this.notes = notes;
        }

        public String getExperiment() { return experiment; }
        public void setExperiment(String experiment) { this.experiment = experiment; }
        public String getReagent() { return reagent; }
        public void setReagent(String reagent) { this.reagent = reagent; }
        public Double getQuantity() { return quantity; }
        public void setQuantity(Double quantity) { this.quantity = quantity; }
        public String getResult() { return result; }
        public void setResult(String result) { this.result = result; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getTechnician() { return technician; }
        public void setTechnician(String technician) { this.technician = technician; }
        public String getTemperature() { return temperature; }
        public void setTemperature(String temperature) { this.temperature = temperature; }
        public String getHumidity() { return humidity; }
        public void setHumidity(String humidity) { this.humidity = humidity; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
        public LocalDate getTestDate() { return testDate; }
        public void setTestDate(LocalDate testDate) { this.testDate = testDate; }
    }
}