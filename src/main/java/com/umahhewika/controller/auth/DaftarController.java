package com.umahhewika.controller.auth;

import java.net.URL;

import com.umahhewika.App;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.skin.TextFieldSkin;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;

public class DaftarController {

    private static final String SVG_EYE_HIDDEN =
            "M1.51867 9.03428C0.88122 8.20613 0.5625 7.79205 0.5625 6.5625C0.5625 5.33295 0.88122 4.9189 1.51867 4.09075C2.79147 2.43717 4.92608 0.5625 8.0625 0.5625C11.1989 0.5625 13.3335 2.43717 14.6063 4.09075C15.2437 4.9189 15.5625 5.33295 15.5625 6.5625C15.5625 7.79205 15.2437 8.20613 14.6063 9.03428C13.3335 10.6878 11.1989 12.5625 8.0625 12.5625C4.92608 12.5625 2.79147 10.6878 1.51867 9.03428Z "
            + "M10.3125 6.5625C10.3125 7.80518 9.30518 8.8125 8.0625 8.8125C6.81982 8.8125 5.8125 7.80518 5.8125 6.5625C5.8125 5.31982 6.81982 4.3125 8.0625 4.3125C9.30518 4.3125 10.3125 5.31982 10.3125 6.5625Z";

    private static final String SVG_EYE_VISIBLE = SVG_EYE_HIDDEN + " M1.8 12.0 L14.3 1.1";

    @FXML
    private StackPane heroPane;

    @FXML
    private StackPane miniBannerPane;

    @FXML
    private TextField namaLengkapField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField noTeleponField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField passwordVisibleField;

    @FXML
    private Button togglePasswordBtn;

    @FXML
    private SVGPath eyePasswordIcon;

    @FXML
    private PasswordField konfirmasiPasswordField;

    @FXML
    private TextField konfirmasiPasswordVisibleField;

    @FXML
    private Button toggleKonfirmasiPasswordBtn;

    @FXML
    private SVGPath eyeKonfirmasiIcon;

    @FXML
    private CheckBox setujuCheckBox;

    @FXML
    private Label errorLabel;

    @FXML
    private Button daftarButton;

    private boolean passwordTerlihat = false;
    private boolean konfirmasiPasswordTerlihat = false;

    @FXML
    public void initialize() {
        // Ganti karakter masking bawaan PasswordField (•) menjadi (*)
        pakaiMaskBintang(passwordField);
        pakaiMaskBintang(konfirmasiPasswordField);

        passwordVisibleField.textProperty().bindBidirectional(passwordField.textProperty());
        konfirmasiPasswordVisibleField.textProperty().bindBidirectional(konfirmasiPasswordField.textProperty());

        namaLengkapField.textProperty().addListener((obs, oldVal, newVal) -> sembunyikanPesan());
        emailField.textProperty().addListener((obs, oldVal, newVal) -> sembunyikanPesan());
        noTeleponField.textProperty().addListener((obs, oldVal, newVal) -> sembunyikanPesan());
        passwordField.textProperty().addListener((obs, oldVal, newVal) -> sembunyikanPesan());
        konfirmasiPasswordField.textProperty().addListener((obs, oldVal, newVal) -> sembunyikanPesan());
        setujuCheckBox.selectedProperty().addListener((obs, oldVal, newVal) -> sembunyikanPesan());

        muatBackgroundGambar(
                heroPane,
                "/com/umahhewika/images/source_auth/gate.png",
                0,
                "-fx-background-color: linear-gradient(to bottom, #4C573B, #2D2419);"
        );
        muatBackgroundGambar(
                miniBannerPane,
                "/com/umahhewika/images/source_auth/statue.png",
                12,
                "-fx-background-color: linear-gradient(to right, #3E362E, #5C4B3B); -fx-background-radius: 12px;"
        );
    }

    @FXML
    private void handleTogglePassword() {
        passwordTerlihat = !passwordTerlihat;
        passwordVisibleField.setVisible(passwordTerlihat);
        passwordVisibleField.setManaged(passwordTerlihat);
        passwordField.setVisible(!passwordTerlihat);
        passwordField.setManaged(!passwordTerlihat);
        eyePasswordIcon.setContent(passwordTerlihat ? SVG_EYE_VISIBLE : SVG_EYE_HIDDEN);

        if (passwordTerlihat) {
            passwordVisibleField.requestFocus();
            passwordVisibleField.positionCaret(passwordVisibleField.getText().length());
        } else {
            passwordField.requestFocus();
            passwordField.positionCaret(passwordField.getText().length());
        }
    }

    @FXML
    private void handleToggleKonfirmasiPassword() {
        konfirmasiPasswordTerlihat = !konfirmasiPasswordTerlihat;
        konfirmasiPasswordVisibleField.setVisible(konfirmasiPasswordTerlihat);
        konfirmasiPasswordVisibleField.setManaged(konfirmasiPasswordTerlihat);
        konfirmasiPasswordField.setVisible(!konfirmasiPasswordTerlihat);
        konfirmasiPasswordField.setManaged(!konfirmasiPasswordTerlihat);
        eyeKonfirmasiIcon.setContent(konfirmasiPasswordTerlihat ? SVG_EYE_VISIBLE : SVG_EYE_HIDDEN);

        if (konfirmasiPasswordTerlihat) {
            konfirmasiPasswordVisibleField.requestFocus();
            konfirmasiPasswordVisibleField.positionCaret(konfirmasiPasswordVisibleField.getText().length());
        } else {
            konfirmasiPasswordField.requestFocus();
            konfirmasiPasswordField.positionCaret(konfirmasiPasswordField.getText().length());
        }
    }

    @FXML
    private void handleDaftar() {
        String namaLengkap = ambilTeks(namaLengkapField);
        String email = ambilTeks(emailField);
        String noTelepon = ambilTeks(noTeleponField);
        String password = passwordField.getText() != null ? passwordField.getText() : "";
        String konfirmasi = konfirmasiPasswordField.getText() != null ? konfirmasiPasswordField.getText() : "";

        if (namaLengkap.isEmpty() || email.isEmpty() || noTelepon.isEmpty() || password.isEmpty() || konfirmasi.isEmpty()) {
            tampilkanError("Semua kolom wajib diisi.");
            return;
        }

        if (namaLengkap.length() < 3) {
            tampilkanError("Nama lengkap minimal 3 karakter.");
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            tampilkanError("Format email tidak valid.");
            return;
        }

        String digitTelepon = noTelepon.replaceAll("[\\s-]", "");
        if (!digitTelepon.matches("^(\\+62|62|0)\\d{8,13}$")) {
            tampilkanError("Format no. telepon tidak valid (contoh: 0812-3456-7890).");
            return;
        }

        if (password.length() < 8) {
            tampilkanError("Password minimal 8 karakter.");
            return;
        }

        if (!password.equals(konfirmasi)) {
            tampilkanError("Konfirmasi password tidak cocok.");
            return;
        }

        if (!setujuCheckBox.isSelected()) {
            tampilkanError("Anda harus menyetujui Syarat & Ketentuan.");
            return;
        }

        // TODO: Sambungkan ke AuthService setelah branch service di-merge:
        // authService.daftar(namaLengkap, email, digitTelepon, password);
        // App.setRoot("auth/login");

        tampilkanInfo("Preview berhasil! Siap disambungkan ke AuthService untuk: " + namaLengkap);
    }

    @FXML
    private void handleKeLogin() {
        try {
            App.setRoot("auth/login");
        } catch (Exception e) {
            e.printStackTrace();
            tampilkanError("Gagal membuka halaman Masuk.");
        }
    }

    @FXML
    private void handleSyaratKetentuan() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    App.class.getResource("view/auth/syarat_ketentuan.fxml")
            );
            javafx.scene.Parent root = loader.load();

            SyaratKetentuanController controller = loader.getController();
            controller.setOnSetujuCallback(() -> {
                setujuCheckBox.setSelected(true);
                sembunyikanPesan();
            });

            javafx.scene.Scene modalScene = new javafx.scene.Scene(root);
            modalScene.getStylesheets().addAll(daftarButton.getScene().getStylesheets());

            javafx.stage.Stage modalStage = new javafx.stage.Stage();
            modalStage.setTitle("Syarat & Ketentuan — Umah Hewika");
            modalStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            modalStage.initOwner(daftarButton.getScene().getWindow());
            modalStage.setResizable(false);
            modalStage.setScene(modalScene);
            modalStage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
            tampilkanError("Gagal membuka halaman Syarat & Ketentuan.");
        }
    }

    private void pakaiMaskBintang(PasswordField field) {
        field.setSkin(new TextFieldSkin(field) {
            @Override
            protected String maskText(String txt) {
                return txt == null ? "" : "*".repeat(txt.length());
            }
        });
    }

    private String ambilTeks(TextField field) {
        return field.getText() != null ? field.getText().trim() : "";
    }

    private void muatBackgroundGambar(Region target, String resourcePath, double radius, String fallbackStyle) {
        if (target == null) {
            return;
        }
        if (radius > 0) {
            Rectangle clip = new Rectangle();
            clip.setArcWidth(radius * 2);
            clip.setArcHeight(radius * 2);
            clip.widthProperty().bind(target.widthProperty());
            clip.heightProperty().bind(target.heightProperty());
            target.setClip(clip);
        }

        URL url = getClass().getResource(resourcePath);
        if (url != null) {
            target.setStyle(
                    "-fx-background-image: url('" + url.toExternalForm() + "');"
                    + " -fx-background-size: cover;"
                    + " -fx-background-position: center center;"
                    + " -fx-background-repeat: no-repeat;"
            );
        } else {
            target.setStyle(fallbackStyle);
        }
    }

    private void tampilkanError(String pesan) {
        errorLabel.getStyleClass().setAll("error-label");
        errorLabel.setStyle("");
        errorLabel.setText(pesan);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void tampilkanInfo(String pesan) {
        errorLabel.getStyleClass().clear();
        errorLabel.setStyle("-fx-text-fill: #6B8F6B; -fx-font-size: 12px; -fx-font-weight: 600;");
        errorLabel.setText(pesan);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void sembunyikanPesan() {
        if (errorLabel.isVisible()) {
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
            errorLabel.setText("");
        }
    }
}