package com.example.controller;

import com.example.dao.*;
import com.example.model.*;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class MainController {

    @FXML private TabPane tabPane;
    @FXML private Menu statsMenu;
    @FXML private Menu adminMenu;

    private User currentUser;

    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final PatientDAO patientDAO = new PatientDAO();
    private final UserDAO userDAO = new UserDAO();
    private final ScheduleDAO scheduleDAO = new ScheduleDAO();
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final MedicalRecordDAO medicalRecordDAO = new MedicalRecordDAO();

    public void setUser(User user) {
        this.currentUser = user;
        String role = user.getRole();
        statsMenu.setVisible("ADMIN".equals(role));
        adminMenu.setVisible("ADMIN".equals(role));
    }

    @FXML private void showDoctors() { showEntityTab("Врачи", this::createDoctorTable, this::createDoctorControls); }
    @FXML private void showPatients() { showEntityTab("Пациенты", this::createPatientTable, this::createPatientControls); }
    @FXML private void showSchedules() { showEntityTab("Расписание", this::createScheduleTable, this::createScheduleControls); }
    @FXML private void showAppointments() { showEntityTab("Записи на прием", this::createAppointmentTable, this::createAppointmentControls); }
    @FXML private void showMedicalRecords() {
        Tab tab = new Tab("Медкарты");
        TableView<MedicalRecord> table = createMedicalRecordTable();
        loadMedicalRecords(table);
        HBox controls = createMedicalRecordControls(table);
        VBox vbox = new VBox(10, controls, table);
        tab.setContent(vbox);
        addTab(tab);
    }

    @FXML private void showUsers() {
        if (!"ADMIN".equals(currentUser.getRole())) {
            showAlert("Доступ запрещён", "Только администратор может управлять пользователями.");
            return;
        }

        Tab tab = new Tab("Пользователи");
        TableView<User> table = new TableView<>();
        TableColumn<User, String> usernameCol = new TableColumn<>("Логин");
        usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        TableColumn<User, String> roleCol = new TableColumn<>("Роль");
        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));
        table.getColumns().addAll(usernameCol, roleCol);
        table.setItems(FXCollections.observableList(userDAO.findAll()));

        Button editRoleBtn = new Button("Изменить роль");
        editRoleBtn.setOnAction(e -> {
            User selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                editUserRole(selected);
                table.refresh();
            }
        });

        Button deleteUserBtn = new Button("Удалить пользователя");
        deleteUserBtn.setOnAction(e -> {
            User selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                deleteUser(selected, table);
            }
        });

        HBox controls = new HBox(15, editRoleBtn, deleteUserBtn);
        VBox vbox = new VBox(10, controls, table);
        tab.setContent(vbox);
        addTab(tab);
    }

    private void editUserRole(User selected) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Изменение роли");
        GridPane grid = new GridPane();
        ComboBox<String> roleBox = new ComboBox<>(FXCollections.observableArrayList("PATIENT", "REGISTRAR", "DOCTOR", "ADMIN"));
        roleBox.setValue(selected.getRole());
        grid.add(new Label("Новая роль:"), 0, 0);
        grid.add(roleBox, 1, 0);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(btn -> btn == ButtonType.OK ? roleBox.getValue() : null);
        dialog.showAndWait().ifPresent(newRole -> {
            selected.setRole(newRole);
            userDAO.update(selected);
            showAlert("Успех", "Роль изменена.");
        });
    }

    private void deleteUser(User user, TableView<User> table) {
        if (user == null) return;

        if (user.getUsername().equals(currentUser.getUsername())) {
            showAlert("Ошибка", "Вы не можете удалить свою учётную запись.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Удаление пользователя");
        confirm.setHeaderText(null);
        confirm.setContentText("Удалить пользователя \"" + user.getUsername() + "\" (роль: " + user.getRole() + ")?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                userDAO.delete(user.getId());
                table.getItems().remove(user);
                showAlert("Успех", "Пользователь удалён.");
            }
        });
    }

    @FXML private void showStats() {
        long userCount = userDAO.countUsers();
        double avgExperience = doctorDAO.averageExperience();
        double avgWaiting = appointmentDAO.averageWaitingTime();

        Tab tab = new Tab("Статистика");
        VBox vbox = new VBox(10,
                new Label("Пользователей: " + userCount),
                new Label("Средний опыт врачей: " + String.format("%.2f", avgExperience) + " лет"),
                new Label("Среднее время ожидания приёма: " + String.format("%.2f", avgWaiting) + " часов")
        );
        tab.setContent(vbox);
        addTab(tab);
    }

    @FXML private void showAbout() {
        Tab tab = new Tab("Об авторе");
        VBox vbox = new VBox(10,
                new Label("ФИО: Александрова Анастасия Алексеевна"),
                new Label("Группа: ПИ23-1"),
                new Label("Email: ryjgrf943@gmail.com"),
                new Label("Телефон: +7 (901) 707-43-81"),
                new Label("Опыт: Java, JavaFX, Hibernate, PostgreSQL"),
                new Label("Даты: 14.11.2025 — 17.12.2025")
        );
        tab.setContent(vbox);
        addTab(tab);
    }

    @FXML private void logout() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
        Scene scene = new Scene(loader.load());
        Stage stage = (Stage) tabPane.getScene().getWindow();
        stage.setScene(scene);
        stage.setTitle("Информационно-справочная система поликлиники");
    }

    private <T> void showEntityTab(String title, java.util.function.Supplier<TableView<T>> tableSupplier, java.util.function.Function<TableView<T>, HBox> controlsSupplier) {
        Tab tab = new Tab(title);
        TableView<T> table = tableSupplier.get();
        table.setItems(FXCollections.observableList(getAllForTable(title)));
        HBox controls = controlsSupplier.apply(table);
        VBox vbox = new VBox(10, controls, table);
        tab.setContent(vbox);
        addTab(tab);
    }

    @SuppressWarnings("unchecked")
    private <T> List<T> getAllForTable(String title) {
        return switch (title) {
            case "Врачи" -> (List<T>) doctorDAO.findAll();
            case "Пациенты" -> (List<T>) patientDAO.findAll();
            case "Расписание" -> (List<T>) scheduleDAO.findAll();
            case "Записи на прием" -> (List<T>) appointmentDAO.findAll();
            default -> List.of();
        };
    }

    private void loadMedicalRecords(TableView<MedicalRecord> table) {
        Patient patient = getCurrentPatient();
        if (patient != null) {
            table.setItems(FXCollections.observableList(medicalRecordDAO.findByPatient(patient)));
        } else {
            table.setItems(FXCollections.observableList(medicalRecordDAO.findAll()));
        }
    }

    private TableView<Doctor> createDoctorTable() {
        TableView<Doctor> table = new TableView<>();
        TableColumn<Doctor, String> nameCol = new TableColumn<>("ФИО");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        TableColumn<Doctor, String> specCol = new TableColumn<>("Специальность");
        specCol.setCellValueFactory(new PropertyValueFactory<>("specialty"));
        TableColumn<Doctor, Integer> expCol = new TableColumn<>("Опыт");
        expCol.setCellValueFactory(new PropertyValueFactory<>("experience"));
        table.getColumns().addAll(nameCol, specCol, expCol);
        return table;
    }

    private TableView<Patient> createPatientTable() {
        TableView<Patient> table = new TableView<>();
        TableColumn<Patient, String> nameCol = new TableColumn<>("ФИО");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        TableColumn<Patient, LocalDate> birthCol = new TableColumn<>("Дата рождения");
        birthCol.setCellValueFactory(new PropertyValueFactory<>("birthDate"));
        TableColumn<Patient, String> diagCol = new TableColumn<>("Диагноз");
        diagCol.setCellValueFactory(new PropertyValueFactory<>("diagnosis"));
        TableColumn<Patient, String> policyCol = new TableColumn<>("Полис");
        policyCol.setCellValueFactory(new PropertyValueFactory<>("insurancePolicy"));
        table.getColumns().addAll(nameCol, birthCol, diagCol, policyCol);
        return table;
    }

    private TableView<Schedule> createScheduleTable() {
        TableView<Schedule> table = new TableView<>();
        TableColumn<Schedule, String> doctorCol = new TableColumn<>("Врач");
        doctorCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getDoctor().getFullName()));
        TableColumn<Schedule, LocalDate> dateCol = new TableColumn<>("Дата");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        TableColumn<Schedule, String> timeCol = new TableColumn<>("Время");  // Переименовали с "Слоты" на "Время"
        timeCol.setCellValueFactory(new PropertyValueFactory<>("timeSlots"));
        table.getColumns().addAll(doctorCol, dateCol, timeCol);
        return table;
    }

    private TableView<Appointment> createAppointmentTable() {
        TableView<Appointment> table = new TableView<>();
        TableColumn<Appointment, String> patientCol = new TableColumn<>("Пациент");
        patientCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getPatient().getFullName()));
        TableColumn<Appointment, String> doctorCol = new TableColumn<>("Врач");
        doctorCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getDoctor().getFullName()));
        TableColumn<Appointment, Date> timeCol = new TableColumn<>("Дата и время приёма");
        timeCol.setCellValueFactory(new PropertyValueFactory<>("appointmentTime"));
        TableColumn<Appointment, String> statusCol = new TableColumn<>("Статус");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        table.getColumns().addAll(patientCol, doctorCol, timeCol, statusCol);
        return table;
    }

    private TableView<MedicalRecord> createMedicalRecordTable() {
        TableView<MedicalRecord> table = new TableView<>();
        TableColumn<MedicalRecord, String> patientCol = new TableColumn<>("Пациент");
        patientCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getPatient().getFullName()));
        TableColumn<MedicalRecord, Date> dateCol = new TableColumn<>("Дата записи");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("recordDate"));
        TableColumn<MedicalRecord, String> diagCol = new TableColumn<>("Диагноз");
        diagCol.setCellValueFactory(new PropertyValueFactory<>("diagnosis"));
        TableColumn<MedicalRecord, String> recCol = new TableColumn<>("Рекомендации");
        recCol.setCellValueFactory(new PropertyValueFactory<>("recommendations"));
        TableColumn<MedicalRecord, String> resultsCol = new TableColumn<>("Результаты");
        resultsCol.setCellValueFactory(new PropertyValueFactory<>("testResults"));
        table.getColumns().addAll(patientCol, dateCol, diagCol, recCol, resultsCol);
        return table;
    }

    private HBox createDoctorControls(TableView<Doctor> table) {
        HBox box = new HBox(10);
        if (hasRole("ADMIN", "REGISTRAR")) {
            box.getChildren().addAll(createAddButton(() -> addDoctor(table)), createEditButton(table, this::editDoctor), createDeleteButton(table, this::deleteDoctor));
        }
        return box;
    }

    private HBox createPatientControls(TableView<Patient> table) {
        HBox box = new HBox(10);
        if (hasRole("ADMIN", "REGISTRAR")) {
            box.getChildren().addAll(createAddButton(() -> addPatient(table)), createEditButton(table, this::editPatient), createDeleteButton(table, this::deletePatient));
        }
        return box;
    }

    private HBox createScheduleControls(TableView<Schedule> table) {
        HBox box = new HBox(10);
        if (hasRole("ADMIN", "REGISTRAR")) {
            box.getChildren().addAll(createAddButton(() -> addSchedule(table)), createEditButton(table, this::editSchedule), createDeleteButton(table, this::deleteSchedule));
        }
        return box;
    }

    private HBox createAppointmentControls(TableView<Appointment> table) {
        HBox box = new HBox(10);
        if (hasRole("ADMIN", "REGISTRAR", "PATIENT")) {
            box.getChildren().add(createAddButton(() -> addAppointment(table)));
        }
        if (hasRole("ADMIN", "DOCTOR")) {
            box.getChildren().addAll(createEditButton(table, this::editAppointment), createDeleteButton(table, this::deleteAppointment));
        }
        return box;
    }

    private HBox createMedicalRecordControls(TableView<MedicalRecord> table) {
        HBox box = new HBox(10);
        if (hasRole("ADMIN", "DOCTOR")) {
            box.getChildren().addAll(createAddButton(() -> addMedicalRecord(table)), createEditButton(table, this::editMedicalRecord), createDeleteButton(table, this::deleteMedicalRecord));
        }
        return box;
    }

    private boolean hasRole(String... roles) {
        for (String r : roles) if (r.equals(currentUser.getRole())) return true;
        return false;
    }

    private Button createAddButton(Runnable action) {
        Button btn = new Button("Добавить");
        btn.setOnAction(e -> action.run());
        return btn;
    }

    private <T> Button createEditButton(TableView<T> table, java.util.function.BiConsumer<T, TableView<T>> action) {
        Button btn = new Button("Редактировать");
        btn.setOnAction(e -> {
            T selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) action.accept(selected, table);
        });
        return btn;
    }

    private <T> Button createDeleteButton(TableView<T> table, java.util.function.BiConsumer<T, TableView<T>> action) {
        Button btn = new Button("Удалить");
        btn.setOnAction(e -> {
            T selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) action.accept(selected, table);
        });
        return btn;
    }

    private void addDoctor(TableView<Doctor> table) {
        Doctor doctor = showDoctorDialog(null);
        if (doctor != null) {
            try {
                doctorDAO.save(doctor);
                table.setItems(FXCollections.observableList(doctorDAO.findAll()));
            } catch (IllegalArgumentException e) {
                showAlert("Ошибка", e.getMessage());
            } catch (Exception e) {
                showAlert("Ошибка добавления", "Не удалось добавить врача.");
                e.printStackTrace();
            }
        }
    }

    private void editDoctor(Doctor doctor, TableView<Doctor> table) {
        Doctor updated = showDoctorDialog(doctor);
        if (updated != null) {
            try {
                doctorDAO.update(doctor);
                table.refresh();
            } catch (IllegalArgumentException e) {
                showAlert("Ошибка", e.getMessage());
            } catch (Exception e) {
                showAlert("Ошибка редактирования", "Не удалось сохранить изменения.");
                e.printStackTrace();
            }
        }
    }

    private Doctor showDoctorDialog(Doctor doctor) {
        Dialog<Doctor> dialog = new Dialog<>();
        dialog.setTitle(doctor == null ? "Новый врач" : "Редактировать врача");
        GridPane grid = createGrid();

        TextField name = new TextField(doctor != null ? doctor.getFullName() : "");
        TextField spec = new TextField(doctor != null ? doctor.getSpecialty() : "");
        TextField exp = new TextField(doctor != null ? String.valueOf(doctor.getExperience()) : "");

        grid.addRow(0, new Label("ФИО:"), name);
        grid.addRow(1, new Label("Специальность:"), spec);
        grid.addRow(2, new Label("Опыт (лет):"), exp);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                String nameText = name.getText().trim();
                String specText = spec.getText().trim();
                String expText = exp.getText().trim();

                if (nameText.isEmpty() || specText.isEmpty() || expText.isEmpty()) {
                    showAlert("Ошибка", "Заполните все поля.");
                    return null;
                }

                if (!nameText.matches("[A-Za-zА-Яа-яЁё\\s-]+")) {
                    showAlert("Ошибка", "ФИО может содержать только буквы, пробелы и дефисы.");
                    return null;
                }

                int experience;
                try {
                    experience = Integer.parseInt(expText);
                    if (experience < 0) {
                        showAlert("Ошибка", "Опыт должен быть натуральным числом (0 или больше).");
                        return null;
                    }
                } catch (NumberFormatException e) {
                    showAlert("Ошибка", "Опыт должен быть целым числом.");
                    return null;
                }

                Doctor d = doctor != null ? doctor : new Doctor();
                d.setFullName(nameText);
                d.setSpecialty(specText);
                d.setExperience(experience);
                return d;
            }
            return null;
        });

        return dialog.showAndWait().orElse(null);
    }

    private void addPatient(TableView<Patient> table) {
        Patient patient = showPatientDialog(null);
        if (patient != null) {
            try {
                patientDAO.save(patient);
                table.setItems(FXCollections.observableList(patientDAO.findAll()));
            } catch (IllegalArgumentException e) {
                showAlert("Ошибка", e.getMessage());
            } catch (Exception e) {
                showAlert("Ошибка добавления", "Не удалось добавить пациента.");
                e.printStackTrace();
            }
        }
    }

    private void editPatient(Patient patient, TableView<Patient> table) {
        Patient updated = showPatientDialog(patient);
        if (updated != null) {
            try {
                patientDAO.update(patient);
                table.refresh();
            } catch (IllegalArgumentException e) {
                showAlert("Ошибка", e.getMessage());
            } catch (Exception e) {
                showAlert("Ошибка редактирования", "Не удалось сохранить изменения.");
                e.printStackTrace();
            }
        }
    }

    private Patient showPatientDialog(Patient patient) {
        Dialog<Patient> dialog = new Dialog<>();
        dialog.setTitle(patient == null ? "Новый пациент" : "Редактировать пациента");
        GridPane grid = createGrid();

        TextField name = new TextField(patient != null ? patient.getFullName() : "");
        DatePicker birth = new DatePicker(patient != null ? patient.getBirthDate() : null);
        TextField diag = new TextField(patient != null ? patient.getDiagnosis() : "");
        TextField policy = new TextField(patient != null ? patient.getInsurancePolicy() : "");

        grid.addRow(0, new Label("ФИО:"), name);
        grid.addRow(1, new Label("Дата рождения:"), birth);
        grid.addRow(2, new Label("Диагноз:"), diag);
        grid.addRow(3, new Label("Полис:"), policy);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                String nameText = name.getText().trim();
                LocalDate birthDate = birth.getValue();
                String diagText = diag.getText().trim();
                String policyText = policy.getText().trim();

                if (nameText.isEmpty() || birthDate == null || diagText.isEmpty() || policyText.isEmpty()) {
                    showAlert("Ошибка", "Заполните все поля.");
                    return null;
                }

                if (!nameText.matches("[A-Za-zА-Яа-яЁё\\s-]+")) {
                    showAlert("Ошибка", "ФИО может содержать только буквы, пробелы и дефисы.");
                    return null;
                }

                if (birthDate.isAfter(LocalDate.now())) {
                    showAlert("Ошибка", "Дата рождения не может быть в будущем.");
                    return null;
                }

                if (!policyText.matches("\\d+")) {
                    showAlert("Ошибка", "Полис может содержать только цифры.");
                    return null;
                }

                Patient p = patient != null ? patient : new Patient();
                p.setFullName(nameText);
                p.setBirthDate(birthDate);
                p.setDiagnosis(diagText);
                p.setInsurancePolicy(policyText);
                return p;
            }
            return null;
        });

        return dialog.showAndWait().orElse(null);
    }

    private void addSchedule(TableView<Schedule> table) {
        Schedule schedule = showScheduleDialog(null);
        if (schedule != null) {
            scheduleDAO.save(schedule);
            table.setItems(FXCollections.observableList(scheduleDAO.findAll()));
        }
    }

    private void editSchedule(Schedule schedule, TableView<Schedule> table) {
        Schedule updated = showScheduleDialog(schedule);
        if (updated != null) {
            scheduleDAO.update(schedule);
            table.refresh();
        }
    }

    private Schedule showScheduleDialog(Schedule schedule) {
        Dialog<Schedule> dialog = new Dialog<>();
        dialog.setTitle(schedule == null ? "Новое расписание" : "Редактировать расписание");
        GridPane grid = createGrid();

        ComboBox<Doctor> doctorBox = new ComboBox<>(FXCollections.observableList(doctorDAO.findAll()));
        doctorBox.setConverter(new StringConverter<Doctor>() {
            @Override public String toString(Doctor d) { return d == null ? "" : d.getFullName(); }
            @Override public Doctor fromString(String s) { return null; }
        });
        if (schedule != null) doctorBox.setValue(schedule.getDoctor());

        DatePicker date = new DatePicker(schedule != null ? schedule.getDate() : null);
        TextField timeField = new TextField(schedule != null ? schedule.getTimeSlots() : "");
        timeField.setPromptText("через запятую, например: 09:00,10:00,11:00");

        grid.addRow(0, new Label("Врач:"), doctorBox);
        grid.addRow(1, new Label("Дата:"), date);
        grid.addRow(2, new Label("Время:"), timeField);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK && doctorBox.getValue() != null && date.getValue() != null) {
                Schedule s = schedule != null ? schedule : new Schedule();
                s.setDoctor(doctorBox.getValue());
                s.setDate(date.getValue());
                s.setTimeSlots(timeField.getText().trim());
                return s;
            }
            return null;
        });

        return dialog.showAndWait().orElse(null);
    }

    private void addAppointment(TableView<Appointment> table) {
        Appointment app = showAppointmentDialog(null);
        if (app != null) {
            appointmentDAO.save(app);
            table.setItems(FXCollections.observableList(appointmentDAO.findAll()));
        }
    }

    private void editAppointment(Appointment appointment, TableView<Appointment> table) {
        Appointment updated = showAppointmentDialog(appointment);
        if (updated != null) {
            appointmentDAO.update(appointment);
            table.refresh();
        }
    }

    private void deleteAppointment(Appointment appointment, TableView<Appointment> table) {
        if (appointment == null) return;
        if (confirmDelete("запись на приём")) {
            appointmentDAO.delete(appointment.getId());
            table.getItems().remove(appointment);
        }
    }

    private Appointment showAppointmentDialog(Appointment app) {
        Dialog<Appointment> dialog = new Dialog<>();
        dialog.setTitle(app == null ? "Новая запись на приём" : "Редактировать запись на приём");
        GridPane grid = createGrid();

        ComboBox<Patient> patientBox = new ComboBox<>(FXCollections.observableList(patientDAO.findAll()));
        patientBox.setConverter(new StringConverter<Patient>() {
            @Override
            public String toString(Patient p) {
                return p == null ? "" : p.getFullName() + " (полис: " + p.getInsurancePolicy() + ")";
            }
            @Override
            public Patient fromString(String s) { return null; }
        });

        ComboBox<Doctor> doctorBox = new ComboBox<>(FXCollections.observableList(doctorDAO.findAll()));
        doctorBox.setConverter(new StringConverter<Doctor>() {
            @Override
            public String toString(Doctor d) { return d == null ? "" : d.getFullName(); }
            @Override
            public Doctor fromString(String s) { return null; }
        });

        DatePicker datePicker = new DatePicker();
        TextField timeField = new TextField();
        TextField statusField = new TextField();

        if (app != null) {
            patientBox.setValue(app.getPatient());
            doctorBox.setValue(app.getDoctor());
            if (app.getAppointmentTime() != null) {
                LocalDateTime ldt = app.getAppointmentTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
                datePicker.setValue(ldt.toLocalDate());
                timeField.setText(ldt.toLocalTime().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")));
            }
            statusField.setText(app.getStatus());
        } else {
            statusField.setText("Запланировано");
        }

        grid.addRow(0, new Label("Пациент:"), patientBox);
        grid.addRow(1, new Label("Врач:"), doctorBox);
        grid.addRow(2, new Label("Дата:"), datePicker);
        grid.addRow(3, new Label("Время (чч:мм):"), timeField);
        grid.addRow(4, new Label("Статус:"), statusField);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK && patientBox.getValue() != null && doctorBox.getValue() != null
                    && datePicker.getValue() != null && !timeField.getText().trim().isEmpty()) {

                String timeStr = timeField.getText().trim();
                if (!timeStr.matches("\\d{2}:\\d{2}")) {
                    showAlert("Ошибка", "Неверный формат времени (чч:мм).");
                    return null;
                }

                LocalDate date = datePicker.getValue();
                LocalTime time = LocalTime.parse(timeStr);
                LocalDateTime dateTime = LocalDateTime.of(date, time);
                Date appointmentDateTime = Date.from(dateTime.atZone(ZoneId.systemDefault()).toInstant());

                if (appointmentDAO.isDoctorBusy(doctorBox.getValue(), appointmentDateTime)) {
                    showAlert("Ошибка", "Врач уже занят в это время.");
                    return null;
                }

                Appointment a = app != null ? app : new Appointment();
                a.setPatient(patientBox.getValue());
                a.setDoctor(doctorBox.getValue());
                a.setAppointmentTime(appointmentDateTime);
                a.setStatus(statusField.getText().trim());
                return a;
            }
            return null;
        });

        return dialog.showAndWait().orElse(null);
    }

    private void addMedicalRecord(TableView<MedicalRecord> table) {
        MedicalRecord record = showMedicalRecordDialog(null);
        if (record != null) {
            medicalRecordDAO.save(record);
            loadMedicalRecords(table);
        }
    }

    private void editMedicalRecord(MedicalRecord record, TableView<MedicalRecord> table) {
        MedicalRecord updated = showMedicalRecordDialog(record);
        if (updated != null) {
            medicalRecordDAO.update(record);
            loadMedicalRecords(table);
        }
    }

    private void deleteMedicalRecord(MedicalRecord record, TableView<MedicalRecord> table) {
        if (record == null) return;
        if (confirmDelete("запись в медкарте")) {
            medicalRecordDAO.delete(record.getId());
            loadMedicalRecords(table);
        }
    }

    private MedicalRecord showMedicalRecordDialog(MedicalRecord record) {
        Dialog<MedicalRecord> dialog = new Dialog<>();
        dialog.setTitle(record == null ? "Новая запись" : "Редактировать запись");
        GridPane grid = createGrid();

        ComboBox<Patient> patientBox = new ComboBox<>(FXCollections.observableList(patientDAO.findAll()));
        patientBox.setConverter(new StringConverter<Patient>() {
            @Override public String toString(Patient p) { return p == null ? "" : p.getFullName(); }
            @Override public Patient fromString(String s) { return null; }
        });
        if (record != null) patientBox.setValue(record.getPatient());

        TextArea diag = new TextArea(record != null ? record.getDiagnosis() : "");
        TextArea rec = new TextArea(record != null ? record.getRecommendations() : "");
        TextArea results = new TextArea(record != null ? record.getTestResults() : "");

        grid.addRow(0, new Label("Пациент:"), patientBox);
        grid.addRow(1, new Label("Диагноз:"), diag);
        grid.addRow(2, new Label("Рекомендации:"), rec);
        grid.addRow(3, new Label("Результаты анализов:"), results);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK && patientBox.getValue() != null) {
                MedicalRecord r = record != null ? record : new MedicalRecord();
                r.setPatient(patientBox.getValue());
                r.setRecordDate(new Date());
                r.setDiagnosis(diag.getText().trim());
                r.setRecommendations(rec.getText().trim());
                r.setTestResults(results.getText().trim());
                return r;
            }
            return null;
        });

        return dialog.showAndWait().orElse(null);
    }

    private void deleteDoctor(Doctor doctor, TableView<Doctor> table) {
        if (doctor == null) return;
        if (confirmDelete("врача")) {
            doctorDAO.delete(doctor.getId());
            table.getItems().remove(doctor);
        }
    }

    private void deletePatient(Patient patient, TableView<Patient> table) {
        if (patient == null) return;
        if (confirmDelete("пациента")) {
            patientDAO.delete(patient.getId());
            table.getItems().remove(patient);
        }
    }

    private void deleteSchedule(Schedule schedule, TableView<Schedule> table) {
        if (schedule == null) return;
        if (confirmDelete("запись расписания")) {
            scheduleDAO.delete(schedule.getId());
            table.getItems().remove(schedule);
        }
    }

    private boolean confirmDelete(String what) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setContentText("Удалить " + what + "?");
        return alert.showAndWait().filter(r -> r == ButtonType.OK).isPresent();
    }

    private GridPane createGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20));
        return grid;
    }

    private Patient getCurrentPatient() {
        if ("PATIENT".equals(currentUser.getRole())) {
            return patientDAO.findByUser(currentUser);
        }
        return null;
    }

    private void addTab(Tab tab) {
        tabPane.getTabs().removeIf(t -> t.getText().equals(tab.getText()));
        tabPane.getTabs().add(tab);
        tabPane.getSelectionModel().select(tab);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}