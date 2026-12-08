package com.umahhewika.controller.tamu;

import com.umahhewika.dao.member.JenisMemberDao;
import com.umahhewika.dao.member.KartuMemberDao;
import com.umahhewika.dao.member.LanggananMemberDao;
import com.umahhewika.dao.member.PromoDao;
import com.umahhewika.dao.member.VoucherMemberDao;
import com.umahhewika.dao.reservasi.ReservasiDao;
import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.exception.ValidasiException;
import com.umahhewika.exception.VoucherHangusException;
import com.umahhewika.model.member.JenisMember;
import com.umahhewika.model.member.KartuMember;
import com.umahhewika.model.member.LanggananMember;
import com.umahhewika.model.member.Promo;
import com.umahhewika.model.member.VoucherMember;
import com.umahhewika.model.member.enums.StatusLangganan;
import com.umahhewika.model.member.enums.StatusVoucher;
import com.umahhewika.model.pengguna.Tamu;
import com.umahhewika.model.reservasi.Reservasi;
import com.umahhewika.model.reservasi.enums.StatusReservasi;
import com.umahhewika.service.MemberService;
import com.umahhewika.service.PembayaranService;
import com.umahhewika.util.Session;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Controller halaman Membership Tamu: kartu member, progres malam menginap,
 * pilihan jenis member, unggah bukti pembayaran langganan, perpanjang, dan daftar voucher.
 */
public class TamuMembershipController {

    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID"));
    private static final DateTimeFormatter FORMAT_KARTU_BULAN =
            DateTimeFormatter.ofPattern("MM / yyyy", Locale.forLanguageTag("id-ID"));
    private static final NumberFormat FORMAT_RUPIAH =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    @FXML private SidebarTamuController sidebarController;

    @FXML private TextField txtCariVoucher;
    @FXML private ImageView imgAvatarTopbar;
    @FXML private Label lblNamaTopbar;
    @FXML private Label lblMemberTopbar;

    @FXML private Label lblPesan;
    @FXML private VBox boxKartuMember;
    @FXML private Label lblTierBadgeKartu;
    @FXML private Label lblNomorKartu;
    @FXML private Label lblPemegangKartu;
    @FXML private Label lblMasaBerlakuKartu;

    @FXML private Label lblJudulProgres;
    @FXML private Label lblStatusLangganan;
    @FXML private Label lblJumlahMalam;
    @FXML private Label lblTargetMalam;
    @FXML private Label lblPeriodeLangganan;
    @FXML private ProgressBar pbProgresTier;
    @FXML private Label lblInfoProgres;

    @FXML private Label lblSaldoPoin;
    @FXML private Label lblTanggalTerbit;
    @FXML private Label lblJumlahVoucherAktif;
    @FXML private Label lblRingkasanVoucher;

    @FXML private Label lblTierSaatIni;
    @FXML private HBox boxTingkatanMember;

    @FXML private ComboBox<JenisMember> cbJenisMember;
    @FXML private Label lblDetailPaket;
    @FXML private Button btnPilihBukti;
    @FXML private Label lblNamaBukti;
    @FXML private ImageView imgBuktiPreview;
    @FXML private Button btnDaftarLangganan;
    @FXML private Button btnPerpanjang;

    @FXML private Label lblJudulKeuntungan;
    @FXML private Label lblKeuntunganDiskon;
    @FXML private Label lblKeuntunganKuota;
    @FXML private Label lblKeuntunganBenefit;

    @FXML private TableView<VoucherRow> tblVoucher;
    @FXML private TableColumn<VoucherRow, String> colKodeVoucher;
    @FXML private TableColumn<VoucherRow, String> colPromoVoucher;
    @FXML private TableColumn<VoucherRow, String> colTanggalBerlaku;
    @FXML private TableColumn<VoucherRow, String> colTanggalKedaluwarsa;
    @FXML private TableColumn<VoucherRow, String> colStatusVoucher;

    private final JenisMemberDao jenisMemberDao = new JenisMemberDao();
    private final KartuMemberDao kartuMemberDao = new KartuMemberDao();
    private final LanggananMemberDao langgananMemberDao = new LanggananMemberDao();
    private final VoucherMemberDao voucherMemberDao = new VoucherMemberDao();
    private final PromoDao promoDao = new PromoDao();
    private final ReservasiDao reservasiDao = new ReservasiDao();
    private final MemberService memberService = new MemberService();
    private final PembayaranService pembayaranService = new PembayaranService();

    private final ObservableList<VoucherRow> semuaVoucher = FXCollections.observableArrayList();
    private final Map<Long, JenisMember> mapJenisMember = new HashMap<>();

    private Tamu tamuAktif;
    private KartuMember kartuAktif;
    private File fileBuktiDipilih;

    @FXML
    public void initialize() {
        if (sidebarController != null) {
            sidebarController.setAktif("membership");
        }

        imgAvatarTopbar.setClip(new Circle(18, 18, 18));
        siapkanComboJenisMember();
        siapkanTabelVoucher();
        muatPaketMemberAktif();

        if (Session.getUser() instanceof Tamu tamu) {
            this.tamuAktif = tamu;
            muatTopbarTamu();
            muatProgresMenginap();
            muatDataMembershipTamu();
        } else {
            tampilkanError("Sesi tamu tidak ditemukan. Silakan masuk sebagai tamu terlebih dahulu.");
            btnDaftarLangganan.setDisable(true);
            btnPerpanjang.setDisable(true);
            btnPilihBukti.setDisable(true);
        }
    }

    private void muatTopbarTamu() {
        lblNamaTopbar.setText(tamuAktif.getNamaLengkap() != null ? tamuAktif.getNamaLengkap() : "Tamu");
        lblPemegangKartu.setText(tamuAktif.getNamaLengkap() != null ? tamuAktif.getNamaLengkap() : "-");
        muatAvatar(imgAvatarTopbar, tamuAktif.getFotoProfil());
    }

    private void muatAvatar(ImageView target, String pathFoto) {
        Image image = null;
        if (pathFoto != null && !pathFoto.isBlank()) {
            File file = new File(pathFoto);
            if (file.exists() && file.isFile()) {
                image = new Image(file.toURI().toString());
            } else {
                String resPath = pathFoto.startsWith("/") ? pathFoto : "/com/umahhewika/" + pathFoto;
                URL url = getClass().getResource(resPath);
                if (url != null) {
                    image = new Image(url.toExternalForm());
                }
            }
        }
        if (image == null) {
            URL fallback = getClass().getResource("/com/umahhewika/images/foto_profil/woman.png");
            if (fallback != null) {
                image = new Image(fallback.toExternalForm());
            }
        }
        target.setImage(image);
    }

    private void siapkanComboJenisMember() {
        cbJenisMember.setConverter(new StringConverter<>() {
            @Override
            public String toString(JenisMember jenis) {
                if (jenis == null) {
                    return "";
                }
                return jenis.getNamaJenis() + " - " + formatRupiah(jenis.getBiaya()) + "/bulan";
            }

            @Override
            public JenisMember fromString(String string) {
                return null;
            }
        });
        cbJenisMember.valueProperty().addListener((obs, lama, baru) -> perbaruiDetailPaket(baru));
    }

    private void siapkanTabelVoucher() {
        colKodeVoucher.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().kodeVoucher()));
        colPromoVoucher.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().promoInfo()));
        colTanggalBerlaku.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().tanggalBerlaku()));
        colTanggalKedaluwarsa.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().tanggalKedaluwarsa()));
        colStatusVoucher.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().statusTeks()));

        colStatusVoucher.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                VoucherRow row = getTableView().getItems().get(getIndex());
                Label badge = new Label(item);
                badge.getStyleClass().addAll("badge", row.badgeClass());
                setGraphic(badge);
                setText(null);
            }
        });

        FilteredList<VoucherRow> filtered = new FilteredList<>(semuaVoucher, item -> true);
        txtCariVoucher.textProperty().addListener((obs, lama, baru) -> {
            String kata = baru == null ? "" : baru.trim().toLowerCase(Locale.ROOT);
            filtered.setPredicate(row -> kata.isEmpty()
                    || row.kodeVoucher().toLowerCase(Locale.ROOT).contains(kata)
                    || row.promoInfo().toLowerCase(Locale.ROOT).contains(kata)
                    || row.statusTeks().toLowerCase(Locale.ROOT).contains(kata));
        });

        tblVoucher.setItems(filtered);
    }

    private void muatPaketMemberAktif() {
        try {
            List<JenisMember> semuaJenis = jenisMemberDao.findAll();
            mapJenisMember.clear();
            for (JenisMember jm : semuaJenis) {
                mapJenisMember.put(jm.getIdJenisMember(), jm);
            }

            List<JenisMember> aktif = jenisMemberDao.findActive();
            cbJenisMember.setItems(FXCollections.observableArrayList(aktif));
            tampilkanKartuTingkatan(aktif);
            if (!aktif.isEmpty()) {
                cbJenisMember.getSelectionModel().selectFirst();
            }
        } catch (SQLException e) {
            tampilkanError("Gagal memuat daftar jenis member: " + e.getMessage());
        }
    }

    private void tampilkanKartuTingkatan(List<JenisMember> daftarPaket) {
        boxTingkatanMember.getChildren().clear();
        for (JenisMember paket : daftarPaket) {
            VBox kartu = new VBox(8.0);
            HBox.setHgrow(kartu, Priority.ALWAYS);
            kartu.setMinHeight(170.0);
            kartu.setStyle("-fx-background-color: " + gayaGradienTier(paket.getNamaJenis())
                    + "; -fx-background-radius: 16px; -fx-padding: 18 20 18 20; -fx-cursor: hand;"
                    + " -fx-effect: dropshadow(gaussian, rgba(92, 59, 41, 0.08), 14, 0, 0, 4);");

            HBox header = new HBox(8.0);
            header.setAlignment(Pos.CENTER_LEFT);
            URL logoUrl = getClass().getResource("/com/umahhewika/images/logo-putih.png");
            if (logoUrl != null) {
                ImageView logo = new ImageView(new Image(logoUrl.toExternalForm()));
                logo.setFitHeight(22.0);
                logo.setPreserveRatio(true);
                header.getChildren().add(logo);
            }
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label badgeTier = new Label(paket.getNamaJenis().toUpperCase(Locale.ROOT));
            badgeTier.setStyle("-fx-background-color: rgba(255,255,255,0.22); -fx-background-radius: 999px;"
                    + " -fx-padding: 4 10 4 10; -fx-text-fill: #F7F3E9; -fx-font-size: 11px; -fx-font-weight: bold;");
            header.getChildren().addAll(spacer, badgeTier);

            Region fill = new Region();
            VBox.setVgrow(fill, Priority.ALWAYS);

            Label benefit = new Label("Diskon " + paket.getPersenDiskon() + "% • " + paket.getKuotaVoucher() + " voucher/bln");
            benefit.setStyle("-fx-text-fill: rgba(247,243,233,0.92); -fx-font-size: 12px;");
            benefit.setWrapText(true);

            Label biaya = new Label(formatRupiah(paket.getBiaya()) + " / bulan");
            biaya.setStyle("-fx-text-fill: #F7F3E9; -fx-font-size: 14px; -fx-font-weight: bold;");

            kartu.getChildren().addAll(header, fill, benefit, biaya);
            kartu.setOnMouseClicked(e -> cbJenisMember.setValue(paket));
            boxTingkatanMember.getChildren().add(kartu);
        }
    }

    private void perbaruiDetailPaket(JenisMember paket) {
        if (paket == null) {
            lblDetailPaket.setText("Pilih salah satu paket untuk melihat biaya dan benefit.");
            return;
        }
        String benefit = paket.getBenefit() != null ? paket.getBenefit() : "-";
        lblDetailPaket.setText(
                "Biaya: " + formatRupiah(paket.getBiaya())
                        + " | Diskon: " + paket.getPersenDiskon() + "%"
                        + " | Kuota Voucher: " + paket.getKuotaVoucher()
                        + "\nBenefit: " + benefit
        );
    }

    private void muatProgresMenginap() {
        try {
            long totalMalam = 0;
            for (Reservasi r : reservasiDao.findByIdTamu(tamuAktif.getIdTamu())) {
                if (r.getStatus() == StatusReservasi.CHECK_OUT
                        && r.getTanggalCheckin() != null && r.getTanggalCheckout() != null) {
                    totalMalam += Math.max(1, ChronoUnit.DAYS.between(r.getTanggalCheckin(), r.getTanggalCheckout()));
                }
            }
            lblJumlahMalam.setText(String.valueOf(totalMalam));
            long target = totalMalam >= 25 ? 25 : (totalMalam >= 10 ? 25 : 10);
            lblTargetMalam.setText("/ " + target + " malam");
            pbProgresTier.setProgress(Math.min(1.0, (double) totalMalam / target));
            long sisa = Math.max(0, target - totalMalam);
            lblInfoProgres.setText(sisa == 0
                    ? "Target malam menginap tercapai! Nikmati benefit tier tertinggi."
                    : sisa + " malam menginap selesai lagi untuk mencapai milestone berikutnya.");
        } catch (SQLException e) {
            lblJumlahMalam.setText("0");
        }
    }

    private void muatDataMembershipTamu() {
        semuaVoucher.clear();
        try {
            kartuAktif = kartuMemberDao.findByIdTamu(tamuAktif.getIdTamu());
        } catch (DataTidakDitemukanException e) {
            kartuAktif = null;
            tampilkanStatusBelumMember();
            return;
        } catch (SQLException e) {
            tampilkanError("Gagal membaca kartu member tamu: " + e.getMessage());
            return;
        }

        try {
            memberService.hanguskanVoucherSisa(kartuAktif.getIdKartuMember());
        } catch (VoucherHangusException infoHangus) {
            tampilkanSukses(infoHangus.getMessage());
        } catch (DataTidakDitemukanException ignored) {
        }

        try {
            kartuAktif = kartuMemberDao.findById(kartuAktif.getIdKartuMember());
        } catch (SQLException | DataTidakDitemukanException e) {
            tampilkanError("Gagal menyegarkan data kartu member: " + e.getMessage());
            return;
        }

        JenisMember jenisKartu = mapJenisMember.get(kartuAktif.getIdJenisMember());
        String namaTier = jenisKartu != null ? jenisKartu.getNamaJenis() : "Member";

        boxKartuMember.setStyle("-fx-background-color: " + gayaGradienTier(namaTier)
                + "; -fx-background-radius: 16px; -fx-padding: 26 28 24 28;"
                + " -fx-effect: dropshadow(gaussian, rgba(92, 59, 41, 0.10), 18, 0, 0, 4);");
        lblTierBadgeKartu.setText(namaTier.toUpperCase(Locale.ROOT));
        lblNomorKartu.setText(kartuAktif.getNomorKartu());
        lblTanggalTerbit.setText("Terbit: " + formatTanggal(kartuAktif.getTanggalTerbit()));
        lblSaldoPoin.setText(String.valueOf(kartuAktif.getSaldoPoin()));

        lblMemberTopbar.setText("Member " + namaTier);
        lblTierSaatIni.setText("Tier kamu saat ini: " + namaTier);
        lblJudulProgres.setText("Membership " + namaTier);
        btnPerpanjang.setDisable(false);

        tampilkanKeuntungan(jenisKartu);

        if (jenisKartu != null) {
            for (JenisMember item : cbJenisMember.getItems()) {
                if (item.getIdJenisMember() == jenisKartu.getIdJenisMember()) {
                    cbJenisMember.setValue(item);
                    break;
                }
            }
        }

        muatStatusLangganan();
        muatDaftarVoucher();
    }

    private void tampilkanStatusBelumMember() {
        boxKartuMember.setStyle("-fx-background-color: linear-gradient(to bottom right, #7A5640, #472B1D);"
                + " -fx-background-radius: 16px; -fx-padding: 26 28 24 28;"
                + " -fx-effect: dropshadow(gaussian, rgba(92, 59, 41, 0.10), 18, 0, 0, 4);");
        lblTierBadgeKartu.setText("BELUM MEMBER");
        lblNomorKartu.setText("Belum ada kartu");
        lblMasaBerlakuKartu.setText("-");
        lblTanggalTerbit.setText("Terbit: -");
        lblSaldoPoin.setText("0");
        lblJumlahVoucherAktif.setText("0");
        lblRingkasanVoucher.setText("0 total voucher");
        lblMemberTopbar.setText("Tamu Reguler");
        lblTierSaatIni.setText("Tier kamu saat ini: Belum Member");
        lblPeriodeLangganan.setText("Belum memiliki langganan.");
        aturBadgeStatus(lblStatusLangganan, "Belum Terdaftar", "badge-check-out");
        tampilkanKeuntungan(null);
        btnPerpanjang.setDisable(true);
    }

    private void tampilkanKeuntungan(JenisMember jenis) {
        if (jenis == null) {
            lblJudulKeuntungan.setText("Keuntungan Member");
            lblKeuntunganDiskon.setText("Diskon hingga 15%");
            lblKeuntunganKuota.setText("Voucher Bulanan");
            lblKeuntunganBenefit.setText("Daftar paket Silver, Gold, atau Platinum untuk mendapatkan diskon menginap dan voucher promo.");
            return;
        }
        lblJudulKeuntungan.setText("Keuntungan " + jenis.getNamaJenis());
        lblKeuntunganDiskon.setText("Diskon " + jenis.getPersenDiskon() + "%");
        lblKeuntunganKuota.setText(jenis.getKuotaVoucher() + " Voucher / Periode");
        lblKeuntunganBenefit.setText(jenis.getBenefit() != null && !jenis.getBenefit().isBlank()
                ? jenis.getBenefit()
                : "Nikmati diskon otomatis dan voucher promo selama masa langganan aktif.");
    }

    private void muatStatusLangganan() {
        try {
            List<LanggananMember> riwayatLangganan = langgananMemberDao.findByIdKartuMember(kartuAktif.getIdKartuMember());
            if (riwayatLangganan.isEmpty()) {
                lblPeriodeLangganan.setText("Belum ada riwayat langganan.");
                lblMasaBerlakuKartu.setText("-");
                aturBadgeStatus(lblStatusLangganan, "Belum Aktif", "badge-check-out");
                return;
            }

            LanggananMember terbaru = riwayatLangganan.get(0);
            StatusLangganan status = terbaru.getStatus();
            if (status == StatusLangganan.AKTIF
                    && terbaru.getTanggalBerakhir() != null
                    && LocalDate.now().isAfter(terbaru.getTanggalBerakhir())) {
                status = StatusLangganan.KEDALUWARSA;
                terbaru.setStatus(StatusLangganan.KEDALUWARSA);
                langgananMemberDao.updateStatus(terbaru.getIdLangganan(), StatusLangganan.KEDALUWARSA);
            }

            lblPeriodeLangganan.setText(formatTanggal(terbaru.getTanggalMulai())
                    + " s.d. " + formatTanggal(terbaru.getTanggalBerakhir()));
            lblMasaBerlakuKartu.setText(terbaru.getTanggalBerakhir() != null
                    ? terbaru.getTanggalBerakhir().format(FORMAT_KARTU_BULAN) : "-");

            if (status == StatusLangganan.AKTIF) {
                aturBadgeStatus(lblStatusLangganan, "Aktif", "badge-tersedia");
            } else if (status == StatusLangganan.KEDALUWARSA) {
                aturBadgeStatus(lblStatusLangganan, "Kedaluwarsa", "badge-ditolak");
            } else {
                aturBadgeStatus(lblStatusLangganan, "Dibatalkan", "badge-dibatalkan");
            }
        } catch (SQLException | DataTidakDitemukanException e) {
            tampilkanError("Gagal memuat status langganan: " + e.getMessage());
        }
    }

    private void muatDaftarVoucher() {
        try {
            Map<Long, Promo> mapPromo = new HashMap<>();
            for (Promo promo : promoDao.findAll()) {
                mapPromo.put(promo.getIdPromo(), promo);
            }

            List<VoucherMember> vouchers = voucherMemberDao.findByIdKartuMember(kartuAktif.getIdKartuMember());
            int tersediaCount = 0;
            for (VoucherMember v : vouchers) {
                if (v.getStatus() == StatusVoucher.TERSEDIA
                        && v.getTanggalKedaluwarsa() != null
                        && LocalDate.now().isAfter(v.getTanggalKedaluwarsa())) {
                    v.setStatus(StatusVoucher.KEDALUWARSA);
                    try {
                        voucherMemberDao.updateStatus(v.getIdVoucherMember(), StatusVoucher.KEDALUWARSA);
                    } catch (DataTidakDitemukanException ignored) {
                    }
                }

                if (v.getStatus() == StatusVoucher.TERSEDIA) {
                    tersediaCount++;
                }

                Promo promo = mapPromo.get(v.getIdPromo());
                String promoInfo = promo != null
                        ? promo.getNamaPromo() + " (" + promo.getPersenDiskon() + "%)"
                        : "Promo #" + v.getIdPromo();

                semuaVoucher.add(new VoucherRow(
                        v.getKodeVoucher(),
                        promoInfo,
                        formatTanggal(v.getTanggalBerlaku()),
                        formatTanggal(v.getTanggalKedaluwarsa()),
                        v.getStatus()
                ));
            }
            lblJumlahVoucherAktif.setText(String.valueOf(tersediaCount));
            lblRingkasanVoucher.setText(vouchers.size() + " total voucher");
        } catch (SQLException e) {
            tampilkanError("Gagal memuat daftar voucher: " + e.getMessage());
        }
    }

    @FXML
    private void handlePilihBukti() {
        sembunyikanPesan();
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Pilih Bukti Pembayaran Langganan");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Gambar & PDF (*.png, *.jpg, *.jpeg, *.pdf)", "*.png", "*.jpg", "*.jpeg", "*.pdf")
        );

        File file = chooser.showOpenDialog(btnPilihBukti.getScene().getWindow());
        if (file == null) {
            return;
        }

        try {
            pembayaranService.validasiFormatBukti(file.getAbsolutePath());
        } catch (IllegalArgumentException e) {
            this.fileBuktiDipilih = null;
            lblNamaBukti.setText("Belum ada file dipilih");
            imgBuktiPreview.setImage(null);
            imgBuktiPreview.setVisible(false);
            imgBuktiPreview.setManaged(false);
            tampilkanError(e.getMessage());
            return;
        }

        this.fileBuktiDipilih = file;
        lblNamaBukti.setText(file.getName());

        String namaBawah = file.getName().toLowerCase(Locale.ROOT);
        if (namaBawah.endsWith(".png") || namaBawah.endsWith(".jpg") || namaBawah.endsWith(".jpeg")) {
            imgBuktiPreview.setImage(new Image(file.toURI().toString()));
            imgBuktiPreview.setVisible(true);
            imgBuktiPreview.setManaged(true);
        } else {
            imgBuktiPreview.setImage(null);
            imgBuktiPreview.setVisible(false);
            imgBuktiPreview.setManaged(false);
        }
    }

    @FXML
    private void handleDaftarLangganan() {
        sembunyikanPesan();
        String pathBukti = null;
        try {
            if (tamuAktif == null) {
                throw new ValidasiException("Sesi tamu tidak valid.");
            }
            JenisMember paketDipilih = cbJenisMember.getValue();
            if (paketDipilih == null) {
                throw new ValidasiException("Pilih paket membership terlebih dahulu.");
            }
            if (fileBuktiDipilih == null) {
                throw new ValidasiException("Unggah bukti pembayaran langganan terlebih dahulu.");
            }
            pembayaranService.validasiFormatBukti(fileBuktiDipilih.getAbsolutePath());

            pathBukti = salinBuktiPembayaran(fileBuktiDipilih);
            LanggananMember langgananBaru = memberService.daftarLangganan(
                    tamuAktif.getIdTamu(),
                    paketDipilih.getIdJenisMember()
            );

            resetFormBukti();
            muatDataMembershipTamu();
            tampilkanSukses("Membership " + paketDipilih.getNamaJenis() + " aktif s.d. "
                    + formatTanggal(langgananBaru.getTanggalBerakhir())
                    + ". Bukti tersimpan: " + pathBukti);
        } catch (ValidasiException | DataTidakDitemukanException | IllegalArgumentException | IOException e) {
            hapusFileJikaAda(pathBukti);
            tampilkanError(e.getMessage());
        } catch (RuntimeException e) {
            hapusFileJikaAda(pathBukti);
            tampilkanError(e.getMessage() != null ? e.getMessage() : "Gagal mengaktifkan membership.");
        }
    }

    @FXML
    private void handlePerpanjangLangganan() {
        sembunyikanPesan();
        String pathBukti = null;
        try {
            if (tamuAktif == null || kartuAktif == null) {
                throw new ValidasiException("Anda belum memiliki kartu member untuk diperpanjang.");
            }
            if (fileBuktiDipilih == null) {
                throw new ValidasiException("Unggah bukti pembayaran perpanjangan terlebih dahulu.");
            }
            pembayaranService.validasiFormatBukti(fileBuktiDipilih.getAbsolutePath());

            pathBukti = salinBuktiPembayaran(fileBuktiDipilih);
            LanggananMember hasil = memberService.perpanjangLangganan(kartuAktif.getIdKartuMember());

            resetFormBukti();
            muatDataMembershipTamu();
            tampilkanSukses("Langganan berhasil diperpanjang s.d. "
                    + formatTanggal(hasil.getTanggalBerakhir())
                    + ". Bukti tersimpan: " + pathBukti);
        } catch (ValidasiException | DataTidakDitemukanException | IllegalArgumentException | IOException e) {
            hapusFileJikaAda(pathBukti);
            tampilkanError(e.getMessage());
        } catch (RuntimeException e) {
            hapusFileJikaAda(pathBukti);
            tampilkanError(e.getMessage() != null ? e.getMessage() : "Gagal memperpanjang membership.");
        }
    }

    private void hapusFileJikaAda(String pathRelatif) {
        if (pathRelatif == null || pathRelatif.isBlank()) {
            return;
        }
        try {
            Files.deleteIfExists(Path.of(pathRelatif));
        } catch (IOException ignored) {
        }
    }

    private String salinBuktiPembayaran(File sumber) throws IOException {
        Path folderTujuan = Path.of("uploads", "membership");
        Files.createDirectories(folderTujuan);
        String namaBaru = "bukti-" + tamuAktif.getIdTamu() + "-" + System.currentTimeMillis() + "-" + sumber.getName();
        Path tujuan = folderTujuan.resolve(namaBaru);
        Files.copy(sumber.toPath(), tujuan, StandardCopyOption.REPLACE_EXISTING);
        return tujuan.toString().replace('\\', '/');
    }

    private void resetFormBukti() {
        fileBuktiDipilih = null;
        lblNamaBukti.setText("Belum ada file dipilih");
        imgBuktiPreview.setImage(null);
        imgBuktiPreview.setVisible(false);
        imgBuktiPreview.setManaged(false);
    }

    private String gayaGradienTier(String namaJenis) {
        if (namaJenis == null) {
            return "linear-gradient(to bottom right, #7A5640, #472B1D)";
        }
        String lower = namaJenis.toLowerCase(Locale.ROOT);
        if (lower.contains("gold")) {
            return "linear-gradient(to bottom right, #D8B45A, #8A6420)";
        }
        if (lower.contains("silver")) {
            return "linear-gradient(to bottom right, #C3C8CF, #6B737D)";
        }
        if (lower.contains("platinum") || lower.contains("diamond")) {
            return "linear-gradient(to bottom right, #7DB4EE, #1F4E8C)";
        }
        return "linear-gradient(to bottom right, #8B6F4E, #5B3A28)";
    }

    private void aturBadgeStatus(Label label, String teks, String styleClass) {
        label.setText(teks);
        label.getStyleClass().setAll("badge", styleClass);
    }

    private void tampilkanError(String pesan) {
        lblPesan.setText(pesan);
        lblPesan.getStyleClass().setAll("error-label");
        lblPesan.setStyle("-fx-background-color: #FCE8E6; -fx-padding: 10 14; -fx-background-radius: 8;");
        lblPesan.setVisible(true);
        lblPesan.setManaged(true);
    }

    private void tampilkanSukses(String pesan) {
        lblPesan.setText(pesan);
        lblPesan.getStyleClass().setAll("label");
        lblPesan.setStyle("-fx-background-color: #E6F4EA; -fx-text-fill: #1E7E34; -fx-padding: 10 14; -fx-background-radius: 8; -fx-font-weight: 600;");
        lblPesan.setVisible(true);
        lblPesan.setManaged(true);
    }

    private void sembunyikanPesan() {
        lblPesan.setVisible(false);
        lblPesan.setManaged(false);
    }

    private String formatTanggal(LocalDate tanggal) {
        return tanggal != null ? tanggal.format(FORMAT_TANGGAL) : "-";
    }

    private String formatRupiah(BigDecimal nominal) {
        if (nominal == null) {
            return "Rp0";
        }
        return FORMAT_RUPIAH.format(nominal).replace(",00", "");
    }

    public static class VoucherRow {
        private final String kodeVoucher;
        private final String promoInfo;
        private final String tanggalBerlaku;
        private final String tanggalKedaluwarsa;
        private final StatusVoucher status;

        public VoucherRow(String kodeVoucher, String promoInfo, String tanggalBerlaku,
                          String tanggalKedaluwarsa, StatusVoucher status) {
            this.kodeVoucher = kodeVoucher;
            this.promoInfo = promoInfo;
            this.tanggalBerlaku = tanggalBerlaku;
            this.tanggalKedaluwarsa = tanggalKedaluwarsa;
            this.status = status;
        }

        public String kodeVoucher() {
            return kodeVoucher;
        }

        public String promoInfo() {
            return promoInfo;
        }

        public String tanggalBerlaku() {
            return tanggalBerlaku;
        }

        public String tanggalKedaluwarsa() {
            return tanggalKedaluwarsa;
        }

        public String statusTeks() {
            if (status == null) {
                return "-";
            }
            return switch (status) {
                case TERSEDIA -> "Tersedia";
                case TERPAKAI -> "Terpakai";
                case KEDALUWARSA -> "Kedaluwarsa";
            };
        }

        public String badgeClass() {
            if (status == null) {
                return "badge-check-out";
            }
            return switch (status) {
                case TERSEDIA -> "badge-tersedia";
                case TERPAKAI -> "badge-check-out";
                case KEDALUWARSA -> "badge-ditolak";
            };
        }
    }
}
