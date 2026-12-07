package com.umahhewika.controller.owner;

import com.umahhewika.App;
import com.umahhewika.dao.kamar.KamarDao;
import com.umahhewika.dao.kamar.TipeKamarDao;
import com.umahhewika.dao.member.LanggananMemberDao;
import com.umahhewika.dao.pengguna.TamuDao;
import com.umahhewika.dao.reservasi.DetailReservasiDao;
import com.umahhewika.dao.reservasi.PembayaranDao;
import com.umahhewika.dao.reservasi.ReservasiDao;
import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.kamar.Kamar;
import com.umahhewika.model.kamar.TipeKamar;
import com.umahhewika.model.kamar.enums.StatusKamar;
import com.umahhewika.model.member.LanggananMember;
import com.umahhewika.model.member.enums.StatusLangganan;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.model.pengguna.Tamu;
import com.umahhewika.model.reservasi.DetailReservasi;
import com.umahhewika.model.reservasi.Reservasi;
import com.umahhewika.model.reservasi.enums.StatusReservasi;
import com.umahhewika.util.Session;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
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

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Controller Dashboard Bisnis Owner.
 * Memuat ringkasan pendapatan, total reservasi, tingkat okupansi (dihitung dari reservasi dan kamar),
 * member aktif, kondisi kamar (PieChart), grafik reservasi per tipe (BarChart), dan daftar reservasi terbaru.
 */
public class OwnerDashboardController {

    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID"));

    private static final String STYLE_BTN_LIHAT =
            "-fx-background-color: #FFFFFF; -fx-text-fill: #3D332B; -fx-border-color: #D2C3B0; -fx-border-width: 1px; "
            + "-fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 8px; -fx-border-radius: 8px; "
            + "-fx-padding: 4 12 4 12; -fx-cursor: hand;";

    @FXML private SidebarOwnerController sidebarController;

    @FXML private TextField txtCariDashboard;
    @FXML private ImageView imgAvatarTopbar;
    @FXML private Label lblNamaTopbar;
    @FXML private Label lblPeranTopbar;
    @FXML private Label lblJudulSapaan;
    @FXML private Label lblPesan;

    @FXML private Label lblTotalReservasi;
    @FXML private Label lblTrendReservasi;
    @FXML private Label lblKamarTerisi;
    @FXML private Label lblTrendKamar;
    @FXML private Label lblPendapatanHariIni;
    @FXML private Label lblTrendPendapatan;
    @FXML private Label lblMemberAktif;
    @FXML private Label lblTrendMember;

    @FXML private Label lblTotalKamar;
    @FXML private Label lblTotalKamarDonut;
    @FXML private PieChart chartStatusKamar;
    @FXML private Label lblJumlahTersedia;
    @FXML private Label lblJumlahDipesan;
    @FXML private Label lblJumlahTerisi;
    @FXML private Label lblJumlahDibersihkan;
    @FXML private Label lblJumlahRusak;
    @FXML private Label lblOkupansiInfo;

    @FXML private TableView<BarisReservasi> tblReservasiTerbaru;
    @FXML private TableColumn<BarisReservasi, String> colKode;
    @FXML private TableColumn<BarisReservasi, String> colNamaTamu;
    @FXML private TableColumn<BarisReservasi, String> colTipeKamar;
    @FXML private TableColumn<BarisReservasi, String> colCheckin;
    @FXML private TableColumn<BarisReservasi, BarisReservasi> colStatus;
    @FXML private TableColumn<BarisReservasi, BarisReservasi> colAksi;

    @FXML private Label lblRingkasanGrafik;
    @FXML private BarChart<String, Number> chartTipeTerlaris;
    @FXML private CategoryAxis axisTipeKamar;
    @FXML private NumberAxis axisJumlahReservasi;

    private final ReservasiDao reservasiDao = new ReservasiDao();
    private final PembayaranDao pembayaranDao = new PembayaranDao();
    private final DetailReservasiDao detailReservasiDao = new DetailReservasiDao();
    private final KamarDao kamarDao = new KamarDao();
    private final TipeKamarDao tipeKamarDao = new TipeKamarDao();
    private final TamuDao tamuDao = new TamuDao();
    private final LanggananMemberDao langgananMemberDao = new LanggananMemberDao();

    private final List<BarisReservasi> semuaReservasi = new ArrayList<>();

    @FXML
    public void initialize() {
        if (sidebarController != null) {
            sidebarController.setAktif("dashboard");
        }

        imgAvatarTopbar.setClip(new Circle(18, 18, 18));
        muatTopbarPengguna();
        siapkanTabelReservasi();

        txtCariDashboard.textProperty().addListener((obs, lama, baru) -> terapkanFilterReservasi());
        muatDataDashboard();
    }

    private void muatTopbarPengguna() {
        Pengguna user = Session.getUser();
        if (user != null) {
            String nama = user.getNamaLengkap() != null ? user.getNamaLengkap() : "Owner";
            lblNamaTopbar.setText(nama);
            lblPeranTopbar.setText(user.getRoleLabel());
            lblJudulSapaan.setText("Selamat Datang, " + nama + "!");
            muatAvatar(user.getFotoProfil());
        } else {
            lblNamaTopbar.setText("Owner");
            lblPeranTopbar.setText("Owner");
            lblJudulSapaan.setText("Selamat Datang, Owner!");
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

    private void siapkanTabelReservasi() {
        tblReservasiTerbaru.setSelectionModel(null);

        colKode.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().reservasi.getKodeReservasi()));
        colNamaTamu.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().namaTamu));
        colTipeKamar.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().namaTipeKamar));
        colCheckin.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().tanggalCheckinText));

        colStatus.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue()));
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BarisReservasi item, boolean empty) {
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
            protected void updateItem(BarisReservasi item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                Button btnLihat = new Button("Lihat");
                btnLihat.setStyle(STYLE_BTN_LIHAT);
                btnLihat.setOnAction(e -> tampilkanDetailReservasi(item));

                HBox box = new HBox(btnLihat);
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

    private void muatDataDashboard() {
        sembunyikanPesan();
        semuaReservasi.clear();

        try {
            LocalDate hariIni = LocalDate.now();
            List<Reservasi> daftarReservasi = reservasiDao.findAll();
            List<Kamar> daftarKamar = kamarDao.findAll();
            List<DetailReservasi> semuaDetail = detailReservasiDao.findAll();

            Map<Long, Kamar> mapKamar = buatMapKamar(daftarKamar);
            Map<Long, TipeKamar> mapTipe = buatMapTipeKamar();
            Map<Long, List<DetailReservasi>> detailByReservasi = kelompokkanDetailByReservasi(semuaDetail);

            muatKartuRingkasan(hariIni, daftarReservasi, daftarKamar);
            muatKondisiKamarDanDonut(hariIni, daftarKamar, daftarReservasi, detailByReservasi);
            muatGrafikTipeTerlaris();
            muatDaftarReservasiTerbaru(daftarReservasi, detailByReservasi, mapKamar, mapTipe);
        } catch (SQLException e) {
            tampilkanPesan("Gagal memuat data dashboard bisnis: " + e.getMessage(), true);
        }
    }

    private void muatKartuRingkasan(LocalDate hariIni, List<Reservasi> daftarReservasi, List<Kamar> daftarKamar)
            throws SQLException {
        int totalReservasiValid = 0;
        for (Reservasi r : daftarReservasi) {
            if (r.getStatus() != StatusReservasi.DIBATALKAN && r.getStatus() != StatusReservasi.DITOLAK) {
                totalReservasiValid++;
            }
        }
        int reservasiBulanIni = reservasiDao.hitungJumlahReservasi(hariIni.withDayOfMonth(1), hariIni);
        lblTotalReservasi.setText(String.valueOf(totalReservasiValid));
        lblTrendReservasi.setText(reservasiBulanIni + " reservasi bulan ini");

        int jumlahTerisi = 0;
        for (Kamar k : daftarKamar) {
            if (k.getStatus() == StatusKamar.TERISI) {
                jumlahTerisi++;
            }
        }
        double okupansiPersen = reservasiDao.hitungOkupansi(hariIni);
        lblKamarTerisi.setText(String.valueOf(jumlahTerisi));
        lblTrendKamar.setText("Okupansi " + Math.round(okupansiPersen) + "% dari " + daftarKamar.size() + " kamar");

        BigDecimal pendapatanHariIni = reservasiDao.hitungTotalPendapatan(hariIni, hariIni);
        BigDecimal totalPendapatan = pembayaranDao.getTotalPendapatan();
        lblPendapatanHariIni.setText(formatRupiahRingkas(pendapatanHariIni));
        lblTrendPendapatan.setText("Total terverifikasi " + formatRupiahRingkas(totalPendapatan));

        int memberAktif = hitungMemberAktif(hariIni);
        lblMemberAktif.setText(String.valueOf(memberAktif));
        lblTrendMember.setText("Langganan aktif saat ini");
    }

    private int hitungMemberAktif(LocalDate hariIni) throws SQLException {
        int aktif = 0;
        for (LanggananMember l : langgananMemberDao.findAll()) {
            boolean belumBerakhir = l.getTanggalBerakhir() == null || !l.getTanggalBerakhir().isBefore(hariIni);
            if (l.getStatus() == StatusLangganan.AKTIF && belumBerakhir) {
                aktif++;
            }
        }
        return aktif;
    }

    private void muatKondisiKamarDanDonut(LocalDate hariIni, List<Kamar> daftarKamar,
                                          List<Reservasi> daftarReservasi,
                                          Map<Long, List<DetailReservasi>> detailByReservasi) throws SQLException {
        Set<Long> idKamarDipesanHariIni = cariKamarDipesanHariIni(hariIni, daftarReservasi, detailByReservasi);

        int tersedia = 0;
        int dipesan = 0;
        int terisi = 0;
        int dibersihkan = 0;
        int rusak = 0;

        for (Kamar k : daftarKamar) {
            StatusKamar status = k.getStatus();
            if (status == StatusKamar.TERISI) {
                terisi++;
            } else if (status == StatusKamar.PERLU_DIBERSIHKAN) {
                dibersihkan++;
            } else if (status == StatusKamar.RUSAK) {
                rusak++;
            } else if (status == StatusKamar.TERSEDIA) {
                if (idKamarDipesanHariIni.contains(k.getIdKamar())) {
                    dipesan++;
                } else {
                    tersedia++;
                }
            }
        }

        int totalKamar = daftarKamar.size();
        double okupansi = reservasiDao.hitungOkupansi(hariIni);

        lblTotalKamar.setText(totalKamar + " Kamar");
        lblTotalKamarDonut.setText(String.valueOf(totalKamar));
        lblJumlahTersedia.setText(String.valueOf(tersedia));
        lblJumlahDipesan.setText(String.valueOf(dipesan));
        lblJumlahTerisi.setText(String.valueOf(terisi));
        lblJumlahDibersihkan.setText(String.valueOf(dibersihkan));
        lblJumlahRusak.setText(String.valueOf(rusak));
        lblOkupansiInfo.setText("Okupansi hari ini " + Math.round(okupansi) + "%");

        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        Map<PieChart.Data, String> warnaIrisan = new HashMap<>();
        tambahIrisanDonut(pieData, warnaIrisan, "Tersedia", tersedia, "#4A6B4A");
        tambahIrisanDonut(pieData, warnaIrisan, "Dipesan", dipesan, "#B99A62");
        tambahIrisanDonut(pieData, warnaIrisan, "Terisi", terisi, "#5B3A28");
        tambahIrisanDonut(pieData, warnaIrisan, "Dibersihkan", dibersihkan, "#3F6478");
        tambahIrisanDonut(pieData, warnaIrisan, "Rusak", rusak, "#A3402F");

        chartStatusKamar.setData(pieData);
        Platform.runLater(() -> {
            for (Map.Entry<PieChart.Data, String> entry : warnaIrisan.entrySet()) {
                Node node = entry.getKey().getNode();
                if (node != null) {
                    node.setStyle("-fx-pie-color: " + entry.getValue() + ";");
                }
            }
        });
    }

    private void tambahIrisanDonut(ObservableList<PieChart.Data> pieData, Map<PieChart.Data, String> warnaMap,
                                   String label, int jumlah, String warnaHex) {
        if (jumlah > 0) {
            PieChart.Data data = new PieChart.Data(label, jumlah);
            pieData.add(data);
            warnaMap.put(data, warnaHex);
        }
    }

    private Set<Long> cariKamarDipesanHariIni(LocalDate hariIni, List<Reservasi> daftarReservasi,
                                              Map<Long, List<DetailReservasi>> detailByReservasi) {
        Set<Long> hasil = new HashSet<>();
        for (Reservasi r : daftarReservasi) {
            if (r.getStatus() != StatusReservasi.DIKONFIRMASI) {
                continue;
            }
            if (r.getTanggalCheckin() == null || r.getTanggalCheckout() == null) {
                continue;
            }
            boolean aktifHariIni = !hariIni.isBefore(r.getTanggalCheckin()) && hariIni.isBefore(r.getTanggalCheckout());
            if (!aktifHariIni) {
                continue;
            }
            List<DetailReservasi> details = detailByReservasi.get(r.getIdReservasi());
            if (details != null) {
                for (DetailReservasi d : details) {
                    if (d.getIdKamar() != null) {
                        hasil.add(d.getIdKamar());
                    }
                }
            }
        }
        return hasil;
    }

    private void muatGrafikTipeTerlaris() throws SQLException {
        Map<String, Integer> peringkat = reservasiDao.findTipeTerlaris();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Jumlah Reservasi");

        int totalTerhitung = 0;
        for (Map.Entry<String, Integer> entry : peringkat.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
            totalTerhitung += entry.getValue();
        }

        ObservableList<XYChart.Series<String, Number>> chartData = FXCollections.observableArrayList();
        chartData.add(series);
        chartTipeTerlaris.setData(chartData);
        lblRingkasanGrafik.setText(peringkat.isEmpty()
                ? "Belum ada data reservasi per tipe kamar"
                : "Total " + totalTerhitung + " reservasi tersebar di " + peringkat.size() + " tipe kamar");

        Platform.runLater(() -> {
            for (XYChart.Data<String, Number> bar : series.getData()) {
                if (bar.getNode() != null) {
                    bar.getNode().setStyle("-fx-bar-fill: #5B3A28;");
                }
            }
        });
    }

    private void muatDaftarReservasiTerbaru(List<Reservasi> daftarReservasi,
                                            Map<Long, List<DetailReservasi>> detailByReservasi,
                                            Map<Long, Kamar> mapKamar,
                                            Map<Long, TipeKamar> mapTipe) throws SQLException {
        List<Reservasi> urut = new ArrayList<>(daftarReservasi);
        urut.sort(Comparator
                .comparing(Reservasi::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(Reservasi::getIdReservasi, Comparator.reverseOrder()));

        Map<Long, String> cacheNamaTamu = new HashMap<>();
        int batas = Math.min(12, urut.size());
        for (int i = 0; i < batas; i++) {
            Reservasi r = urut.get(i);
            String namaTamu = cacheNamaTamu.computeIfAbsent(r.getIdTamu(), this::ambilNamaTamu);
            String namaTipe = rangkaiTipeKamar(detailByReservasi.get(r.getIdReservasi()), mapKamar, mapTipe);
            String tglCheckin = r.getTanggalCheckin() != null ? r.getTanggalCheckin().format(FORMAT_TANGGAL) : "-";

            semuaReservasi.add(new BarisReservasi(
                    r,
                    namaTamu,
                    namaTipe,
                    tglCheckin,
                    labelStatus(r.getStatus()),
                    badgeClass(r.getStatus())
            ));
        }

        terapkanFilterReservasi();
    }

    private Map<Long, Kamar> buatMapKamar(List<Kamar> daftarKamar) {
        Map<Long, Kamar> map = new HashMap<>();
        for (Kamar k : daftarKamar) {
            map.put(k.getIdKamar(), k);
        }
        return map;
    }

    private Map<Long, TipeKamar> buatMapTipeKamar() throws SQLException {
        Map<Long, TipeKamar> map = new HashMap<>();
        for (TipeKamar t : tipeKamarDao.findAll()) {
            map.put(t.getIdTipeKamar(), t);
        }
        return map;
    }

    private Map<Long, List<DetailReservasi>> kelompokkanDetailByReservasi(List<DetailReservasi> semuaDetail) {
        Map<Long, List<DetailReservasi>> map = new HashMap<>();
        for (DetailReservasi d : semuaDetail) {
            map.computeIfAbsent(d.getIdReservasi(), k -> new ArrayList<>()).add(d);
        }
        return map;
    }

    private String ambilNamaTamu(long idTamu) {
        try {
            Tamu tamu = tamuDao.findById(idTamu);
            return tamu.getNamaLengkap() != null ? tamu.getNamaLengkap() : "Tamu #" + idTamu;
        } catch (SQLException | DataTidakDitemukanException e) {
            return "Tamu #" + idTamu;
        }
    }

    private String rangkaiTipeKamar(List<DetailReservasi> details, Map<Long, Kamar> mapKamar, Map<Long, TipeKamar> mapTipe) {
        if (details == null || details.isEmpty()) {
            return "-";
        }
        Set<String> tipeSet = new LinkedHashSet<>();
        for (DetailReservasi d : details) {
            if (d.getIdKamar() == null) {
                continue;
            }
            Kamar k = mapKamar.get(d.getIdKamar());
            if (k != null) {
                TipeKamar t = mapTipe.get(k.getIdTipeKamar());
                if (t != null && t.getNamaTipe() != null) {
                    tipeSet.add(t.getNamaTipe());
                }
            }
        }
        return tipeSet.isEmpty() ? "Belum di-assign" : String.join(", ", tipeSet);
    }

    private String labelStatus(StatusReservasi status) {
        if (status == null) {
            return "-";
        }
        return switch (status) {
            case MENUNGGU_PEMBAYARAN -> "Menunggu Bayar";
            case MENUNGGU_VERIFIKASI -> "Menunggu";
            case DIKONFIRMASI -> "Dikonfirmasi";
            case CHECK_IN -> "Check-in";
            case CHECK_OUT -> "Selesai";
            case DIBATALKAN -> "Dibatalkan";
            case DITOLAK -> "Ditolak";
        };
    }

    private String badgeClass(StatusReservasi status) {
        if (status == null) {
            return "badge-menunggu";
        }
        return switch (status) {
            case MENUNGGU_PEMBAYARAN, MENUNGGU_VERIFIKASI -> "badge-menunggu";
            case DIKONFIRMASI -> "badge-tersedia";
            case CHECK_IN -> "badge-dibersihkan";
            case CHECK_OUT -> "badge-selesai";
            case DIBATALKAN, DITOLAK -> "badge-rusak";
        };
    }

    private void tampilkanDetailReservasi(BarisReservasi baris) {
        Reservasi r = baris.reservasi;
        String tglCheckout = r.getTanggalCheckout() != null ? r.getTanggalCheckout().format(FORMAT_TANGGAL) : "-";

        Alert info = new Alert(Alert.AlertType.INFORMATION);
        info.setTitle("Detail Reservasi");
        info.setHeaderText(r.getKodeReservasi() + " — " + baris.namaTamu);
        info.setContentText(
                "Tipe Kamar   : " + baris.namaTipeKamar + "\n"
                + "Check-in     : " + baris.tanggalCheckinText + "\n"
                + "Check-out    : " + tglCheckout + "\n"
                + "Jumlah Tamu  : " + r.getJumlahTamu() + " orang\n"
                + "Jenis        : " + (r.getJenis() != null ? r.getJenis().getDbValue() : "-") + "\n"
                + "Total Harga  : " + formatRupiahPenuh(r.getTotalHarga()) + "\n"
                + "Status       : " + baris.labelStatus
        );
        info.showAndWait();
    }

    private void terapkanFilterReservasi() {
        String kata = txtCariDashboard.getText() == null
                ? ""
                : txtCariDashboard.getText().trim().toLowerCase(Locale.ROOT);
        List<BarisReservasi> hasil = new ArrayList<>();
        for (BarisReservasi b : semuaReservasi) {
            if (kata.isEmpty() || cocokPencarian(b, kata)) {
                hasil.add(b);
            }
        }
        tblReservasiTerbaru.setItems(FXCollections.observableArrayList(hasil));
    }

    private boolean cocokPencarian(BarisReservasi b, String kata) {
        String kode = b.reservasi.getKodeReservasi() != null
                ? b.reservasi.getKodeReservasi().toLowerCase(Locale.ROOT) : "";
        return kode.contains(kata)
                || b.namaTamu.toLowerCase(Locale.ROOT).contains(kata)
                || b.namaTipeKamar.toLowerCase(Locale.ROOT).contains(kata)
                || b.labelStatus.toLowerCase(Locale.ROOT).contains(kata);
    }

    private String formatRupiahRingkas(BigDecimal nominal) {
        if (nominal == null || nominal.compareTo(BigDecimal.ZERO) == 0) {
            return "Rp 0";
        }
        double nilai = nominal.doubleValue();
        if (nilai >= 1_000_000_000) {
            return String.format(Locale.forLanguageTag("id-ID"), "Rp %.2f M", nilai / 1_000_000_000.0);
        }
        if (nilai >= 1_000_000) {
            return String.format(Locale.forLanguageTag("id-ID"), "Rp %.2f jt", nilai / 1_000_000.0);
        }
        return formatRupiahPenuh(nominal);
    }

    private String formatRupiahPenuh(BigDecimal nominal) {
        if (nominal == null) {
            return "Rp 0";
        }
        NumberFormat fmt = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        fmt.setMaximumFractionDigits(0);
        return fmt.format(nominal);
    }

    @FXML
    private void handleRefresh() {
        muatDataDashboard();
    }

    @FXML
    private void handleBukaLaporan() {
        try {
            App.setRoot("owner/laporan-keuangan");
        } catch (IOException e) {
            tampilkanPesan("Gagal membuka halaman laporan keuangan: " + e.getMessage(), true);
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
     * Model baris tabel reservasi terbaru di dashboard owner.
     */
    public static class BarisReservasi {
        final Reservasi reservasi;
        final String namaTamu;
        final String namaTipeKamar;
        final String tanggalCheckinText;
        final String labelStatus;
        final String badgeClass;

        BarisReservasi(Reservasi reservasi, String namaTamu, String namaTipeKamar,
                       String tanggalCheckinText, String labelStatus, String badgeClass) {
            this.reservasi = reservasi;
            this.namaTamu = namaTamu;
            this.namaTipeKamar = namaTipeKamar;
            this.tanggalCheckinText = tanggalCheckinText;
            this.labelStatus = labelStatus;
            this.badgeClass = badgeClass;
        }
    }
}
