package com.umahhewika.controller.resepsionis;

import com.umahhewika.dao.kamar.TipeKamarDao;
import com.umahhewika.dao.pengguna.TamuDao;
import com.umahhewika.dao.reservasi.DetailReservasiDao;
import com.umahhewika.dao.reservasi.ReservasiDao;
import com.umahhewika.model.kamar.Kamar;
import com.umahhewika.model.kamar.TipeKamar;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.model.pengguna.Tamu;
import com.umahhewika.model.pengguna.enums.Role;
import com.umahhewika.model.reservasi.DetailReservasi;
import com.umahhewika.model.reservasi.Reservasi;
import com.umahhewika.model.reservasi.enums.JenisReservasi;
import com.umahhewika.model.reservasi.enums.MetodePembayaran;
import com.umahhewika.model.reservasi.enums.StatusReservasi;
import com.umahhewika.service.KamarService;
import com.umahhewika.service.PembayaranService;
import com.umahhewika.util.Session;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.util.StringConverter;

import java.io.InputStream;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class ResepsionisWalkInController {

    @FXML private VBox sidebar;
    @FXML private Button btnToggleSidebar;
    @FXML private Button btnNotifikasi;
    @FXML private ImageView imgAvatarTopbar;
    @FXML private Label lblNamaTopbar;
    @FXML private Label lblRoleTopbar;

    @FXML private VBox cardTipeStandard;
    @FXML private ImageView imgTipeStandard;
    @FXML private Label lblBadgeStandard;
    @FXML private Label lblInfoStandard;

    @FXML private VBox cardTipeDeluxe;
    @FXML private ImageView imgTipeDeluxe;
    @FXML private Label lblBadgeDeluxe;
    @FXML private Label lblInfoDeluxe;

    @FXML private VBox cardTipeVIP;
    @FXML private ImageView imgTipeVIP;
    @FXML private Label lblBadgeVIP;
    @FXML private Label lblInfoVIP;

    @FXML private VBox cardTipeVVIP;
    @FXML private ImageView imgTipeVVIP;
    @FXML private Label lblBadgeVVIP;
    @FXML private Label lblInfoVVIP;

    @FXML private DatePicker dpCheckin;
    @FXML private DatePicker dpCheckout;
    @FXML private ComboBox<String> cbJumlahTamu;

    @FXML private TextField tfNamaLengkap;
    @FXML private TextField tfNoHp;
    @FXML private TextField tfNoIdentitas;
    @FXML private TextField tfEmail;
    @FXML private Label lblPesanStatus;

    @FXML private ImageView imgFotoKamarRingkasan;
    @FXML private Label lblNamaKamarRingkasan;
    @FXML private Label lblKeteranganKamarRingkasan;
    @FXML private Label lblRincianMalam;
    @FXML private Label lblSubtotal;
    @FXML private Label lblTotalTagihan;
    @FXML private ComboBox<String> cbMetodeBayar;
    @FXML private Button btnBuatDanCheckin;

    private final KamarService kamarService = new KamarService();
    private final TipeKamarDao tipeKamarDao = new TipeKamarDao();
    private final PembayaranService pembayaranService = new PembayaranService();
    private final ReservasiDao reservasiDao = new ReservasiDao();
    private final DetailReservasiDao detailReservasiDao = new DetailReservasiDao();
    private final TamuDao tamuDao = new TamuDao();

    private String tipeTerpilih = "Deluxe";
    private TipeKamar tipeKamarAktif;
    private Kamar kamarOtomatisAktif;
    private BigDecimal totalTagihanAktif = BigDecimal.valueOf(1300000);

    private final Locale localeId = Locale.of("id", "ID");
    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(localeId);
    private final DateTimeFormatter formatTanggalPendek = DateTimeFormatter.ofPattern("d MMM yyyy", localeId);
    private final DateTimeFormatter formatHariTanggal = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", localeId);

    @FXML
    public void initialize() {
        rupiahFormat.setMaximumFractionDigits(0);
        muatDataResepsionisSession();
        aturClipDanUkuranGambar();
        muatSemuaGambarTipe();
        aturFormatDanKlikDatePicker();

        dpCheckin.setValue(LocalDate.now());
        dpCheckout.setValue(LocalDate.now().plusDays(2));

        cbJumlahTamu.setItems(FXCollections.observableArrayList("1 Dewasa", "2 Dewasa", "3 Dewasa", "4 Dewasa"));
        cbJumlahTamu.getSelectionModel().select("2 Dewasa");

        cbMetodeBayar.setItems(FXCollections.observableArrayList("Tunai", "Transfer", "QRIS"));
        cbMetodeBayar.getSelectionModel().select("Tunai");

        perbaruiGayaKartuTipe();
        muatKetersediaanSemuaTipe();
        perbaruiRingkasan();
    }

    private void aturClipDanUkuranGambar() {
        ImageView[] listImgKartu = {imgTipeStandard, imgTipeDeluxe, imgTipeVIP, imgTipeVVIP};
        for (ImageView iv : listImgKartu) {
            if (iv != null && iv.getParent() instanceof StackPane parent) {
                terapkanGambarCover(iv, parent, 16.0);
            }
        }

        if (imgFotoKamarRingkasan != null && imgFotoKamarRingkasan.getParent() instanceof StackPane parentRingkasan) {
            terapkanGambarCover(imgFotoKamarRingkasan, parentRingkasan, 20.0);
        }
    }

    private void terapkanGambarCover(ImageView iv, StackPane parent, double arc) {
        iv.setPreserveRatio(false);
        iv.fitWidthProperty().bind(parent.widthProperty());
        iv.fitHeightProperty().bind(parent.heightProperty());

        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(parent.widthProperty());
        clip.heightProperty().bind(parent.heightProperty());
        clip.setArcWidth(arc);
        clip.setArcHeight(arc);
        parent.setClip(clip);

        Runnable perbaruiCrop = () -> perbaruiViewportCover(iv, parent.getWidth(), parent.getHeight());
        parent.widthProperty().addListener((obs, lama, baru) -> perbaruiCrop.run());
        parent.heightProperty().addListener((obs, lama, baru) -> perbaruiCrop.run());
        iv.imageProperty().addListener((obs, lama, baru) -> perbaruiCrop.run());
    }

    private void perbaruiViewportCover(ImageView iv, double boxW, double boxH) {
        Image img = iv.getImage();
        if (img == null || boxW <= 0 || boxH <= 0 || img.getWidth() <= 0 || img.getHeight() <= 0) {
            return;
        }
        double imgW = img.getWidth();
        double imgH = img.getHeight();
        double imgRatio = imgW / imgH;
        double boxRatio = boxW / boxH;

        double cropW;
        double cropH;
        double cropX;
        double cropY;

        if (boxRatio > imgRatio) {
            cropW = imgW;
            cropH = imgW / boxRatio;
            cropX = 0;
            cropY = (imgH - cropH) / 2.0;
        } else {
            cropH = imgH;
            cropW = imgH * boxRatio;
            cropX = (imgW - cropW) / 2.0;
            cropY = 0;
        }
        iv.setViewport(new Rectangle2D(cropX, cropY, cropW, cropH));
    }

    private void aturFormatDanKlikDatePicker() {
        StringConverter<LocalDate> converter = new StringConverter<>() {
            @Override
            public String toString(LocalDate date) {
                if (date == null) {
                    return "";
                }
                if (date.equals(LocalDate.now())) {
                    return "Hari ini, " + date.format(formatTanggalPendek);
                }
                return date.format(formatHariTanggal);
            }

            @Override
            public LocalDate fromString(String string) {
                return null;
            }
        };

        dpCheckin.setConverter(converter);
        dpCheckout.setConverter(converter);
        dpCheckin.setEditable(false);
        dpCheckout.setEditable(false);

        dpCheckin.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
            dpCheckin.requestFocus();
            dpCheckin.show();
        });
        dpCheckout.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
            dpCheckout.requestFocus();
            dpCheckout.show();
        });
    }

    private void muatDataResepsionisSession() {
        Pengguna user = Session.getUser();
        if (user != null) {
            lblNamaTopbar.setText(user.getNamaLengkap() != null ? user.getNamaLengkap() : user.getUsername());
            lblRoleTopbar.setText("Resepsionis");
        }
    }

    private void muatSemuaGambarTipe() {
        muatGambar(imgTipeStandard, "/com/umahhewika/images/kamar/standard.png");
        muatGambar(imgTipeDeluxe, "/com/umahhewika/images/kamar/deluxe.png");
        muatGambar(imgTipeVIP, "/com/umahhewika/images/kamar/vip.png");
        muatGambar(imgTipeVVIP, "/com/umahhewika/images/kamar/vvip.png");
    }

    private void muatKetersediaanSemuaTipe() {
        LocalDate checkin = dpCheckin.getValue() != null ? dpCheckin.getValue() : LocalDate.now();
        LocalDate checkout = dpCheckout.getValue() != null && dpCheckout.getValue().isAfter(checkin)
                ? dpCheckout.getValue()
                : checkin.plusDays(1);

        try {
            List<TipeKamar> daftarTipe = tipeKamarDao.findActive();
            List<Kamar> tersedia = kamarService.cariKamarTersedia(checkin, checkout);

            for (TipeKamar t : daftarTipe) {
                long jumlah = tersedia.stream().filter(k -> k.getIdTipeKamar() == t.getIdTipeKamar()).count();
                String hargaRingkas = formatHargaRingkas(t.getHargaDasar());
                String teksInfo = jumlah + " kamar · " + hargaRingkas;
                String nama = t.getNamaTipe().toLowerCase();

                if (nama.contains("standard")) {
                    lblInfoStandard.setText(teksInfo);
                    lblBadgeStandard.setText(jumlah > 0 ? "Tersedia" : "Penuh");
                } else if (nama.contains("vvip")) {
                    lblInfoVVIP.setText(teksInfo);
                    lblBadgeVVIP.setText(jumlah > 0 ? "Tersedia" : "Penuh");
                } else if (nama.contains("vip")) {
                    lblInfoVIP.setText(teksInfo);
                    lblBadgeVIP.setText(jumlah > 0 ? "Tersedia" : "Penuh");
                } else if (nama.contains("deluxe")) {
                    lblInfoDeluxe.setText(teksInfo);
                    lblBadgeDeluxe.setText(jumlah > 0 ? "Tersedia" : "Penuh");
                }
            }
        } catch (Exception ignored) {
        }
    }

    private String formatHargaRingkas(BigDecimal harga) {
        if (harga == null) {
            return "Rp 0";
        }
        long val = harga.longValue();
        if (val >= 1_000_000) {
            double jt = val / 1_000_000.0;
            return String.format(localeId, "Rp %.2f jt", jt).replace(",00", "");
        }
        return "Rp " + (val / 1000) + "rb";
    }

    @FXML
    public void bukaKalenderCheckin(MouseEvent event) {
        dpCheckin.show();
    }

    @FXML
    public void bukaKalenderCheckout(MouseEvent event) {
        dpCheckout.show();
    }

    @FXML
    public void pilihTipeStandard(MouseEvent event) {
        tipeTerpilih = "Standard";
        perbaruiGayaKartuTipe();
        perbaruiRingkasan();
    }

    @FXML
    public void pilihTipeDeluxe(MouseEvent event) {
        tipeTerpilih = "Deluxe";
        perbaruiGayaKartuTipe();
        perbaruiRingkasan();
    }

    @FXML
    public void pilihTipeVIP(MouseEvent event) {
        tipeTerpilih = "VIP";
        perbaruiGayaKartuTipe();
        perbaruiRingkasan();
    }

    @FXML
    public void pilihTipeVVIP(MouseEvent event) {
        tipeTerpilih = "VVIP";
        perbaruiGayaKartuTipe();
        perbaruiRingkasan();
    }

    @FXML
    public void perbaruiTanggalDanHarga(ActionEvent event) {
        if (dpCheckin.getValue() != null && dpCheckout.getValue() != null
                && !dpCheckout.getValue().isAfter(dpCheckin.getValue())) {
            dpCheckout.setValue(dpCheckin.getValue().plusDays(1));
        }
        muatKetersediaanSemuaTipe();
        perbaruiRingkasan();
    }

    private void perbaruiGayaKartuTipe() {
        VBox[] cards = {cardTipeStandard, cardTipeDeluxe, cardTipeVIP, cardTipeVVIP};
        String[] names = {"Standard", "Deluxe", "VIP", "VVIP"};

        for (int i = 0; i < cards.length; i++) {
            if (names[i].equalsIgnoreCase(tipeTerpilih)) {
                cards[i].setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #5B3A28; -fx-border-width: 2; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 8 8 12 8; -fx-cursor: hand;");
            } else {
                cards[i].setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E6D7C3; -fx-border-width: 1; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 8 8 12 8; -fx-cursor: hand;");
            }
        }
    }

    private void perbaruiRingkasan() {
        LocalDate checkin = dpCheckin.getValue() != null ? dpCheckin.getValue() : LocalDate.now();
        LocalDate checkout = dpCheckout.getValue() != null && dpCheckout.getValue().isAfter(checkin)
                ? dpCheckout.getValue()
                : checkin.plusDays(1);
        long malam = Math.max(1, ChronoUnit.DAYS.between(checkin, checkout));

        BigDecimal hargaPerMalam = BigDecimal.valueOf(650000);
        if ("Standard".equalsIgnoreCase(tipeTerpilih)) {
            hargaPerMalam = BigDecimal.valueOf(375000);
        } else if ("VIP".equalsIgnoreCase(tipeTerpilih)) {
            hargaPerMalam = BigDecimal.valueOf(1050000);
        } else if ("VVIP".equalsIgnoreCase(tipeTerpilih)) {
            hargaPerMalam = BigDecimal.valueOf(2400000);
        }

        String nomorKamarTeks = "Otomatis";
        this.kamarOtomatisAktif = null;
        this.tipeKamarAktif = null;

        try {
            List<TipeKamar> semuaTipe = tipeKamarDao.findActive();
            for (TipeKamar t : semuaTipe) {
                if (t.getNamaTipe().equalsIgnoreCase(tipeTerpilih)) {
                    this.tipeKamarAktif = t;
                    if (t.getHargaDasar() != null) {
                        hargaPerMalam = t.getHargaDasar();
                    }
                    List<Kamar> tersedia = kamarService.cariKamarTersedia(checkin, checkout).stream()
                            .filter(k -> k.getIdTipeKamar() == t.getIdTipeKamar())
                            .sorted(Comparator.comparing(Kamar::getNomorKamar))
                            .collect(Collectors.toList());
                    if (!tersedia.isEmpty()) {
                        this.kamarOtomatisAktif = tersedia.get(0);
                        nomorKamarTeks = "Kamar " + kamarOtomatisAktif.getNomorKamar();
                    } else {
                        nomorKamarTeks = "Penuh";
                    }
                    break;
                }
            }
        } catch (Exception ignored) {
        }

        this.totalTagihanAktif = hargaPerMalam.multiply(BigDecimal.valueOf(malam));

        lblNamaKamarRingkasan.setText(tipeTerpilih + " · " + nomorKamarTeks);
        lblRincianMalam.setText(malam + " malam × " + rupiahFormat.format(hargaPerMalam));
        lblSubtotal.setText(rupiahFormat.format(totalTagihanAktif));
        lblTotalTagihan.setText(rupiahFormat.format(totalTagihanAktif));
        muatGambar(imgFotoKamarRingkasan, "/com/umahhewika/images/kamar/" + tipeTerpilih.toLowerCase() + ".png");
    }

    @FXML
    public void buatDanCheckin(ActionEvent event) {
        String nama = tfNamaLengkap.getText() != null ? tfNamaLengkap.getText().trim() : "";
        String noHp = tfNoHp.getText() != null ? tfNoHp.getText().trim() : "";
        String noIdentitas = tfNoIdentitas.getText() != null ? tfNoIdentitas.getText().trim() : "";
        String email = tfEmail.getText() != null ? tfEmail.getText().trim() : "";

        if (nama.isEmpty() || noHp.isEmpty() || noIdentitas.isEmpty()) {
            tampilkanError("Nama lengkap, No. HP, dan No. Identitas wajib diisi.");
            return;
        }
        if (kamarOtomatisAktif == null || tipeKamarAktif == null) {
            tampilkanError("Tidak ada kamar tersedia untuk tipe " + tipeTerpilih + " pada tanggal tersebut.");
            return;
        }

        sembunyikanError();

        try {
            LocalDate checkin = dpCheckin.getValue();
            LocalDate checkout = dpCheckout.getValue();
            int malam = (int) Math.max(1, ChronoUnit.DAYS.between(checkin, checkout));
            int jumlahTamu = Integer.parseInt(cbJumlahTamu.getValue().split(" ")[0]);

            String usernameUnik = "walkin_" + System.currentTimeMillis();
            Tamu tamuBaru = new Tamu();
            tamuBaru.setUsername(usernameUnik);
            tamuBaru.setPassword("walkin123");
            tamuBaru.setNamaLengkap(nama);
            tamuBaru.setEmail(email.isEmpty() ? usernameUnik + "@walkin.local" : email);
            tamuBaru.setNoHp(noHp);
            tamuBaru.setRole(Role.TAMU);
            tamuBaru.setActive(true);
            tamuBaru.setNik(noIdentitas);
            tamuBaru.setBlacklisted(false);
            long idTamu = tamuDao.insert(tamuBaru);

            String kode = "WLK-" + System.currentTimeMillis();
            Reservasi reservasi = new Reservasi(
                    idTamu,
                    kode,
                    checkin,
                    checkout,
                    jumlahTamu,
                    JenisReservasi.WALK_IN,
                    totalTagihanAktif,
                    BigDecimal.ZERO,
                    totalTagihanAktif,
                    StatusReservasi.CHECK_IN
            );
            reservasiDao.insert(reservasi);

            DetailReservasi detail = new DetailReservasi();
            detail.setIdReservasi(reservasi.getIdReservasi());
            detail.setIdKamar(kamarOtomatisAktif.getIdKamar());
            detail.setHargaPerMalam(tipeKamarAktif.getHargaDasar());
            detail.setJumlahMalam(malam);
            detail.setSubtotal(totalTagihanAktif);
            detailReservasiDao.insert(detail);

            MetodePembayaran metode = MetodePembayaran.fromDb(cbMetodeBayar.getValue());
            long idVerifikator = Session.getUser() != null ? Session.getUser().getIdUser() : 1L;
            pembayaranService.catatPelunasanPenuh(reservasi.getIdReservasi(), metode, idVerifikator, "Walk-in Check-in");
            reservasiDao.updateStatus(reservasi.getIdReservasi(), StatusReservasi.CHECK_IN);

            Alert info = new Alert(Alert.AlertType.INFORMATION,
                    "Walk-in berhasil dibuat (" + kode + ") untuk " + nama + " di Kamar " + kamarOtomatisAktif.getNomorKamar() + ".",
                    ButtonType.OK);
            info.setHeaderText(null);
            info.showAndWait();

            tfNamaLengkap.clear();
            tfNoHp.clear();
            tfNoIdentitas.clear();
            tfEmail.clear();
            muatKetersediaanSemuaTipe();
            perbaruiRingkasan();
        } catch (Exception e) {
            tampilkanError("Gagal memproses walk-in: " + e.getMessage());
        }
    }

    private void tampilkanError(String pesan) {
        lblPesanStatus.setText(pesan);
        lblPesanStatus.setVisible(true);
        lblPesanStatus.setManaged(true);
    }

    private void sembunyikanError() {
        lblPesanStatus.setVisible(false);
        lblPesanStatus.setManaged(false);
    }

    private void muatGambar(ImageView imageView, String path) {
        try (InputStream is = getClass().getResourceAsStream(path)) {
            if (is != null) {
                imageView.setImage(new Image(is));
            }
        } catch (Exception ignored) {
        }
    }

    @FXML
    public void toggleSidebar(ActionEvent event) {
        if (sidebar != null) {
            boolean tampil = !sidebar.isVisible();
            sidebar.setVisible(tampil);
            sidebar.setManaged(tampil);
        }
    }
}