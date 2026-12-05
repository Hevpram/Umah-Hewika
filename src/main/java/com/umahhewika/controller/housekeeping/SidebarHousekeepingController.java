package com.umahhewika.controller.housekeeping;

import com.umahhewika.App;
import com.umahhewika.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

import java.io.IOException;
import java.util.List;


public class SidebarHousekeepingController {

    @FXML private Button btnStatusKamar;
    @FXML private Button btnKamarCheckout;
    @FXML private Button btnKonfirmasiKebersihan;
    @FXML private Button btnLaporanKerusakan;

    private List<Button> semuaMenu;

    @FXML
    private void initialize() {
        semuaMenu = List.of(btnStatusKamar, btnKamarCheckout,
                btnKonfirmasiKebersihan, btnLaporanKerusakan);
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
    private void bukaStatusKamar() {
        pindah("housekeeping/dashboard");
    }


    @FXML
    private void bukaKamarCheckout() {
        pindah("housekeeping/kamar-checkout");
    }

    @FXML
    private void bukaKonfirmasiKebersihan() {
        pindah("housekeeping/checklist");
    }

    @FXML
    private void bukaLaporanKerusakan() {
        pindah("housekeeping/laporan-kerusakan");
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