package com.umahhewika.controller.tamu;

import com.umahhewika.App;
import com.umahhewika.dao.member.JenisMemberDao;
import com.umahhewika.dao.pengguna.TamuDao;
import com.umahhewika.dao.reservasi.ReservasiDao;
import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.exception.PromoTidakBerlakuException;
import com.umahhewika.exception.VoucherTelahDigunakanException;
import com.umahhewika.model.kamar.Kamar;
import com.umahhewika.model.kamar.TipeKamar;
import com.umahhewika.model.member.JenisMember;
import com.umahhewika.model.member.KartuMember;
import com.umahhewika.model.member.Promo;
import com.umahhewika.model.member.VoucherMember;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.model.pengguna.Tamu;
import com.umahhewika.model.reservasi.Reservasi;
import com.umahhewika.model.reservasi.enums.JenisReservasi;
import com.umahhewika.model.reservasi.enums.MetodePembayaran;
import com.umahhewika.model.reservasi.enums.StatusReservasi;
import com.umahhewika.service.KamarService;
import com.umahhewika.service.MemberService;
import com.umahhewika.service.PembayaranService;
import com.umahhewika.service.PromoService;
import com.umahhewika.service.ReservasiService;
import com.umahhewika.util.Session;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class TamuBuatReservasiController {

    // ==================== PARAMETER TRANSFER DARI DETAIL KAMAR ====================
    private static Long preselectedIdTipeKamar;
    private static Long preselectedIdKamar;
    private static LocalDate preselectedCheckin;
    private static LocalDate preselectedCheckout;
    private static Integer preselectedJumlahTamu;

    public static void setDataReservasiAwal(Long idTipeKamar, Long idKamar,
                                            LocalDate checkin, LocalDate checkout, Integer jumlahTamu) {
        preselectedIdTipeKamar = idTipeKamar;
        preselectedIdKamar = idKamar;
        preselectedCheckin = checkin;
        preselectedCheckout = checkout;
        preselectedJumlahTamu = jumlahTamu;
    }

    // ==================== KOMPONEN FXML ====================
    @FXML private VBox sidebar;
    @FXML private SidebarTamuController sidebarController;
    @FXML private Button btnToggleSidebar;
    @FXML private TextField txtCariTopbar;
    @FXML private Button btnNotifikasi;
    @FXML private ImageView imgAvatarTopbar;
    @FXML private Label lblNamaTopbar;
    @FXML private Label lblMemberTopbar;

    @FXML private Label lblBreadcrumbTipe;
    @FXML private ComboBox<TipeKamar> cmbTipeKamar;
    @FXML private ComboBox<Integer> cmbJumlahTamu;
    @FXML private DatePicker dpCheckin;
    @FXML private DatePicker dpCheckout;

    @FXML private TextField txtNamaLengkap;
    @FXML private TextField txtNoHp;
    @FXML private TextField txtEmail;
    @FXML private TextArea txtPermintaanKhusus;

    @FXML private ComboBox<VoucherMember> cmbVoucherMember;
    @FXML private TextField txtKodePromo;
    @FXML private Button btnTerapkanPromo;
    @FXML private Label lblStatusPromo;

    @FXML private ComboBox<MetodePembayaran> cmbMetodePembayaran;
    @FXML private TextField txtNamaPengirim;
    @FXML private TextField txtBankPengirim;
    @FXML private TextField txtNoReferensi;
    @FXML private Button btnPilihBukti;
    @FXML private Label lblNamaFileBukti;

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
    @FXML private Label lblPesanForm;
    @FXML private Button btnLanjutPembayaran;

    // ==================== SERVICE & DAO ====================
    private final KamarService kamarService = new KamarService();
    private final ReservasiService reservasiService = new ReservasiService();
    private final PembayaranService pembayaranService = new PembayaranService();
    private final PromoService promoService = new PromoService();
    private final MemberService memberService = new MemberService();
    private final TamuDao tamuDao = new TamuDao();
    private final JenisMemberDao jenisMemberDao = new JenisMemberDao();
    private final ReservasiDao reservasiDao = new ReservasiDao();

    // ==================== STATE INTERNAL ====================
    private Tamu tamuLogin;
    private Promo promoTerpasang;
    private File fileBuktiTerpilih;
    private Kamar kamarTerpilihOtomatis;
    private BigDecimal nilaiPotonganAktif = BigDecimal.ZERO;
    private BigDecimal nilaiPotonganVoucher = BigDecimal.ZERO;

    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));
    private final DateTimeFormatter tanggalFormat = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.of("id", "ID"));

    @FXML
    public void initialize() {
        if (sidebarController != null) {
            sidebarController.setAktif("cari-kamar");
        }
        rupiahFormat.setMaximumFractionDigits(0);
        konfigurasiTampilanComboBox();
        aturValidasiTanggalPicker();
        muatDataPenggunaSession();
        muatDaftarTipeKamar();
        muatOpsiJumlahTamu(4);
        muatMetodePembayaran();
        terapkanDataAwalJikaAda();
        muatVoucherMemberTamu();
        hitungUlangRingkasan(null);
    }

    private void aturValidasiTanggalPicker() {
        dpCheckin.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item.isBefore(LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #EFECE6; -fx-text-fill: #A89F96;");
                }
            }
        });
        dpCheckout.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                LocalDate minCheckout = dpCheckin.getValue() != null
                        ? dpCheckin.getValue().plusDays(1)
                        : LocalDate.now().plusDays(1);
                if (empty || item.isBefore(minCheckout)) {
                    setDisable(true);
                    setStyle("-fx-background-color: #EFECE6; -fx-text-fill: #A89F96;");
                }
            }
        });
    }

    private void konfigurasiTampilanComboBox() {
        cmbTipeKamar.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(TipeKamar item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNamaTipe() + " (" + rupiahFormat.format(item.getHargaDasar()) + "/malam)");
            }
        });
        cmbTipeKamar.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(TipeKamar item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Pilih tipe kamar" : item.getNamaTipe());
            }
        });

        cmbVoucherMember.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(VoucherMember item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                } else if (item == null) {
                    setText("Tanpa voucher");
                } else {
                    setText(item.getKodeVoucher() + " (berlaku s/d " + item.getTanggalKedaluwarsa() + ")");
                }
            }
        });
        cmbVoucherMember.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(VoucherMember item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Tanpa voucher" : item.getKodeVoucher());
            }
        });

        cmbMetodePembayaran.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(MetodePembayaran item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.name());
            }
        });
        cmbMetodePembayaran.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(MetodePembayaran item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Pilih metode" : item.name());
            }
        });
    }

    private void muatDataPenggunaSession() {
        Pengguna user = Session.getUser();
        if (user == null) {
            return;
        }

        lblNamaTopbar.setText(user.getNamaLengkap() != null ? user.getNamaLengkap() : user.getUsername());
        txtNamaLengkap.setText(user.getNamaLengkap() != null ? user.getNamaLengkap() : "");
        txtEmail.setText(user.getEmail() != null ? user.getEmail() : "");
        txtNoHp.setText(user.getNoHp() != null ? user.getNoHp() : "");
        txtNamaPengirim.setText(user.getNamaLengkap() != null ? user.getNamaLengkap() : "");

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

    private void muatDaftarTipeKamar() {
        try {
            List<TipeKamar> daftarTipe = kamarService.getSemuaTipeKamarAktif();
            cmbTipeKamar.setItems(FXCollections.observableArrayList(daftarTipe));
            if (!daftarTipe.isEmpty()) {
                cmbTipeKamar.getSelectionModel().selectFirst();
            }
        } catch (Exception e) {
            tampilkanPesanForm("Gagal memuat daftar tipe kamar: " + e.getMessage(), true);
        }
    }

    private void muatOpsiJumlahTamu(int kapasitasMaks) {
        int batas = Math.max(1, kapasitasMaks);
        Integer pilihanSebelumnya = cmbJumlahTamu.getValue();
        cmbJumlahTamu.getItems().clear();
        for (int i = 1; i <= batas; i++) {
            cmbJumlahTamu.getItems().add(i);
        }
        if (pilihanSebelumnya != null && pilihanSebelumnya <= batas) {
            cmbJumlahTamu.setValue(pilihanSebelumnya);
        } else {
            cmbJumlahTamu.setValue(Math.min(2, batas));
        }
    }

    private void muatMetodePembayaran() {
        cmbMetodePembayaran.setItems(FXCollections.observableArrayList(
                MetodePembayaran.TRANSFER,
                MetodePembayaran.QRIS
        ));
        cmbMetodePembayaran.setValue(MetodePembayaran.TRANSFER);
    }

    private void terapkanDataAwalJikaAda() {
        LocalDate checkin = preselectedCheckin != null ? preselectedCheckin : LocalDate.now().plusDays(1);
        LocalDate checkout = preselectedCheckout != null && preselectedCheckout.isAfter(checkin)
                ? preselectedCheckout
                : checkin.plusDays(1);

        dpCheckin.setValue(checkin);
        dpCheckout.setValue(checkout);

        if (preselectedIdTipeKamar != null && cmbTipeKamar.getItems() != null) {
            for (TipeKamar tk : cmbTipeKamar.getItems()) {
                if (tk.getIdTipeKamar() == preselectedIdTipeKamar) {
                    cmbTipeKamar.setValue(tk);
                    muatOpsiJumlahTamu(tk.getKapasitas());
                    break;
                }
            }
        } else if (cmbTipeKamar.getValue() != null) {
            muatOpsiJumlahTamu(cmbTipeKamar.getValue().getKapasitas());
        }

        if (preselectedJumlahTamu != null && cmbJumlahTamu.getItems().contains(preselectedJumlahTamu)) {
            cmbJumlahTamu.setValue(preselectedJumlahTamu);
        }
    }

    private void muatVoucherMemberTamu() {
        cmbVoucherMember.getItems().clear();
        cmbVoucherMember.getItems().add(null);
        cmbVoucherMember.setValue(null);

        if (tamuLogin == null) {
            return;
        }

        try {
            KartuMember kartu = memberService.getKartuByIdTamu(tamuLogin.getIdTamu());
            List<VoucherMember> voucherTersedia = memberService.getVoucherTersediaByKartu(kartu.getIdKartuMember());
            cmbVoucherMember.getItems().addAll(voucherTersedia);
        } catch (DataTidakDitemukanException ignored) {
            // Tamu belum memiliki kartu member
        } catch (Exception e) {
            System.err.println("Gagal memuat voucher member: " + e.getMessage());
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

    @FXML
    public void terapkanPromo(ActionEvent event) {
        String kode = txtKodePromo.getText() != null ? txtKodePromo.getText().trim() : "";
        if (kode.isEmpty()) {
            promoTerpasang = null;
            lblStatusPromo.setVisible(false);
            lblStatusPromo.setManaged(false);
            hitungUlangRingkasan(null);
            return;
        }

        Promo ditemukan = null;
        for (Promo p : promoService.getPromoAktif()) {
            if (p.getKodePromo() != null && p.getKodePromo().equalsIgnoreCase(kode)) {
                ditemukan = p;
                break;
            }
        }

        if (ditemukan == null) {
            promoTerpasang = null;
            lblStatusPromo.setText("Kode promo tidak ditemukan atau tidak aktif.");
            lblStatusPromo.setStyle("-fx-font-size: 12px; -fx-text-fill: #C62828;");
            lblStatusPromo.setVisible(true);
            lblStatusPromo.setManaged(true);
        } else {
            try {
                promoService.cekPromoBerlaku(ditemukan, LocalDate.now());
                promoTerpasang = ditemukan;
                lblStatusPromo.setText("Promo diterapkan: " + ditemukan.getNamaPromo() + " (Diskon " + ditemukan.getPersenDiskon() + "%)");
                lblStatusPromo.setStyle("-fx-font-size: 12px; -fx-text-fill: #2E7D32;");
                lblStatusPromo.setVisible(true);
                lblStatusPromo.setManaged(true);
            } catch (PromoTidakBerlakuException e) {
                promoTerpasang = null;
                lblStatusPromo.setText(e.getMessage());
                lblStatusPromo.setStyle("-fx-font-size: 12px; -fx-text-fill: #C62828;");
                lblStatusPromo.setVisible(true);
                lblStatusPromo.setManaged(true);
            }
        }

        hitungUlangRingkasan(null);
    }

    @FXML
    public void pilihFileBukti(ActionEvent event) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Pilih Bukti Transfer");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Gambar & PDF (*.jpg, *.jpeg, *.png, *.pdf)", "*.jpg", "*.jpeg", "*.png", "*.pdf")
        );

        Node source = (Node) event.getSource();
        File file = chooser.showOpenDialog(source.getScene().getWindow());
        if (file != null) {
            try {
                pembayaranService.validasiFormatBukti(file.getAbsolutePath());
                this.fileBuktiTerpilih = file;
                lblNamaFileBukti.setText(file.getName());
                lblNamaFileBukti.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #2E7D32;");
                sembunyikanPesanForm();
            } catch (IllegalArgumentException e) {
                tampilkanPesanForm(e.getMessage(), true);
            }
        }
    }

    @FXML
    public void hitungUlangRingkasan(ActionEvent event) {
        TipeKamar tipe = cmbTipeKamar.getValue();
        LocalDate checkin = dpCheckin.getValue();
        LocalDate checkout = dpCheckout.getValue();

        if (tipe != null) {
            lblBreadcrumbTipe.setText(tipe.getNamaTipe());
            lblRingkasanNamaKamar.setText("Kamar " + tipe.getNamaTipe());
            muatGambarKamar(tipe);

            if (event != null && event.getSource() == cmbTipeKamar) {
                muatOpsiJumlahTamu(tipe.getKapasitas());
            }
        }

        Integer jumlahTamu = cmbJumlahTamu.getValue() != null ? cmbJumlahTamu.getValue() : 1;
        lblRingkasanTamu.setText(jumlahTamu + " Tamu");
        lblRingkasanCheckin.setText(checkin != null ? checkin.format(tanggalFormat) : "-");
        lblRingkasanCheckout.setText(checkout != null ? checkout.format(tanggalFormat) : "-");

        // Cek ketersediaan kamar pada tanggal yang dipilih
        kamarTerpilihOtomatis = null;
        if (tipe != null && checkin != null && checkout != null && checkout.isAfter(checkin)) {
            try {
                if (preselectedIdKamar != null && kamarService.cekKetersediaanKamar(preselectedIdKamar, checkin, checkout)) {
                    Kamar k = kamarService.cariById(preselectedIdKamar);
                    if (k.getIdTipeKamar() == tipe.getIdTipeKamar()) {
                        kamarTerpilihOtomatis = k;
                    }
                }
                if (kamarTerpilihOtomatis == null) {
                    kamarTerpilihOtomatis = kamarService.pilihKamarOtomatis(tipe.getIdTipeKamar(), checkin, checkout);
                }
            } catch (Exception ignored) {
            }
        }

        if (kamarTerpilihOtomatis != null) {
            lblStatusTersedia.setText("Tersedia");
            lblStatusTersedia.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #1E6B24;");
            String modeAssign = (preselectedIdKamar != null && kamarTerpilihOtomatis.getIdKamar() == preselectedIdKamar)
                    ? "Nomor kamar dipilih: " + kamarTerpilihOtomatis.getNomorKamar()
                    : "Nomor kamar: " + kamarTerpilihOtomatis.getNomorKamar() + " (ditetapkan otomatis)";
            lblInfoNomorKamar.setText(modeAssign);
        } else {
            lblStatusTersedia.setText("Penuh / Tanggal Tidak Valid");
            lblStatusTersedia.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #C62828;");
            lblInfoNomorKamar.setText("Tidak ada kamar tersedia untuk tanggal ini");
        }

        // Hitung malam, subtotal, diskon, dan total
        long jumlahMalam = (checkin != null && checkout != null && checkout.isAfter(checkin))
                ? ChronoUnit.DAYS.between(checkin, checkout)
                : 1;
        BigDecimal hargaPerMalam = (tipe != null && tipe.getHargaDasar() != null)
                ? tipe.getHargaDasar()
                : BigDecimal.ZERO;
        BigDecimal subtotal = hargaPerMalam.multiply(BigDecimal.valueOf(jumlahMalam));

        VoucherMember voucherDipilih = cmbVoucherMember.getValue();
        BigDecimal potonganPromo = BigDecimal.ZERO;
        BigDecimal potonganVoucher = BigDecimal.ZERO;

        if (promoTerpasang != null) {
            try {
                potonganPromo = promoService.hitungPotongan(subtotal, promoTerpasang);
            } catch (PromoTidakBerlakuException e) {
                promoTerpasang = null;
                tampilkanPesanForm(e.getMessage(), true);
            }
        }
        if (voucherDipilih != null) {
            try {
                potonganVoucher = promoService.hitungPotonganVoucher(subtotal, voucherDipilih);
            } catch (PromoTidakBerlakuException | VoucherTelahDigunakanException e) {
                potonganVoucher = BigDecimal.ZERO;
                cmbVoucherMember.setValue(null);
                tampilkanPesanForm(e.getMessage(), true);
            }
        }

        nilaiPotonganVoucher = potonganVoucher.min(subtotal);
        nilaiPotonganAktif = potonganPromo.add(potonganVoucher).min(subtotal);

        BigDecimal totalAkhir = subtotal.subtract(nilaiPotonganAktif).max(BigDecimal.ZERO);

        lblRumusHarga.setText(rupiahFormat.format(hargaPerMalam) + " × " + jumlahMalam + " malam");
        lblSubtotal.setText(rupiahFormat.format(subtotal));

        if (nilaiPotonganAktif.compareTo(BigDecimal.ZERO) > 0) {
            rowDiskon.setVisible(true);
            rowDiskon.setManaged(true);
            String labelDiskon = (voucherDipilih != null && promoTerpasang != null)
                    ? "Diskon Voucher & Promo"
                    : (voucherDipilih != null ? "Voucher " + voucherDipilih.getKodeVoucher() : "Promo " + promoTerpasang.getKodePromo());
            lblKeteranganDiskon.setText(labelDiskon);
            lblNilaiDiskon.setText("- " + rupiahFormat.format(nilaiPotonganAktif));
        } else {
            rowDiskon.setVisible(false);
            rowDiskon.setManaged(false);
        }

        lblTotalHarga.setText(rupiahFormat.format(totalAkhir));
    }

    @FXML
    public void lanjutKePembayaran(ActionEvent event) {
        sembunyikanPesanForm();

        if (tamuLogin == null) {
            tampilkanPesanForm("Sesi tamu tidak ditemukan. Silakan login kembali sebagai tamu.", true);
            return;
        }
        if (tamuLogin.isBlacklisted()) {
            tampilkanPesanForm("Akun Anda sedang dalam status blacklist dan tidak dapat membuat reservasi.", true);
            return;
        }

        TipeKamar tipe = cmbTipeKamar.getValue();
        LocalDate checkin = dpCheckin.getValue();
        LocalDate checkout = dpCheckout.getValue();
        Integer jumlahTamu = cmbJumlahTamu.getValue();

        if (tipe == null || checkin == null || checkout == null || jumlahTamu == null) {
            tampilkanPesanForm("Lengkapi tipe kamar, jumlah tamu, tanggal check-in, dan check-out.", true);
            return;
        }
        if (checkin.isBefore(LocalDate.now())) {
            tampilkanPesanForm("Tanggal check-in tidak boleh sebelum hari ini.", true);
            return;
        }
        if (!checkout.isAfter(checkin)) {
            tampilkanPesanForm("Tanggal check-out harus minimal 1 hari setelah tanggal check-in.", true);
            return;
        }
        if (kamarTerpilihOtomatis == null) {
            tampilkanPesanForm("Maaf, tidak ada kamar " + tipe.getNamaTipe() + " yang tersedia pada rentang tanggal tersebut.", true);
            return;
        }

        if (txtNamaLengkap.getText() == null || txtNamaLengkap.getText().isBlank()
                || txtNoHp.getText() == null || txtNoHp.getText().isBlank()
                || txtEmail.getText() == null || txtEmail.getText().isBlank()) {
            tampilkanPesanForm("Nama lengkap, nomor HP, dan email wajib diisi.", true);
            return;
        }

        // Jika pengguna mengunggah bukti transfer, pastikan data pengirim dan format file valid sebelum menulis ke DB
        if (fileBuktiTerpilih != null) {
            if (cmbMetodePembayaran.getValue() == null
                    || txtNamaPengirim.getText() == null || txtNamaPengirim.getText().isBlank()) {
                tampilkanPesanForm("Pilih metode pembayaran dan isi nama pengirim untuk bukti transfer yang diunggah.", true);
                return;
            }
            try {
                pembayaranService.validasiFormatBukti(fileBuktiTerpilih.getAbsolutePath());
            } catch (IllegalArgumentException e) {
                tampilkanPesanForm(e.getMessage(), true);
                return;
            }
        }

        Reservasi reservasiBaru = null;
        String pathRelatifBukti = null;
        try {
            // Validasi ulang promo & voucher sebelum membuat reservasi di DB
            long jumlahMalam = Math.max(1, ChronoUnit.DAYS.between(checkin, checkout));
            BigDecimal subtotal = (tipe.getHargaDasar() != null ? tipe.getHargaDasar() : BigDecimal.ZERO)
                    .multiply(BigDecimal.valueOf(jumlahMalam));
            VoucherMember voucherDipilih = cmbVoucherMember.getValue();
            BigDecimal potonganPromo = promoTerpasang != null
                    ? promoService.hitungPotongan(subtotal, promoTerpasang)
                    : BigDecimal.ZERO;
            BigDecimal potonganVoucherFinal = voucherDipilih != null
                    ? promoService.hitungPotonganVoucher(subtotal, voucherDipilih)
                    : BigDecimal.ZERO;
            BigDecimal totalDiskonFinal = potonganPromo.add(potonganVoucherFinal).min(subtotal);

            if (fileBuktiTerpilih != null) {
                pathRelatifBukti = salinFileKeUploads(fileBuktiTerpilih);
            }

            // 1. Simpan reservasi + detail_reservasi
            reservasiBaru = reservasiService.buatReservasi(
                    tamuLogin.getIdTamu(),
                    kamarTerpilihOtomatis.getIdKamar(),
                    checkin,
                    checkout,
                    jumlahTamu,
                    JenisReservasi.ONLINE,
                    totalDiskonFinal
            );

            // 2. Catat penggunaan voucher member jika dipilih
            if (voucherDipilih != null) {
                BigDecimal nilaiVoucherDisimpan = potonganVoucherFinal.min(reservasiBaru.getSubtotal());
                memberService.gunakanVoucher(
                        voucherDipilih.getIdVoucherMember(),
                        reservasiBaru.getIdReservasi(),
                        nilaiVoucherDisimpan
                );
            }

            // 3. Jika bukti transfer sudah diunggah, simpan pembayaran (status MENUNGGU)
            if (pathRelatifBukti != null) {
                String noRefInput = txtNoReferensi.getText() != null ? txtNoReferensi.getText().trim() : "";
                String noRefFinal = noRefInput.isEmpty() ? "-" : noRefInput;
                pembayaranService.ajukanPembayaranTransfer(
                        reservasiBaru.getIdReservasi(),
                        cmbMetodePembayaran.getValue(),
                        reservasiBaru.getTotalHarga(),
                        txtNamaPengirim.getText().trim(),
                        txtBankPengirim.getText() != null && !txtBankPengirim.getText().isBlank() ? txtBankPengirim.getText().trim() : "-",
                        "-",
                        noRefFinal,
                        pathRelatifBukti,
                        LocalDateTime.now()
                );
            }

            // Bersihkan state transfer halaman
            setDataReservasiAwal(null, null, null, null, null);

            String permintaanKhusus = txtPermintaanKhusus != null && txtPermintaanKhusus.getText() != null
                    ? txtPermintaanKhusus.getText().trim() : "";
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("Reservasi Berhasil");
            info.setHeaderText("Kode Reservasi: " + reservasiBaru.getKodeReservasi());
            String pesanDasar = fileBuktiTerpilih != null
                    ? "Reservasi dan bukti pembayaran berhasil dikirim. Menunggu verifikasi resepsionis."
                    : "Reservasi berhasil dibuat. Silakan lanjutkan unggah bukti pembayaran di menu Pembayaran / Reservasi Saya.";
            if (!permintaanKhusus.isEmpty()) {
                pesanDasar += "\n\nCatatan permintaan khusus Anda: \"" + permintaanKhusus + "\"";
            }
            info.setContentText(pesanDasar);
            info.showAndWait();

            App.setRoot("tamu/reservasi-saya");

        } catch (Exception e) {
            if (reservasiBaru != null && reservasiBaru.getIdReservasi() > 0) {
                try {
                    reservasiDao.updateStatus(reservasiBaru.getIdReservasi(), StatusReservasi.DIBATALKAN);
                } catch (Exception ignored) {
                }
            }
            if (pathRelatifBukti != null) {
                try {
                    Files.deleteIfExists(Paths.get(pathRelatifBukti));
                } catch (Exception ignored) {
                }
            }
            tampilkanPesanForm("Gagal menyimpan reservasi: " + e.getMessage(), true);
        }
    }

    private String salinFileKeUploads(File sumber) throws IOException {
        Path folderUploads = Paths.get("uploads", "bukti-transfer");
        Files.createDirectories(folderUploads);

        String namaAsli = sumber.getName();
        String ekstensi = "";
        int titik = namaAsli.lastIndexOf('.');
        if (titik != -1) {
            ekstensi = namaAsli.substring(titik);
        }

        String namaFileBaru = "bukti-" + System.currentTimeMillis() + "-"
                + UUID.randomUUID().toString().substring(0, 6) + ekstensi;
        Path tujuan = folderUploads.resolve(namaFileBaru);
        Files.copy(sumber.toPath(), tujuan, StandardCopyOption.REPLACE_EXISTING);

        return tujuan.toString().replace("\\", "/");
    }

    private void muatGambarKamar(TipeKamar tipe) {
        if (imgFotoKamar == null || tipe == null) {
            return;
        }
        String namaTipeLower = tipe.getNamaTipe() != null ? tipe.getNamaTipe().toLowerCase() : "deluxe";
        String resourcePath = "/com/umahhewika/images/kamar/deluxe.png";
        if (namaTipeLower.contains("vvip")) {
            resourcePath = "/com/umahhewika/images/kamar/vvip.png";
        } else if (namaTipeLower.contains("vip")) {
            resourcePath = "/com/umahhewika/images/kamar/vip.png";
        } else if (namaTipeLower.contains("standard")) {
            resourcePath = "/com/umahhewika/images/kamar/standard.png";
        }

        try (InputStream is = getClass().getResourceAsStream(resourcePath)) {
            if (is != null) {
                imgFotoKamar.setImage(new Image(is));
            }
        } catch (Exception ignored) {
        }
    }

    private void tampilkanPesanForm(String pesan, boolean error) {
        lblPesanForm.setText(pesan);
        lblPesanForm.setStyle(error
                ? "-fx-font-size: 12px; -fx-text-fill: #C62828;"
                : "-fx-font-size: 12px; -fx-text-fill: #2E7D32;");
        lblPesanForm.setVisible(true);
        lblPesanForm.setManaged(true);
    }

    private void sembunyikanPesanForm() {
        lblPesanForm.setVisible(false);
        lblPesanForm.setManaged(false);
    }
}