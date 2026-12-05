package com.umahhewika.controller.tamu;

import com.umahhewika.App;
import com.umahhewika.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

import java.io.IOException;
import java.util.List;


public class SidebarTamuController {

    @FXML private Button btnCariKamar;
    @FXML private Button btnReservasiSaya;
    @FXML private Button btnPembayaran;
    @FXML private Button btnRiwayat;
    @FXML private Button btnMembership;
    @FXML private Button btnProfil;

    // Semua tombol menu, dipakai untuk mengatur kelas "active"
    private List<Button> semuaMenu;

    @FXML
    private void initialize() {
        semuaMenu = List.of(btnCariKamar, btnReservasiSaya, btnPembayaran,
                btnRiwayat, btnMembership, btnProfil);
    }

 
    public void setAktif(String kunci) {
        for (Button menu : semuaMenu) {
            menu.getStyleClass().remove("active");
            if (kunci != null && kunci.equals(menu.getUserData())) {
                menu.getStyleClass().add("active");
            }
        }
    }

    // ===================== NAVIGASI MENU =====================

    @FXML
    private void bukaCariKamar() {
        pindah("tamu/dashboard");
    }

    @FXML
    private void bukaReservasiSaya() {
        pindah("tamu/reservasi-saya");
    }

    @FXML
    private void bukaPembayaran() {
        pindah("tamu/pembayaran");
    }

    @FXML
    private void bukaRiwayat() {
        pindah("tamu/riwayat");
    }

    @FXML
    private void bukaMembership() {
        pindah("tamu/membership");
    }

    @FXML
    private void bukaProfil() {
        pindah("tamu/profil");
    }

    // Keluar: hapus sesi, lalu kembali ke layar login
    @FXML
    private void keluar() {
        Session.clear();
        pindah("auth/login");
    }

    // Pindah layar lewat App.setRoot (path tanpa view/ dan tanpa .fxml)
    private void pindah(String path) {
        try {
            App.setRoot(path);
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membuka layar: " + path, e);
        }
    }
}