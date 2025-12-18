package com.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        loadCustomFont("/fonts/Inter-Regular.otf", 14);

        FXMLLoader fxmlLoader = new FXMLLoader(MainApp.class.getResource("/login.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 800, 600);
        stage.setTitle("Информационно-справочная система поликлиники");
        stage.setScene(scene);
        stage.setResizable(true);
        stage.show();
    }

    private void loadCustomFont(String fontPath, double size) {
        try (InputStream fontStream = getClass().getResourceAsStream(fontPath)) {
            if (fontStream == null) {
                System.err.println("Шрифт не найден: " + fontPath);
                return;
            }
            Font.loadFont(fontStream, size);
            System.out.println("Шрифт Inter Regular успешно загружен.");
        } catch (IOException e) {
            System.err.println("Ошибка загрузки шрифта: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch();
    }
}