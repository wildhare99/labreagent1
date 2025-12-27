package com.example.labreagent.view.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import com.example.labreagent.model.entity.Inventory;
import com.example.labreagent.model.entity.Reagent;
import javafx.util.StringConverter;

public class InventoryController {

    @FXML private TableView<Inventory> inventoryTable;
    @FXML private TableColumn<Inventory, String> reagentNameColumn;
    @FXML private TableColumn<Inventory, Double> quantityColumn;
    @FXML private TableColumn<Inventory, String> locationColumn;
    @FXML private TableColumn<Inventory, String> lastRestockColumn;

    @FXML private TextField searchField;
    @FXML private ComboBox<Reagent> reagentComboBox;
    @FXML private TextField quantityField;
    @FXML private TextField reorderPointField;
    @FXML private TextField optimalQuantityField;
    @FXML private TextField locationField;
    @FXML private TextField batchNumberField;

    private ObservableList<Inventory> inventoryList = FXCollections.observableArrayList();
    private ObservableList<Reagent> reagentList = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        // Настройка колонок таблицы
        reagentNameColumn.setCellValueFactory(cellData -> {
            Reagent reagent = findReagentById(cellData.getValue().getReagentId());
            return new javafx.beans.property.SimpleStringProperty(reagent != null ? reagent.getName() : "Неизвестно");
        });
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        locationColumn.setCellValueFactory(new PropertyValueFactory<>("storageLocation"));
        lastRestockColumn.setCellValueFactory(cellData -> {
            LocalDateTime date = cellData.getValue().getLastRestockDate();
            return new javafx.beans.property.SimpleStringProperty(
                    date != null ? date.toLocalDate().toString() : "Не было"
            );
        });

        // Настройка ComboBox для реактивов
        reagentComboBox.setConverter(new StringConverter<Reagent>() {
            @Override
            public String toString(Reagent reagent) {
                return reagent != null ? reagent.getName() + " (" + reagent.getChemicalFormula() + ")" : "";
            }

            @Override
            public Reagent fromString(String string) {
                return null; // Не нужно для выбора из списка
            }
        });

        loadTestData();
        reagentComboBox.setItems(reagentList);

        inventoryTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> showInventoryDetails(newValue));
    }

    @FXML
    private void handleAddInventory() {
        try {
            // Валидация обязательных полей
            if (reagentComboBox.getValue() == null) {
                showAlert("Ошибка", "Выберите реактив");
                return;
            }

            if (quantityField.getText().trim().isEmpty()) {
                showAlert("Ошибка", "Введите количество");
                return;
            }

            if (locationField.getText().trim().isEmpty()) {
                showAlert("Ошибка", "Введите место хранения");
                return;
            }

            if (batchNumberField.getText().trim().isEmpty()) {
                showAlert("Ошибка", "Введите номер партии");
                return;
            }

            // Валидация числовых полей
            double quantity = validateAndGetDouble("Количество", quantityField.getText(), false);
            if (quantity <= 0) {
                showAlert("Ошибка", "Количество должно быть больше 0");
                return;
            }

            double reorderPoint = validateAndGetDouble("Точка заказа", reorderPointField.getText(), true);
            if (reorderPoint < 0) return;

            double optimalQuantity = validateAndGetDouble("Оптимальное количество", optimalQuantityField.getText(), true);
            if (optimalQuantity < 0) return;

            // Проверка логики: оптимальное количество должно быть больше точки заказа
            if (optimalQuantity > 0 && reorderPoint > 0 && optimalQuantity <= reorderPoint) {
                showAlert("Внимание", "Оптимальное количество должно быть больше точки заказа");
            }

            Reagent selectedReagent = reagentComboBox.getValue();
            String batchNumber = batchNumberField.getText().trim();
            String location = locationField.getText().trim();

            // Проверка на дубликат (реактив + партия + место хранения)
            Optional<Inventory> existingItem = inventoryList.stream()
                    .filter(i -> i.getReagentId().equals(selectedReagent.getId()) &&
                            i.getBatchNumber().equalsIgnoreCase(batchNumber) &&
                            i.getStorageLocation().equalsIgnoreCase(location))
                    .findFirst();

            if (existingItem.isPresent()) {
                Inventory duplicate = existingItem.get();

                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Дубликат инвентаря");
                alert.setHeaderText("Позиция уже существует на складе");
                alert.setContentText("Реактив: " + selectedReagent.getName() + "\n" +
                        "Партия: " + duplicate.getBatchNumber() + "\n" +
                        "Место: " + duplicate.getStorageLocation() + "\n" +
                        "Текущее количество: " + duplicate.getQuantity() + "\n\n" +
                        "Хотите пополнить существующий запас?");

                ButtonType restockButton = new ButtonType("Пополнить");
                ButtonType addNewButton = new ButtonType("Добавить как новую");
                ButtonType cancelButton = new ButtonType("Отмена", ButtonBar.ButtonData.CANCEL_CLOSE);

                alert.getButtonTypes().setAll(restockButton, addNewButton, cancelButton);

                Optional<ButtonType> result = alert.showAndWait();
                if (result.isPresent()) {
                    if (result.get() == restockButton) {
                        // Пополняем существующий запас
                        duplicate.restock(quantity);
                        duplicate.setLastRestockDate(LocalDateTime.now());
                        inventoryTable.refresh();
                        showAlert("Успех", "Запас пополнен на " + quantity +
                                ". Текущее количество: " + duplicate.getQuantity());
                        clearFields();
                        return;
                    } else if (result.get() == cancelButton) {
                        return;
                    }
                    // Если выбрано "Добавить как новую" - продолжаем
                }
            }

            Inventory item = new Inventory();
            item.setReagentId(selectedReagent.getId());
            item.setQuantity(quantity);
            item.setReorderPoint(reorderPoint > 0 ? reorderPoint : null);
            item.setOptimalQuantity(optimalQuantity > 0 ? optimalQuantity : null);
            item.setStorageLocation(location);
            item.setBatchNumber(batchNumber);
            item.setLastRestockDate(LocalDateTime.now());

            inventoryList.add(item);
            clearFields();
            showAlert("Успех", "Позиция инвентаря добавлена: " + selectedReagent.getName());

        } catch (Exception e) {
            showAlert("Ошибка", "Ошибка при добавлении: " + e.getMessage());
        }
    }

    @FXML
    private void handleUpdateInventory() {
        int selectedIndex = inventoryTable.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            try {
                // Валидация обязательных полей
                if (reagentComboBox.getValue() == null) {
                    showAlert("Ошибка", "Выберите реактив");
                    return;
                }

                if (quantityField.getText().trim().isEmpty()) {
                    showAlert("Ошибка", "Введите количество");
                    return;
                }

                if (locationField.getText().trim().isEmpty()) {
                    showAlert("Ошибка", "Введите место хранения");
                    return;
                }

                if (batchNumberField.getText().trim().isEmpty()) {
                    showAlert("Ошибка", "Введите номер партии");
                    return;
                }

                // Валидация числовых полей
                double quantity = validateAndGetDouble("Количество", quantityField.getText(), false);
                if (quantity <= 0) {
                    showAlert("Ошибка", "Количество должно быть больше 0");
                    return;
                }

                double reorderPoint = validateAndGetDouble("Точка заказа", reorderPointField.getText(), true);
                if (reorderPoint < 0) return;

                double optimalQuantity = validateAndGetDouble("Оптимальное количество", optimalQuantityField.getText(), true);
                if (optimalQuantity < 0) return;

                Inventory item = inventoryList.get(selectedIndex);
                Reagent selectedReagent = reagentComboBox.getValue();
                String batchNumber = batchNumberField.getText().trim();
                String location = locationField.getText().trim();

                // Проверка на дубликат при обновлении
                Optional<Inventory> duplicate = inventoryList.stream()
                        .filter(i -> !i.getId().equals(item.getId()) &&
                                i.getReagentId().equals(selectedReagent.getId()) &&
                                i.getBatchNumber().equalsIgnoreCase(batchNumber) &&
                                i.getStorageLocation().equalsIgnoreCase(location))
                        .findFirst();

                if (duplicate.isPresent()) {
                    showAlert("Ошибка",
                            "Позиция с таким реактивом, партией и местом хранения уже существует!\n" +
                                    "Реактив: " + selectedReagent.getName() + "\n" +
                                    "Партия: " + duplicate.get().getBatchNumber() + "\n" +
                                    "Место: " + duplicate.get().getStorageLocation());
                    return;
                }

                item.setReagentId(selectedReagent.getId());
                item.setQuantity(quantity);
                item.setReorderPoint(reorderPoint > 0 ? reorderPoint : null);
                item.setOptimalQuantity(optimalQuantity > 0 ? optimalQuantity : null);
                item.setStorageLocation(location);
                item.setBatchNumber(batchNumber);

                inventoryTable.refresh();
                showAlert("Успех", "Позиция инвентаря обновлена: " + selectedReagent.getName());

            } catch (Exception e) {
                showAlert("Ошибка", "Ошибка при обновлении: " + e.getMessage());
            }
        } else {
            showAlert("Ошибка", "Выберите позицию для обновления");
        }
    }

    @FXML
    private void handleDeleteInventory() {
        int selectedIndex = inventoryTable.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            Inventory item = inventoryList.get(selectedIndex);
            Reagent reagent = findReagentById(item.getReagentId());
            inventoryList.remove(selectedIndex);
            clearFields();
            showAlert("Успех", "Позиция удалена: " + (reagent != null ? reagent.getName() : "Неизвестно"));
        } else {
            showAlert("Ошибка", "Выберите позицию для удаления");
        }
    }

    @FXML
    private void handleSearch() {
        String searchText = searchField.getText().toLowerCase().trim();
        if (searchText.isEmpty()) {
            inventoryTable.setItems(inventoryList);
            return;
        }

        ObservableList<Inventory> filteredList = FXCollections.observableArrayList();
        for (Inventory item : inventoryList) {
            Reagent reagent = findReagentById(item.getReagentId());
            if (reagent != null &&
                    (reagent.getName().toLowerCase().contains(searchText) ||
                            reagent.getChemicalFormula().toLowerCase().contains(searchText) ||
                            item.getStorageLocation().toLowerCase().contains(searchText) ||
                            item.getBatchNumber().toLowerCase().contains(searchText))) {
                filteredList.add(item);
            }
        }
        inventoryTable.setItems(filteredList);
    }

    @FXML
    private void handleRestock() {
        int selectedIndex = inventoryTable.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            Inventory item = inventoryList.get(selectedIndex);
            Reagent reagent = findReagentById(item.getReagentId());

            TextInputDialog dialog = new TextInputDialog("0");
            dialog.setTitle("Пополнение запаса");
            dialog.setHeaderText("Пополнение: " + (reagent != null ? reagent.getName() : "Неизвестно"));
            dialog.setContentText("Введите количество для добавления:");

            dialog.showAndWait().ifPresent(amount -> {
                try {
                    if (amount.trim().isEmpty()) {
                        showAlert("Ошибка", "Введите количество");
                        return;
                    }

                    double addAmount = validateAndGetDouble("Количество для добавления", amount, false);
                    if (addAmount <= 0) {
                        showAlert("Ошибка", "Количество для добавления должно быть больше 0");
                        return;
                    }

                    item.restock(addAmount);
                    inventoryTable.refresh();
                    showAlert("Успех", "Запас пополнен на " + addAmount +
                            ". Текущее количество: " + item.getQuantity());

                } catch (Exception e) {
                    showAlert("Ошибка", "Некорректное количество: " + e.getMessage());
                }
            });
        } else {
            showAlert("Ошибка", "Выберите позицию для пополнения");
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

    private void loadTestData() {
        // Создаем тестовые реактивы
        Reagent reagent1 = new Reagent("Натрия гидроксид", 0.0, "г");
        reagent1.setChemicalFormula("NaOH");
        reagent1.setId(java.util.UUID.randomUUID());

        Reagent reagent2 = new Reagent("Соляная кислота", 0.0, "мл");
        reagent2.setChemicalFormula("HCl");
        reagent2.setId(java.util.UUID.randomUUID());

        reagentList.addAll(reagent1, reagent2);

        // Создаем тестовый инвентарь
        Inventory item1 = new Inventory();
        item1.setReagentId(reagent1.getId());
        item1.setQuantity(500.0);
        item1.setReorderPoint(100.0);
        item1.setOptimalQuantity(800.0);
        item1.setStorageLocation("Склад А, полка 3");
        item1.setBatchNumber("BATCH-2024-001");
        item1.setLastRestockDate(LocalDateTime.now().minusDays(30));

        Inventory item2 = new Inventory();
        item2.setReagentId(reagent2.getId());
        item2.setQuantity(1000.0);
        item2.setReorderPoint(200.0);
        item2.setOptimalQuantity(1500.0);
        item2.setStorageLocation("Склад Б, полка 1");
        item2.setBatchNumber("BATCH-2024-002");
        item2.setLastRestockDate(LocalDateTime.now().minusDays(15));

        inventoryList.addAll(item1, item2);
        inventoryTable.setItems(inventoryList);
    }

    private void showInventoryDetails(Inventory item) {
        if (item != null) {
            // Находим реактив по ID
            Reagent reagent = findReagentById(item.getReagentId());
            if (reagent != null) {
                reagentComboBox.setValue(reagent);
            }

            quantityField.setText(String.valueOf(item.getQuantity()));
            reorderPointField.setText(item.getReorderPoint() != null ? String.valueOf(item.getReorderPoint()) : "");
            optimalQuantityField.setText(item.getOptimalQuantity() != null ? String.valueOf(item.getOptimalQuantity()) : "");
            locationField.setText(item.getStorageLocation());
            batchNumberField.setText(item.getBatchNumber());
        } else {
            clearFields();
        }
    }

    private Reagent findReagentById(java.util.UUID reagentId) {
        return reagentList.stream()
                .filter(r -> r.getId().equals(reagentId))
                .findFirst()
                .orElse(null);
    }

    private void clearFields() {
        reagentComboBox.setValue(null);
        quantityField.clear();
        reorderPointField.clear();
        optimalQuantityField.clear();
        locationField.clear();
        batchNumberField.clear();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}