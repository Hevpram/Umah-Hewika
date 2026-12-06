package com.umahhewika.controller.tamu;

import com.umahhewika.model.kamar.Kamar;
import com.umahhewika.model.kamar.TipeKamar;
import com.umahhewika.service.KamarService;
import com.umahhewika.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

public class BuatReservasiController {

    // Sidebar yang di-include
    @FXML private VBox sidebar;
    @FXML private SidebarTamuController sidebarController;

    // Topbar
    @FXML private Button btnToggleSidebar;
    @FXML private TextField txtCariTopbar;
    @FXML private Button btnNotifikasi;
    @FXML private ImageView imgAvatarTopbar;
    @FXML private Label lblNamaTopbar;
    @FXML private Label lblMemberTopbar;

    // Breadcrumb
    @FXML private Label lblBreadcrumbTipe;

    // Form Detail Menginap
    @FXML private ComboBox<TipeKamar> cmbTipeKamar;
    @FXML private ComboBox<Integer> cmbJumlahTamu;
    @FXML private DatePicker dpCheckin;
    @FXML private DatePicker dpCheckout;

    // Form Data Tamu
    @FXML private TextField txtNamaLengkap;
    @FXML private TextField txtNoHp;
    @FXML private TextField txtEmail;
    @FXML private TextArea txtPermintaanKhusus;
    @FXML private TextField txtKodePromo;
    @FXML private Button btnTerapkanPromo;
    @FXML private Label lblStatusPromo;

    // Ringkasan Reservasi
    @FXML private ImageView imgFotoKamar;
    @FXML private Label lblRingkasanNamaKamar;
    @FXML private HBox badgeStatusKamar;
    @FXML private Label lblStatusTersedia;
    @FXML private Label lblInfoNomorKamar;
    @FXML private Label lblRingkasanCheckin;
    @FXML private Label lblRingkasanCheckout;
    @FXML private Label lblRingkasanTamu;
    @FXML private Label lblRumusHarga;
    @FXML private Label lblSubtotal;
    @FXML private HBox rowDiskon;
    @FXML private Label lblKeteranganDiskon;
    @FXML private Label lblNilaiDiskon;
    @FXML private Label lblTotalHarga;
    @FXML private Button btnLanjutPembayaran;

    private final KamarService kamarService = new KamarService();
    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.of("id", "ID"));

    private BigDecimal persenDiskonPromo = BigDecimal.ZERO;

    @FXML
    public void initialize() {
        // Tandai menu sidebar aktif
        if (sidebarController != null) {
            sidebarController.setAktif("cari-kamar");
        }

        // Isi data user dari Session jika tersedia
        if (Session.getNamaUser() != null) {
            lblNamaTopbar.setText(Session.getNamaUser());
            txtNamaLengkap.setText(Session.getNamaUser());
        }
        if (Session.getEmailUser() != null) {
            txtEmail.setText(Session.getEmailUser());
        }

        setupComboTipeKamar();
        setupComboJumlahTamu();
        setupDefaultTanggal();
        hitungUlangRingkasan();
    }

    private void setupComboTipeKamar() {
        cmbTipeKamar.setConverter(new StringConverter<>() {
            @Override
            public String toString(TipeKamar tipe) {
                return tipe == null ? "" : tipe.getNamaTipe();
            }

            @Override
            public TipeKamar fromString(String string) {
                return null;
            }
        });

        try {
            List<TipeKamar> daftarTipe = kamarService.getSemuaTipeKamarAktif();
            cmbTipeKamar.getItems().setAll(daftarTipe);
            if (!daftarTipe.isEmpty()) {
                cmbTipeKamar.getSelectionModel().selectFirst();
            }
        } catch (Exception e) {
            System.err.println("Gagal memuat tipe kamar: " + e.getMessage());
        }
    }

    private void setupComboJumlahTamu() {
        cmbJumlahTamu.getItems().setAll(1, 2, 3, 4);
        cmbJumlahTamu.getSelectionModel().select(Integer.valueOf(2));
    }

    private void setupDefaultTanggal() {
        dpCheckin.setValue(LocalDate.now());
        dpCheckout.setValue(LocalDate.now().plusDays(1));
    }

    @FXML
    private void toggleSidebar() {
        if (sidebar != null) {
            boolean tampil = !sidebar.isVisible();
            sidebar.setVisible(tampil);
            sidebar.setManaged(tampil);
        }
    }

    @FXML
    private void hitungUlangRingkasan() {
        TipeKamar tipe = cmbTipeKamar.getValue();
        LocalDate checkIn = dpCheckin.getValue();
        LocalDate checkOut = dpCheckout.getValue();
        Integer tamu = cmbJumlahTamu.getValue();

        lblRingkasanCheckin.setText(checkIn != null ? checkIn.format(dateFormatter) : "-");
        lblRingkasanCheckout.setText(checkOut != null ? checkOut.format(dateFormatter) : "-");
        lblRingkasanTamu.setText((tamu != null ? tamu : 1) + " Dewasa");

        if (tipe == null) {
            return;
        }

        lblBreadcrumbTipe.setText(tipe.getNamaTipe());
        lblRingkasanNamaKamar.setText("Kamar " + tipe.getNamaTipe());

        long malam = 1;
        if (checkIn != null && checkOut != null && checkOut.isAfter(checkIn)) {
            malam = ChronoUnit.DAYS.between(checkIn, checkOut);
            try {
                Kamar kamarOtomatis = kamarService.pilihKamarOtomatis(tipe.getIdTipeKamar(), checkIn, checkOut);
                if (kamarOtomatis != null) {
                    lblStatusTersedia.setText("Tersedia");
                    lblInfoNomorKamar.setText("Nomor kamar: " + kamarOtomatis.getNomorKamar() + " (otomatis)");
                } else {
                    lblStatusTersedia.setText("Penuh");
                    lblInfoNomorKamar.setText("Tidak ada kamar kosong pada tanggal ini");
                }
            } catch (Exception ignored) {
            }
        }

        BigDecimal hargaPerMalam = tipe.getHargaDasar() != null ? tipe.getHargaDasar() : BigDecimal.ZERO;
        BigDecimal subtotal = hargaPerMalam.multiply(BigDecimal.valueOf(malam));
        BigDecimal diskon = subtotal.multiply(persenDiskonPromo);
        BigDecimal total = subtotal.subtract(diskon);

        lblRumusHarga.setText(formatRupiah(hargaPerMalam) + " × " + malam + " malam");
        lblSubtotal.setText(formatRupiah(subtotal));

        if (diskon.compareTo(BigDecimal.ZERO) > 0) {
            rowDiskon.setVisible(true);
            rowDiskon.setManaged(true);
            lblNilaiDiskon.setText("- " + formatRupiah(diskon));
        } else {
            rowDiskon.setVisible(false);
            rowDiskon.setManaged(false);
        }

        lblTotalHarga.setText(formatRupiah(total));
    }

    @FXML
    private void terapkanPromo() {
        String kode = txtKodePromo.getText() == null ? "" : txtKodePromo.getText().trim().toUpperCase();
        lblStatusPromo.setVisible(true);
        lblStatusPromo.setManaged(true);

        if (kode.equals("HEWIKA10")) {
            persenDiskonPromo = new BigDecimal("0.10");
            lblStatusPromo.setStyle("-fx-font-size: 12px; -fx-text-fill: #2E7D32;");
            lblStatusPromo.setText("Kode promo HEWIKA10 diterapkan (Diskon 10%)");
            lblKeteranganDiskon.setText("Promo HEWIKA10 (10%)");
        } else if (kode.isEmpty()) {
            persenDiskonPromo = BigDecimal.ZERO;
            lblStatusPromo.setStyle("-fx-font-size: 12px; -fx-text-fill: #C62828;");
            lblStatusPromo.setText("Masukkan kode promo terlebih dahulu.");
        } else {
            persenDiskonPromo = BigDecimal.ZERO;
            lblStatusPromo.setStyle("-fx-font-size: 12px; -fx-text-fill: #C62828;");
            lblStatusPromo.setText("Kode promo tidak valid atau sudah kedaluwarsa.");
        }
        hitungUlangRingkasan();
    }

    @FXML
    private void lanjutKePembayaran() {
        System.out.println("Tombol Lanjut ke Pembayaran diklik!");
    }

    private String formatRupiah(BigDecimal nominal) {
        return rupiahFormat.format(nominal).replace(",00", "");
    }
}