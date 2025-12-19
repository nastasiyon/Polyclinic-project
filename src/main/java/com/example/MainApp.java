package com.example;

import com.example.dao.HibernateUtil;
import com.example.dao.UserDAO;
import com.example.model.User;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import org.hibernate.Session;

import java.io.IOException;
import java.io.InputStream;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        // Загрузка шрифта Inter (если используешь)
        loadCustomFont("/fonts/Inter-Regular.otf", 14);

        // Автосоздание админа при пустой базе
        createAdminIfNotExists();

        FXMLLoader fxmlLoader = new FXMLLoader(MainApp.class.getResource("/login.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 800, 600);
        stage.setTitle("Информационно-справочная система поликлиники");
        stage.setScene(scene);
        stage.setResizable(true);
        stage.show();
    }

    private void createAdminIfNotExists() {
        UserDAO userDAO = new UserDAO();
        if (userDAO.findByUsername("admin") == null) {
            User admin = new User("admin", "123", "ADMIN"); // логин: admin, пароль: admin123
            userDAO.save(admin);
            System.out.println("Админ автоматически создан: логин 'admin', пароль '123'");
        }
    }

    private void loadCustomFont(String fontPath, double size) {
        try (InputStream fontStream = getClass().getResourceAsStream(fontPath)) {
            if (fontStream != null) {
                Font.loadFont(fontStream, size);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch();
    }
}