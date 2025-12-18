package com.example.controller;

import com.example.dao.UserDAO;
import com.example.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<String> roleCombo;
    @FXML private Label roleLabel;
    @FXML private Button cancelButton;
    @FXML private Button registerButton;

    private UserDAO userDAO = new UserDAO();

    @FXML
    private void initialize() {
        // Заполняем ComboBox только русскими названиями
        roleCombo.getItems().clear(); // На всякий случай очищаем
        roleCombo.getItems().addAll("Пациент", "Сотрудник регистратуры", "Врач");
    }

    @FXML
    private void login() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Ошибка", "Заполните логин и пароль.");
            return;
        }

        User user = userDAO.findByUsername(username);
        if (user == null || !userDAO.checkPassword(user, password)) {
            showAlert("Ошибка", "Неверный логин или пароль.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main.fxml"));
            Scene mainScene = new Scene(loader.load(), 1200, 800);
            MainController mainController = loader.getController();
            mainController.setUser(user);

            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(mainScene);
            stage.setTitle("Информационно-справочная система поликлиники");
            stage.show();
        } catch (Exception e) {
            showAlert("Ошибка", "Не удалось открыть главное окно: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void showRegistration() {
        roleLabel.setVisible(true);
        roleLabel.setManaged(true);
        roleCombo.setVisible(true);
        roleCombo.setManaged(true);
        cancelButton.setVisible(true);
        cancelButton.setManaged(true);
        registerButton.setVisible(true);
        registerButton.setManaged(true);
    }

    @FXML
    private void hideRegistration() {
        roleLabel.setVisible(false);
        roleLabel.setManaged(false);
        roleCombo.setVisible(false);
        roleCombo.setManaged(false);
        roleCombo.setValue(null);
        cancelButton.setVisible(false);
        cancelButton.setManaged(false);
        registerButton.setVisible(false);
        registerButton.setManaged(false);
    }

    @FXML
    private void register() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String displayRole = roleCombo.getValue();

        if (username.isEmpty() || password.isEmpty() || displayRole == null) {
            showAlert("Ошибка", "Заполните все поля и выберите роль.");
            return;
        }

        if (userDAO.findByUsername(username) != null) {
            showAlert("Ошибка", "Пользователь с таким логином уже существует.");
            return;
        }

        // Преобразование русского названия в английское значение для БД
        String role = switch (displayRole) {
            case "Пациент" -> "PATIENT";
            case "Сотрудник регистратуры" -> "REGISTRAR";
            case "Врач" -> "DOCTOR";
            default -> throw new IllegalStateException("Неизвестная роль");
        };

        User newUser = new User(username, password, role);
        userDAO.save(newUser);

        showAlert("Успех", "Регистрация прошла успешно!\nРоль: " + displayRole + "\nТеперь войдите в систему.");
        hideRegistration();
        usernameField.clear();
        passwordField.clear();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}