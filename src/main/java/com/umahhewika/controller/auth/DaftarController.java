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

import java.sql.SQLException;
import java.util.concurrent.ThreadLocalRandom;
import com.umahhewika.dao.pengguna.PenggunaDao;
import com.umahhewika.dao.pengguna.TamuDao;
import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.exception.ValidasiException;
import com.umahhewika.model.pengguna.Tamu;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

public class DaftarController {

    private static final String SVG_EYE_HIDDEN =
            "M1.51867 9.03428C0.88122 8.20613 0.5625 7.79205 0.5625 6.5625C0.5625 5.33295 0.88122 4.9189 1.51867 4.09075C2.79147 2.43717 4.92608 0.5625 8.0625 0.5625C11.1989 0.5625 13.3335 2.43717 14.6063 4.09075C15.2437 4.9189 15.5625 5.33295 15.5625 6.5625C15.5625 7.79205 15.2437 8.20613 14.6063 9.03428C13.3335 10.6878 11.1989 12.5625 8.0625 12.5625C4.92608 12.5625 2.79147 10.6878 1.51867 9.03428Z "
            + "M10.3125 6.5625C10.3125 7.80518 9.30518 8.8125 8.0625 8.8125C6.81982 8.8125 5.8125 7.80518 5.8125 6.5625C5.8125 5.31982 6.81982 4.3125 8.0625 4.3125C9.30518 4.3125 10.3125 5.31982 10.3125 6.5625Z";

    private static final String SVG_EYE_VISIBLE = SVG_EYE_HIDDEN + " M1.8 12.0 L14.3 1.1";

    private final PenggunaDao penggunaDao = new PenggunaDao();
    private final TamuDao tamuDao = new TamuDao();
    private boolean sedangProses = false;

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
            String teks = passwordVisibleField.getText();
            passwordVisibleField.requestFocus();
            passwordVisibleField.positionCaret(teks != null ? teks.length() : 0);
        } else {
            String teks = passwordField.getText();
            passwordField.requestFocus();
            passwordField.positionCaret(teks != null ? teks.length() : 0);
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
    private void handleDaftar() {
        if (sedangProses) {
            return;
        }
        String namaLengkap = ambilTeks(namaLengkapField);
        String email = ambilTeks(emailField).toLowerCase();
        String noTelepon = ambilTeks(noTeleponField);
        String password = passwordField.getText() != null ? passwordField.getText() : "";
        String konfirmasi = konfirmasiPasswordField.getText() != null ? konfirmasiPasswordField.getText() : "";

        try {
            sedangProses = true;
            validasiPendaftaran(namaLengkap, email, noTelepon, password, konfirmasi);

            String digitTelepon = normalisasiNoHp(noTelepon);
            String usernameUnik = buatUsernameUnik(email);

            Tamu tamuBaru = new Tamu();
            tamuBaru.setUsername(usernameUnik);
            tamuBaru.setEmail(email);
            tamuBaru.setPassword(password);
            tamuBaru.setNamaLengkap(namaLengkap);
            tamuBaru.setNoHp(digitTelepon);
            tamuBaru.setActive(true);
            tamuBaru.setBlacklisted(false);

            tamuDao.insert(tamuBaru);

            daftarButton.setDisable(true);
            tampilkanInfo("Pendaftaran berhasil! Silakan masuk dengan akun Anda...");

            PauseTransition jeda = new PauseTransition(Duration.seconds(1.2));
            jeda.setOnFinished(e -> handleKeLogin());
            jeda.play();
        } catch (ValidasiException e) {
            sedangProses = false;
            tampilkanError(e.getMessage());
        } catch (SQLException e) {
            sedangProses = false;
            e.printStackTrace();
            tampilkanError("Gagal menyimpan data pendaftaran ke database.");
        }
    }

    private String buatUsernameUnik(String email) throws SQLException {
        String prefix = email.split("@")[0].replaceAll("[^a-zA-Z0-9._]", "");
        if (prefix.isEmpty()) {
            prefix = "tamu";
        }
        if (prefix.length() > 30) {
            prefix = prefix.substring(0, 30);
        }
        for (int i = 0; i < 10; i++) {
            String kandidat = prefix + "_" + ThreadLocalRandom.current().nextInt(1000, 9999);
            if (!penggunaDao.isUsernameTerpakai(kandidat)) {
                return kandidat;
            }
        }
        return prefix + "_" + (System.currentTimeMillis() % 100000);
    }

    private void validasiPendaftaran(String namaLengkap, String email, String noTelepon,
                                    String password, String konfirmasi)
            throws ValidasiException, SQLException {
        if (namaLengkap.isEmpty() || email.isEmpty() || noTelepon.isEmpty()
                || password.isEmpty() || konfirmasi.isEmpty()) {
            throw new ValidasiException("Semua kolom wajib diisi.");
        }
        if (namaLengkap.length() < 3) {
            throw new ValidasiException("Nama lengkap minimal 3 karakter.");
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new ValidasiException("Format email tidak valid.");
        }
        String digitTelepon = noTelepon.replaceAll("[\\s-]", "");
        if (!digitTelepon.matches("^(\\+62|62|0)\\d{8,13}$")) {
            throw new ValidasiException("Format no. telepon tidak valid (contoh: 0812-3456-7890).");
        }
        if (password.length() < 8) {
            throw new ValidasiException("Password minimal 8 karakter.");
        }
        if (!password.equals(konfirmasi)) {
            throw new ValidasiException("Konfirmasi password tidak cocok.");
        }
        if (!setujuCheckBox.isSelected()) {
            throw new ValidasiException("Anda harus menyetujui Syarat & Ketentuan.");
        }

        try {
            penggunaDao.findByEmail(email);
            throw new ValidasiException("Email sudah terdaftar. Silakan gunakan email lain atau masuk.");
        } catch (DataTidakDitemukanException ignored) {
            // Email belum terdaftar, aman dilanjutkan
        }
    }

    private String normalisasiNoHp(String noHp) {
        String bersih = noHp.replaceAll("[\\s-]", "");
        if (bersih.startsWith("+62")) {
            return "0" + bersih.substring(3);
        }
        if (bersih.startsWith("62")) {
            return "0" + bersih.substring(2);
        }
        return bersih;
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