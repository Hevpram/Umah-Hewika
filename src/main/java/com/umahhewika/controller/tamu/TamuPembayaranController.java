package com.umahhewika.controller.tamu;

import com.umahhewika.App;
import com.umahhewika.dao.member.JenisMemberDao;
import com.umahhewika.dao.pengguna.TamuDao;
import com.umahhewika.model.kamar.Kamar;
import com.umahhewika.model.kamar.TipeKamar;
import com.umahhewika.model.member.JenisMember;
import com.umahhewika.model.member.KartuMember;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.model.pengguna.Tamu;
import com.umahhewika.model.reservasi.DetailReservasi;
import com.umahhewika.model.reservasi.Reservasi;
import com.umahhewika.model.reservasi.enums.MetodePembayaran;
import com.umahhewika.model.reservasi.enums.StatusReservasi;
import com.umahhewika.service.KamarService;
import com.umahhewika.service.MemberService;
import com.umahhewika.service.PembayaranService;
import com.umahhewika.service.ReservasiService;
import com.umahhewika.util.Session;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.util.Duration;

import java.io.File;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

public class TamuPembayaranController {

    @FXML private VBox sidebar;
    @FXML private Button btnToggleSidebar;
    @FXML private Button btnNotifikasi;
    @FXML private ImageView imgAvatarTopbar;
    @FXML private Label lblNamaTopbar;
    @FXML private Label lblMemberTopbar;

    @FXML private Label lblSisaWaktu;

    @FXML private ToggleGroup groupMetodePembayaran;
    @FXML private HBox cardMetodeBCA;
    @FXML private RadioButton rbBCA;
    @FXML private HBox cardMetodeMandiri;
    @FXML private RadioButton rbMandiri;

    @FXML private VBox boxDropzone;
    @FXML private HBox boxFileTerpilih;
    @FXML private Label lblNamaFileBukti;
    @FXML private Label lblInfoFileBukti;
    @FXML private Button btnHapusBukti;
    @FXML private Label lblPesanStatus;

    @FXML private ImageView imgFotoKamar;
    @FXML private Label lblNamaKamar;
    @FXML private Label lblInfoNomorKamar;
    @FXML private Label lblBadgeKetersediaan;
    @FXML private Label lblCheckin;
    @FXML private Label lblCheckout;
    @FXML private Label lblJumlahTamu;
    @FXML private Label lblRincianMalam;
    @FXML private Label lblSubtotal;
    @FXML private Label lblLabelDiskon;
    @FXML private Label lblDiskon;
    @FXML private Label lblTotalTagihan;
    @FXML private Button btnKirimPembayaran;

    private final ReservasiService reservasiService = new ReservasiService();
    private final KamarService kamarService = new KamarService();
    private final MemberService memberService = new MemberService();
    private final PembayaranService pembayaranService = new PembayaranService();
    private final TamuDao tamuDao = new TamuDao();
    private final JenisMemberDao jenisMemberDao = new JenisMemberDao();

    private Tamu tamuLogin;
    private Reservasi reservasiAktif;
    private File fileBuktiTerpilih;
    private Timeline timerCountdown;
    private long sisaDetik = 24 * 3600;

    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));
    private final DateTimeFormatter formatTanggalHari = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.of("id", "ID"));

    @FXML
    public void initialize() {
        rupiahFormat.setMaximumFractionDigits(0);
        muatDataPenggunaSession();
        perbaruiGayaMetodePembayaran();
        muatReservasiMenungguPembayaran();
        mulaiTimerSisaWaktu();
    }

    private void muatDataPenggunaSession() {
        Pengguna user = Session.getUser();
        if (user == null) {
            return;
        }

        lblNamaTopbar.setText(user.getNamaLengkap() != null ? user.getNamaLengkap() : user.getUsername());

        if (user instanceof Tamu t) {
            this.tamuLogin = t;
        } else {
            try {
                this.tamuLogin = tamuDao.findByIdUser(user.getIdUser());
            } catch (Exception ignored) {
            }
        }

        if (tamuLogin != null) {
            try {
                KartuMember kartu = memberService.getKartuByIdTamu(tamuLogin.getIdTamu());
                JenisMember jenis = jenisMemberDao.findById(kartu.getIdJenisMember());
                lblMemberTopbar.setText("Member " + jenis.getNamaJenis());
            } catch (Exception e) {
                lblMemberTopbar.setText("Tamu Reguler");
            }
        }
    }

    private void muatReservasiMenungguPembayaran() {
        if (tamuLogin == null) {
            return;
        }

        try {
            List<Reservasi> daftar = reservasiService.getReservasiTamu(tamuLogin.getIdTamu());
            reservasiAktif = daftar.stream()
                    .filter(r -> r.getStatus() == StatusReservasi.MENUNGGU_PEMBAYARAN)
                    .findFirst()
                    .orElse(daftar.isEmpty() ? null : daftar.get(0));

            if (reservasiAktif != null) {
                tampilkanRingkasanReservasi(reservasiAktif);
                hitungSisaWaktu(reservasiAktif);
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    private void tampilkanRingkasanReservasi(Reservasi reservasi) {
        String namaTipe = "Deluxe";
        String infoNomor = "Nomor kamar ditetapkan otomatis";
        BigDecimal hargaPerMalam = BigDecimal.ZERO;

        try {
            List<DetailReservasi> details = reservasiService.getDetailReservasi(reservasi.getIdReservasi());
            if (!details.isEmpty()) {
                DetailReservasi d = details.get(0);
                if (d.getHargaPerMalam() != null) {
                    hargaPerMalam = d.getHargaPerMalam();
                }
                if (d.getIdKamar() != null) {
                    Kamar kamar = kamarService.cariById(d.getIdKamar());
                    infoNomor = "Kamar " + kamar.getNomorKamar();
                    TipeKamar tipe = kamarService.getTipeKamarById(kamar.getIdTipeKamar());
                    namaTipe = tipe.getNamaTipe();
                    if (hargaPerMalam.compareTo(BigDecimal.ZERO) == 0 && tipe.getHargaDasar() != null) {
                        hargaPerMalam = tipe.getHargaDasar();
                    }
                }
            }
        } catch (Exception ignored) {
        }

        lblNamaKamar.setText("Kamar " + namaTipe);
        lblInfoNomorKamar.setText(infoNomor);
        muatGambarTipe(imgFotoKamar, namaTipe);

        long malam = (reservasi.getTanggalCheckin() != null && reservasi.getTanggalCheckout() != null)
                ? Math.max(1, ChronoUnit.DAYS.between(reservasi.getTanggalCheckin(), reservasi.getTanggalCheckout()))
                : 1;

        lblCheckin.setText(reservasi.getTanggalCheckin() != null ? reservasi.getTanggalCheckin().format(formatTanggalHari) : "-");
        lblCheckout.setText(reservasi.getTanggalCheckout() != null ? reservasi.getTanggalCheckout().format(formatTanggalHari) : "-");
        lblJumlahTamu.setText(reservasi.getJumlahTamu() + " Dewasa");

        BigDecimal total = reservasi.getTotalHarga() != null ? reservasi.getTotalHarga() : BigDecimal.ZERO;
        BigDecimal subtotal = reservasi.getSubtotal() != null && reservasi.getSubtotal().compareTo(BigDecimal.ZERO) > 0
                ? reservasi.getSubtotal()
                : (hargaPerMalam.compareTo(BigDecimal.ZERO) > 0 ? hargaPerMalam.multiply(BigDecimal.valueOf(malam)) : total);
        if (subtotal.compareTo(total) < 0) {
            subtotal = total;
        }
        BigDecimal diskon = reservasi.getTotalDiskon() != null && reservasi.getTotalDiskon().compareTo(BigDecimal.ZERO) > 0
                ? reservasi.getTotalDiskon()
                : subtotal.subtract(total);

        lblRincianMalam.setText(rupiahFormat.format(hargaPerMalam.compareTo(BigDecimal.ZERO) > 0 ? hargaPerMalam : total) + " × " + malam + " malam");
        lblSubtotal.setText(rupiahFormat.format(subtotal));

        int persenDiskon = 0;
        String namaMember = "Member";
        try {
            if (tamuLogin != null) {
                KartuMember kartu = memberService.getKartuByIdTamu(tamuLogin.getIdTamu());
                JenisMember jenis = jenisMemberDao.findById(kartu.getIdJenisMember());
                namaMember = "Member " + jenis.getNamaJenis();
                persenDiskon = jenis.getPersenDiskon();
            }
        } catch (Exception ignored) {
        }

        lblLabelDiskon.setText("Diskon " + namaMember + " (" + persenDiskon + "%)");
        lblDiskon.setText("- " + rupiahFormat.format(diskon.max(BigDecimal.ZERO)));
        lblTotalTagihan.setText(rupiahFormat.format(total));
    }

    private void hitungSisaWaktu(Reservasi reservasi) {
        if (reservasi.getCreatedAt() != null) {
            LocalDateTime batas = reservasi.getCreatedAt().plusHours(24);
            long diff = ChronoUnit.SECONDS.between(LocalDateTime.now(), batas);
            sisaDetik = Math.max(0, diff);
        }
    }

    private void mulaiTimerSisaWaktu() {
        perbaruiLabelTimer();
        timerCountdown = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if (sisaDetik > 0) {
                sisaDetik--;
                perbaruiLabelTimer();
            } else {
                timerCountdown.stop();
            }
        }));
        timerCountdown.setCycleCount(Timeline.INDEFINITE);
        timerCountdown.play();
    }

    private void perbaruiLabelTimer() {
        long jam = sisaDetik / 3600;
        long menit = (sisaDetik % 3600) / 60;
        long detik = sisaDetik % 60;
        lblSisaWaktu.setText(String.format("Sisa waktu %02d:%02d:%02d", jam, menit, detik));
    }

    @FXML
    public void klikCardBCA(MouseEvent event) {
        rbBCA.setSelected(true);
        perbaruiGayaMetodePembayaran();
    }

    @FXML
    public void klikCardMandiri(MouseEvent event) {
        rbMandiri.setSelected(true);
        perbaruiGayaMetodePembayaran();
    }

    @FXML
    public void pilihMetodePembayaran(ActionEvent event) {
        perbaruiGayaMetodePembayaran();
    }

    private void perbaruiGayaMetodePembayaran() {
        if (rbBCA.isSelected()) {
            cardMetodeBCA.setStyle("-fx-background-color: #FAF6F0; -fx-border-color: #5B3A28; -fx-border-width: 1.5; -fx-border-radius: 10; -fx-background-radius: 10; -fx-cursor: hand;");
            cardMetodeMandiri.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #EAE2D6; -fx-border-width: 1; -fx-border-radius: 10; -fx-background-radius: 10; -fx-cursor: hand;");
        } else {
            cardMetodeMandiri.setStyle("-fx-background-color: #FAF6F0; -fx-border-color: #5B3A28; -fx-border-width: 1.5; -fx-border-radius: 10; -fx-background-radius: 10; -fx-cursor: hand;");
            cardMetodeBCA.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #EAE2D6; -fx-border-width: 1; -fx-border-radius: 10; -fx-background-radius: 10; -fx-cursor: hand;");
        }
    }

    @FXML
    public void pilihBukti(MouseEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Pilih Bukti Pembayaran");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Gambar & PDF (*.jpg, *.jpeg, *.png, *.pdf)", "*.jpg", "*.jpeg", "*.png", "*.pdf")
        );

        File file = fileChooser.showOpenDialog(boxDropzone.getScene().getWindow());
        if (file == null) {
            return;
        }

        long maxBytes = 5L * 1024L * 1024L;
        if (file.length() > maxBytes) {
            tampilkanPesanError("Ukuran file melebihi batas maksimal 5 MB.");
            return;
        }

        sembunyikanPesanError();
        this.fileBuktiTerpilih = file;
        double ukuranMb = file.length() / (1024.0 * 1024.0);
        lblNamaFileBukti.setText(file.getName());
        lblInfoFileBukti.setText(String.format(Locale.of("id", "ID"), "%.1f MB · siap diunggah", ukuranMb));
        boxFileTerpilih.setVisible(true);
        boxFileTerpilih.setManaged(true);
    }

    @FXML
    public void hapusBukti(ActionEvent event) {
        this.fileBuktiTerpilih = null;
        boxFileTerpilih.setVisible(false);
        boxFileTerpilih.setManaged(false);
        sembunyikanPesanError();
    }

    @FXML
    public void kirimPembayaran(ActionEvent event) {
        if (reservasiAktif == null) {
            tampilkanPesanError("Tidak ada data reservasi aktif yang perlu dibayar.");
            return;
        }
        if (fileBuktiTerpilih == null) {
            tampilkanPesanError("Silakan unggah bukti pembayaran terlebih dahulu.");
            return;
        }

        try {
            Path folderTujuan = Paths.get("uploads", "bukti-pembayaran");
            Files.createDirectories(folderTujuan);
            String namaFileBaru = reservasiAktif.getKodeReservasi() + "_" + System.currentTimeMillis() + "_" + fileBuktiTerpilih.getName();
            Path tujuan = folderTujuan.resolve(namaFileBaru);
            Files.copy(fileBuktiTerpilih.toPath(), tujuan, StandardCopyOption.REPLACE_EXISTING);

            String namaPengirim = lblNamaTopbar.getText();
            String bankTujuan = rbBCA.isSelected() ? "BCA" : "Mandiri";
            String rekeningTujuan = rbBCA.isSelected() ? "123 456 7890" : "140 000 987 6543";
            String noReferensi = "TRF-" + System.currentTimeMillis();
            BigDecimal sisaTagihan = pembayaranService.hitungSisaTagihan(reservasiAktif.getIdReservasi());
            BigDecimal jumlahBayar = sisaTagihan.compareTo(BigDecimal.ZERO) > 0
                    ? sisaTagihan
                    : (reservasiAktif.getTotalHarga() != null ? reservasiAktif.getTotalHarga() : BigDecimal.ZERO);

            pembayaranService.ajukanPembayaranTransfer(
                    reservasiAktif.getIdReservasi(),
                    MetodePembayaran.TRANSFER,
                    jumlahBayar,
                    namaPengirim,
                    bankTujuan,
                    rekeningTujuan,
                    noReferensi,
                    tujuan.toString(),
                    LocalDateTime.now()
            );

            if (timerCountdown != null) {
                timerCountdown.stop();
            }
            App.setRoot("tamu/reservasi-saya");
        } catch (Exception e) {
            tampilkanPesanError("Gagal mengirim bukti pembayaran: " + e.getMessage());
        }
    }

    private void tampilkanPesanError(String pesan) {
        lblPesanStatus.setText(pesan);
        lblPesanStatus.setVisible(true);
        lblPesanStatus.setManaged(true);
    }

    private void sembunyikanPesanError() {
        lblPesanStatus.setVisible(false);
        lblPesanStatus.setManaged(false);
    }

    private void muatGambarTipe(ImageView imageView, String namaTipe) {
        String lower = namaTipe != null ? namaTipe.toLowerCase() : "deluxe";
        String path = "/com/umahhewika/images/kamar/deluxe.png";
        if (lower.contains("vvip")) {
            path = "/com/umahhewika/images/kamar/vvip.png";
        } else if (lower.contains("vip")) {
            path = "/com/umahhewika/images/kamar/vip.png";
        } else if (lower.contains("standard")) {
            path = "/com/umahhewika/images/kamar/standard.png";
        }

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