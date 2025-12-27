package com.example.labreagent.view.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;
import java.util.Optional;

import com.example.labreagent.model.entity.Reagent;

public class ReagentController {

    @FXML private TableView<Reagent> reagentTable;
    @FXML private TableColumn<Reagent, String> nameColumn;
    @FXML private TableColumn<Reagent, Double> quantityColumn;
    @FXML private TableColumn<Reagent, String> unitColumn;
    @FXML private TableColumn<Reagent, String> expiryColumn;

    @FXML private TextField searchField;
    @FXML private TextField nameField;
    @FXML private TextField descriptionField;
    @FXML private TextField quantityField;
    @FXML private ComboBox<String> unitComboBox;
    @FXML private DatePicker expiryDatePicker;
    @FXML private TextField minQuantityField;
    @FXML private TextField costField;
    @FXML private TextField chemicalFormulaField;
    @FXML private ComboBox<String> hazardClassComboBox;
    @FXML private TextField storageConditionsField;
    @FXML private TextField criticalityField;

    private ObservableList<Reagent> reagentList = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        unitColumn.setCellValueFactory(new PropertyValueFactory<>("unit"));
        expiryColumn.setCellValueFactory(new PropertyValueFactory<>("expiryDate"));

        unitComboBox.setItems(FXCollections.observableArrayList("г", "кг", "мл", "л", "шт"));
        hazardClassComboBox.setItems(FXCollections.observableArrayList(
                "1 - Взрывоопасный", "2 - Воспламеняющийся", "3 - Окислитель",
                "4 - Коррозийный", "5 - Токсичный", "6 - Радиоактивный", "7 - Безопасный"
        ));

        loadTestData();

        reagentTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> showReagentDetails(newValue));
    }

    private void loadTestData() {
        Reagent reagent1 = new Reagent("Натрия гидроксид", 500.0, "г");
        reagent1.setChemicalFormula("NaOH");
        reagent1.setDescription("Гидроксид натрия");
        reagent1.setExpiryDate(LocalDate.now().plusMonths(6));
        reagent1.setMinQuantity(100.0);
        reagent1.setCost(1500.0);
        reagent1.setHazardClass("4 - Коррозийный");
        reagent1.setStorageConditions("Сухое место");
        reagent1.setCriticality(0.9);

        Reagent reagent2 = new Reagent("Соляная кислота", 1000.0, "мл");
        reagent2.setChemicalFormula("HCl");
        reagent2.setDescription("Кислота соляная");
        reagent2.setExpiryDate(LocalDate.now().plusMonths(12));
        reagent2.setMinQuantity(200.0);
        reagent2.setCost(800.0);
        reagent2.setHazardClass("4 - Коррозийный");
        reagent2.setStorageConditions("Прохладное место");
        reagent2.setCriticality(0.8);

        reagentList.addAll(reagent1, reagent2);
        reagentTable.setItems(reagentList);
    }

    @FXML
    private void handleAddReagent() {
        try {
            // Валидация обязательных полей
            if (nameField.getText().trim().isEmpty()) {
                showAlert("Ошибка", "Введите название реактива");
                return;
            }

            if (chemicalFormulaField.getText().trim().isEmpty()) {
                showAlert("Ошибка", "Введите химическую формулу");
                return;
            }

            if (quantityField.getText().trim().isEmpty()) {
                showAlert("Ошибка", "Введите количество");
                return;
            }

            // Валидация числовых полей
            double quantity = validateAndGetDouble("Количество", quantityField.getText(), false);
            if (quantity < 0) return;

            double minQuantity = validateAndGetDouble("Минимальный остаток", minQuantityField.getText(), true);
            if (minQuantity < 0) return;

            double cost = validateAndGetDouble("Стоимость", costField.getText(), true);
            if (cost < 0) return;

            // Проверка на дубликат (название + формула)
            String newName = nameField.getText().trim().toLowerCase();
            String newFormula = chemicalFormulaField.getText().trim().toLowerCase();

            Optional<Reagent> existingReagent = reagentList.stream()
                    .filter(r -> r.getName().toLowerCase().equals(newName) &&
                            r.getChemicalFormula().toLowerCase().equals(newFormula))
                    .findFirst();

            if (existingReagent.isPresent()) {
                Reagent duplicate = existingReagent.get();

                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Дубликат реактива");
                alert.setHeaderText("Реактив '" + duplicate.getName() + "' уже существует");
                alert.setContentText("Химическая формула: " + duplicate.getChemicalFormula() + "\n" +
                        "Текущее количество: " + duplicate.getQuantity() + " " + duplicate.getUnit() + "\n\n" +
                        "Хотите обновить существующий реактив?");

                ButtonType updateButton = new ButtonType("Обновить");
                ButtonType addNewButton = new ButtonType("Добавить как новый");
                ButtonType cancelButton = new ButtonType("Отмена", ButtonBar.ButtonData.CANCEL_CLOSE);

                alert.getButtonTypes().setAll(updateButton, addNewButton, cancelButton);

                Optional<ButtonType> result = alert.showAndWait();
                if (result.isPresent()) {
                    if (result.get() == updateButton) {
                        showReagentDetails(duplicate);
                        return;
                    } else if (result.get() == cancelButton) {
                        return;
                    }
                    // Если выбрано "Добавить как новый" - продолжаем
                }
            }

            // Проверка срока годности
            if (expiryDatePicker.getValue() != null &&
                    expiryDatePicker.getValue().isBefore(LocalDate.now())) {
                showAlert("Внимание", "Срок годности истек или истекает сегодня!");
            }

            Reagent reagent = new Reagent();
            reagent.setName(nameField.getText().trim());
            reagent.setChemicalFormula(chemicalFormulaField.getText().trim());
            reagent.setQuantity(quantity);
            reagent.setUnit(unitComboBox.getValue() != null ? unitComboBox.getValue() : "шт");
            reagent.setExpiryDate(expiryDatePicker.getValue());
            reagent.setDescription(descriptionField.getText().trim());
            reagent.setMinQuantity(minQuantity);
            reagent.setCost(cost);
            reagent.setHazardClass(hazardClassComboBox.getValue());
            reagent.setStorageConditions(storageConditionsField.getText().trim());

            if (!criticalityField.getText().trim().isEmpty()) {
                double criticality = validateAndGetDouble("Критичность", criticalityField.getText(), false);
                if (criticality >= 0 && criticality <= 1) {
                    reagent.setCriticality(criticality);
                }
            }

            reagentList.add(reagent);
            clearFields();
            showAlert("Успех", "Реактив добавлен: " + reagent.getName());

        } catch (Exception e) {
            showAlert("Ошибка", "Ошибка при добавлении: " + e.getMessage());
        }
    }

    @FXML
    private void handleUpdateReagent() {
        int selectedIndex = reagentTable.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            try {
                // Валидация обязательных полей
                if (nameField.getText().trim().isEmpty()) {
                    showAlert("Ошибка", "Введите название реактива");
                    return;
                }

                if (chemicalFormulaField.getText().trim().isEmpty()) {
                    showAlert("Ошибка", "Введите химическую формулу");
                    return;
                }

                // Валидация числовых полей
                double quantity = validateAndGetDouble("Количество", quantityField.getText(), false);
                if (quantity < 0) return;

                double minQuantity = validateAndGetDouble("Минимальный остаток", minQuantityField.getText(), true);
                if (minQuantity < 0) return;

                double cost = validateAndGetDouble("Стоимость", costField.getText(), true);
                if (cost < 0) return;

                Reagent reagent = reagentList.get(selectedIndex);

                // Проверяем, не дублирует ли обновленная запись другой реактив
                String newName = nameField.getText().trim().toLowerCase();
                String newFormula = chemicalFormulaField.getText().trim().toLowerCase();

                Optional<Reagent> duplicate = reagentList.stream()
                        .filter(r -> !r.getId().equals(reagent.getId()) &&
                                r.getName().toLowerCase().equals(newName) &&
                                r.getChemicalFormula().toLowerCase().equals(newFormula))
                        .findFirst();

                if (duplicate.isPresent()) {
                    showAlert("Ошибка", "Реактив с таким названием и формулой уже существует!");
                    return;
                }

                reagent.setName(nameField.getText().trim());
                reagent.setDescription(descriptionField.getText().trim());
                reagent.setQuantity(quantity);
                reagent.setUnit(unitComboBox.getValue() != null ? unitComboBox.getValue() : "шт");
                reagent.setExpiryDate(expiryDatePicker.getValue());
                reagent.setChemicalFormula(chemicalFormulaField.getText().trim());
                reagent.setMinQuantity(minQuantity);
                reagent.setCost(cost);
                reagent.setHazardClass(hazardClassComboBox.getValue());
                reagent.setStorageConditions(storageConditionsField.getText().trim());

                if (!criticalityField.getText().trim().isEmpty()) {
                    double criticality = validateAndGetDouble("Критичность", criticalityField.getText(), false);
                    if (criticality >= 0 && criticality <= 1) {
                        reagent.setCriticality(criticality);
                    }
                }

                reagentTable.refresh();
                showAlert("Успех", "Реактив обновлен: " + reagent.getName());

            } catch (Exception e) {
                showAlert("Ошибка", "Ошибка при обновлении: " + e.getMessage());
            }
        } else {
            showAlert("Ошибка", "Выберите реактив для обновления");
        }
    }

    @FXML
    private void handleDeleteReagent() {
        int selectedIndex = reagentTable.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            Reagent reagent = reagentList.get(selectedIndex);
            reagentList.remove(selectedIndex);
            clearFields();
            showAlert("Успех", "Реактив удален: " + reagent.getName());
        } else {
            showAlert("Ошибка", "Выберите реактив для удаления");
        }
    }

    @FXML
    private void handleSearch() {
        String searchText = searchField.getText().toLowerCase().trim();
        if (searchText.isEmpty()) {
            reagentTable.setItems(reagentList);
            return;
        }

        ObservableList<Reagent> filteredList = FXCollections.observableArrayList();
        for (Reagent reagent : reagentList) {
            if (reagent.getName().toLowerCase().contains(searchText) ||
                    reagent.getDescription().toLowerCase().contains(searchText) ||
                    reagent.getChemicalFormula().toLowerCase().contains(searchText)) {
                filteredList.add(reagent);
            }
        }
        reagentTable.setItems(filteredList);
    }

    @FXML
    private void handleClear() {
        searchField.clear();
        reagentTable.setItems(reagentList);
    }

    @FXML
    private void handleShowExpired() {
        ObservableList<Reagent> filteredList = FXCollections.observableArrayList();
        LocalDate today = LocalDate.now();

        for (Reagent reagent : reagentList) {
            if (reagent.getExpiryDate() != null &&
                    reagent.getExpiryDate().isBefore(today)) {
                filteredList.add(reagent);
            }
        }

        if (filteredList.isEmpty()) {
            showAlert("Информация", "Нет просроченных реактивов");
        } else {
            reagentTable.setItems(filteredList);
        }
    }

    @FXML
    private void handleShowLowStock() {
        ObservableList<Reagent> filteredList = FXCollections.observableArrayList();

        for (Reagent reagent : reagentList) {
            if (reagent.isLowStock()) {
                filteredList.add(reagent);
            }
        }

        if (filteredList.isEmpty()) {
            showAlert("Информация", "Нет реактивов с низким запасом");
            reagentTable.setItems(reagentList);
        } else {
            reagentTable.setItems(filteredList);
        }
    }

    private double validateAndGetDouble(String fieldName, String value, boolean allowEmpty) {
        if (allowEmpty && (value == null || value.trim().isEmpty())) {
            return 0.0;
        }

        if (value.trim().isEmpty()) {
            showAlert("Ошибка", "Поле '" + fieldName + "' обязательно для заполнения");
            throw new IllegalArgumentException("Пустое поле: " + fieldName);
        }

        try {
            double number = Double.parseDouble(value.trim());
            if (number < 0) {
                showAlert("Ошибка", "Поле '" + fieldName + "' не может быть отрицательным");
                throw new IllegalArgumentException("Отрицательное значение: " + fieldName);
            }
            return number;
        } catch (NumberFormatException e) {
            showAlert("Ошибка", "Некорректное значение в поле '" + fieldName + "'. Введите число.");
            throw new IllegalArgumentException("Некорректное число: " + fieldName);
        }
    }

    private void showReagentDetails(Reagent reagent) {
        if (reagent != null) {
            nameField.setText(reagent.getName());
            descriptionField.setText(reagent.getDescription());
            quantityField.setText(String.valueOf(reagent.getQuantity()));
            unitComboBox.setValue(reagent.getUnit());
            expiryDatePicker.setValue(reagent.getExpiryDate());
            chemicalFormulaField.setText(reagent.getChemicalFormula());
            minQuantityField.setText(reagent.getMinQuantity() != null ? String.valueOf(reagent.getMinQuantity()) : "");
            costField.setText(reagent.getCost() != null ? String.valueOf(reagent.getCost()) : "");
            hazardClassComboBox.setValue(reagent.getHazardClass());
            storageConditionsField.setText(reagent.getStorageConditions());
            criticalityField.setText(reagent.getCriticality() != null ? String.valueOf(reagent.getCriticality()) : "");
        } else {
            clearFields();
        }
    }

    private void clearFields() {
        nameField.clear();
        descriptionField.clear();
        quantityField.clear();
        unitComboBox.setValue(null);
        expiryDatePicker.setValue(null);
        chemicalFormulaField.clear();
        minQuantityField.clear();
        costField.clear();
        hazardClassComboBox.setValue(null);
        storageConditionsField.clear();
        criticalityField.clear();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}