package com.umahhewika.controller.housekeeping;

import com.umahhewika.App;
import com.umahhewika.dao.kamar.KamarDao;
import com.umahhewika.dao.kamar.KebersihanDao;
import com.umahhewika.dao.kamar.LaporanKerusakanDao;
import com.umahhewika.dao.kamar.TipeKamarDao;
import com.umahhewika.dao.pengguna.HousekeepingDao;
import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.kamar.Kamar;
import com.umahhewika.model.kamar.Kebersihan;
import com.umahhewika.model.kamar.LaporanKerusakan;
import com.umahhewika.model.kamar.TipeKamar;
import com.umahhewika.model.kamar.enums.StatusKamar;
import com.umahhewika.model.kamar.enums.StatusKebersihan;
import com.umahhewika.model.kamar.enums.StatusLaporanKerusakan;
import com.umahhewika.model.pengguna.Housekeeping;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.util.Session;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Controller Dashboard Housekeeping (Status Kamar).
 * Layar pantauan kondisi seluruh kamar secara real-time berdasarkan status.
 * Pengisian checklist kebersihan dilakukan di menu Kamar Checkout, bukan di layar ini.
 */
public class HousekeepingDashboardController {

    private static final DateTimeFormatter FORMAT_JAM =
            DateTimeFormatter.ofPattern("HH.mm", Locale.forLanguageTag("id-ID"));
    private static final DateTimeFormatter FORMAT_TANGGAL_PENDEK =
            DateTimeFormatter.ofPattern("dd MMM", Locale.forLanguageTag("id-ID"));
    private static final DateTimeFormatter FORMAT_DETAIL_WAKTU =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH.mm", Locale.forLanguageTag("id-ID"));

    private static final String STYLE_FILTER_AKTIF =
            "-fx-background-color: #5B3A28; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 13px; "
            + "-fx-background-radius: 999px; -fx-border-radius: 999px; -fx-padding: 8 18 8 18; -fx-cursor: hand;";
    private static final String STYLE_FILTER_NONAKTIF =
            "-fx-background-color: #FFFFFF; -fx-text-fill: #5C554D; -fx-border-color: #E6D7C3; -fx-font-size: 13px; "
            + "-fx-background-radius: 999px; -fx-border-radius: 999px; -fx-padding: 8 18 8 18; -fx-cursor: hand;";
    private static final String STYLE_AKSI_ROW =
            "-fx-background-color: #FFFFFF; -fx-text-fill: #5B3A28; -fx-border-color: #5B3A28; -fx-border-width: 1px; "
            + "-fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 8px; -fx-border-radius: 8px; "
            + "-fx-padding: 5 12 5 12; -fx-cursor: hand;";

    @FXML private SidebarHousekeepingController sidebarController;

    @FXML private TextField txtCariKamar;
    @FXML private ImageView imgAvatarTopbar;
    @FXML private Label lblNamaTopbar;
    @FXML private Label lblPeranTopbar;

    @FXML private Label lblSubjudul;
    @FXML private Label lblPesan;
    @FXML private Label lblStatTersedia;
    @FXML private Label lblStatDibersihkan;
    @FXML private Label lblStatTerisi;
    @FXML private Label lblStatRusak;
    @FXML private Label lblJumlahTampil;

    @FXML private Button btnFilterSemua;
    @FXML private Button btnFilterLantai1;
    @FXML private Button btnFilterLantai2;
    @FXML private Button btnFilterLantai3;
    @FXML private Button btnFilterLantai4;

    @FXML private TableView<BarisKamar> tblKamar;
    @FXML private TableColumn<BarisKamar, String> colKamar;
    @FXML private TableColumn<BarisKamar, String> colTipe;
    @FXML private TableColumn<BarisKamar, BarisKamar> colStatus;
    @FXML private TableColumn<BarisKamar, String> colPetugas;
    @FXML private TableColumn<BarisKamar, String> colUpdate;
    @FXML private TableColumn<BarisKamar, BarisKamar> colAksi;

    private final KamarDao kamarDao = new KamarDao();
    private final TipeKamarDao tipeKamarDao = new TipeKamarDao();
    private final KebersihanDao kebersihanDao = new KebersihanDao();
    private final LaporanKerusakanDao laporanKerusakanDao = new LaporanKerusakanDao();
    private final HousekeepingDao housekeepingDao = new HousekeepingDao();

    private final List<BarisKamar> semuaBaris = new ArrayList<>();
    private final Map<String, Image> cacheFotoTipe = new HashMap<>();

    private String filterLantaiAktif = null;

    @FXML
    public void initialize() {
        if (sidebarController != null) {
            sidebarController.setAktif("status-kamar");
        }

        imgAvatarTopbar.setClip(new Circle(18, 18, 18));
        muatTopbarPengguna();
        siapkanTabel();

        txtCariKamar.textProperty().addListener((obs, lama, baru) -> terapkanFilter());
        muatDataStatusKamar();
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
        Image image = muatGambarDariPath(pathFoto, "/com/umahhewika/images/foto_profil/staff.png");
        imgAvatarTopbar.setImage(image);
    }

    private Image muatGambarDariPath(String path, String fallbackResource) {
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

    private void siapkanTabel() {
        tblKamar.setSelectionModel(null);

        colKamar.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().nomorKamar));
        colKamar.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                BarisKamar baris = getTableRow().getItem();
                ImageView thumb = new ImageView(baris.thumbnail);
                thumb.setFitWidth(44);
                thumb.setFitHeight(30);
                thumb.setPreserveRatio(false);
                Rectangle clip = new Rectangle(44, 30);
                clip.setArcWidth(8);
                clip.setArcHeight(8);
                thumb.setClip(clip);

                Label lblNomor = new Label(baris.nomorKamar);
                lblNomor.setStyle("-fx-font-weight: bold; -fx-font-size: 13.5px; -fx-text-fill: #3D332B;");

                HBox box = new HBox(12, thumb, lblNomor);
                box.setAlignment(Pos.CENTER_LEFT);
                setText(null);
                setGraphic(box);
            }
        });

        colTipe.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().namaTipe));

        colStatus.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue()));
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BarisKamar item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                Label badge = buatBadgeStatus(item.labelStatus, item.badgeClass);
                HBox wrapper = new HBox(badge);
                wrapper.setAlignment(Pos.CENTER_LEFT);
                setText(null);
                setGraphic(wrapper);
            }
        });

        colPetugas.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().namaPetugas));
        colUpdate.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().infoUpdate));

        colAksi.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue()));
        colAksi.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BarisKamar item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                Button btnAksi = new Button(labelAksiUntuk(item.kamar.getStatus()));
                btnAksi.setStyle(STYLE_AKSI_ROW);
                btnAksi.setOnAction(e -> tanganiAksiBaris(item));

                HBox wrapper = new HBox(btnAksi);
                wrapper.setAlignment(Pos.CENTER_LEFT);
                setText(null);
                setGraphic(wrapper);
            }
        });
    }

    private Label buatBadgeStatus(String teks, String styleClassStatus) {
        Region dot = new Region();
        dot.getStyleClass().add("badge-dot");

        Label badge = new Label(teks, dot);
        badge.getStyleClass().addAll("badge", styleClassStatus);
        return badge;
    }

    private String labelAksiUntuk(StatusKamar status) {
        if (status == StatusKamar.PERLU_DIBERSIHKAN) {
            return "Kamar Checkout";
        }
        if (status == StatusKamar.RUSAK) {
            return "Laporan Rusak";
        }
        return "Detail Kamar";
    }

    private void tanganiAksiBaris(BarisKamar baris) {
        StatusKamar status = baris.kamar.getStatus();
        if (status == StatusKamar.PERLU_DIBERSIHKAN) {
            pindahHalaman("housekeeping/kamar-checkout");
            return;
        }
        if (status == StatusKamar.RUSAK) {
            pindahHalaman("housekeeping/laporan-kerusakan");
            return;
        }
        tampilkanDetailPantauan(baris);
    }

    private void pindahHalaman(String fxml) {
        try {
            App.setRoot(fxml);
        } catch (IOException e) {
            tampilkanPesan("Gagal membuka halaman " + fxml + ": " + e.getMessage(), true);
        }
    }

    private void tampilkanDetailPantauan(BarisKamar baris) {
        NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        rupiah.setMaximumFractionDigits(0);
        String hargaText = baris.hargaDasar != null ? rupiah.format(baris.hargaDasar) : "-";
        String waktuText = baris.waktuTerakhir != null ? baris.waktuTerakhir.format(FORMAT_DETAIL_WAKTU) : "-";
        String catatan = baris.catatanLengkap != null && !baris.catatanLengkap.isBlank()
                ? baris.catatanLengkap
                : "-";

        Alert info = new Alert(Alert.AlertType.INFORMATION);
        info.setTitle("Detail Pantauan Kamar");
        info.setHeaderText("Kamar " + baris.nomorKamar + " (" + baris.namaTipe + ")");
        info.setContentText(
                "Status         : " + baris.labelStatus + "\n"
                + "Tarif Dasar    : " + hargaText + " / malam\n"
                + "Petugas Terakhir: " + baris.namaPetugas + "\n"
                + "Pembaruan      : " + waktuText + "\n"
                + "Catatan        : " + catatan + "\n\n"
                + "Catatan: Layar ini bersifat pantauan. Pengisian checklist dilakukan melalui menu Kamar Checkout."
        );
        info.showAndWait();
    }

    private void muatDataStatusKamar() {
        sembunyikanPesan();
        semuaBaris.clear();

        try {
            List<Kamar> daftarKamar = kamarDao.findAll();
            Map<Long, TipeKamar> mapTipe = buatMapTipeKamar(tipeKamarDao.findAll());
            Map<Long, String> mapPetugas = buatMapPetugasHousekeeping(housekeepingDao.findAll());
            Map<Long, LaporanKerusakan> mapLaporanAktif = buatMapLaporanAktif(laporanKerusakanDao.findAll());

            int countTersedia = 0;
            int countDibersihkan = 0;
            int countTerisi = 0;
            int countRusak = 0;

            for (Kamar kamar : daftarKamar) {
                StatusKamar status = kamar.getStatus();
                if (status == StatusKamar.TERSEDIA) {
                    countTersedia++;
                } else if (status == StatusKamar.PERLU_DIBERSIHKAN) {
                    countDibersihkan++;
                } else if (status == StatusKamar.TERISI) {
                    countTerisi++;
                } else if (status == StatusKamar.RUSAK) {
                    countRusak++;
                }

                TipeKamar tipe = mapTipe.get(kamar.getIdTipeKamar());
                Kebersihan kebersihanTerakhir = ambilKebersihanTerakhir(kamar.getIdKamar());
                LaporanKerusakan laporanAktif = mapLaporanAktif.get(kamar.getIdKamar());

                semuaBaris.add(bangunBarisKamar(kamar, tipe, kebersihanTerakhir, laporanAktif, mapPetugas));
            }

            lblStatTersedia.setText(String.valueOf(countTersedia));
            lblStatDibersihkan.setText(String.valueOf(countDibersihkan));
            lblStatTerisi.setText(String.valueOf(countTerisi));
            lblStatRusak.setText(String.valueOf(countRusak));
            lblSubjudul.setText("Pantau kondisi " + daftarKamar.size() + " kamar secara real-time.");

            perbaruiGayaFilterLantai();
            terapkanFilter();
        } catch (SQLException e) {
            tampilkanPesan("Gagal memuat status kamar dari database: " + e.getMessage(), true);
        }
    }

    private Kebersihan ambilKebersihanTerakhir(long idKamar) throws SQLException {
        try {
            return kebersihanDao.findLatestByIdKamar(idKamar);
        } catch (DataTidakDitemukanException e) {
            return null;
        }
    }

    private Map<Long, TipeKamar> buatMapTipeKamar(List<TipeKamar> daftar) {
        Map<Long, TipeKamar> map = new HashMap<>();
        for (TipeKamar tipe : daftar) {
            map.put(tipe.getIdTipeKamar(), tipe);
        }
        return map;
    }

    private Map<Long, String> buatMapPetugasHousekeeping(List<Housekeeping> daftar) {
        Map<Long, String> map = new HashMap<>();
        for (Housekeeping hk : daftar) {
            if (hk.getNamaLengkap() != null && !hk.getNamaLengkap().isBlank()) {
                map.put(hk.getIdHousekeeping(), hk.getNamaLengkap());
            }
        }
        return map;
    }

    private Map<Long, LaporanKerusakan> buatMapLaporanAktif(List<LaporanKerusakan> daftar) {
        Map<Long, LaporanKerusakan> map = new HashMap<>();
        for (LaporanKerusakan laporan : daftar) {
            if (laporan.getStatus() != StatusLaporanKerusakan.SELESAI) {
                map.putIfAbsent(laporan.getIdKamar(), laporan);
            }
        }
        return map;
    }

    private BarisKamar bangunBarisKamar(Kamar kamar, TipeKamar tipe, Kebersihan kebersihan,
                                        LaporanKerusakan laporanAktif, Map<Long, String> mapPetugas) {
        String nomor = kamar.getNomorKamar() != null ? kamar.getNomorKamar() : "-";
        String namaTipe = tipe != null && tipe.getNamaTipe() != null ? tipe.getNamaTipe() : "-";
        BigDecimal hargaDasar = tipe != null ? tipe.getHargaDasar() : null;
        Image thumb = ambilThumbnailKamar(tipe, namaTipe);

        String badgeClass = tentukanBadgeClass(kamar.getStatus());
        String labelStatus = tentukanLabelStatus(kamar.getStatus(), kebersihan);

        String namaPetugas = "—";
        if (kebersihan != null && mapPetugas.containsKey(kebersihan.getIdHousekeeping())) {
            namaPetugas = mapPetugas.get(kebersihan.getIdHousekeeping());
        } else if (laporanAktif != null && mapPetugas.containsKey(laporanAktif.getIdHousekeeping())) {
            namaPetugas = mapPetugas.get(laporanAktif.getIdHousekeeping());
        }

        LocalDateTime waktuTerakhir = kebersihan != null && kebersihan.getUpdatedAt() != null
                ? kebersihan.getUpdatedAt()
                : kamar.getUpdatedAt();

        String infoUpdate = formatWaktuUpdate(waktuTerakhir);
        String catatanLengkap = kamar.getKeterangan();
        if (kamar.getStatus() == StatusKamar.RUSAK) {
            if (laporanAktif != null && laporanAktif.getDeskripsi() != null && !laporanAktif.getDeskripsi().isBlank()) {
                infoUpdate = ringkasTeks(laporanAktif.getDeskripsi(), 26);
                catatanLengkap = laporanAktif.getDeskripsi();
            } else if (kamar.getKeterangan() != null && !kamar.getKeterangan().isBlank()) {
                infoUpdate = ringkasTeks(kamar.getKeterangan(), 26);
            }
        }

        return new BarisKamar(kamar, nomor, namaTipe, hargaDasar, thumb,
                labelStatus, badgeClass, namaPetugas, infoUpdate, catatanLengkap, waktuTerakhir);
    }

    private String tentukanBadgeClass(StatusKamar status) {
        if (status == null) {
            return "badge-tersedia";
        }
        return switch (status) {
            case TERSEDIA -> "badge-tersedia";
            case PERLU_DIBERSIHKAN -> "badge-dibersihkan";
            case TERISI -> "badge-terisi";
            case RUSAK -> "badge-rusak";
        };
    }

    private String tentukanLabelStatus(StatusKamar status, Kebersihan kebersihan) {
        if (status == null) {
            return "-";
        }
        if (status == StatusKamar.PERLU_DIBERSIHKAN
                && kebersihan != null
                && kebersihan.getStatus() == StatusKebersihan.DIBERSIHKAN) {
            return "Dibersihkan";
        }
        return switch (status) {
            case TERSEDIA -> "Tersedia";
            case PERLU_DIBERSIHKAN -> "Perlu Dibersihkan";
            case TERISI -> "Terisi";
            case RUSAK -> "Rusak";
        };
    }

    private Image ambilThumbnailKamar(TipeKamar tipe, String namaTipe) {
        String key = (tipe != null && tipe.getFoto() != null && !tipe.getFoto().isBlank())
                ? tipe.getFoto()
                : defaultFotoUntukTipe(namaTipe);

        return cacheFotoTipe.computeIfAbsent(key, k ->
                muatGambarDariPath(k, "/com/umahhewika/images/kamar/standard.png"));
    }

    private String defaultFotoUntukTipe(String namaTipe) {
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

    private String formatWaktuUpdate(LocalDateTime waktu) {
        if (waktu == null) {
            return "—";
        }
        if (waktu.toLocalDate().equals(LocalDate.now())) {
            return waktu.format(FORMAT_JAM);
        }
        return waktu.format(FORMAT_TANGGAL_PENDEK);
    }

    private String ringkasTeks(String teks, int maxLen) {
        if (teks == null) {
            return "—";
        }
        String rapi = teks.trim().replaceAll("\\s+", " ");
        if (rapi.length() <= maxLen) {
            return rapi;
        }
        return rapi.substring(0, maxLen - 1) + "…";
    }

    private void terapkanFilter() {
        String kataKunci = txtCariKamar.getText() == null
                ? ""
                : txtCariKamar.getText().trim().toLowerCase(Locale.ROOT);

        List<BarisKamar> tersaring = new ArrayList<>();
        for (BarisKamar baris : semuaBaris) {
            boolean cocokLantai = filterLantaiAktif == null
                    || baris.nomorKamar.startsWith(filterLantaiAktif);
            if (!cocokLantai) {
                continue;
            }
            if (kataKunci.isEmpty() || cocokKataKunci(baris, kataKunci)) {
                tersaring.add(baris);
            }
        }

        tblKamar.setItems(FXCollections.observableArrayList(tersaring));
        lblJumlahTampil.setText(tersaring.size() + " kamar ditampilkan");
    }

    private boolean cocokKataKunci(BarisKamar baris, String kataKunci) {
        return baris.nomorKamar.toLowerCase(Locale.ROOT).contains(kataKunci)
                || baris.namaTipe.toLowerCase(Locale.ROOT).contains(kataKunci)
                || baris.labelStatus.toLowerCase(Locale.ROOT).contains(kataKunci)
                || baris.namaPetugas.toLowerCase(Locale.ROOT).contains(kataKunci)
                || baris.infoUpdate.toLowerCase(Locale.ROOT).contains(kataKunci);
    }

    private void pilihLantai(String prefixLantai) {
        this.filterLantaiAktif = prefixLantai;
        perbaruiGayaFilterLantai();
        terapkanFilter();
    }

    private void perbaruiGayaFilterLantai() {
        btnFilterSemua.setStyle(filterLantaiAktif == null ? STYLE_FILTER_AKTIF : STYLE_FILTER_NONAKTIF);
        btnFilterLantai1.setStyle("1".equals(filterLantaiAktif) ? STYLE_FILTER_AKTIF : STYLE_FILTER_NONAKTIF);
        btnFilterLantai2.setStyle("2".equals(filterLantaiAktif) ? STYLE_FILTER_AKTIF : STYLE_FILTER_NONAKTIF);
        btnFilterLantai3.setStyle("3".equals(filterLantaiAktif) ? STYLE_FILTER_AKTIF : STYLE_FILTER_NONAKTIF);
        btnFilterLantai4.setStyle("4".equals(filterLantaiAktif) ? STYLE_FILTER_AKTIF : STYLE_FILTER_NONAKTIF);
    }

    @FXML
    private void handleFilterSemua() {
        pilihLantai(null);
    }

    @FXML
    private void handleFilterLantai1() {
        pilihLantai("1");
    }

    @FXML
    private void handleFilterLantai2() {
        pilihLantai("2");
    }

    @FXML
    private void handleFilterLantai3() {
        pilihLantai("3");
    }

    @FXML
    private void handleFilterLantai4() {
        pilihLantai("4");
    }

    @FXML
    private void handleLihatSemua() {
        txtCariKamar.clear();
        pilihLantai(null);
    }

    @FXML
    private void handleRefresh() {
        muatDataStatusKamar();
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

    /**
     * Model baris tabel pantauan status kamar.
     */
    public static class BarisKamar {
        final Kamar kamar;
        final String nomorKamar;
        final String namaTipe;
        final BigDecimal hargaDasar;
        final Image thumbnail;
        final String labelStatus;
        final String badgeClass;
        final String namaPetugas;
        final String infoUpdate;
        final String catatanLengkap;
        final LocalDateTime waktuTerakhir;

        BarisKamar(Kamar kamar, String nomorKamar, String namaTipe, BigDecimal hargaDasar, Image thumbnail,
                   String labelStatus, String badgeClass, String namaPetugas, String infoUpdate,
                   String catatanLengkap, LocalDateTime waktuTerakhir) {
            this.kamar = kamar;
            this.nomorKamar = nomorKamar;
            this.namaTipe = namaTipe;
            this.hargaDasar = hargaDasar;
            this.thumbnail = thumbnail;
            this.labelStatus = labelStatus;
            this.badgeClass = badgeClass;
            this.namaPetugas = namaPetugas;
            this.infoUpdate = infoUpdate;
            this.catatanLengkap = catatanLengkap;
            this.waktuTerakhir = waktuTerakhir;
        }
    }
}
