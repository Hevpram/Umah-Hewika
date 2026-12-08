package com.umahhewika.controller.auth;

import java.net.URL;

import com.umahhewika.App;

import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.skin.TextFieldSkin;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.util.Duration;

import java.sql.SQLException;
import com.umahhewika.dao.pengguna.PenggunaDao;
import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.model.pengguna.Tamu;
import java.util.Locale;

public class LupaPasswordController {

    private static final String SVG_EYE_HIDDEN =
            "M1.51867 9.03428C0.88122 8.20613 0.5625 7.79205 0.5625 6.5625C0.5625 5.33295 0.88122 4.9189 1.51867 4.09075C2.79147 2.43717 4.92608 0.5625 8.0625 0.5625C11.1989 0.5625 13.3335 2.43717 14.6063 4.09075C15.2437 4.9189 15.5625 5.33295 15.5625 6.5625C15.5625 7.79205 15.2437 8.20613 14.6063 9.03428C13.3335 10.6878 11.1989 12.5625 8.0625 12.5625C4.92608 12.5625 2.79147 10.6878 1.51867 9.03428Z "
            + "M10.3125 6.5625C10.3125 7.80518 9.30518 8.8125 8.0625 8.8125C6.81982 8.8125 5.8125 7.80518 5.8125 6.5625C5.8125 5.31982 6.81982 4.3125 8.0625 4.3125C9.30518 4.3125 10.3125 5.31982 10.3125 6.5625Z";

    private static final String SVG_EYE_VISIBLE = SVG_EYE_HIDDEN + " M1.8 12.0 L14.3 1.1";

    private final PenggunaDao penggunaDao = new PenggunaDao();

    @FXML
    private StackPane heroPane;

    @FXML
    private StackPane miniBannerPane;

    @FXML
    private Label judulLabel;

    @FXML
    private Label subjudulLabel;

    @FXML
    private VBox stepVerifikasiBox;

    @FXML
    private TextField emailField;

    @FXML
    private TextField noTeleponField;

    @FXML
    private Button verifikasiButton;

    @FXML
    private VBox stepResetBox;

    @FXML
    private Label akunTerverifikasiLabel;

    @FXML
    private PasswordField passwordBaruField;

    @FXML
    private TextField passwordBaruVisibleField;

    @FXML
    private Button togglePasswordBaruBtn;

    @FXML
    private SVGPath eyePasswordBaruIcon;

    @FXML
    private PasswordField konfirmasiPasswordField;

    @FXML
    private TextField konfirmasiPasswordVisibleField;

    @FXML
    private Button toggleKonfirmasiPasswordBtn;

    @FXML
    private SVGPath eyeKonfirmasiIcon;

    @FXML
    private Button simpanButton;

    @FXML
    private Label errorLabel;

    private boolean passwordBaruTerlihat = false;
    private boolean konfirmasiTerlihat = false;
    private String emailTerverifikasi = "";

    @FXML
    public void initialize() {
        pakaiMaskBintang(passwordBaruField);
        pakaiMaskBintang(konfirmasiPasswordField);

        passwordBaruVisibleField.textProperty().bindBidirectional(passwordBaruField.textProperty());
        konfirmasiPasswordVisibleField.textProperty().bindBidirectional(konfirmasiPasswordField.textProperty());

        emailField.textProperty().addListener((obs, oldVal, newVal) -> sembunyikanPesan());
        noTeleponField.textProperty().addListener((obs, oldVal, newVal) -> sembunyikanPesan());
        passwordBaruField.textProperty().addListener((obs, oldVal, newVal) -> sembunyikanPesan());
        konfirmasiPasswordField.textProperty().addListener((obs, oldVal, newVal) -> sembunyikanPesan());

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
    private void handleVerifikasi() {
        String email = ambilTeks(emailField).toLowerCase(Locale.ROOT);
        String noTelepon = ambilTeks(noTeleponField);

        if (email.isEmpty() || noTelepon.isEmpty()) {
            tampilkanError("Email dan No. HP wajib diisi.");
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            tampilkanError("Format email tidak valid.");
            return;
        }

        String digitTelepon = noTelepon.replaceAll("[\\s-]", "");
        if (!digitTelepon.matches("^(\\+62|62|0)\\d{8,13}$")) {
            tampilkanError("Format no. HP tidak valid (contoh: 0812-3456-7890).");
            return;
        }

        try {
            Pengguna pengguna = penggunaDao.findByEmail(email);
            if (!pengguna.isActive()) {
                tampilkanError("Akun sedang dinonaktifkan. Hubungi pengelola untuk bantuan.");
                return;
            }
            if (pengguna instanceof Tamu tamu && tamu.isBlacklisted()) {
                tampilkanError("Akun Anda sedang diblokir dan tidak dapat mereset password.");
                return;
            }
            String hpDb = pengguna.getNoHp() != null
                    ? pengguna.getNoHp().replaceAll("[\\s-]", "").replaceFirst("^(\\+62|62)", "0")
                    : "";
            String hpInput = digitTelepon.replaceFirst("^(\\+62|62)", "0");

            if (!hpDb.equals(hpInput)) {
                tampilkanError("Email dan No. HP tidak cocok dengan akun yang terdaftar.");
                return;
            }
        } catch (DataTidakDitemukanException e) {
            tampilkanError("Email dan No. HP tidak cocok dengan akun yang terdaftar.");
            return;
        } catch (SQLException e) {
            e.printStackTrace();
            tampilkanError("Gagal memverifikasi akun ke database.");
            return;
        }

        emailTerverifikasi = email;
        akunTerverifikasiLabel.setText("Akun terverifikasi: " + emailTerverifikasi);

        // Pindah dari Tahap 1 ke Tahap 2
        stepVerifikasiBox.setVisible(false);
        stepVerifikasiBox.setManaged(false);
        stepResetBox.setVisible(true);
        stepResetBox.setManaged(true);

        judulLabel.setText("Buat Password Baru");
        subjudulLabel.setText("Silakan masukkan password baru untuk akun Anda.");
        tampilkanInfo("Verifikasi berhasil! Masukkan password baru Anda.");
        passwordBaruField.requestFocus();
    }

    @FXML
    private void handleSimpanPassword() {
        String passwordBaru = passwordBaruField.getText() != null ? passwordBaruField.getText() : "";
        String konfirmasi = konfirmasiPasswordField.getText() != null ? konfirmasiPasswordField.getText() : "";

        if (passwordBaru.isEmpty() || konfirmasi.isEmpty()) {
            tampilkanError("Password baru dan konfirmasi password wajib diisi.");
            return;
        }

        if (passwordBaru.length() < 8) {
            tampilkanError("Password baru minimal 8 karakter.");
            return;
        }

        if (!passwordBaru.equals(konfirmasi)) {
            tampilkanError("Konfirmasi password tidak cocok.");
            return;
        }

    try {
        Pengguna pengguna = penggunaDao.findByEmail(emailTerverifikasi);
        pengguna.setPassword(passwordBaru);
        if (!penggunaDao.update(pengguna)) {
            tampilkanError("Gagal memperbarui password. Silakan coba lagi.");
            return;
        }
    } catch (DataTidakDitemukanException e) {
        tampilkanError(e.getMessage());
        return;
    } catch (SQLException e) {
        e.printStackTrace();
        tampilkanError("Terjadi kesalahan koneksi database saat menyimpan password.");
        return;
    }

        simpanButton.setDisable(true);
        tampilkanInfo("Password berhasil diperbarui! Mengalihkan ke halaman Masuk...");

        PauseTransition jeda = new PauseTransition(Duration.seconds(1.2));
        jeda.setOnFinished(e -> handleKeLogin());
        jeda.play();
    }

    @FXML
    private void handleTogglePasswordBaru() {
        passwordBaruTerlihat = !passwordBaruTerlihat;
        passwordBaruVisibleField.setVisible(passwordBaruTerlihat);
        passwordBaruVisibleField.setManaged(passwordBaruTerlihat);
        passwordBaruField.setVisible(!passwordBaruTerlihat);
        passwordBaruField.setManaged(!passwordBaruTerlihat);
        eyePasswordBaruIcon.setContent(passwordBaruTerlihat ? SVG_EYE_VISIBLE : SVG_EYE_HIDDEN);

        if (passwordBaruTerlihat) {
            String teks = passwordBaruVisibleField.getText();
            passwordBaruVisibleField.requestFocus();
            passwordBaruVisibleField.positionCaret(teks != null ? teks.length() : 0);
        } else {
            String teks = passwordBaruField.getText();
            passwordBaruField.requestFocus();
            passwordBaruField.positionCaret(teks != null ? teks.length() : 0);
        }
    }

    @FXML
    private void handleToggleKonfirmasiPassword() {
        konfirmasiTerlihat = !konfirmasiTerlihat;
        konfirmasiPasswordVisibleField.setVisible(konfirmasiTerlihat);
        konfirmasiPasswordVisibleField.setManaged(konfirmasiTerlihat);
        konfirmasiPasswordField.setVisible(!konfirmasiTerlihat);
        konfirmasiPasswordField.setManaged(!konfirmasiTerlihat);
        eyeKonfirmasiIcon.setContent(konfirmasiTerlihat ? SVG_EYE_VISIBLE : SVG_EYE_HIDDEN);

        if (konfirmasiTerlihat) {
            String teks = konfirmasiPasswordVisibleField.getText();
            konfirmasiPasswordVisibleField.requestFocus();
            konfirmasiPasswordVisibleField.positionCaret(teks != null ? teks.length() : 0);
        } else {
            String teks = konfirmasiPasswordField.getText();
            konfirmasiPasswordField.requestFocus();
            konfirmasiPasswordField.positionCaret(teks != null ? teks.length() : 0);
        }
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