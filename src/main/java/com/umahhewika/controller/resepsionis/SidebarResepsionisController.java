package com.umahhewika.controller.resepsionis;

import com.umahhewika.App;
import com.umahhewika.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

import java.io.IOException;
import java.util.List;

public class SidebarResepsionisController {

    @FXML private Button btnKetersediaan;
    @FXML private Button btnKonfirmasi;
    @FXML private Button btnWalkin;
    @FXML private Button btnCheckin;
    @FXML private Button btnVerifikasi;
    @FXML private Button btnBarangTertinggal;
    @FXML private Button btnAjukanBlacklist;

    private static String menuAktifSaatIni = "ketersediaan";
    private List<Button> semuaMenu;

    @FXML
    private void initialize() {
        semuaMenu = List.of(btnKetersediaan, btnKonfirmasi, btnWalkin, btnCheckin,
                btnVerifikasi, btnBarangTertinggal, btnAjukanBlacklist);
        setAktif(menuAktifSaatIni);
    }

    public void setAktif(String kunci) {
        if (kunci != null && !kunci.isBlank()) {
            menuAktifSaatIni = kunci;
        }
        if (semuaMenu == null) {
            return;
        }
        for (Button menu : semuaMenu) {
            menu.getStyleClass().remove("active");
            if (menuAktifSaatIni.equals(menu.getUserData())) {
                menu.getStyleClass().add("active");
            }
        }
    }

    @FXML
    private void bukaKetersediaan() {
        pindah("resepsionis/dashboard", "ketersediaan");
    }

    @FXML
    private void bukaKonfirmasi() {
        pindah("resepsionis/konfirmasi", "konfirmasi");
    }

    @FXML
    private void bukaWalkin() {
        pindah("resepsionis/walkin", "walkin");
    }

    @FXML
    private void bukaCheckin() {
        pindah("resepsionis/checkin", "checkin");
    }

    @FXML
    private void bukaVerifikasi() {
        pindah("resepsionis/verifikasi", "verifikasi");
    }

    @FXML
    private void bukaBarangTertinggal() {
        pindah("resepsionis/barang-tertinggal", "barang-tertinggal");
    }

    @FXML
    private void bukaAjukanBlacklist() {
        pindah("resepsionis/ajukan-blacklist", "ajukan-blacklist");
    }

    @FXML
    private void keluar() {
        Session.clear();
        menuAktifSaatIni = "ketersediaan";
        pindah("auth/login", "ketersediaan");
    }

    private void pindah(String path, String kunciMenu) {
        menuAktifSaatIni = kunciMenu;
        try {
            App.setRoot(path);
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membuka layar: " + path, e);
        }
    }
}