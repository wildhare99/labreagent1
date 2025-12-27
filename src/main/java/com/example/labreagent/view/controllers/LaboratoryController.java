package com.example.labreagent.view.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import java.util.Optional;

import com.example.labreagent.model.entity.Laboratory;

public class LaboratoryController {

    @FXML private TableView<Laboratory> laboratoryTable;
    @FXML private TableColumn<Laboratory, String> nameColumn;
    @FXML private TableColumn<Laboratory, String> locationColumn;
    @FXML private TableColumn<Laboratory, String> managerColumn;

    @FXML private TextField searchField;
    @FXML private TextField nameField;
    @FXML private TextField locationField;
    @FXML private TextField managerField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextField departmentField;
    @FXML private TextField capacityField;
    @FXML private TextArea equipmentField;

    private ObservableList<Laboratory> laboratoryList = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        locationColumn.setCellValueFactory(new PropertyValueFactory<>("location"));
        managerColumn.setCellValueFactory(new PropertyValueFactory<>("manager"));

        loadTestData();

        laboratoryTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> showLaboratoryDetails(newValue));
    }

    @FXML
    private void handleAddLaboratory() {
        try {
            // Валидация обязательных полей
            if (nameField.getText().trim().isEmpty()) {
                showAlert("Ошибка", "Введите название лаборатории");
                return;
            }

            if (locationField.getText().trim().isEmpty()) {
                showAlert("Ошибка", "Введите местоположение");
                return;
            }

            // Проверка на дубликат (название + местоположение)
            String newName = nameField.getText().trim().toLowerCase();
            String newLocation = locationField.getText().trim().toLowerCase();

            Optional<Laboratory> existingLab = laboratoryList.stream()
                    .filter(l -> l.getName().toLowerCase().equals(newName) &&
                            l.getLocation().toLowerCase().equals(newLocation))
                    .findFirst();

            if (existingLab.isPresent()) {
                Laboratory duplicate = existingLab.get();
                showAlert("Ошибка",
                        "Лаборатория с таким названием и местоположением уже существует!\n" +
                                "Название: " + duplicate.getName() + "\n" +
                                "Местоположение: " + duplicate.getLocation());
                return;
            }

            // Валидация числовых полей
            int capacity = validateAndGetInteger("Вместимость", capacityField.getText(), true);
            if (capacity < 0) return;

            // Валидация email
            String email = emailField.getText().trim();
            if (!email.isEmpty() && !email.contains("@")) {
                showAlert("Внимание", "Email может быть некорректным. Проверьте правильность ввода.");
            }

            Laboratory laboratory = new Laboratory();
            laboratory.setName(nameField.getText().trim());
            laboratory.setLocation(locationField.getText().trim());
            laboratory.setManager(managerField.getText().trim());
            laboratory.setPhone(phoneField.getText().trim());
            laboratory.setEmail(email);
            laboratory.setDepartment(departmentField.getText().trim());
            laboratory.setCapacity(capacity);
            laboratory.setEquipment(equipmentField.getText().trim());

            laboratoryList.add(laboratory);
            clearFields();
            showAlert("Успех", "Лаборатория добавлена: " + laboratory.getName());

        } catch (Exception e) {
            showAlert("Ошибка", "Ошибка при добавлении: " + e.getMessage());
        }
    }

    @FXML
    private void handleUpdateLaboratory() {
        int selectedIndex = laboratoryTable.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            try {
                // Валидация обязательных полей
                if (nameField.getText().trim().isEmpty()) {
                    showAlert("Ошибка", "Введите название лаборатории");
                    return;
                }

                if (locationField.getText().trim().isEmpty()) {
                    showAlert("Ошибка", "Введите местоположение");
                    return;
                }

                // Проверка на дубликат при обновлении
                Laboratory laboratory = laboratoryList.get(selectedIndex);
                String newName = nameField.getText().trim().toLowerCase();
                String newLocation = locationField.getText().trim().toLowerCase();

                Optional<Laboratory> duplicate = laboratoryList.stream()
                        .filter(l -> !l.getId().equals(laboratory.getId()) &&
                                l.getName().toLowerCase().equals(newName) &&
                                l.getLocation().toLowerCase().equals(newLocation))
                        .findFirst();

                if (duplicate.isPresent()) {
                    showAlert("Ошибка",
                            "Лаборатория с таким названием и местоположением уже существует!\n" +
                                    "Название: " + duplicate.get().getName() + "\n" +
                                    "Местоположение: " + duplicate.get().getLocation());
                    return;
                }

                // Валидация числовых полей
                int capacity = validateAndGetInteger("Вместимость", capacityField.getText(), true);
                if (capacity < 0) return;

                laboratory.setName(nameField.getText().trim());
                laboratory.setLocation(locationField.getText().trim());
                laboratory.setManager(managerField.getText().trim());
                laboratory.setPhone(phoneField.getText().trim());
                laboratory.setEmail(emailField.getText().trim());
                laboratory.setDepartment(departmentField.getText().trim());
                laboratory.setCapacity(capacity);
                laboratory.setEquipment(equipmentField.getText().trim());

                laboratoryTable.refresh();
                showAlert("Успех", "Лаборатория обновлена: " + laboratory.getName());

            } catch (Exception e) {
                showAlert("Ошибка", "Ошибка при обновлении: " + e.getMessage());
            }
        } else {
            showAlert("Ошибка", "Выберите лабораторию для обновления");
        }
    }

    private int validateAndGetInteger(String fieldName, String value, boolean allowEmpty) {
        if (allowEmpty && (value == null || value.trim().isEmpty())) {
            return 0;
        }

        try {
            int number = Integer.parseInt(value.trim());
            if (number < 0) {
                showAlert("Ошибка", "Поле '" + fieldName + "' не может быть отрицательным");
                throw new IllegalArgumentException("Отрицательное значение: " + fieldName);
            }
            return number;
        } catch (NumberFormatException e) {
            showAlert("Ошибка", "Некорректное значение в поле '" + fieldName + "'. Введите целое число.");
            throw new IllegalArgumentException("Некорректное число: " + fieldName);
        }
    }

    private void loadTestData() {
        Laboratory lab1 = new Laboratory("Лаборатория №1", "Корпус А, 3 этаж", "Иванов И.И.");
        lab1.setPhone("+7 (495) 123-45-67");
        lab1.setEmail("lab1@company.ru");
        lab1.setDepartment("Химический отдел");
        lab1.setCapacity(15);
        lab1.setEquipment("Спектрометр, центрифуга, термостат");

        Laboratory lab2 = new Laboratory("Центральная лаборатория", "Главный корпус, 2 этаж", "Петрова А.С.");
        lab2.setPhone("+7 (495) 234-56-78");
        lab2.setEmail("central-lab@company.ru");
        lab2.setDepartment("Аналитический отдел");
        lab2.setCapacity(25);
        lab2.setEquipment("Хроматограф, pH-метр, аналитические весы");

        laboratoryList.addAll(lab1, lab2);
        laboratoryTable.setItems(laboratoryList);
    }

    private void showLaboratoryDetails(Laboratory laboratory) {
        if (laboratory != null) {
            nameField.setText(laboratory.getName());
            locationField.setText(laboratory.getLocation());
            managerField.setText(laboratory.getManager());
            phoneField.setText(laboratory.getPhone());
            emailField.setText(laboratory.getEmail());
            departmentField.setText(laboratory.getDepartment());
            capacityField.setText(laboratory.getCapacity() != null ? String.valueOf(laboratory.getCapacity()) : "");
            equipmentField.setText(laboratory.getEquipment());
        } else {
            clearFields();
        }
    }

    @FXML
    private void handleDeleteLaboratory() {
        int selectedIndex = laboratoryTable.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            Laboratory laboratory = laboratoryList.get(selectedIndex);
            laboratoryList.remove(selectedIndex);
            clearFields();
            showAlert("Успех", "Лаборатория удалена: " + laboratory.getName());
        } else {
            showAlert("Ошибка", "Выберите лабораторию для удаления");
        }
    }

    @FXML
    private void handleSearch() {
        String searchText = searchField.getText().toLowerCase().trim();
        if (searchText.isEmpty()) {
            laboratoryTable.setItems(laboratoryList);
            return;
        }

        ObservableList<Laboratory> filteredList = FXCollections.observableArrayList();
        for (Laboratory laboratory : laboratoryList) {
            if (laboratory.getName().toLowerCase().contains(searchText) ||
                    laboratory.getLocation().toLowerCase().contains(searchText) ||
                    laboratory.getManager().toLowerCase().contains(searchText) ||
                    laboratory.getDepartment().toLowerCase().contains(searchText)) {
                filteredList.add(laboratory);
            }
        }
        laboratoryTable.setItems(filteredList);
    }

    private void clearFields() {
        nameField.clear();
        locationField.clear();
        managerField.clear();
        phoneField.clear();
        emailField.clear();
        departmentField.clear();
        capacityField.clear();
        equipmentField.clear();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}