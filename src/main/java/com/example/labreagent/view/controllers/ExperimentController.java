package com.example.labreagent.view.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;

public class ExperimentController {

    @FXML private TableView<Experiment> experimentTable;
    @FXML private TableColumn<Experiment, String> nameColumn;
    @FXML private TableColumn<Experiment, String> statusColumn;
    @FXML private TableColumn<Experiment, String> startDateColumn;
    @FXML private TableColumn<Experiment, String> endDateColumn;

    @FXML private TextField searchField;
    @FXML private TextField nameField;
    @FXML private ComboBox<String> laboratoryComboBox;
    @FXML private ComboBox<String> statusComboBox;
    @FXML private TextField researcherField;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private TextArea descriptionField;

    private ObservableList<Experiment> experimentList = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        startDateColumn.setCellValueFactory(new PropertyValueFactory<>("startDateFormatted"));
        endDateColumn.setCellValueFactory(new PropertyValueFactory<>("endDateFormatted"));

        statusComboBox.setItems(FXCollections.observableArrayList(
                "Планируется", "В процессе", "Завершен", "Отменен"
        ));
        laboratoryComboBox.setItems(FXCollections.observableArrayList(
                "Лаборатория №1", "Лаборатория №2", "Лаборатория №3",
                "Центральная лаборатория", "Исследовательский центр"
        ));

        loadTestData();

        experimentTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> showExperimentDetails(newValue));
    }

    @FXML
    private void handleAddExperiment() {
        try {
            // Валидация обязательных полей
            if (nameField.getText().trim().isEmpty()) {
                showAlert("Ошибка", "Введите название эксперимента");
                return;
            }

            if (researcherField.getText().trim().isEmpty()) {
                showAlert("Ошибка", "Введите исследователя");
                return;
            }

            // Валидация дат
            LocalDate startDate = startDatePicker.getValue() != null ?
                    startDatePicker.getValue() : LocalDate.now();
            LocalDate endDate = endDatePicker.getValue();

            if (endDate != null && endDate.isBefore(startDate)) {
                showAlert("Ошибка", "Дата окончания не может быть раньше даты начала");
                return;
            }

            Experiment experiment = new Experiment(
                    nameField.getText().trim(),
                    laboratoryComboBox.getValue(),
                    statusComboBox.getValue() != null ? statusComboBox.getValue() : "Планируется",
                    researcherField.getText().trim(),
                    startDate,
                    endDate,
                    descriptionField.getText().trim()
            );

            experimentList.add(experiment);
            clearFields();
            showAlert("Успех", "Эксперимент добавлен: " + experiment.getName());

        } catch (Exception e) {
            showAlert("Ошибка", "Ошибка при добавлении: " + e.getMessage());
        }
    }

    @FXML
    private void handleUpdateExperiment() {
        int selectedIndex = experimentTable.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            try {
                // Валидация обязательных полей
                if (nameField.getText().trim().isEmpty()) {
                    showAlert("Ошибка", "Введите название эксперимента");
                    return;
                }

                if (researcherField.getText().trim().isEmpty()) {
                    showAlert("Ошибка", "Введите исследователя");
                    return;
                }

                // Валидация дат
                LocalDate startDate = startDatePicker.getValue();
                LocalDate endDate = endDatePicker.getValue();

                if (startDate == null) {
                    showAlert("Ошибка", "Введите дату начала");
                    return;
                }

                if (endDate != null && endDate.isBefore(startDate)) {
                    showAlert("Ошибка", "Дата окончания не может быть раньше даты начала");
                    return;
                }

                Experiment experiment = experimentList.get(selectedIndex);

                experiment.setName(nameField.getText().trim());
                experiment.setLaboratory(laboratoryComboBox.getValue());
                experiment.setStatus(statusComboBox.getValue());
                experiment.setResearcher(researcherField.getText().trim());
                experiment.setStartDate(startDate);
                experiment.setEndDate(endDate);
                experiment.setDescription(descriptionField.getText().trim());

                experimentTable.refresh();
                showAlert("Успех", "Эксперимент обновлен: " + experiment.getName());

            } catch (Exception e) {
                showAlert("Ошибка", "Ошибка при обновлении: " + e.getMessage());
            }
        } else {
            showAlert("Ошибка", "Выберите эксперимент для обновления");
        }
    }

    @FXML
    private void handleDeleteExperiment() {
        int selectedIndex = experimentTable.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            Experiment experiment = experimentList.get(selectedIndex);
            experimentList.remove(selectedIndex);
            clearFields();
            showAlert("Успех", "Эксперимент удален: " + experiment.getName());
        } else {
            showAlert("Ошибка", "Выберите эксперимент для удаления");
        }
    }

    @FXML
    private void handleSearch() {
        String searchText = searchField.getText().toLowerCase().trim();
        if (searchText.isEmpty()) {
            experimentTable.setItems(experimentList);
            return;
        }

        ObservableList<Experiment> filteredList = FXCollections.observableArrayList();
        for (Experiment experiment : experimentList) {
            if (experiment.getName().toLowerCase().contains(searchText) ||
                    experiment.getResearcher().toLowerCase().contains(searchText) ||
                    experiment.getLaboratory().toLowerCase().contains(searchText) ||
                    experiment.getDescription().toLowerCase().contains(searchText)) {
                filteredList.add(experiment);
            }
        }
        experimentTable.setItems(filteredList);
    }

    @FXML
    private void handleCompleteExperiment() {
        int selectedIndex = experimentTable.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            Experiment experiment = experimentList.get(selectedIndex);
            experiment.setStatus("Завершен");
            experiment.setEndDate(LocalDate.now());
            experimentTable.refresh();
            showAlert("Успех", "Эксперимент завершен: " + experiment.getName());
        } else {
            showAlert("Ошибка", "Выберите эксперимент");
        }
    }

    @FXML
    private void handleCancelExperiment() {
        int selectedIndex = experimentTable.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            Experiment experiment = experimentList.get(selectedIndex);
            experiment.setStatus("Отменен");
            experimentTable.refresh();
            showAlert("Успех", "Эксперимент отменен: " + experiment.getName());
        } else {
            showAlert("Ошибка", "Выберите эксперимент");
        }
    }

    // Остальные методы без изменений...

    private void loadTestData() {
        experimentList.addAll(
                new Experiment("Анализ состава воды", "Центральная лаборатория",
                        "В процессе", "Иванов И.И.",
                        LocalDate.now().minusDays(15), LocalDate.now().plusDays(30),
                        "Определение концентрации минералов в питьевой воде"),
                new Experiment("Исследование катализаторов", "Лаборатория №1",
                        "Планируется", "Петрова А.С.",
                        LocalDate.now().plusDays(7), LocalDate.now().plusDays(90),
                        "Поиск эффективных катализаторов для органического синтеза")
        );

        experimentTable.setItems(experimentList);
    }

    private void showExperimentDetails(Experiment experiment) {
        if (experiment != null) {
            nameField.setText(experiment.getName());
            laboratoryComboBox.setValue(experiment.getLaboratory());
            statusComboBox.setValue(experiment.getStatus());
            researcherField.setText(experiment.getResearcher());
            startDatePicker.setValue(experiment.getStartDate());
            endDatePicker.setValue(experiment.getEndDate());
            descriptionField.setText(experiment.getDescription());
        } else {
            clearFields();
        }
    }

    private void clearFields() {
        nameField.clear();
        laboratoryComboBox.setValue(null);
        statusComboBox.setValue(null);
        researcherField.clear();
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
        descriptionField.clear();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class Experiment {
        private String name;
        private String laboratory;
        private String status;
        private String researcher;
        private LocalDate startDate;
        private LocalDate endDate;
        private String description;

        public Experiment() {}

        public Experiment(String name, String laboratory, String status, String researcher,
                          LocalDate startDate, LocalDate endDate, String description) {
            this.name = name;
            this.laboratory = laboratory;
            this.status = status;
            this.researcher = researcher;
            this.startDate = startDate;
            this.endDate = endDate;
            this.description = description;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getLaboratory() { return laboratory; }
        public void setLaboratory(String laboratory) { this.laboratory = laboratory; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getResearcher() { return researcher; }
        public void setResearcher(String researcher) { this.researcher = researcher; }
        public LocalDate getStartDate() { return startDate; }
        public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
        public String getStartDateFormatted() {
            return startDate != null ? startDate.toString() : "Не указана";
        }
        public LocalDate getEndDate() { return endDate; }
        public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
        public String getEndDateFormatted() {
            return endDate != null ? endDate.toString() : "Не указана";
        }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }
}