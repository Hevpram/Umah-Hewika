package com.umahhewika.controller.owner;

import com.umahhewika.App;
import com.umahhewika.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

import java.io.IOException;
import java.util.List;


public class SidebarOwnerController {

    @FXML private Button btnDashboard;
    @FXML private Button btnLaporanKeuangan;
    @FXML private Button btnPromo;
    @FXML private Button btnKartuMember;
    @FXML private Button btnTipeKamar;
    @FXML private Button btnAkunPegawai;
    @FXML private Button btnBlacklist;

    private List<Button> semuaMenu;

    @FXML
    private void initialize() {
        semuaMenu = List.of(btnDashboard, btnLaporanKeuangan, btnPromo, btnKartuMember,
                btnTipeKamar, btnAkunPegawai, btnBlacklist);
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
    private void bukaDashboard() {
        pindah("owner/dashboard");
    }

    @FXML
    private void bukaLaporanKeuangan() {
        pindah("owner/laporan-keuangan");
    }

    @FXML
    private void bukaPromo() {
        pindah("owner/promo");
    }

    @FXML
    private void bukaKartuMember() {
        pindah("owner/kartu-member");
    }

    @FXML
    private void bukaTipeKamar() {
        pindah("owner/tipe-kamar");
    }

    @FXML
    private void bukaAkunPegawai() {
        pindah("owner/akun-pegawai");
    }

    @FXML
    private void bukaBlacklist() {
        pindah("owner/blacklist");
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