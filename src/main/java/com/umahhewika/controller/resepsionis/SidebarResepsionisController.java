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

    private List<Button> semuaMenu;

    @FXML
    private void initialize() {
        semuaMenu = List.of(btnKetersediaan, btnKonfirmasi, btnWalkin, btnCheckin,
                btnVerifikasi, btnBarangTertinggal, btnAjukanBlacklist);
    }


    public void setAktif(String kunci) {
        for (Button menu : semuaMenu) {
            menu.getStyleClass().remove("active");
            if (kunci != null && kunci.equals(menu.getUserData())) {
                menu.getStyleClass().add("active");
            }
        }
    }

    @FXML
    private void bukaKetersediaan() {
        pindah("resepsionis/dashboard");
    }

    @FXML
    private void bukaKonfirmasi() {
        pindah("resepsionis/konfirmasi");
    }

    @FXML
    private void bukaWalkin() {
        pindah("resepsionis/walkin");
    }

    @FXML
    private void bukaCheckin() {
        pindah("resepsionis/checkin");
    }

    @FXML
    private void bukaVerifikasi() {
        pindah("resepsionis/verifikasi");
    }

    @FXML
    private void bukaBarangTertinggal() {
        pindah("resepsionis/barang-tertinggal");
    }

    @FXML
    private void bukaAjukanBlacklist() {
        pindah("resepsionis/ajukan-blacklist");
    }

    @FXML
    private void keluar() {
        Session.clear();
        pindah("auth/login");
    }

    private void pindah(String path) {
        try {
            App.setRoot(path);
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membuka layar: " + path, e);
        }
    }
}