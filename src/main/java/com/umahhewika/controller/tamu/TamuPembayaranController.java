package com.umahhewika.controller.tamu;

import com.umahhewika.App;
import com.umahhewika.dao.member.JenisMemberDao;
import com.umahhewika.dao.member.KartuMemberDao;
import com.umahhewika.dao.member.PenggunaanVoucherDao;
import com.umahhewika.dao.pengguna.TamuDao;
import com.umahhewika.model.kamar.Kamar;
import com.umahhewika.model.kamar.TipeKamar;
import com.umahhewika.model.member.JenisMember;
import com.umahhewika.model.member.KartuMember;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.model.pengguna.Tamu;
import com.umahhewika.model.reservasi.DetailReservasi;
import com.umahhewika.model.reservasi.Pembayaran;
import com.umahhewika.model.reservasi.Reservasi;
import com.umahhewika.model.reservasi.enums.MetodePembayaran;
import com.umahhewika.model.reservasi.enums.StatusPembayaran;
import com.umahhewika.model.reservasi.enums.StatusReservasi;
import com.umahhewika.service.KamarService;
import com.umahhewika.service.MemberService;
import com.umahhewika.service.PembayaranService;
import com.umahhewika.service.ReservasiService;
import com.umahhewika.util.Session;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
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

    private static Long selectedReservasiId;

    public static void setSelectedReservasiId(Long idReservasi) {
        selectedReservasiId = idReservasi;
    }

    @FXML private VBox sidebar;
    @FXML private SidebarTamuController sidebarController;
    @FXML private Button btnToggleSidebar;
    @FXML private Button btnNotifikasi;
    @FXML private ImageView imgAvatarTopbar;
    @FXML private Label lblNamaTopbar;
    @FXML private Label lblMemberTopbar;

    @FXML private HBox boxTimerSisaWaktu;
    @FXML private Label lblSisaWaktu;
    @FXML private HBox boxPilihReservasi;
    @FXML private ComboBox<Reservasi> cmbPilihReservasi;
    @FXML private Label lblStatusPilihan;
    @FXML private VBox boxKosongPembayaran;
    @FXML private HBox boxKontenPembayaran;

    @FXML private ToggleGroup groupMetodePembayaran;
    @FXML private HBox cardMetodeBCA;
    @FXML private RadioButton rbBCA;
    @FXML private HBox cardMetodeMandiri;
    @FXML private RadioButton rbMandiri;

    @FXML private VBox boxDropzone;
    @FXML private VBox boxBannerStatus;
    @FXML private Label lblJudulBannerStatus;
    @FXML private Label lblIsiBannerStatus;
    @FXML private HBox boxFileTerpilih;
    @FXML private Label lblNamaFileBukti;
    @FXML private Label lblInfoFileBukti;
    @FXML private Button btnHapusBukti;
    @FXML private Label lblPesanStatus;
    @FXML private VBox vboxRiwayatPembayaran;
    @FXML private VBox vboxListRiwayat;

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
    private final KartuMemberDao kartuMemberDao = new KartuMemberDao();
    private final PenggunaanVoucherDao penggunaanVoucherDao = new PenggunaanVoucherDao();

    private Tamu tamuLogin;
    private Reservasi reservasiAktif;
    private File fileBuktiTerpilih;
    private Timeline timerCountdown;
    private long sisaDetik = 24 * 3600;
    private boolean sedangInisialisasiCombo = false;

    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));
    private final DateTimeFormatter formatTanggalHari = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.of("id", "ID"));
    private final DateTimeFormatter formatTanggalJam = DateTimeFormatter.ofPattern("d MMM yyyy HH:mm", Locale.of("id", "ID"));

    @FXML
    public void initialize() {
        if (sidebarController != null) {
            sidebarController.setAktif("pembayaran");
        }
        rupiahFormat.setMaximumFractionDigits(0);
        konfigurasiComboReservasi();
        muatDataPenggunaSession();
        perbaruiGayaMetodePembayaran();
        muatDaftarReservasiPembayaran();

        if (lblNamaTopbar != null) {
            lblNamaTopbar.sceneProperty().addListener((obs, oldScene, newScene) -> {
                if (newScene == null && timerCountdown != null) {
                    timerCountdown.stop();
                }
            });
        }
    }

    private void konfigurasiComboReservasi() {
        if (cmbPilihReservasi == null) {
            return;
        }
        cmbPilihReservasi.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Reservasi item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String tgl = item.getTanggalCheckin() != null ? item.getTanggalCheckin().format(formatTanggalHari) : "-";
                    String nominal = item.getTotalHarga() != null ? rupiahFormat.format(item.getTotalHarga()) : "Rp 0";
                    setText(item.getKodeReservasi() + " · " + tgl + " (" + nominal + ")");
                }
            }
        });
        cmbPilihReservasi.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Reservasi item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("Pilih reservasi");
                } else {
                    String nominal = item.getTotalHarga() != null ? rupiahFormat.format(item.getTotalHarga()) : "Rp 0";
                    setText(item.getKodeReservasi() + " · " + nominal);
                }
            }
        });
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

        if (imgAvatarTopbar != null) {
            Circle clip = new Circle(18, 18, 18);
            imgAvatarTopbar.setClip(clip);
            muatAvatarPengguna(user.getFotoProfil());
        }
    }

    private void muatAvatarPengguna(String fotoProfil) {
        if (fotoProfil != null && !fotoProfil.isBlank()) {
            try {
                Path p = Paths.get(fotoProfil);
                if (Files.exists(p)) {
                    imgAvatarTopbar.setImage(new Image(p.toUri().toString()));
                    return;
                }
                var url = getClass().getResource(fotoProfil.startsWith("/") ? fotoProfil : "/com/umahhewika/" + fotoProfil);
                if (url != null) {
                    imgAvatarTopbar.setImage(new Image(url.toExternalForm()));
                    return;
                }
            } catch (Exception ignored) {
            }
        }
        try (InputStream is = getClass().getResourceAsStream("/com/umahhewika/images/foto_profil/man.png")) {
            if (is != null) {
                imgAvatarTopbar.setImage(new Image(is));
            }
        } catch (Exception ignored) {
        }
    }

    @FXML
    public void handleBukaProfil(MouseEvent event) {
        if (timerCountdown != null) {
            timerCountdown.stop();
        }
        try {
            App.setRoot("tamu/profil");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void keCariKamar(ActionEvent event) {
        if (timerCountdown != null) {
            timerCountdown.stop();
        }
        try {
            App.setRoot("tamu/dashboard");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void muatDaftarReservasiPembayaran() {
        Long targetId = selectedReservasiId;
        selectedReservasiId = null;

        if (tamuLogin == null) {
            tampilkanKosongPembayaran(true);
            return;
        }

        try {
            List<Reservasi> semua = reservasiService.getReservasiTamu(tamuLogin.getIdTamu());
            List<Reservasi> kandidat = semua.stream()
                    .filter(r -> (r.getStatus() != StatusReservasi.CHECK_OUT
                            && r.getStatus() != StatusReservasi.DIBATALKAN
                            && r.getStatus() != StatusReservasi.DITOLAK)
                            || (targetId != null && r.getIdReservasi() == targetId))
                    .toList();

            if (kandidat.isEmpty()) {
                tampilkanKosongPembayaran(true);
                return;
            }

            tampilkanKosongPembayaran(false);
            sedangInisialisasiCombo = true;
            cmbPilihReservasi.setItems(FXCollections.observableArrayList(kandidat));

            Reservasi dipilih = null;
            if (targetId != null) {
                dipilih = kandidat.stream()
                        .filter(r -> r.getIdReservasi() == targetId)
                        .findFirst()
                        .orElse(null);
            }
            if (dipilih == null) {
                dipilih = kandidat.stream()
                        .filter(r -> r.getStatus() == StatusReservasi.MENUNGGU_PEMBAYARAN)
                        .findFirst()
                        .orElse(kandidat.stream()
                                .filter(r -> r.getStatus() == StatusReservasi.MENUNGGU_VERIFIKASI)
                                .findFirst()
                                .orElse(kandidat.get(0)));
            }

            cmbPilihReservasi.setValue(dipilih);
            sedangInisialisasiCombo = false;
            pilihReservasiAktif(dipilih);
        } catch (Exception e) {
            sedangInisialisasiCombo = false;
            tampilkanPesanError("Gagal memuat daftar reservasi: " + e.getMessage());
        }
    }

    private void tampilkanKosongPembayaran(boolean kosong) {
        if (boxKosongPembayaran != null) {
            boxKosongPembayaran.setVisible(kosong);
            boxKosongPembayaran.setManaged(kosong);
        }
        if (boxKontenPembayaran != null) {
            boxKontenPembayaran.setVisible(!kosong);
            boxKontenPembayaran.setManaged(!kosong);
        }
        if (boxPilihReservasi != null) {
            boxPilihReservasi.setVisible(!kosong);
            boxPilihReservasi.setManaged(!kosong);
        }
        if (boxTimerSisaWaktu != null) {
            boxTimerSisaWaktu.setVisible(!kosong);
            boxTimerSisaWaktu.setManaged(!kosong);
        }
        if (kosong && timerCountdown != null) {
            timerCountdown.stop();
        }
    }

    @FXML
    public void gantiReservasiDipilih(ActionEvent event) {
        if (sedangInisialisasiCombo || cmbPilihReservasi == null) {
            return;
        }
        Reservasi dipilih = cmbPilihReservasi.getValue();
        if (dipilih != null) {
            hapusBukti(null);
            pilihReservasiAktif(dipilih);
        }
    }

    private void pilihReservasiAktif(Reservasi reservasi) {
        this.reservasiAktif = reservasi;
        if (timerCountdown != null) {
            timerCountdown.stop();
        }
        if (reservasi == null) {
            return;
        }
        tampilkanRingkasanReservasi(reservasi);
        perbaruiStatusDanRiwayatPembayaran(reservasi);
        hitungSisaWaktu(reservasi);
        if (reservasi.getStatus() == StatusReservasi.MENUNGGU_PEMBAYARAN) {
            if (boxTimerSisaWaktu != null) {
                boxTimerSisaWaktu.setVisible(true);
                boxTimerSisaWaktu.setManaged(true);
            }
            mulaiTimerSisaWaktu();
        } else if (boxTimerSisaWaktu != null) {
            boxTimerSisaWaktu.setVisible(false);
            boxTimerSisaWaktu.setManaged(false);
        }
    }

    private void perbaruiStatusDanRiwayatPembayaran(Reservasi reservasi) {
        List<Pembayaran> riwayat = List.of();
        boolean lunas = false;
        try {
            riwayat = pembayaranService.getRiwayatPembayaranReservasi(reservasi.getIdReservasi());
            lunas = pembayaranService.isLunas(reservasi.getIdReservasi());
        } catch (Exception ignored) {
        }

        boolean adaMenunggu = riwayat.stream()
                .anyMatch(p -> p.getStatusVerifikasi() == StatusPembayaran.MENUNGGU);
        Pembayaran terakhirDitolak = riwayat.stream()
                .filter(p -> p.getStatusVerifikasi() == StatusPembayaran.DITOLAK)
                .findFirst()
                .orElse(null);

        // Badge pilihan di bar atas
        if (lblStatusPilihan != null) {
            String teksBadge = switch (reservasi.getStatus()) {
                case MENUNGGU_PEMBAYARAN -> terakhirDitolak != null ? "Bukti Ditolak · Perlu Unggah Ulang" : "Menunggu Pembayaran";
                case MENUNGGU_VERIFIKASI -> "Menunggu Verifikasi Resepsionis";
                case DIKONFIRMASI -> "Dikonfirmasi (Lunas)";
                case CHECK_IN -> "Sudah Check-in";
                case CHECK_OUT -> "Selesai (Check-out)";
                case DIBATALKAN -> "Dibatalkan";
                case DITOLAK -> "Ditolak";
            };
            String styleBadge = switch (reservasi.getStatus()) {
                case DIKONFIRMASI, CHECK_IN, CHECK_OUT -> "-fx-background-color: #E8F2E8; -fx-background-radius: 12; -fx-padding: 4 12; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: #2E5E2E;";
                case MENUNGGU_VERIFIKASI -> "-fx-background-color: #F7EFE0; -fx-background-radius: 12; -fx-padding: 4 12; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: #8C6D32;";
                default -> "-fx-background-color: #FDECEA; -fx-background-radius: 12; -fx-padding: 4 12; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: #B71C1C;";
            };
            lblStatusPilihan.setText(teksBadge);
            lblStatusPilihan.setStyle(styleBadge);
        }

        if (lblBadgeKetersediaan != null) {
            if (lunas || reservasi.getStatus() == StatusReservasi.DIKONFIRMASI) {
                lblBadgeKetersediaan.setText("Lunas");
            } else if (adaMenunggu) {
                lblBadgeKetersediaan.setText("Diverifikasi");
            } else {
                lblBadgeKetersediaan.setText(terakhirDitolak != null ? "Ditolak" : "Menunggu");
            }
        }

        // Banner status & kunci upload bila sudah lunas / masih menunggu verifikasi
        boolean blokirUpload = lunas
                || adaMenunggu
                || reservasi.getStatus() == StatusReservasi.DIKONFIRMASI
                || reservasi.getStatus() == StatusReservasi.CHECK_IN
                || reservasi.getStatus() == StatusReservasi.CHECK_OUT
                || reservasi.getStatus() == StatusReservasi.DIBATALKAN
                || reservasi.getStatus() == StatusReservasi.DITOLAK;

        if (boxBannerStatus != null) {
            if (adaMenunggu) {
                boxBannerStatus.setVisible(true);
                boxBannerStatus.setManaged(true);
                boxBannerStatus.setStyle("-fx-background-color: #FFF8E7; -fx-border-color: #E8D5A7; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 12 14;");
                lblJudulBannerStatus.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #8C6D32;");
                lblJudulBannerStatus.setText("Bukti Pembayaran Sedang Diverifikasi");
                lblIsiBannerStatus.setText("Anda sudah mengunggah bukti pembayaran. Mohon tunggu konfirmasi dari resepsionis sebelum mengunggah ulang.");
            } else if (lunas || reservasi.getStatus() == StatusReservasi.DIKONFIRMASI) {
                boxBannerStatus.setVisible(true);
                boxBannerStatus.setManaged(true);
                boxBannerStatus.setStyle("-fx-background-color: #E8F2E8; -fx-border-color: #C3DEC3; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 12 14;");
                lblJudulBannerStatus.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #2E5E2E;");
                lblJudulBannerStatus.setText("Pembayaran Sudah Diterima");
                lblIsiBannerStatus.setText("Tagihan untuk reservasi " + reservasi.getKodeReservasi() + " telah lunas dan reservasi sudah dikonfirmasi.");
            } else if (terakhirDitolak != null && reservasi.getStatus() == StatusReservasi.MENUNGGU_PEMBAYARAN) {
                boxBannerStatus.setVisible(true);
                boxBannerStatus.setManaged(true);
                boxBannerStatus.setStyle("-fx-background-color: #FDECEA; -fx-border-color: #F5C2C0; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 12 14;");
                lblJudulBannerStatus.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #B71C1C;");
                lblJudulBannerStatus.setText("Bukti Pembayaran Sebelumnya Ditolak");
                String catatan = terakhirDitolak.getCatatan() != null && !terakhirDitolak.getCatatan().isBlank()
                        ? terakhirDitolak.getCatatan()
                        : "Bukti transfer tidak sesuai / tidak terbaca.";
                lblIsiBannerStatus.setText("Alasan resepsionis: " + catatan + " — Silakan unggah ulang bukti pembayaran yang valid.");
            } else {
                boxBannerStatus.setVisible(false);
                boxBannerStatus.setManaged(false);
            }
        }

        if (boxDropzone != null) {
            boxDropzone.setDisable(blokirUpload);
            boxDropzone.setOpacity(blokirUpload ? 0.55 : 1.0);
        }
        if (btnKirimPembayaran != null) {
            btnKirimPembayaran.setDisable(blokirUpload);
            btnKirimPembayaran.setText(terakhirDitolak != null && !blokirUpload ? "Unggah Ulang Bukti Pembayaran" : "Kirim Bukti Pembayaran");
        }

        // Render daftar riwayat pembayaran reservasi ini
        if (vboxRiwayatPembayaran != null && vboxListRiwayat != null) {
            vboxListRiwayat.getChildren().clear();
            if (riwayat.isEmpty()) {
                vboxRiwayatPembayaran.setVisible(false);
                vboxRiwayatPembayaran.setManaged(false);
            } else {
                vboxRiwayatPembayaran.setVisible(true);
                vboxRiwayatPembayaran.setManaged(true);
                for (Pembayaran p : riwayat) {
                    HBox baris = new HBox(10.0);
                    baris.setAlignment(Pos.CENTER_LEFT);
                    baris.setStyle("-fx-background-color: #FAF7F2; -fx-border-color: #E6DDD0; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10 12;");

                    VBox info = new VBox(2.0);
                    HBox.setHgrow(info, Priority.ALWAYS);
                    String waktu = p.getWaktuTransfer() != null ? p.getWaktuTransfer().format(formatTanggalJam) : "-";
                    String metodeText = (p.getMetode() != null ? p.getMetode().name() : "TRANSFER")
                            + (p.getBankPengirim() != null && !p.getBankPengirim().isBlank() ? " · " + p.getBankPengirim() : "");
                    Label lblTop = new Label(metodeText + " · " + rupiahFormat.format(p.getJumlah() != null ? p.getJumlah() : BigDecimal.ZERO));
                    lblTop.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #3D332B;");
                    String catatanText = (p.getCatatan() != null && !p.getCatatan().isBlank()) ? " · " + p.getCatatan() : "";
                    Label lblSub = new Label(waktu + catatanText);
                    lblSub.setStyle("-fx-font-size: 11px; -fx-text-fill: #7A7269;");
                    lblSub.setWrapText(true);
                    info.getChildren().addAll(lblTop, lblSub);

                    Label lblSt = new Label(p.getStatusVerifikasi() != null ? p.getStatusVerifikasi().getDbValue().toUpperCase() : "-");
                    String stStyle = switch (p.getStatusVerifikasi()) {
                        case DITERIMA -> "-fx-background-color: #E8F2E8; -fx-text-fill: #2E5E2E;";
                        case DITOLAK -> "-fx-background-color: #FDECEA; -fx-text-fill: #B71C1C;";
                        default -> "-fx-background-color: #F7EFE0; -fx-text-fill: #8C6D32;";
                    };
                    lblSt.setStyle(stStyle + " -fx-background-radius: 10; -fx-padding: 3 9; -fx-font-size: 10.5px; -fx-font-weight: bold;");

                    baris.getChildren().addAll(info, lblSt);
                    vboxListRiwayat.getChildren().add(baris);
                }
            }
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

        BigDecimal diskonDisplay = diskon.max(BigDecimal.ZERO);
        String labelDiskon = "Diskon & Promo";
        if (diskonDisplay.compareTo(BigDecimal.ZERO) > 0) {
            try {
                boolean pakaiVoucher = !penggunaanVoucherDao.findByIdReservasi(reservasi.getIdReservasi()).isEmpty();
                labelDiskon = pakaiVoucher ? "Diskon Voucher / Promo" : "Diskon Promo";
            } catch (Exception ignored) {
            }
        }

        lblLabelDiskon.setText(labelDiskon);
        lblDiskon.setText("- " + rupiahFormat.format(diskonDisplay));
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
            pembayaranService.validasiFormatBukti(fileBuktiTerpilih.getAbsolutePath());
        } catch (IllegalArgumentException e) {
            tampilkanPesanError(e.getMessage());
            return;
        }

        Path tujuan = null;
        try {
            Path folderTujuan = Paths.get("uploads", "bukti-pembayaran");
            Files.createDirectories(folderTujuan);
            String namaFileBaru = reservasiAktif.getKodeReservasi() + "_" + System.currentTimeMillis() + "_" + fileBuktiTerpilih.getName();
            tujuan = folderTujuan.resolve(namaFileBaru);
            Files.copy(fileBuktiTerpilih.toPath(), tujuan, StandardCopyOption.REPLACE_EXISTING);

            String namaPengirim = (tamuLogin != null && tamuLogin.getNamaLengkap() != null && !tamuLogin.getNamaLengkap().isBlank())
                    ? tamuLogin.getNamaLengkap()
                    : lblNamaTopbar.getText();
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
                    tujuan.toString().replace("\\", "/"),
                    LocalDateTime.now()
            );

            if (timerCountdown != null) {
                timerCountdown.stop();
            }
            App.setRoot("tamu/reservasi-saya");
        } catch (Exception e) {
            if (tujuan != null) {
                try {
                    Files.deleteIfExists(tujuan);
                } catch (Exception ignored) {
                }
            }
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