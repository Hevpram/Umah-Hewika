package com.umahhewika.controller.auth;

import java.net.URL;
import java.util.prefs.Preferences;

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

public class LoginController {

    private static final String PREF_REMEMBER_CHECKED = "login_remember_checked";
    private static final String PREF_REMEMBER_EMAIL = "login_remember_email";

    private final Preferences prefs = Preferences.userNodeForPackage(LoginController.class);

    @FXML
    private StackPane heroPane;

    @FXML
    private StackPane miniBannerPane;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField passwordVisibleField;

    @FXML
    private Button togglePasswordBtn;

    @FXML
    private SVGPath eyeOpenIcon;

    @FXML
    private SVGPath eyeOffIcon;

    @FXML
    private CheckBox ingatSayaCheckBox;

    @FXML
    private Label errorLabel;

    @FXML
    private Button loginButton;

    private boolean passwordTerlihat = false;

    @FXML
    public void initialize() {
        // Ubah karakter mask PasswordField menjadi tanda '*' agar konsisten di semua font
        passwordField.setSkin(new TextFieldSkin(passwordField) {
            @Override
            protected String maskText(String txt) {
                if (getSkinnable() instanceof PasswordField) {
                    return "*".repeat(txt.length());
                }
                return txt;
            }
        });

        passwordVisibleField.textProperty().bindBidirectional(passwordField.textProperty());
        perbaruiIkonPassword();

        // Muat status "Ingat saya" & email tersimpan
        boolean ingatSebelumnya = prefs.getBoolean(PREF_REMEMBER_CHECKED, false);
        ingatSayaCheckBox.setSelected(ingatSebelumnya);
        if (ingatSebelumnya) {
            String savedEmail = prefs.get(PREF_REMEMBER_EMAIL, "");
            if (!savedEmail.isEmpty()) {
                emailField.setText(savedEmail);
            }
        }

        emailField.textProperty().addListener((obs, oldVal, newVal) -> sembunyikanPesan());
        passwordField.textProperty().addListener((obs, oldVal, newVal) -> sembunyikanPesan());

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
        perbaruiIkonPassword();

        if (passwordTerlihat) {
            String teks = passwordVisibleField.getText();
            passwordVisibleField.requestFocus();
            passwordVisibleField.positionCaret(teks != null ? teks.length() : 0);
        } else {
            String teks = passwordField.getText();
            passwordField.requestFocus();
            passwordField.positionCaret(teks != null ? teks.length() : 0);
        }
    }

    private void perbaruiIkonPassword() {
        if (eyeOpenIcon != null && eyeOffIcon != null) {
            eyeOpenIcon.setVisible(!passwordTerlihat);
            eyeOpenIcon.setManaged(!passwordTerlihat);
            eyeOffIcon.setVisible(passwordTerlihat);
            eyeOffIcon.setManaged(passwordTerlihat);
        }
    }

    @FXML
    private void handleLogin() {
        String email = emailField.getText() != null ? emailField.getText().trim() : "";
        String password = passwordField.getText() != null ? passwordField.getText() : "";

        if (email.isEmpty() || password.isEmpty()) {
            tampilkanError("Email dan password wajib diisi.");
            return;
        }

        simpanPreferensiIngatSaya(email);

        // TODO: Ganti blok preview di bawah dengan AuthService & Session setelah di-merge:
        // Pengguna user = authService.login(email, password);
        // Session.setPenggunaAktif(user);
        // arahkanSesuaiRole(user.getRole());

        String lowerEmail = email.toLowerCase();
        if (lowerEmail.startsWith("owner")) {
            arahkanSesuaiRole("OWNER");
        } else if (lowerEmail.startsWith("resepsionis")) {
            arahkanSesuaiRole("RESEPSIONIS");
        } else if (lowerEmail.startsWith("housekeeping")) {
            arahkanSesuaiRole("HOUSEKEEPING");
        } else {
            arahkanSesuaiRole("TAMU");
        }
    }

    private void arahkanSesuaiRole(String role) {
        try {
            if (role == null) {
                tampilkanError("Role pengguna tidak dikenali.");
                return;
            }
            switch (role.trim().toUpperCase()) {
                case "OWNER" -> App.setRoot("owner/dashboard");
                case "RESEPSIONIS" -> App.setRoot("resepsionis/dashboard");
                case "HOUSEKEEPING" -> App.setRoot("housekeeping/dashboard");
                case "TAMU" -> App.setRoot("tamu/dashboard");
                default -> tampilkanError("Role tidak valid: " + role);
            }
        } catch (Exception e) {
            e.printStackTrace();
            tampilkanError("Gagal membuka halaman Dashboard " + role + ".");
        }
    }

    private void simpanPreferensiIngatSaya(String email) {
        if (ingatSayaCheckBox.isSelected()) {
            prefs.putBoolean(PREF_REMEMBER_CHECKED, true);
            prefs.put(PREF_REMEMBER_EMAIL, email);
        } else {
            prefs.putBoolean(PREF_REMEMBER_CHECKED, false);
            prefs.remove(PREF_REMEMBER_EMAIL);
        }
    }

    @FXML
    private void handleKeDaftar() {
        try {
            App.setRoot("auth/daftar");
        } catch (Exception e) {
            e.printStackTrace();
            tampilkanError("Gagal membuka halaman Daftar.");
        }
    }

    @FXML
    private void handleLupaPassword() {
        try {
            App.setRoot("auth/lupa_password");
        } catch (Exception e) {
            e.printStackTrace();
            tampilkanError("Gagal membuka halaman Lupa Password.");
        }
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