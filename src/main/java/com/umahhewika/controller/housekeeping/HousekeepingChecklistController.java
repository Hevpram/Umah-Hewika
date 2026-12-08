package com.umahhewika.controller.housekeeping;

import com.umahhewika.App;
import com.umahhewika.dao.kamar.KamarDao;
import com.umahhewika.dao.kamar.KebersihanDao;
import com.umahhewika.dao.kamar.TipeKamarDao;
import com.umahhewika.dao.pengguna.HousekeepingDao;
import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.exception.ValidasiException;
import com.umahhewika.model.kamar.Kamar;
import com.umahhewika.model.kamar.Kebersihan;
import com.umahhewika.model.kamar.TipeKamar;
import com.umahhewika.model.kamar.enums.StatusKamar;
import com.umahhewika.model.kamar.enums.StatusKebersihan;
import com.umahhewika.model.pengguna.Housekeeping;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.util.Session;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Controller Konfirmasi Kebersihan (Housekeeping).
 * Mengikat ketujuh CheckBox checklist ke tabel kebersihan dan menandai kamar siap (TERSEDIA)
 * hanya jika seluruh 7 item checklist selesai dicentang.
 */
public class HousekeepingChecklistController {

    private static final DateTimeFormatter FORMAT_JAM =
            DateTimeFormatter.ofPattern("HH.mm", Locale.forLanguageTag("id-ID"));
    private static final DateTimeFormatter FORMAT_TANGGAL_WAKTU =
            DateTimeFormatter.ofPattern("dd MMM, HH.mm", Locale.forLanguageTag("id-ID"));

    private static final String STYLE_BARIS_SELESAI =
            "-fx-background-color: #EEF4EE; -fx-background-radius: 10px; -fx-border-color: #C5D9C5; "
            + "-fx-border-radius: 10px; -fx-padding: 13 16 13 16; -fx-cursor: hand;";
    private static final String STYLE_BARIS_BELUM =
            "-fx-background-color: #FFFFFF; -fx-background-radius: 10px; -fx-border-color: #E6D7C3; "
            + "-fx-border-radius: 10px; -fx-padding: 13 16 13 16; -fx-cursor: hand;";

    private static Long idKamarDipilih;

    public static void setIdKamarDipilih(Long idKamar) {
        idKamarDipilih = idKamar;
    }

    @FXML private SidebarHousekeepingController sidebarController;

    @FXML private TextField txtCariAntrian;
    @FXML private ImageView imgAvatarTopbar;
    @FXML private Label lblNamaTopbar;
    @FXML private Label lblPeranTopbar;
    @FXML private Label lblPesan;

    @FXML private Label lblJudulChecklist;
    @FXML private Label lblProgresTeks;
    @FXML private ProgressBar pbProgres;

    @FXML private HBox rowItem1;
    @FXML private HBox rowItem2;
    @FXML private HBox rowItem3;
    @FXML private HBox rowItem4;
    @FXML private HBox rowItem5;
    @FXML private HBox rowItem6;
    @FXML private HBox rowItem7;

    @FXML private CheckBox chkGantiSprei;
    @FXML private CheckBox chkBersihKamarMandi;
    @FXML private CheckBox chkIsiPerlengkapan;
    @FXML private CheckBox chkVakumPel;
    @FXML private CheckBox chkLapPerabot;
    @FXML private CheckBox chkCekElektronik;
    @FXML private CheckBox chkBuangSampah;

    @FXML private Label lblStatusItem1;
    @FXML private Label lblStatusItem2;
    @FXML private Label lblStatusItem3;
    @FXML private Label lblStatusItem4;
    @FXML private Label lblStatusItem5;
    @FXML private Label lblStatusItem6;
    @FXML private Label lblStatusItem7;

    @FXML private Button btnLaporkanKerusakan;
    @FXML private Button btnTandaiSiap;

    @FXML private ImageView imgFotoKamar;
    @FXML private Label lblBadgeKamar;
    @FXML private Label lblInfoKamarJudul;
    @FXML private Label lblWaktuCheckout;
    @FXML private Label lblTamuBerikutnya;
    @FXML private Label lblNamaPetugas;

    @FXML private Label lblJumlahAntrian;
    @FXML private VBox boxAntrianKamar;

    private final KamarDao kamarDao = new KamarDao();
    private final TipeKamarDao tipeKamarDao = new TipeKamarDao();
    private final KebersihanDao kebersihanDao = new KebersihanDao();
    private final HousekeepingDao housekeepingDao = new HousekeepingDao();

    private final List<Kamar> daftarAntrian = new ArrayList<>();
    private final Map<Long, TipeKamar> mapTipe = new HashMap<>();
    private final Map<Long, Kebersihan> mapKebersihanTerakhir = new HashMap<>();

    private List<BarisChecklistItem> daftarItemChecklist;
    private Kamar kamarAktif = null;
    private Kebersihan sesiKebersihanAktif = null;
    private boolean sedangMemuat = false;

    @FXML
    public void initialize() {
        if (sidebarController != null) {
            sidebarController.setAktif("konfirmasi-kebersihan");
        }

        imgAvatarTopbar.setClip(new Circle(18, 18, 18));
        Rectangle fotoClip = new Rectangle(302, 152);
        fotoClip.setArcWidth(10);
        fotoClip.setArcHeight(10);
        imgFotoKamar.setClip(fotoClip);

        muatTopbarPengguna();
        inisialisasiItemChecklist();

        txtCariAntrian.textProperty().addListener((obs, lama, baru) -> renderAntrianKamar());
        muatSemuaData();
    }

    private void muatTopbarPengguna() {
        Pengguna user = Session.getUser();
        if (user != null) {
            lblNamaTopbar.setText(user.getNamaLengkap() != null ? user.getNamaLengkap() : "Housekeeping");
            lblPeranTopbar.setText(user.getRoleLabel());
            muatAvatar(user.getFotoProfil());
        } else {
            lblNamaTopbar.setText("Housekeeping");
            lblPeranTopbar.setText("Housekeeping");
            muatAvatar(null);
        }
    }

    private void muatAvatar(String pathFoto) {
        imgAvatarTopbar.setImage(muatGambar(pathFoto, "/com/umahhewika/images/foto_profil/staff.png"));
    }

    private Image muatGambar(String path, String fallbackResource) {
        if (path != null && !path.isBlank()) {
            File file = new File(path);
            if (file.exists() && file.isFile()) {
                return new Image(file.toURI().toString());
            }
            String resPath = path.startsWith("/") ? path : "/com/umahhewika/" + path;
            URL url = getClass().getResource(resPath);
            if (url != null) {
                return new Image(url.toExternalForm());
            }
        }
        if (fallbackResource != null) {
            URL fallback = getClass().getResource(fallbackResource);
            if (fallback != null) {
                return new Image(fallback.toExternalForm());
            }
        }
        return null;
    }

    private void inisialisasiItemChecklist() {
        daftarItemChecklist = List.of(
                new BarisChecklistItem(rowItem1, chkGantiSprei, lblStatusItem1),
                new BarisChecklistItem(rowItem2, chkBersihKamarMandi, lblStatusItem2),
                new BarisChecklistItem(rowItem3, chkIsiPerlengkapan, lblStatusItem3),
                new BarisChecklistItem(rowItem4, chkVakumPel, lblStatusItem4),
                new BarisChecklistItem(rowItem5, chkLapPerabot, lblStatusItem5),
                new BarisChecklistItem(rowItem6, chkCekElektronik, lblStatusItem6),
                new BarisChecklistItem(rowItem7, chkBuangSampah, lblStatusItem7)
        );

        for (BarisChecklistItem item : daftarItemChecklist) {
            item.row.setOnMouseClicked(e -> {
                if (!item.checkBox.isDisabled() && e.getTarget() != item.checkBox) {
                    item.checkBox.setSelected(!item.checkBox.isSelected());
                }
            });
            item.checkBox.selectedProperty().addListener((obs, lama, baru) -> {
                if (!sedangMemuat) {
                    perbaruiTampilanProgres();
                    simpanProgresSementara();
                }
            });
        }
    }

    private void muatSemuaData() {
        sembunyikanPesan();
        daftarAntrian.clear();
        mapTipe.clear();
        mapKebersihanTerakhir.clear();

        try {
            for (TipeKamar t : tipeKamarDao.findAll()) {
                mapTipe.put(t.getIdTipeKamar(), t);
            }

            List<Kamar> semuaKamar = kamarDao.findAll();
            Kamar kandidatDipilih = null;

            for (Kamar k : semuaKamar) {
                Kebersihan terakhir = ambilKebersihanTerakhir(k.getIdKamar());
                if (terakhir != null) {
                    mapKebersihanTerakhir.put(k.getIdKamar(), terakhir);
                }
                if (k.getStatus() == StatusKamar.PERLU_DIBERSIHKAN) {
                    daftarAntrian.add(k);
                }
                if (idKamarDipilih != null && k.getIdKamar() == idKamarDipilih) {
                    kandidatDipilih = k;
                }
            }

            if (kandidatDipilih == null && !daftarAntrian.isEmpty()) {
                kandidatDipilih = cariKandidatPrioritas();
            }

            renderAntrianKamar();
            pilihKamar(kandidatDipilih);
        } catch (SQLException e) {
            tampilkanPesan("Gagal memuat data kebersihan kamar: " + e.getMessage(), true);
        }
    }

    private Kamar cariKandidatPrioritas() {
        for (Kamar k : daftarAntrian) {
            Kebersihan keb = mapKebersihanTerakhir.get(k.getIdKamar());
            if (keb != null && keb.getStatus() == StatusKebersihan.DIBERSIHKAN) {
                return k;
            }
        }
        return daftarAntrian.get(0);
    }

    private Kebersihan ambilKebersihanTerakhir(long idKamar) throws SQLException {
        try {
            return kebersihanDao.findLatestByIdKamar(idKamar);
        } catch (DataTidakDitemukanException e) {
            return null;
        }
    }

    private void pilihKamar(Kamar kamar) {
        this.kamarAktif = kamar;
        if (kamar == null) {
            tampilkanKeadaanKosong();
            return;
        }

        idKamarDipilih = kamar.getIdKamar();
        TipeKamar tipe = mapTipe.get(kamar.getIdTipeKamar());
        String namaTipe = tipe != null ? tipe.getNamaTipe() : "Kamar";

        lblJudulChecklist.setText("Checklist · " + namaTipe + " · Kamar " + kamar.getNomorKamar());
        lblInfoKamarJudul.setText(namaTipe + " · Kamar " + kamar.getNomorKamar());
        imgFotoKamar.setImage(muatGambar(tipe != null ? tipe.getFoto() : null, defaultFotoTipe(namaTipe)));

        lblWaktuCheckout.setText(formatWaktuSingkat(kamar.getUpdatedAt()));
        lblTamuBerikutnya.setText("Sesuai jadwal reservasi");

        Pengguna user = Session.getUser();
        lblNamaPetugas.setText(user != null && user.getNamaLengkap() != null ? user.getNamaLengkap() : "Housekeeping");

        Kebersihan terakhir = mapKebersihanTerakhir.get(kamar.getIdKamar());
        if (kamar.getStatus() == StatusKamar.TERSEDIA) {
            lblBadgeKamar.setText("Siap");
            lblBadgeKamar.getStyleClass().setAll("badge", "badge-tersedia");
            sesiKebersihanAktif = terakhir;
        } else if (terakhir != null && terakhir.getStatus() == StatusKebersihan.DIBERSIHKAN) {
            lblBadgeKamar.setText("Dibersihkan");
            lblBadgeKamar.getStyleClass().setAll("badge", "badge-dibersihkan");
            sesiKebersihanAktif = terakhir;
        } else {
            lblBadgeKamar.setText("Menunggu");
            lblBadgeKamar.getStyleClass().setAll("badge", "badge-menunggu");
            sesiKebersihanAktif = null;
        }

        aturCheckBoxDariSesi(sesiKebersihanAktif, kamar.getStatus() == StatusKamar.PERLU_DIBERSIHKAN);
        renderAntrianKamar();
    }

    private void tampilkanKeadaanKosong() {
        lblJudulChecklist.setText("Checklist Kebersihan");
        lblInfoKamarJudul.setText("Tidak ada kamar dalam antrian");
        imgFotoKamar.setImage(muatGambar(null, "/com/umahhewika/images/kamar/standard.png"));
        lblBadgeKamar.setText("Semua Siap");
        lblBadgeKamar.getStyleClass().setAll("badge", "badge-tersedia");
        lblWaktuCheckout.setText("-");
        lblTamuBerikutnya.setText("-");
        lblNamaPetugas.setText("-");
        aturCheckBoxDariSesi(null, false);
    }

    private void aturCheckBoxDariSesi(Kebersihan keb, boolean bolehDiedit) {
        sedangMemuat = true;
        try {
            chkGantiSprei.setSelected(keb != null && keb.isGantiSprei());
            chkBersihKamarMandi.setSelected(keb != null && keb.isBersihKamarMandi());
            chkIsiPerlengkapan.setSelected(keb != null && keb.isIsiPerlengkapan());
            chkVakumPel.setSelected(keb != null && keb.isVakumPel());
            chkLapPerabot.setSelected(keb != null && keb.isLapPerabot());
            chkCekElektronik.setSelected(keb != null && keb.isCekElektronik());
            chkBuangSampah.setSelected(keb != null && keb.isBuangSampah());

            for (BarisChecklistItem item : daftarItemChecklist) {
                item.checkBox.setDisable(!bolehDiedit);
            }
            btnTandaiSiap.setDisable(!bolehDiedit);
        } finally {
            sedangMemuat = false;
        }
        perbaruiTampilanProgres();
    }

    private void perbaruiTampilanProgres() {
        int selesai = 0;
        for (BarisChecklistItem item : daftarItemChecklist) {
            boolean checked = item.checkBox.isSelected();
            if (checked) {
                selesai++;
                item.row.setStyle(STYLE_BARIS_SELESAI);
                item.statusLabel.setText("Selesai");
                item.statusLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #4A6B4A;");
            } else {
                item.row.setStyle(STYLE_BARIS_BELUM);
                item.statusLabel.setText("Belum");
                item.statusLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #8A8178;");
            }
        }
        pbProgres.setProgress(selesai / 7.0);
        lblProgresTeks.setText(selesai + " / 7 selesai");
    }

    private void simpanProgresSementara() {
        if (kamarAktif == null || kamarAktif.getStatus() != StatusKamar.PERLU_DIBERSIHKAN) {
            return;
        }
        try {
            Kebersihan sesi = pastikanSesiKebersihan(StatusKebersihan.DIBERSIHKAN);
            mapKebersihanTerakhir.put(kamarAktif.getIdKamar(), sesi);
            lblBadgeKamar.setText("Dibersihkan");
            lblBadgeKamar.getStyleClass().setAll("badge", "badge-dibersihkan");
        } catch (SQLException e) {
            tampilkanPesan("Gagal menyimpan progres checklist: " + e.getMessage(), true);
        }
    }

    private Kebersihan pastikanSesiKebersihan(StatusKebersihan statusTarget) throws SQLException {
        long idHk = ambilIdHousekeepingAktif();
        if (sesiKebersihanAktif == null || sesiKebersihanAktif.getStatus() == StatusKebersihan.SIAP) {
            sesiKebersihanAktif = new Kebersihan();
            sesiKebersihanAktif.setIdKamar(kamarAktif.getIdKamar());
            sesiKebersihanAktif.setIdHousekeeping(idHk);
            salinCheckboxKeObjek(sesiKebersihanAktif, statusTarget);
            kebersihanDao.insert(sesiKebersihanAktif);
        } else {
            sesiKebersihanAktif.setIdHousekeeping(idHk);
            salinCheckboxKeObjek(sesiKebersihanAktif, statusTarget);
            kebersihanDao.update(sesiKebersihanAktif);
        }
        return sesiKebersihanAktif;
    }

    private void salinCheckboxKeObjek(Kebersihan keb, StatusKebersihan statusTarget) {
        keb.setGantiSprei(chkGantiSprei.isSelected());
        keb.setBersihKamarMandi(chkBersihKamarMandi.isSelected());
        keb.setIsiPerlengkapan(chkIsiPerlengkapan.isSelected());
        keb.setVakumPel(chkVakumPel.isSelected());
        keb.setLapPerabot(chkLapPerabot.isSelected());
        keb.setCekElektronik(chkCekElektronik.isSelected());
        keb.setBuangSampah(chkBuangSampah.isSelected());
        keb.setStatus(statusTarget);
    }

    @FXML
    private void handleTandaiSiap() {
        if (kamarAktif == null) {
            tampilkanPesan("Tidak ada kamar yang sedang dipilih.", true);
            return;
        }
        Kebersihan sesi = null;
        try {
            validasiChecklistLengkap();
            sesi = pastikanSesiKebersihan(StatusKebersihan.SIAP);
            kamarDao.updateStatus(kamarAktif.getIdKamar(), StatusKamar.TERSEDIA);

            String nomorSelesai = kamarAktif.getNomorKamar();
            idKamarDipilih = null;
            muatSemuaData();
            tampilkanPesan("Kamar " + nomorSelesai + " telah selesai dibersihkan dan kembali Tersedia.", false);
        } catch (ValidasiException e) {
            tampilkanPesan(e.getMessage(), true);
        } catch (SQLException e) {
            if (sesi != null && sesi.getIdKebersihan() > 0) {
                try {
                    sesi.setStatus(StatusKebersihan.DIBERSIHKAN);
                    kebersihanDao.update(sesi);
                } catch (SQLException ignored) {
                }
            }
            tampilkanPesan("Gagal menandai kamar siap: " + e.getMessage(), true);
        }
    }

    private void validasiChecklistLengkap() throws ValidasiException {
        for (BarisChecklistItem item : daftarItemChecklist) {
            if (!item.checkBox.isSelected()) {
                throw new ValidasiException("Lengkapi dan centang semua 7 item checklist sebelum menandai kamar siap.");
            }
        }
    }

    private void renderAntrianKamar() {
        boxAntrianKamar.getChildren().clear();
        String kata = txtCariAntrian.getText() == null
                ? ""
                : txtCariAntrian.getText().trim().toLowerCase(Locale.ROOT);

        List<Kamar> tersaring = new ArrayList<>();
        for (Kamar k : daftarAntrian) {
            TipeKamar t = mapTipe.get(k.getIdTipeKamar());
            String namaTipe = t != null && t.getNamaTipe() != null ? t.getNamaTipe() : "";
            String nomor = k.getNomorKamar() != null ? k.getNomorKamar() : "";
            if (kata.isEmpty()
                    || nomor.toLowerCase(Locale.ROOT).contains(kata)
                    || namaTipe.toLowerCase(Locale.ROOT).contains(kata)) {
                tersaring.add(k);
            }
        }

        lblJumlahAntrian.setText(tersaring.size() + " kamar");
        if (tersaring.isEmpty()) {
            Label kosong = new Label("Tidak ada kamar dalam antrian.");
            kosong.getStyleClass().add("text-secondary");
            boxAntrianKamar.getChildren().add(kosong);
            return;
        }

        for (Kamar k : tersaring) {
            boxAntrianKamar.getChildren().add(buatKartuAntrian(k));
        }
    }

    private HBox buatKartuAntrian(Kamar k) {
        TipeKamar t = mapTipe.get(k.getIdTipeKamar());
        String namaTipe = t != null ? t.getNamaTipe() : "Kamar";
        boolean terpilih = kamarAktif != null && kamarAktif.getIdKamar() == k.getIdKamar();

        ImageView thumb = new ImageView(muatGambar(t != null ? t.getFoto() : null, defaultFotoTipe(namaTipe)));
        thumb.setFitWidth(44);
        thumb.setFitHeight(32);
        thumb.setPreserveRatio(false);
        Rectangle clip = new Rectangle(44, 32);
        clip.setArcWidth(6);
        clip.setArcHeight(6);
        thumb.setClip(clip);

        Label lblNama = new Label(namaTipe + " · " + k.getNomorKamar());
        lblNama.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #3D332B;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Kebersihan keb = mapKebersihanTerakhir.get(k.getIdKamar());
        boolean sedang = keb != null && keb.getStatus() == StatusKebersihan.DIBERSIHKAN;
        Label badge = new Label(sedang ? "Dibersihkan" : "Antri");
        badge.getStyleClass().addAll("badge", sedang ? "badge-dibersihkan" : "badge-menunggu");

        HBox row = new HBox(10.0, thumb, lblNama, spacer, badge);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle(terpilih
                ? "-fx-background-color: #F7F3E9; -fx-background-radius: 10px; -fx-border-color: #5B3A28; -fx-border-radius: 10px; -fx-padding: 8 10 8 10; -fx-cursor: hand;"
                : "-fx-background-color: #FFFFFF; -fx-background-radius: 10px; -fx-border-color: #E6D7C3; -fx-border-radius: 10px; -fx-padding: 8 10 8 10; -fx-cursor: hand;");
        row.setOnMouseClicked(e -> pilihKamar(k));
        return row;
    }

    private long ambilIdHousekeepingAktif() throws SQLException {
        Pengguna user = Session.getUser();
        if (user instanceof Housekeeping hk && hk.getIdHousekeeping() > 0) {
            return hk.getIdHousekeeping();
        }
        if (user != null) {
            try {
                return housekeepingDao.findByIdUser(user.getIdUser()).getIdHousekeeping();
            } catch (DataTidakDitemukanException ignored) {
                throw new SQLException("Data profil housekeeping untuk akun aktif tidak ditemukan di database.");
            }
        }
        throw new SQLException("Sesi pengguna housekeeping tidak ditemukan. Silakan login ulang.");
    }

    private String defaultFotoTipe(String namaTipe) {
        if (namaTipe == null) {
            return "/com/umahhewika/images/kamar/standard.png";
        }
        String lower = namaTipe.toLowerCase(Locale.ROOT);
        if (lower.contains("vvip")) {
            return "/com/umahhewika/images/kamar/vvip.png";
        }
        if (lower.contains("vip")) {
            return "/com/umahhewika/images/kamar/vip.png";
        }
        if (lower.contains("deluxe")) {
            return "/com/umahhewika/images/kamar/deluxe.png";
        }
        return "/com/umahhewika/images/kamar/standard.png";
    }

    private String formatWaktuSingkat(LocalDateTime waktu) {
        if (waktu == null) {
            return "-";
        }
        if (waktu.toLocalDate().equals(LocalDate.now())) {
            return "Hari ini, " + waktu.format(FORMAT_JAM);
        }
        return waktu.format(FORMAT_TANGGAL_WAKTU);
    }

    @FXML
    private void handleBukaKamarCheckout() {
        pindahHalaman("housekeeping/kamar-checkout");
    }

    @FXML
    private void handleLaporkanKerusakan() {
        HousekeepingLaporanKerusakanController.setIdKamarDipilih(kamarAktif != null ? kamarAktif.getIdKamar() : null);
        pindahHalaman("housekeeping/laporan-kerusakan");
    }

    private void pindahHalaman(String path) {
        try {
            App.setRoot(path);
        } catch (IOException e) {
            tampilkanPesan("Gagal membuka halaman " + path + ": " + e.getMessage(), true);
        }
    }

    private void tampilkanPesan(String pesan, boolean error) {
        lblPesan.setText(pesan);
        lblPesan.getStyleClass().removeAll("error-label", "success-label");
        lblPesan.getStyleClass().add(error ? "error-label" : "success-label");
        lblPesan.setVisible(true);
        lblPesan.setManaged(true);
    }

    private void sembunyikanPesan() {
        lblPesan.setVisible(false);
        lblPesan.setManaged(false);
    }

    private static class BarisChecklistItem {
        final HBox row;
        final CheckBox checkBox;
        final Label statusLabel;

        BarisChecklistItem(HBox row, CheckBox checkBox, Label statusLabel) {
            this.row = row;
            this.checkBox = checkBox;
            this.statusLabel = statusLabel;
        }
    }
}
