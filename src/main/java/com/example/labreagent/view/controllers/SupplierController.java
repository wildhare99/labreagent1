package com.example.labreagent.view.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import java.util.Optional;

import com.example.labreagent.model.entity.Supplier;

public class SupplierController {

    @FXML private TableView<Supplier> supplierTable;
    @FXML private TableColumn<Supplier, String> nameColumn;
    @FXML private TableColumn<Supplier, String> contactColumn;
    @FXML private TableColumn<Supplier, String> phoneColumn;
    @FXML private TableColumn<Supplier, String> ratingColumn;

    @FXML private TextField searchField;
    @FXML private TextField nameField;
    @FXML private TextField contactPersonField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextField addressField;
    @FXML private TextField websiteField;
    @FXML private TextField ratingField;
    @FXML private TextField paymentTermsField;
    @FXML private TextField deliveryTimeField;
    @FXML private ComboBox<String> reliabilityComboBox;
    @FXML private TextArea suppliedReagentsField;

    private ObservableList<Supplier> supplierList = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        contactColumn.setCellValueFactory(new PropertyValueFactory<>("contactPerson"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        ratingColumn.setCellValueFactory(new PropertyValueFactory<>("rating"));

        reliabilityComboBox.setItems(FXCollections.observableArrayList(
                "Высокая", "Средняя", "Низкая", "Новый поставщик"
        ));

        loadTestData();

        supplierTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> showSupplierDetails(newValue));
    }

    @FXML
    private void handleAddSupplier() {
        try {
            // Валидация обязательных полей
            if (nameField.getText().trim().isEmpty()) {
                showAlert("Ошибка", "Введите название поставщика");
                return;
            }

            if (contactPersonField.getText().trim().isEmpty()) {
                showAlert("Ошибка", "Введите контактное лицо");
                return;
            }

            if (phoneField.getText().trim().isEmpty() && emailField.getText().trim().isEmpty()) {
                showAlert("Ошибка", "Введите телефон или email поставщика");
                return;
            }

            // Проверка на дубликат (название + телефон/email)
            String newName = nameField.getText().trim().toLowerCase();
            String newPhone = phoneField.getText().trim().toLowerCase();
            String newEmail = emailField.getText().trim().toLowerCase();

            Optional<Supplier> existingSupplier = supplierList.stream()
                    .filter(s -> s.getName().toLowerCase().equals(newName) &&
                            (s.getPhone().toLowerCase().equals(newPhone) ||
                                    s.getEmail().toLowerCase().equals(newEmail)))
                    .findFirst();

            if (existingSupplier.isPresent()) {
                Supplier duplicate = existingSupplier.get();

                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Дубликат поставщика");
                alert.setHeaderText("Поставщик '" + duplicate.getName() + "' уже существует");
                alert.setContentText("Контактное лицо: " + duplicate.getContactPerson() + "\n" +
                        "Телефон: " + duplicate.getPhone() + "\n" +
                        "Email: " + duplicate.getEmail() + "\n\n" +
                        "Хотите обновить информацию о поставщике?");

                ButtonType updateButton = new ButtonType("Обновить");
                ButtonType addNewButton = new ButtonType("Добавить как нового");
                ButtonType cancelButton = new ButtonType("Отмена", ButtonBar.ButtonData.CANCEL_CLOSE);

                alert.getButtonTypes().setAll(updateButton, addNewButton, cancelButton);

                Optional<ButtonType> result = alert.showAndWait();
                if (result.isPresent()) {
                    if (result.get() == updateButton) {
                        showSupplierDetails(duplicate);
                        return;
                    } else if (result.get() == cancelButton) {
                        return;
                    }
                    // Если выбрано "Добавить как новый" - продолжаем
                }
            }

            // Валидация числовых полей
            double rating = validateAndGetDouble("Рейтинг", ratingField.getText(), true);
            if (rating < 0 || rating > 5) {
                showAlert("Ошибка", "Рейтинг должен быть от 0 до 5");
                return;
            }

            double deliveryTime = validateAndGetDouble("Срок доставки", deliveryTimeField.getText(), true);
            if (deliveryTime < 0) return;

            // Валидация email
            String email = emailField.getText().trim();
            if (!email.isEmpty() && !email.contains("@")) {
                showAlert("Внимание", "Email может быть некорректным. Проверьте правильность ввода.");
            }

            // Валидация веб-сайта
            String website = websiteField.getText().trim();
            if (!website.isEmpty() && !website.startsWith("http://") && !website.startsWith("https://")) {
                website = "http://" + website;
            }

            Supplier supplier = new Supplier();
            supplier.setName(nameField.getText().trim());
            supplier.setContactPerson(contactPersonField.getText().trim());
            supplier.setPhone(phoneField.getText().trim());
            supplier.setEmail(email);
            supplier.setAddress(addressField.getText().trim());
            supplier.setWebsite(website);
            supplier.setRating(rating);
            supplier.setPaymentTerms(paymentTermsField.getText().trim());
            supplier.setDeliveryTime(deliveryTime);
            supplier.setReliability(reliabilityComboBox.getValue());

            // Добавляем реактивы из текстового поля
            String[] reagents = suppliedReagentsField.getText().trim().split("[,\n]");
            for (String reagent : reagents) {
                String trimmed = reagent.trim();
                if (!trimmed.isEmpty()) {
                    supplier.addSuppliedReagent(trimmed);
                }
            }

            supplierList.add(supplier);
            clearFields();
            showAlert("Успех", "Поставщик добавлен: " + supplier.getName());

        } catch (Exception e) {
            showAlert("Ошибка", "Ошибка при добавлении: " + e.getMessage());
        }
    }

    @FXML
    private void handleUpdateSupplier() {
        int selectedIndex = supplierTable.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            try {
                // Валидация обязательных полей
                if (nameField.getText().trim().isEmpty()) {
                    showAlert("Ошибка", "Введите название поставщика");
                    return;
                }

                if (contactPersonField.getText().trim().isEmpty()) {
                    showAlert("Ошибка", "Введите контактное лицо");
                    return;
                }

                if (phoneField.getText().trim().isEmpty() && emailField.getText().trim().isEmpty()) {
                    showAlert("Ошибка", "Введите телефон или email поставщика");
                    return;
                }

                // Проверка на дубликат при обновлении
                Supplier supplier = supplierList.get(selectedIndex);
                String newName = nameField.getText().trim().toLowerCase();
                String newPhone = phoneField.getText().trim().toLowerCase();
                String newEmail = emailField.getText().trim().toLowerCase();

                Optional<Supplier> duplicate = supplierList.stream()
                        .filter(s -> !s.getId().equals(supplier.getId()) &&
                                s.getName().toLowerCase().equals(newName) &&
                                (s.getPhone().toLowerCase().equals(newPhone) ||
                                        s.getEmail().toLowerCase().equals(newEmail)))
                        .findFirst();

                if (duplicate.isPresent()) {
                    showAlert("Ошибка", "Поставщик с таким названием и контактами уже существует!");
                    return;
                }

                // Валидация числовых полей
                double rating = validateAndGetDouble("Рейтинг", ratingField.getText(), true);
                if (rating < 0 || rating > 5) {
                    showAlert("Ошибка", "Рейтинг должен быть от 0 до 5");
                    return;
                }

                double deliveryTime = validateAndGetDouble("Срок доставки", deliveryTimeField.getText(), true);
                if (deliveryTime < 0) return;

                supplier.setName(nameField.getText().trim());
                supplier.setContactPerson(contactPersonField.getText().trim());
                supplier.setPhone(phoneField.getText().trim());
                supplier.setEmail(emailField.getText().trim());
                supplier.setAddress(addressField.getText().trim());
                supplier.setWebsite(websiteField.getText().trim());
                supplier.setRating(rating);
                supplier.setPaymentTerms(paymentTermsField.getText().trim());
                supplier.setDeliveryTime(deliveryTime);
                supplier.setReliability(reliabilityComboBox.getValue());

                // Очищаем и добавляем реактивы из текстового поля
                supplier.getSuppliedReagents().clear();
                String[] reagents = suppliedReagentsField.getText().trim().split("[,\n]");
                for (String reagent : reagents) {
                    String trimmed = reagent.trim();
                    if (!trimmed.isEmpty()) {
                        supplier.addSuppliedReagent(trimmed);
                    }
                }

                supplierTable.refresh();
                showAlert("Успех", "Поставщик обновлен: " + supplier.getName());

            } catch (Exception e) {
                showAlert("Ошибка", "Ошибка при обновлении: " + e.getMessage());
            }
        } else {
            showAlert("Ошибка", "Выберите поставщика для обновления");
        }
    }

    @FXML
    private void handleDeleteSupplier() {
        int selectedIndex = supplierTable.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            Supplier supplier = supplierList.get(selectedIndex);
            supplierList.remove(selectedIndex);
            clearFields();
            showAlert("Успех", "Поставщик удален: " + supplier.getName());
        } else {
            showAlert("Ошибка", "Выберите поставщика для удаления");
        }
    }

    @FXML
    private void handleSearch() {
        String searchText = searchField.getText().toLowerCase().trim();
        if (searchText.isEmpty()) {
            supplierTable.setItems(supplierList);
            return;
        }

        ObservableList<Supplier> filteredList = FXCollections.observableArrayList();
        for (Supplier supplier : supplierList) {
            if (supplier.getName().toLowerCase().contains(searchText) ||
                    supplier.getContactPerson().toLowerCase().contains(searchText) ||
                    supplier.getSuppliedReagents().stream().anyMatch(r -> r.toLowerCase().contains(searchText))) {
                filteredList.add(supplier);
            }
        }
        supplierTable.setItems(filteredList);
    }

    private double validateAndGetDouble(String fieldName, String value, boolean allowEmpty) {
        if (allowEmpty && (value == null || value.trim().isEmpty())) {
            return 0.0;
        }

        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            showAlert("Ошибка", "Некорректное значение в поле '" + fieldName + "'. Введите число.");
            throw new IllegalArgumentException("Некорректное число: " + fieldName);
        }
    }

    private void loadTestData() {
        Supplier supplier1 = new Supplier("ХимСнаб", "Иванов П.С.", "+7 (495) 111-22-33");
        supplier1.setEmail("info@chemsnab.ru");
        supplier1.setAddress("г. Москва, ул. Химическая, 1");
        supplier1.setWebsite("www.chemsnab.ru");
        supplier1.setRating(4.5);
        supplier1.setPaymentTerms("30 дней");
        supplier1.setDeliveryTime(7.0);
        supplier1.setReliability("Высокая");
        supplier1.addSuppliedReagent("Натрия гидроксид");
        supplier1.addSuppliedReagent("Соляная кислота");
        supplier1.addSuppliedReagent("Этанол");

        Supplier supplier2 = new Supplier("ЛабТех", "Петрова М.В.", "+7 (495) 222-33-44");
        supplier2.setEmail("order@labtech.ru");
        supplier2.setAddress("г. Санкт-Петербург, пр. Науки, 15");
        supplier2.setWebsite("www.labtech.ru");
        supplier2.setRating(4.2);
        supplier2.setPaymentTerms("Предоплата 50%");
        supplier2.setDeliveryTime(5.0);
        supplier2.setReliability("Высокая");
        supplier2.addSuppliedReagent("Аналитическое оборудование");
        supplier2.addSuppliedReagent("Расходные материалы");

        supplierList.addAll(supplier1, supplier2);
        supplierTable.setItems(supplierList);
    }

    private void showSupplierDetails(Supplier supplier) {
        if (supplier != null) {
            nameField.setText(supplier.getName());
            contactPersonField.setText(supplier.getContactPerson());
            phoneField.setText(supplier.getPhone());
            emailField.setText(supplier.getEmail());
            addressField.setText(supplier.getAddress());
            websiteField.setText(supplier.getWebsite());
            ratingField.setText(supplier.getRating() != null ? String.valueOf(supplier.getRating()) : "");
            paymentTermsField.setText(supplier.getPaymentTerms());
            deliveryTimeField.setText(supplier.getDeliveryTime() != null ? String.valueOf(supplier.getDeliveryTime()) : "");
            reliabilityComboBox.setValue(supplier.getReliability());

            // Объединяем список реактивов в строку
            StringBuilder reagents = new StringBuilder();
            for (String reagent : supplier.getSuppliedReagents()) {
                if (!reagents.isEmpty()) {
                    reagents.append(", ");
                }
                reagents.append(reagent);
            }
            suppliedReagentsField.setText(reagents.toString());
        } else {
            clearFields();
        }
    }

    private void clearFields() {
        nameField.clear();
        contactPersonField.clear();
        phoneField.clear();
        emailField.clear();
        addressField.clear();
        websiteField.clear();
        ratingField.clear();
        paymentTermsField.clear();
        deliveryTimeField.clear();
        reliabilityComboBox.setValue(null);
        suppliedReagentsField.clear();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}