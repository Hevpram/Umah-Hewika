package com.umahhewika.controller.resepsionis;

import com.umahhewika.dao.kamar.KamarDao;
import com.umahhewika.dao.kamar.TipeKamarDao;
import com.umahhewika.dao.pengguna.TamuDao;
import com.umahhewika.dao.reservasi.DetailReservasiDao;
import com.umahhewika.dao.reservasi.ReservasiDao;
import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.exception.ValidasiException;
import com.umahhewika.model.kamar.Kamar;
import com.umahhewika.model.kamar.TipeKamar;
import com.umahhewika.model.kamar.enums.StatusKamar;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.model.pengguna.Tamu;
import com.umahhewika.model.reservasi.DetailReservasi;
import com.umahhewika.model.reservasi.Reservasi;
import com.umahhewika.model.reservasi.enums.StatusReservasi;
import com.umahhewika.util.Session;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.util.StringConverter;

import java.io.File;
import java.net.URL;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Controller Dashboard Resepsionis (Ketersediaan Kamar):
 * menampilkan ringkasan status kamar, denah grid nomor kamar beserta info tamu check-in,
 * dan form Pindah Kamar di sisi kanan.
 */
public class ResepsionisDashboardController {

    private static final DateTimeFormatter FORMAT_TANGGAL_PENDEK =
            DateTimeFormatter.ofPattern("dd MMM", Locale.forLanguageTag("id-ID"));

    @FXML private SidebarResepsionisController sidebarController;

    @FXML private TextField txtCariKamar;
    @FXML private ImageView imgAvatarTopbar;
    @FXML private Label lblNamaTopbar;
    @FXML private Label lblPeranTopbar;

    @FXML private Label lblPesan;
    @FXML private Label lblStatTersedia;
    @FXML private Label lblStatTerisi;
    @FXML private Label lblStatDibersihkan;
    @FXML private Label lblStatRusak;
    @FXML private Label lblTotalKamar;

    @FXML private Button chipSemua;
    @FXML private Button chipTersedia;
    @FXML private Button chipTerisi;
    @FXML private Button chipDibersihkan;
    @FXML private Button chipRusak;

    @FXML private FlowPane gridKamar;

    @FXML private ComboBox<ReservasiKamarItem> cbReservasiAsal;
    @FXML private Label lblKamarAsalDetail;
    @FXML private ComboBox<Kamar> cbKamarTujuan;
    @FXML private Button btnPindahKamar;

    private final KamarDao kamarDao = new KamarDao();
    private final TipeKamarDao tipeKamarDao = new TipeKamarDao();
    private final ReservasiDao reservasiDao = new ReservasiDao();
    private final DetailReservasiDao detailReservasiDao = new DetailReservasiDao();
    private final TamuDao tamuDao = new TamuDao();

    private final List<Kamar> semuaKamar = new ArrayList<>();
    private final Map<Long, TipeKamar> mapTipeKamar = new HashMap<>();
    private final Map<Long, ReservasiKamarItem> mapPenghuniCheckIn = new HashMap<>();
    private final Map<Long, ReservasiKamarItem> mapDipesan = new HashMap<>();
    private final List<ReservasiKamarItem> daftarReservasiAktif = new ArrayList<>();

    private StatusKamar filterStatusAktif = null;

    @FXML
    public void initialize() {
        if (sidebarController != null) {
            sidebarController.setAktif("ketersediaan");
        }

        imgAvatarTopbar.setClip(new Circle(18, 18, 18));
        muatTopbarPengguna();
        siapkanComboPindahKamar();

        txtCariKamar.textProperty().addListener((obs, lama, baru) -> renderGridKamar());
        muatDataDashboard();
    }

    private void muatTopbarPengguna() {
        Pengguna user = Session.getUser();
        if (user != null) {
            lblNamaTopbar.setText(user.getNamaLengkap() != null ? user.getNamaLengkap() : "Resepsionis");
            lblPeranTopbar.setText(user.getRoleLabel());
            muatAvatar(user.getFotoProfil());
        } else {
            lblNamaTopbar.setText("Resepsionis");
            lblPeranTopbar.setText("Resepsionis");
            muatAvatar(null);
        }
    }

    private void muatAvatar(String pathFoto) {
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
            URL fallback = getClass().getResource("/com/umahhewika/images/foto_profil/staff.png");
            if (fallback != null) {
                image = new Image(fallback.toExternalForm());
            }
        }
        imgAvatarTopbar.setImage(image);
    }

    private void siapkanComboPindahKamar() {
        cbReservasiAsal.setConverter(new StringConverter<>() {
            @Override
            public String toString(ReservasiKamarItem item) {
                if (item == null) {
                    return "";
                }
                return "Kamar " + item.nomorKamar() + " • " + item.namaTamu() + " (" + item.kodeReservasi() + ")";
            }

            @Override
            public ReservasiKamarItem fromString(String string) {
                return null;
            }
        });

        cbKamarTujuan.setConverter(new StringConverter<>() {
            @Override
            public String toString(Kamar kamar) {
                if (kamar == null) {
                    return "";
                }
                TipeKamar tipe = mapTipeKamar.get(kamar.getIdTipeKamar());
                String namaTipe = tipe != null ? tipe.getNamaTipe() : "Kamar";
                return "Kamar " + kamar.getNomorKamar() + " • " + namaTipe + " (Tersedia)";
            }

            @Override
            public Kamar fromString(String string) {
                return null;
            }
        });

        cbReservasiAsal.valueProperty().addListener((obs, lama, baru) -> perbaruiDetailKamarAsal(baru));
    }

    private void muatDataDashboard() {
        semuaKamar.clear();
        mapTipeKamar.clear();
        mapPenghuniCheckIn.clear();
        mapDipesan.clear();
        daftarReservasiAktif.clear();

        try {
            for (TipeKamar tipe : tipeKamarDao.findAll()) {
                mapTipeKamar.put(tipe.getIdTipeKamar(), tipe);
            }
            semuaKamar.addAll(kamarDao.findAll());

            muatReservasiAktif(StatusReservasi.CHECK_IN, mapPenghuniCheckIn, true);
            muatReservasiAktif(StatusReservasi.DIKONFIRMASI, mapDipesan, true);

            perbaruiRingkasanStatus();
            perbaruiDaftarPindahKamar();
            renderGridKamar();
        } catch (SQLException e) {
            tampilkanError("Gagal memuat data ketersediaan kamar: " + e.getMessage());
        }
    }

    private void muatReservasiAktif(StatusReservasi status, Map<Long, ReservasiKamarItem> targetMap,
                                    boolean masukkanKePindah) throws SQLException {
        Map<Long, Kamar> mapKamarById = new HashMap<>();
        for (Kamar k : semuaKamar) {
            mapKamarById.put(k.getIdKamar(), k);
        }

        for (Reservasi r : reservasiDao.findByStatus(status)) {
            String namaTamu = ambilNamaTamu(r.getIdTamu());
            for (DetailReservasi detail : detailReservasiDao.findByIdReservasi(r.getIdReservasi())) {
                if (detail.getIdKamar() == null) {
                    continue;
                }
                Kamar kamar = mapKamarById.get(detail.getIdKamar());
                String nomorKamar = kamar != null ? kamar.getNomorKamar() : "#" + detail.getIdKamar();
                TipeKamar tipe = kamar != null ? mapTipeKamar.get(kamar.getIdTipeKamar()) : null;
                String namaTipe = tipe != null ? tipe.getNamaTipe() : "-";

                ReservasiKamarItem item = new ReservasiKamarItem(
                        r, detail, detail.getIdKamar(), nomorKamar, namaTipe, namaTamu
                );
                targetMap.putIfAbsent(detail.getIdKamar(), item);
                if (masukkanKePindah) {
                    daftarReservasiAktif.add(item);
                }
            }
        }
    }

    private String ambilNamaTamu(long idTamu) {
        try {
            Tamu tamu = tamuDao.findById(idTamu);
            return tamu.getNamaLengkap() != null ? tamu.getNamaLengkap() : "Tamu #" + idTamu;
        } catch (SQLException | DataTidakDitemukanException e) {
            return "Tamu #" + idTamu;
        }
    }

    private void perbaruiRingkasanStatus() {
        int tersedia = 0;
        int terisi = 0;
        int dibersihkan = 0;
        int rusak = 0;

        for (Kamar k : semuaKamar) {
            if (k.getStatus() == null) {
                continue;
            }
            switch (k.getStatus()) {
                case TERSEDIA -> tersedia++;
                case TERISI -> terisi++;
                case PERLU_DIBERSIHKAN -> dibersihkan++;
                case RUSAK -> rusak++;
            }
        }

        lblStatTersedia.setText(String.valueOf(tersedia));
        lblStatTerisi.setText(String.valueOf(terisi));
        lblStatDibersihkan.setText(String.valueOf(dibersihkan));
        lblStatRusak.setText(String.valueOf(rusak));
        lblTotalKamar.setText(semuaKamar.size() + " kamar");

        chipTersedia.setText("Tersedia · " + tersedia);
        chipTerisi.setText("Terisi · " + terisi);
        chipDibersihkan.setText("Dibersihkan · " + dibersihkan);
        chipRusak.setText("Rusak · " + rusak);
    }

    private void perbaruiDaftarPindahKamar() {
        cbReservasiAsal.setItems(FXCollections.observableArrayList(daftarReservasiAktif));
        if (!daftarReservasiAktif.isEmpty()) {
            cbReservasiAsal.getSelectionModel().selectFirst();
        } else {
            cbReservasiAsal.setValue(null);
            perbaruiDetailKamarAsal(null);
        }
    }

    private void perbaruiDetailKamarAsal(ReservasiKamarItem item) {
        if (item == null) {
            lblKamarAsalDetail.setText("Belum ada reservasi check-in atau dikonfirmasi yang dipilih.");
            cbKamarTujuan.setItems(FXCollections.observableArrayList());
            return;
        }

        String checkinStr = item.reservasi().getTanggalCheckin() != null
                ? item.reservasi().getTanggalCheckin().format(FORMAT_TANGGAL_PENDEK) : "-";
        String checkoutStr = item.reservasi().getTanggalCheckout() != null
                ? item.reservasi().getTanggalCheckout().format(FORMAT_TANGGAL_PENDEK) : "-";
        String statusStr = item.reservasi().getStatus() == StatusReservasi.CHECK_IN ? "Check-in" : "Dikonfirmasi";

        lblKamarAsalDetail.setText(
                "Kamar " + item.nomorKamar() + " (" + item.namaTipe() + ")\n"
                        + "Tamu: " + item.namaTamu() + " • " + statusStr + "\n"
                        + "Kode: " + item.kodeReservasi() + " (" + checkinStr + " – " + checkoutStr + ")"
        );

        try {
            List<Kamar> kandidat = kamarDao.findTersedia(
                    item.reservasi().getTanggalCheckin(),
                    item.reservasi().getTanggalCheckout()
            );
            kandidat.removeIf(k -> k.getIdKamar() == item.idKamar());
            cbKamarTujuan.setItems(FXCollections.observableArrayList(kandidat));
            if (!kandidat.isEmpty()) {
                cbKamarTujuan.getSelectionModel().selectFirst();
            } else {
                cbKamarTujuan.setValue(null);
            }
        } catch (SQLException e) {
            tampilkanError("Gagal memuat daftar kamar tujuan tersedia: " + e.getMessage());
        }
    }

    private void renderGridKamar() {
        gridKamar.getChildren().clear();
        String kata = txtCariKamar.getText() == null ? "" : txtCariKamar.getText().trim().toLowerCase(Locale.ROOT);

        for (Kamar kamar : semuaKamar) {
            if (filterStatusAktif != null && kamar.getStatus() != filterStatusAktif) {
                continue;
            }

            TipeKamar tipe = mapTipeKamar.get(kamar.getIdTipeKamar());
            String namaTipe = tipe != null ? tipe.getNamaTipe() : "-";
            ReservasiKamarItem penghuni = mapPenghuniCheckIn.get(kamar.getIdKamar());
            ReservasiKamarItem pemesan = mapDipesan.get(kamar.getIdKamar());

            if (!kata.isEmpty()) {
                boolean cocokNomor = kamar.getNomorKamar() != null
                        && kamar.getNomorKamar().toLowerCase(Locale.ROOT).contains(kata);
                boolean cocokTipe = namaTipe.toLowerCase(Locale.ROOT).contains(kata);
                boolean cocokTamu = (penghuni != null && penghuni.namaTamu().toLowerCase(Locale.ROOT).contains(kata))
                        || (pemesan != null && pemesan.namaTamu().toLowerCase(Locale.ROOT).contains(kata));
                if (!cocokNomor && !cocokTipe && !cocokTamu) {
                    continue;
                }
            }

            gridKamar.getChildren().add(buatKartuKamar(kamar, namaTipe, penghuni, pemesan));
        }
    }

    private VBox buatKartuKamar(Kamar kamar, String namaTipe,
                                ReservasiKamarItem penghuni, ReservasiKamarItem pemesan) {
        StatusKamar status = kamar.getStatus() != null ? kamar.getStatus() : StatusKamar.TERSEDIA;
        String warnaAksen = warnaBorderStatus(status);

        VBox kartu = new VBox(12.0);
        kartu.setPrefWidth(196.0);
        kartu.setMinHeight(156.0);
        kartu.setStyle("-fx-background-color: #FFFFFF;"
                + " -fx-border-color: " + warnaAksen + ";"
                + " -fx-border-width: 1 1 1 4;"
                + " -fx-border-radius: 12px;"
                + " -fx-background-radius: 12px;"
                + " -fx-padding: 18 16 14 18;"
                + " -fx-cursor: hand;");

        HBox header = new HBox(8.0);
        header.setAlignment(Pos.CENTER_LEFT);
        Label lblNomor = new Label(kamar.getNomorKamar());
        lblNomor.setStyle("-fx-font-family: 'Cormorant Garamond'; -fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #3D332B;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label lblTipe = new Label(namaTipe);
        lblTipe.setStyle("-fx-font-size: 12px; -fx-text-fill: #5C554D;");
        header.getChildren().addAll(lblNomor, spacer, lblTipe);

        Label badge = new Label(labelStatus(status));
        badge.getStyleClass().addAll("badge", badgeClassStatus(status));

        String infoTeks = tentukanInfoKartu(kamar, status, penghuni, pemesan);
        Label lblInfo = new Label(infoTeks);
        lblInfo.setWrapText(true);
        lblInfo.setStyle("-fx-font-size: 12px; -fx-text-fill: #5C554D;");

        kartu.getChildren().addAll(header, badge, lblInfo);

        kartu.setOnMouseClicked(e -> {
            if (penghuni != null) {
                cbReservasiAsal.setValue(penghuni);
            } else if (pemesan != null) {
                cbReservasiAsal.setValue(pemesan);
            } else if (status == StatusKamar.TERSEDIA && cbReservasiAsal.getValue() != null) {
                for (Kamar kandidat : cbKamarTujuan.getItems()) {
                    if (kandidat.getIdKamar() == kamar.getIdKamar()) {
                        cbKamarTujuan.setValue(kandidat);
                        break;
                    }
                }
            }
        });

        return kartu;
    }

    private String tentukanInfoKartu(Kamar kamar, StatusKamar status,
                                     ReservasiKamarItem penghuni, ReservasiKamarItem pemesan) {
        if (status == StatusKamar.TERISI) {
            if (penghuni != null) {
                String tglKeluar = penghuni.reservasi().getTanggalCheckout() != null
                        ? penghuni.reservasi().getTanggalCheckout().format(FORMAT_TANGGAL_PENDEK) : "-";
                return penghuni.namaTamu() + " · s/d " + tglKeluar;
            }
            return "Kamar sedang terisi";
        }
        if (status == StatusKamar.PERLU_DIBERSIHKAN) {
            return "Menunggu dibersihkan housekeeping";
        }
        if (status == StatusKamar.RUSAK) {
            return kamar.getKeterangan() != null && !kamar.getKeterangan().isBlank()
                    ? kamar.getKeterangan() : "Sedang rusak / perbaikan";
        }
        if (pemesan != null) {
            String tglMasuk = pemesan.reservasi().getTanggalCheckin() != null
                    ? pemesan.reservasi().getTanggalCheckin().format(FORMAT_TANGGAL_PENDEK) : "-";
            return "Dipesan: " + pemesan.namaTamu() + " · " + tglMasuk;
        }
        return "Siap ditempati";
    }

    @FXML
    private void handlePindahKamar() {
        sembunyikanPesan();
        try {
            ReservasiKamarItem asal = cbReservasiAsal.getValue();
            Kamar tujuan = cbKamarTujuan.getValue();
            if (asal == null) {
                throw new ValidasiException("Pilih reservasi atau kamar asal terlebih dahulu.");
            }
            if (tujuan == null) {
                throw new ValidasiException("Pilih kamar tujuan yang tersedia terlebih dahulu.");
            }
            if (tujuan.getIdKamar() == asal.idKamar()) {
                throw new ValidasiException("Kamar tujuan harus berbeda dari kamar saat ini.");
            }

            detailReservasiDao.assignKamar(asal.detail().getIdDetailReservasi(), tujuan.getIdKamar());

            if (asal.reservasi().getStatus() == StatusReservasi.CHECK_IN) {
                kamarDao.updateStatus(asal.idKamar(), StatusKamar.PERLU_DIBERSIHKAN);
                kamarDao.updateStatus(tujuan.getIdKamar(), StatusKamar.TERISI);
            }

            String pesan = "Berhasil memindahkan " + asal.namaTamu()
                    + " dari Kamar " + asal.nomorKamar()
                    + " ke Kamar " + tujuan.getNomorKamar() + ".";
            muatDataDashboard();
            tampilkanSukses(pesan);
        } catch (ValidasiException | SQLException e) {
            tampilkanError("Gagal memindahkan kamar: " + e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        sembunyikanPesan();
        muatDataDashboard();
    }

    @FXML private void filterSemua() { setFilterStatus(null); }
    @FXML private void filterTersedia() { setFilterStatus(StatusKamar.TERSEDIA); }
    @FXML private void filterTerisi() { setFilterStatus(StatusKamar.TERISI); }
    @FXML private void filterDibersihkan() { setFilterStatus(StatusKamar.PERLU_DIBERSIHKAN); }
    @FXML private void filterRusak() { setFilterStatus(StatusKamar.RUSAK); }

    private void setFilterStatus(StatusKamar status) {
        this.filterStatusAktif = status;
        renderGridKamar();
    }

    private String warnaBorderStatus(StatusKamar status) {
        return switch (status) {
            case TERSEDIA -> "#4A6B4A";
            case TERISI -> "#5B3A28";
            case PERLU_DIBERSIHKAN -> "#3F6478";
            case RUSAK -> "#A3402F";
        };
    }

    private String badgeClassStatus(StatusKamar status) {
        return switch (status) {
            case TERSEDIA -> "badge-tersedia";
            case TERISI -> "badge-terisi";
            case PERLU_DIBERSIHKAN -> "badge-dibersihkan";
            case RUSAK -> "badge-rusak";
        };
    }

    private String labelStatus(StatusKamar status) {
        return switch (status) {
            case TERSEDIA -> "Tersedia";
            case TERISI -> "Terisi";
            case PERLU_DIBERSIHKAN -> "Dibersihkan";
            case RUSAK -> "Rusak";
        };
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

    /**
     * Item gabungan reservasi + detail + nomor kamar untuk denah dan form Pindah Kamar.
     */
    public static class ReservasiKamarItem {
        private final Reservasi reservasi;
        private final DetailReservasi detail;
        private final long idKamar;
        private final String nomorKamar;
        private final String namaTipe;
        private final String namaTamu;

        public ReservasiKamarItem(Reservasi reservasi, DetailReservasi detail, long idKamar,
                                  String nomorKamar, String namaTipe, String namaTamu) {
            this.reservasi = reservasi;
            this.detail = detail;
            this.idKamar = idKamar;
            this.nomorKamar = nomorKamar;
            this.namaTipe = namaTipe;
            this.namaTamu = namaTamu;
        }

        public Reservasi reservasi() {
            return reservasi;
        }

        public DetailReservasi detail() {
            return detail;
        }

        public long idKamar() {
            return idKamar;
        }

        public String nomorKamar() {
            return nomorKamar;
        }

        public String namaTipe() {
            return namaTipe;
        }

        public String namaTamu() {
            return namaTamu;
        }

        public String kodeReservasi() {
            return reservasi.getKodeReservasi();
        }
    }
}
