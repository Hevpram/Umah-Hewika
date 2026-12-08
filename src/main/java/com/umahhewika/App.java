package com.umahhewika;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;

import com.umahhewika.util.Koneksi;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class App extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        try (Connection ignored = Koneksi.getConnection()) {
            // Uji koneksi awal saat aplikasi dimulai lalu langsung tutup kembali
        } catch (SQLException e) {
            System.err.println("Gagal koneksi database: " + e.getMessage());
        }

        muatFontLokal();

        scene = new Scene(loadFXML("auth/login"), 1280, 800);
        scene.getStylesheets().add(App.class.getResource("css/app.css").toExternalForm());
        stage.setTitle("Umah Hewika");
        stage.setScene(scene);
        stage.show();
    }

    private void muatFontLokal() {
        String[] daftarFont = {
            "CormorantGaramond-Regular.ttf",
            "CormorantGaramond-Bold.ttf",
            "CormorantGaramond-Italic.ttf",
            "CormorantGaramond-BoldItalic.ttf",
            "Montserrat-Regular.ttf",
            "Montserrat-Bold.ttf",
            "Montserrat-Italic.ttf",
            "Montserrat-BoldItalic.ttf"
        };

        for (String namaFile : daftarFont) {
            try (InputStream is = App.class.getResourceAsStream("fonts/" + namaFile)) {
                if (is != null) {
                    Font.loadFont(is, 14);
                } else {
                    System.err.println("Font tidak ditemukan: " + namaFile);
                }
            } catch (IOException e) {
                System.err.println("Gagal memuat font " + namaFile + ": " + e.getMessage());
            }
        }
    }

    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("view/" + fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }
}