package com.umahhewika.controller.housekeeping;

import com.umahhewika.App;
import com.umahhewika.dao.kamar.KamarDao;
import com.umahhewika.dao.kamar.KebersihanDao;
import com.umahhewika.dao.kamar.TipeKamarDao;
import com.umahhewika.dao.pengguna.HousekeepingDao;
import com.umahhewika.dao.pengguna.TamuDao;
import com.umahhewika.dao.reservasi.DetailReservasiDao;
import com.umahhewika.dao.reservasi.ReservasiDao;
import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.kamar.Kamar;
import com.umahhewika.model.kamar.Kebersihan;
import com.umahhewika.model.kamar.TipeKamar;
import com.umahhewika.model.kamar.enums.StatusKamar;
import com.umahhewika.model.kamar.enums.StatusKebersihan;
import com.umahhewika.model.pengguna.Housekeeping;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.model.pengguna.Tamu;
import com.umahhewika.model.reservasi.DetailReservasi;
import com.umahhewika.model.reservasi.Reservasi;
import com.umahhewika.model.reservasi.enums.StatusReservasi;
import com.umahhewika.util.Session;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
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
import java.net.URL;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Controller Kamar Checkout (Housekeeping).
 * Menampilkan daftar kamar berstatus perlu_dibersihkan beserta info reservasi terakhir dan lama menunggu.
 * Tombol Mulai Bersihkan membuat/membuka sesi Kebersihan lalu berpindah ke layar Checklist.
 */
public class HousekeepingKamarCheckoutController {

    private static final DateTimeFormatter FORMAT_JAM =
            DateTimeFormatter.ofPattern("HH.mm", Locale.forLanguageTag("id-ID"));
    private static final DateTimeFormatter FORMAT_TANGGAL_PENDEK =
            DateTimeFormatter.ofPattern("dd MMM", Locale.forLanguageTag("id-ID"));

    private static final String STYLE_BTN_MULAI =
            "-fx-background-color: #E3EDE1; -fx-text-fill: #3B6E4C; -fx-border-color: #9CC097; -fx-border-width: 1px; "
            + "-fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 8px; -fx-border-radius: 8px; "
            + "-fx-padding: 5 12 5 12; -fx-cursor: hand;";
    private static final String STYLE_BTN_LIHAT =
            "-fx-background-color: #FFFFFF; -fx-text-fill: #3D332B; -fx-border-color: #D2C3B0; -fx-border-width: 1px; "
            + "-fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 8px; -fx-border-radius: 8px; "
            + "-fx-padding: 5 12 5 12; -fx-cursor: hand;";

    @FXML private SidebarHousekeepingController sidebarController;

    @FXML private TextField txtCariCheckout;
    @FXML private ImageView imgAvatarTopbar;
    @FXML private Label lblNamaTopbar;
    @FXML private Label lblPeranTopbar;
    @FXML private Label lblPesan;

    @FXML private Label lblStatTotal;
    @FXML private Label lblStatMenunggu;
    @FXML private Label lblStatDibersihkan;
    @FXML private Label lblStatSelesai;
    @FXML private Label lblPrioritasInfo;
    @FXML private Button btnPrioritas;

    @FXML private TableView<BarisCheckout> tblKamarCheckout;
    @FXML private TableColumn<BarisCheckout, BarisCheckout> colFoto;
    @FXML private TableColumn<BarisCheckout, String> colNomor;
    @FXML private TableColumn<BarisCheckout, String> colTipe;
    @FXML private TableColumn<BarisCheckout, String> colTamu;
    @FXML private TableColumn<BarisCheckout, String> colWaktuCheckout;
    @FXML private TableColumn<BarisCheckout, String> colLamaMenunggu;
    @FXML private TableColumn<BarisCheckout, BarisCheckout> colStatus;
    @FXML private TableColumn<BarisCheckout, BarisCheckout> colAksi;

    private final KamarDao kamarDao = new KamarDao();
    private final TipeKamarDao tipeKamarDao = new TipeKamarDao();
    private final KebersihanDao kebersihanDao = new KebersihanDao();
    private final ReservasiDao reservasiDao = new ReservasiDao();
    private final DetailReservasiDao detailReservasiDao = new DetailReservasiDao();
    private final TamuDao tamuDao = new TamuDao();
    private final HousekeepingDao housekeepingDao = new HousekeepingDao();

    private final List<BarisCheckout> semuaBaris = new ArrayList<>();
    private final Map<String, Image> cacheFoto = new HashMap<>();
    private BarisCheckout prioritasUtama = null;

    @FXML
    public void initialize() {
        if (sidebarController != null) {
            sidebarController.setAktif("kamar-checkout");
        }

        imgAvatarTopbar.setClip(new Circle(18, 18, 18));
        muatTopbarPengguna();
        siapkanTabel();

        txtCariCheckout.textProperty().addListener((obs, lama, baru) -> terapkanFilter());
        muatDataCheckout();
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

    private void siapkanTabel() {
        tblKamarCheckout.setSelectionModel(null);

        colFoto.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue()));
        colFoto.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BarisCheckout item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                ImageView thumb = new ImageView(item.thumbnail);
                thumb.setFitWidth(52);
                thumb.setFitHeight(36);
                thumb.setPreserveRatio(false);
                Rectangle clip = new Rectangle(52, 36);
                clip.setArcWidth(8);
                clip.setArcHeight(8);
                thumb.setClip(clip);

                HBox box = new HBox(thumb);
                box.setAlignment(Pos.CENTER_LEFT);
                setText(null);
                setGraphic(box);
            }
        });

        colNomor.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().nomorKamar));
        colTipe.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().namaTipe));
        colTamu.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().namaTamu));
        colWaktuCheckout.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().waktuCheckoutText));
        colLamaMenunggu.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().lamaMenungguText));

        colStatus.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue()));
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BarisCheckout item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                Label badge = buatBadge(item.labelStatus, item.badgeClass);
                HBox box = new HBox(badge);
                box.setAlignment(Pos.CENTER_LEFT);
                setText(null);
                setGraphic(box);
            }
        });

        colAksi.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue()));
        colAksi.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BarisCheckout item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                boolean menunggu = !item.sedangDibersihkan && !item.sudahSiap;
                Button btn = new Button(menunggu ? "Mulai Bersihkan" : "Lihat Checklist");
                btn.setStyle(menunggu ? STYLE_BTN_MULAI : STYLE_BTN_LIHAT);
                btn.setOnAction(e -> tanganiAksiBaris(item));

                HBox box = new HBox(btn);
                box.setAlignment(Pos.CENTER_LEFT);
                setText(null);
                setGraphic(box);
            }
        });
    }

    private Label buatBadge(String teks, String badgeClass) {
        Region dot = new Region();
        dot.getStyleClass().add("badge-dot");
        Label badge = new Label(teks, dot);
        badge.getStyleClass().addAll("badge", badgeClass);
        return badge;
    }

    private void muatDataCheckout() {
        sembunyikanPesan();
        semuaBaris.clear();
        prioritasUtama = null;

        try {
            Map<Long, TipeKamar> mapTipe = buatMapTipe();
            Map<Long, Reservasi> mapReservasiCheckout = buatMapReservasiCheckoutTerakhir();
            List<Kamar> daftarKamar = kamarDao.findAll();

            int countMenunggu = 0;
            int countDibersihkan = 0;
            int countSelesaiHariIni = 0;

            for (Kamar kamar : daftarKamar) {
                Kebersihan kebersihanTerakhir = ambilKebersihanTerakhir(kamar.getIdKamar());
                boolean selesaiHariIni = kamar.getStatus() == StatusKamar.TERSEDIA
                        && kebersihanTerakhir != null
                        && kebersihanTerakhir.getStatus() == StatusKebersihan.SIAP
                        && kebersihanTerakhir.getUpdatedAt() != null
                        && kebersihanTerakhir.getUpdatedAt().toLocalDate().equals(LocalDate.now());

                if (kamar.getStatus() != StatusKamar.PERLU_DIBERSIHKAN && !selesaiHariIni) {
                    continue;
                }

                boolean sedangDibersihkan = kamar.getStatus() == StatusKamar.PERLU_DIBERSIHKAN
                        && kebersihanTerakhir != null
                        && kebersihanTerakhir.getStatus() == StatusKebersihan.DIBERSIHKAN;

                if (kamar.getStatus() == StatusKamar.PERLU_DIBERSIHKAN) {
                    if (sedangDibersihkan) {
                        countDibersihkan++;
                    } else {
                        countMenunggu++;
                    }
                } else {
                    countSelesaiHariIni++;
                }

                TipeKamar tipe = mapTipe.get(kamar.getIdTipeKamar());
                Reservasi reservasiTerakhir = mapReservasiCheckout.get(kamar.getIdKamar());
                BarisCheckout baris = bangunBaris(kamar, tipe, reservasiTerakhir, sedangDibersihkan, selesaiHariIni);
                semuaBaris.add(baris);
            }

            semuaBaris.sort(Comparator
                .comparing((BarisCheckout b) -> b.sudahSiap)
                .thenComparing((BarisCheckout b) -> b.sedangDibersihkan)
                .thenComparing(
                        (BarisCheckout b) -> b.waktuCheckout,
                        Comparator.nullsLast(Comparator.naturalOrder())
                ));

            for (BarisCheckout b : semuaBaris) {
                if (!b.sudahSiap) {
                    prioritasUtama = b;
                    break;
                }
            }

            lblStatTotal.setText(String.valueOf(countMenunggu + countDibersihkan));
            lblStatMenunggu.setText(String.valueOf(countMenunggu));
            lblStatDibersihkan.setText(String.valueOf(countDibersihkan));
            lblStatSelesai.setText(String.valueOf(countSelesaiHariIni));
            perbaruiBannerPrioritas();
            terapkanFilter();
        } catch (SQLException e) {
            tampilkanPesan("Gagal memuat data kamar checkout: " + e.getMessage(), true);
        }
    }

    private void perbaruiBannerPrioritas() {
        if (prioritasUtama == null) {
            lblPrioritasInfo.setText("Semua kamar setelah checkout sudah bersih dan siap digunakan.");
            btnPrioritas.setVisible(false);
            btnPrioritas.setManaged(false);
            return;
        }
        String ket = prioritasUtama.sedangDibersihkan ? "lanjutkan pembersihan" : "bersihkan terlebih dahulu";
        lblPrioritasInfo.setText("Kamar " + prioritasUtama.nomorKamar + " (" + prioritasUtama.namaTipe
                + ") tercatat checkout pukul " + prioritasUtama.waktuCheckoutText + " — " + ket + ".");
        btnPrioritas.setVisible(true);
        btnPrioritas.setManaged(true);
    }

    private Map<Long, TipeKamar> buatMapTipe() throws SQLException {
        Map<Long, TipeKamar> map = new HashMap<>();
        for (TipeKamar t : tipeKamarDao.findAll()) {
            map.put(t.getIdTipeKamar(), t);
        }
        return map;
    }

    private Map<Long, Reservasi> buatMapReservasiCheckoutTerakhir() throws SQLException {
        Map<Long, Reservasi> reservasiById = new HashMap<>();
        for (Reservasi r : reservasiDao.findByStatus(StatusReservasi.CHECK_OUT)) {
            reservasiById.put(r.getIdReservasi(), r);
        }
        Map<Long, Reservasi> hasil = new HashMap<>();
        for (DetailReservasi detail : detailReservasiDao.findAll()) {
            if (detail.getIdKamar() == null) {
                continue;
            }
            Reservasi r = reservasiById.get(detail.getIdReservasi());
            if (r == null) {
                continue;
            }
            Reservasi existing = hasil.get(detail.getIdKamar());
            if (existing == null || bandingkanWaktu(r.getUpdatedAt(), existing.getUpdatedAt()) > 0) {
                hasil.put(detail.getIdKamar(), r);
            }
        }
        return hasil;
    }

    private int bandingkanWaktu(LocalDateTime a, LocalDateTime b) {
        if (a == null && b == null) {
            return 0;
        }
        if (a == null) {
            return -1;
        }
        if (b == null) {
            return 1;
        }
        return a.compareTo(b);
    }

    private Kebersihan ambilKebersihanTerakhir(long idKamar) throws SQLException {
        try {
            return kebersihanDao.findLatestByIdKamar(idKamar);
        } catch (DataTidakDitemukanException e) {
            return null;
        }
    }

    private BarisCheckout bangunBaris(Kamar kamar, TipeKamar tipe, Reservasi reservasi,
                                      boolean sedangDibersihkan, boolean sudahSiap) throws SQLException {
        String nomor = kamar.getNomorKamar() != null ? kamar.getNomorKamar() : "-";
        String namaTipe = tipe != null && tipe.getNamaTipe() != null ? tipe.getNamaTipe() : "-";
        Image thumb = ambilThumbnail(tipe, namaTipe);

        String namaTamu = "—";
        if (reservasi != null) {
            namaTamu = ambilNamaTamu(reservasi.getIdTamu());
        }

        LocalDateTime waktu = (reservasi != null && reservasi.getUpdatedAt() != null)
                ? reservasi.getUpdatedAt()
                : kamar.getUpdatedAt();
        String waktuText = formatWaktu(waktu);
        String lamaMenunggu = (!sedangDibersihkan && !sudahSiap) ? hitungLamaMenunggu(waktu) : "—";

        String labelStatus;
        String badgeClass;
        if (sudahSiap) {
            labelStatus = "Siap";
            badgeClass = "badge-tersedia";
        } else if (sedangDibersihkan) {
            labelStatus = "Sedang Dibersihkan";
            badgeClass = "badge-dibersihkan";
        } else {
            labelStatus = "Menunggu Dibersihkan";
            badgeClass = "badge-menunggu";
        }

        return new BarisCheckout(kamar, nomor, namaTipe, thumb, namaTamu, waktu,
                waktuText, lamaMenunggu, labelStatus, badgeClass, sedangDibersihkan, sudahSiap);
    }

    private String ambilNamaTamu(long idTamu) throws SQLException {
        try {
            Tamu tamu = tamuDao.findById(idTamu);
            return tamu.getNamaLengkap() != null ? tamu.getNamaLengkap() : "Tamu #" + idTamu;
        } catch (DataTidakDitemukanException e) {
            return "—";
        }
    }

    private Image ambilThumbnail(TipeKamar tipe, String namaTipe) {
        String path = (tipe != null && tipe.getFoto() != null && !tipe.getFoto().isBlank())
                ? tipe.getFoto()
                : defaultFotoTipe(namaTipe);
        return cacheFoto.computeIfAbsent(path, p -> muatGambar(p, "/com/umahhewika/images/kamar/standard.png"));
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

    private String formatWaktu(LocalDateTime waktu) {
        if (waktu == null) {
            return "—";
        }
        if (waktu.toLocalDate().equals(LocalDate.now())) {
            return waktu.format(FORMAT_JAM);
        }
        return waktu.format(FORMAT_TANGGAL_PENDEK);
    }

    private String hitungLamaMenunggu(LocalDateTime waktu) {
        if (waktu == null) {
            return "—";
        }
        long totalMenit = Math.max(0, Duration.between(waktu, LocalDateTime.now()).toMinutes());
        long jam = totalMenit / 60;
        long menit = totalMenit % 60;
        if (jam > 0) {
            return jam + " j " + menit + " m";
        }
        return menit + " m";
    }

    private void tanganiAksiBaris(BarisCheckout baris) {
        try {
            if (!baris.sedangDibersihkan && !baris.sudahSiap) {
                Kebersihan sesi = ambilKebersihanTerakhir(baris.kamar.getIdKamar());
                if (sesi == null || sesi.getStatus() == StatusKebersihan.SIAP) {
                    long idHousekeeping = ambilIdHousekeepingAktif();
                    Kebersihan baru = new Kebersihan(
                            baris.kamar.getIdKamar(),
                            idHousekeeping,
                            false, false, false, false, false, false, false,
                            StatusKebersihan.DIBERSIHKAN
                    );
                    kebersihanDao.insert(baru);
                }
            }
            HousekeepingChecklistController.setIdKamarDipilih(baris.kamar.getIdKamar());
            App.setRoot("housekeeping/checklist");
        } catch (SQLException | IOException e) {
            tampilkanPesan("Gagal membuka checklist kebersihan: " + e.getMessage(), true);
        }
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
                // fallback ke petugas pertama di daftar
            }
        }
        List<Housekeeping> daftar = housekeepingDao.findAll();
        if (!daftar.isEmpty()) {
            return daftar.get(0).getIdHousekeeping();
        }
        throw new SQLException("Data akun housekeeping tidak ditemukan di database.");
    }

    private void terapkanFilter() {
        String kata = txtCariCheckout.getText() == null
                ? ""
                : txtCariCheckout.getText().trim().toLowerCase(Locale.ROOT);
        List<BarisCheckout> hasil = new ArrayList<>();
        for (BarisCheckout b : semuaBaris) {
            if (kata.isEmpty() || cocokKataKunci(b, kata)) {
                hasil.add(b);
            }
        }
        tblKamarCheckout.setItems(FXCollections.observableArrayList(hasil));
    }

    private boolean cocokKataKunci(BarisCheckout b, String kata) {
        return b.nomorKamar.toLowerCase(Locale.ROOT).contains(kata)
                || b.namaTipe.toLowerCase(Locale.ROOT).contains(kata)
                || b.namaTamu.toLowerCase(Locale.ROOT).contains(kata)
                || b.labelStatus.toLowerCase(Locale.ROOT).contains(kata);
    }

    @FXML
    private void handleLihatSemua() {
        txtCariCheckout.clear();
        terapkanFilter();
    }

    @FXML
    private void handleRefresh() {
        muatDataCheckout();
    }

    @FXML
    private void handleBukaPrioritas() {
        if (prioritasUtama != null) {
            tanganiAksiBaris(prioritasUtama);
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

    /**
     * Model baris tabel kamar setelah checkout.
     */
    public static class BarisCheckout {
        final Kamar kamar;
        final String nomorKamar;
        final String namaTipe;
        final Image thumbnail;
        final String namaTamu;
        final LocalDateTime waktuCheckout;
        final String waktuCheckoutText;
        final String lamaMenungguText;
        final String labelStatus;
        final String badgeClass;
        final boolean sedangDibersihkan;
        final boolean sudahSiap;

        BarisCheckout(Kamar kamar, String nomorKamar, String namaTipe, Image thumbnail, String namaTamu,
                      LocalDateTime waktuCheckout, String waktuCheckoutText, String lamaMenungguText,
                      String labelStatus, String badgeClass, boolean sedangDibersihkan, boolean sudahSiap) {
            this.kamar = kamar;
            this.nomorKamar = nomorKamar;
            this.namaTipe = namaTipe;
            this.thumbnail = thumbnail;
            this.namaTamu = namaTamu;
            this.waktuCheckout = waktuCheckout;
            this.waktuCheckoutText = waktuCheckoutText;
            this.lamaMenungguText = lamaMenungguText;
            this.labelStatus = labelStatus;
            this.badgeClass = badgeClass;
            this.sedangDibersihkan = sedangDibersihkan;
            this.sudahSiap = sudahSiap;
        }
    }
}
