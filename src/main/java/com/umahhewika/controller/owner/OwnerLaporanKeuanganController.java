package com.umahhewika.controller.owner;

import com.umahhewika.dao.kamar.KamarDao;
import com.umahhewika.dao.kamar.LaporanKerusakanDao;
import com.umahhewika.dao.kamar.TipeKamarDao;
import com.umahhewika.dao.reservasi.DetailReservasiDao;
import com.umahhewika.dao.reservasi.PembayaranDao;
import com.umahhewika.dao.reservasi.ReservasiDao;
import com.umahhewika.model.kamar.Kamar;
import com.umahhewika.model.kamar.LaporanKerusakan;
import com.umahhewika.model.kamar.TipeKamar;
import com.umahhewika.model.kamar.enums.StatusLaporanKerusakan;
import com.umahhewika.model.kamar.enums.TingkatKerusakan;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.model.reservasi.DetailReservasi;
import com.umahhewika.model.reservasi.Pembayaran;
import com.umahhewika.model.reservasi.Reservasi;
import com.umahhewika.model.reservasi.enums.StatusPembayaran;
import com.umahhewika.model.reservasi.enums.StatusReservasi;
import com.umahhewika.util.PdfLaporanExporter;
import com.umahhewika.util.Session;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class OwnerLaporanKeuanganController {

    @FXML private VBox sidebar;
    @FXML private SidebarOwnerController sidebarController;
    @FXML private Button btnNotifikasi;
    @FXML private ImageView imgAvatarTopbar;
    @FXML private Label lblNamaTopbar;
    @FXML private Label lblRoleTopbar;

    @FXML private ComboBox<String> cbPeriode;
    @FXML private Button btnEksporCsv;
    @FXML private Button btnUnduhPdf;
    @FXML private Label lblTipeTerlaris;

    @FXML private Label lblJudulPendapatan;
    @FXML private Label lblNilaiPendapatan;
    @FXML private Label lblSubPendapatan;
    @FXML private Label lblJudulPengeluaran;
    @FXML private Label lblNilaiPengeluaran;
    @FXML private Label lblSubPengeluaran;
    @FXML private Label lblNilaiLabaBersih;
    @FXML private Label lblSubLabaBersih;
    @FXML private Label lblNilaiRataMalam;
    @FXML private Label lblSubRataMalam;

    @FXML private BarChart<String, Number> chartPendapatanPengeluaran;
    @FXML private CategoryAxis xAxisBulan;
    @FXML private NumberAxis yAxisNominal;

    @FXML private Button btnLihatSemua;
    @FXML private VBox vboxDaftarTransaksi;
    @FXML private Label lblKosongTransaksi;

    private final PembayaranDao pembayaranDao = new PembayaranDao();
    private final ReservasiDao reservasiDao = new ReservasiDao();
    private final DetailReservasiDao detailReservasiDao = new DetailReservasiDao();
    private final KamarDao kamarDao = new KamarDao();
    private final TipeKamarDao tipeKamarDao = new TipeKamarDao();
    private final LaporanKerusakanDao laporanKerusakanDao = new LaporanKerusakanDao();

    private final List<Pembayaran> semuaPembayaran = new ArrayList<>();
    private final List<Reservasi> semuaReservasi = new ArrayList<>();
    private final List<LaporanKerusakan> semuaKerusakan = new ArrayList<>();
    private final Map<Long, Reservasi> petaReservasiById = new HashMap<>();
    private final Map<Long, List<DetailReservasi>> petaDetailReservasi = new HashMap<>();
    private final Map<Long, Kamar> petaKamar = new HashMap<>();
    private final Map<Long, TipeKamar> petaTipeKamar = new HashMap<>();
    private final List<BarisTransaksi> semuaTransaksi = new ArrayList<>();

    private boolean modeLihatSemua = false;
    private int jumlahBulanPeriode = 6;

    private final Locale localeId = Locale.of("id", "ID");
    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(localeId);
    private final DateTimeFormatter formatTanggalPendek = DateTimeFormatter.ofPattern("d MMM", localeId);
    private final DateTimeFormatter formatBulanPendek = DateTimeFormatter.ofPattern("MMM", localeId);

    private record BarisTransaksi(
            LocalDateTime waktu,
            String tanggalTeks,
            String keterangan,
            String kategori,
            BigDecimal nominal,
            boolean pemasukan,
            String statusTeks,
            String warnaTeksStatus,
            String warnaBgStatus
    ) {}

    
    @FXML
    public void initialize() {
        if (sidebarController != null) {
        sidebarController.setAktif("laporan-keuangan");
        }
        rupiahFormat.setMaximumFractionDigits(0);
        muatDataOwnerSession();
        inisialisasiPeriode();
        konfigurasiSumbuChart();
        muatSemuaDataDatabase();
        perbaruiTampilanKeuangan();
    }

    private void muatDataOwnerSession() {
        Pengguna user = Session.getUser();
        if (user != null) {
            lblNamaTopbar.setText(user.getNamaLengkap() != null ? user.getNamaLengkap() : user.getUsername());
            lblRoleTopbar.setText("Owner");
            String foto = user.getFotoProfil();
            if (imgAvatarTopbar != null && foto != null && !foto.isBlank()) {
                try {
                    Path p = Paths.get(foto);
                    if (Files.exists(p)) {
                        imgAvatarTopbar.setImage(new Image(p.toUri().toString()));
                    } else {
                        var url = getClass().getResource(foto.startsWith("/") ? foto : "/com/umahhewika/" + foto);
                        if (url != null) {
                            imgAvatarTopbar.setImage(new Image(url.toExternalForm()));
                        }
                    }
                } catch (Exception ignored) {
                }
            }
        }
    }

    private void inisialisasiPeriode() {
        cbPeriode.setItems(FXCollections.observableArrayList(
                "Bulan Ini",
                "3 Bulan Terakhir",
                "6 Bulan Terakhir",
                "12 Bulan Terakhir"
        ));
        cbPeriode.setValue("6 Bulan Terakhir");
        jumlahBulanPeriode = 6;
    }

    private void konfigurasiSumbuChart() {
        yAxisNominal.setAutoRanging(true);
        yAxisNominal.setTickLabelFormatter(new StringConverter<>() {
            @Override
            public String toString(Number object) {
                double val = object.doubleValue();
                if (val == 0) {
                    return "0";
                }
                if (val >= 1_000_000) {
                    return String.format(localeId, "%.0fjt", val / 1_000_000.0);
                }
                if (val >= 1_000) {
                    return String.format(localeId, "%.0frb", val / 1_000.0);
                }
                return String.valueOf((int)val);
            }

            @Override
            public Number fromString(String string) {
                return 0;
            }
        });
    }

    private void muatSemuaDataDatabase() {
        semuaPembayaran.clear();
        semuaReservasi.clear();
        semuaKerusakan.clear();
        petaReservasiById.clear();
        petaDetailReservasi.clear();
        petaKamar.clear();
        petaTipeKamar.clear();

        List<String> galat = new ArrayList<>();
        try {
            semuaPembayaran.addAll(pembayaranDao.findAll());
        } catch (Exception e) {
            galat.add("pembayaran (" + e.getMessage() + ")");
        }
        try {
            semuaReservasi.addAll(reservasiDao.findAll());
            for (Reservasi r : semuaReservasi) {
                petaReservasiById.put(r.getIdReservasi(), r);
            }
        } catch (Exception e) {
            galat.add("reservasi (" + e.getMessage() + ")");
        }
        try {
            for (DetailReservasi d : detailReservasiDao.findAll()) {
                petaDetailReservasi.computeIfAbsent(d.getIdReservasi(), k -> new ArrayList<>()).add(d);
            }
        } catch (Exception e) {
            galat.add("detail reservasi (" + e.getMessage() + ")");
        }
        try {
            semuaKerusakan.addAll(laporanKerusakanDao.findAll());
        } catch (Exception e) {
            galat.add("laporan kerusakan (" + e.getMessage() + ")");
        }
        try {
            for (TipeKamar tk : tipeKamarDao.findAll()) {
                petaTipeKamar.put(tk.getIdTipeKamar(), tk);
            }
            for (Kamar k : kamarDao.findAll()) {
                petaKamar.put(k.getIdKamar(), k);
            }
        } catch (Exception e) {
            galat.add("kamar/tipe (" + e.getMessage() + ")");
        }

        if (!galat.isEmpty()) {
            String ringkas = String.join(", ", galat);
            Platform.runLater(() -> tampilkanAlert(Alert.AlertType.WARNING,
                    "Sebagian data keuangan gagal dimuat dari database: " + ringkas));
        }
    }

    private void perbaruiTampilanKeuangan() {
        YearMonth bulanIni = YearMonth.now();
        YearMonth awalPeriodeIni = bulanIni.minusMonths(jumlahBulanPeriode - 1L);
        YearMonth akhirPeriodeLalu = awalPeriodeIni.minusMonths(1);
        YearMonth awalPeriodeLalu = akhirPeriodeLalu.minusMonths(jumlahBulanPeriode - 1L);

        String labelIni = jumlahBulanPeriode == 1
                ? bulanIni.format(formatBulanPendek)
                : jumlahBulanPeriode + " Bln";
        String labelLalu = jumlahBulanPeriode == 1
                ? akhirPeriodeLalu.format(formatBulanPendek)
                : jumlahBulanPeriode + " Bln sblm";

        BigDecimal pendapatanIni = hitungPendapatanRentang(awalPeriodeIni, bulanIni);
        BigDecimal pendapatanLalu = hitungPendapatanRentang(awalPeriodeLalu, akhirPeriodeLalu);

        BigDecimal pengeluaranIni = hitungPengeluaranRentang(awalPeriodeIni, bulanIni);
        BigDecimal pengeluaranLalu = hitungPengeluaranRentang(awalPeriodeLalu, akhirPeriodeLalu);

        BigDecimal labaIni = pendapatanIni.subtract(pengeluaranIni);
        BigDecimal labaLalu = pendapatanLalu.subtract(pengeluaranLalu);

        BigDecimal rataMalamIni = hitungRataTarifMalamRentang(awalPeriodeIni, bulanIni);
        BigDecimal rataMalamLalu = hitungRataTarifMalamRentang(awalPeriodeLalu, akhirPeriodeLalu);

        lblJudulPendapatan.setText("Pendapatan " + labelIni);
        lblNilaiPendapatan.setText(formatNominalRingkas(pendapatanIni));
        lblSubPendapatan.setText(formatPersentasePerbandingan(pendapatanIni, pendapatanLalu, labelLalu));

        lblJudulPengeluaran.setText("Est. Perawatan " + labelIni);
        lblNilaiPengeluaran.setText(formatNominalRingkas(pengeluaranIni));
        lblSubPengeluaran.setText(formatPersentasePerbandingan(pengeluaranIni, pengeluaranLalu, labelLalu));

        lblNilaiLabaBersih.setText(formatNominalRingkas(labaIni));
        lblSubLabaBersih.setText(formatPersentasePerbandingan(labaIni, labaLalu, labelLalu));

        lblNilaiRataMalam.setText(formatNominalRingkas(rataMalamIni));
        lblSubRataMalam.setText(formatPersentasePerbandingan(rataMalamIni, rataMalamLalu, labelLalu));

        perbaruiLabelTipeTerlaris(awalPeriodeIni, bulanIni);
        muatGrafikBulanan(bulanIni, jumlahBulanPeriode == 1 ? 6 : jumlahBulanPeriode);
        bangunDaftarTransaksi();
        renderTabelTransaksi(semuaTransaksi);
    }

    private BigDecimal hitungPendapatanRentang(YearMonth awal, YearMonth akhir) {
        BigDecimal total = BigDecimal.ZERO;
        YearMonth ym = awal;
        while (!ym.isAfter(akhir)) {
            total = total.add(hitungPendapatanBulan(ym));
            ym = ym.plusMonths(1);
        }
        return total;
    }

    private BigDecimal hitungPengeluaranRentang(YearMonth awal, YearMonth akhir) {
        BigDecimal total = BigDecimal.ZERO;
        YearMonth ym = awal;
        while (!ym.isAfter(akhir)) {
            total = total.add(hitungPengeluaranBulan(ym));
            ym = ym.plusMonths(1);
        }
        return total;
    }

    private BigDecimal hitungPendapatanBulan(YearMonth targetBulan) {
        BigDecimal total = BigDecimal.ZERO;
        for (Pembayaran p : semuaPembayaran) {
            if (p.getStatusVerifikasi() != StatusPembayaran.DITERIMA || p.getJumlah() == null) {
                continue;
            }
            Reservasi res = petaReservasiById.get(p.getIdReservasi());
            if (res != null && (res.getStatus() == StatusReservasi.DIBATALKAN
                    || res.getStatus() == StatusReservasi.DITOLAK)) {
                continue;
            }
            LocalDateTime waktu = p.getWaktuVerifikasi() != null ? p.getWaktuVerifikasi() : p.getWaktuTransfer();
            if (waktu != null && YearMonth.from(waktu).equals(targetBulan)) {
                total = total.add(p.getJumlah());
            }
        }
        return total;
    }

    private BigDecimal hitungPengeluaranBulan(YearMonth targetBulan) {
        BigDecimal biayaPerawatan = BigDecimal.ZERO;
        for (LaporanKerusakan lk : semuaKerusakan) {
            if (lk.getCreatedAt() != null && YearMonth.from(lk.getCreatedAt()).equals(targetBulan)) {
                biayaPerawatan = biayaPerawatan.add(estimasiBiayaKerusakan(lk.getTingkat()));
            }
        }
        return biayaPerawatan;
    }

    private BigDecimal estimasiBiayaKerusakan(TingkatKerusakan tingkat) {
        if (tingkat == null) {
            return new BigDecimal("350000");
        }
        return switch (tingkat) {
            case TINGGI -> new BigDecimal("1250000");
            case SEDANG -> new BigDecimal("650000");
            case RENDAH -> new BigDecimal("250000");
        };
    }

    private BigDecimal hitungRataTarifMalamRentang(YearMonth awal, YearMonth akhir) {
        BigDecimal totalNominal = BigDecimal.ZERO;
        long totalMalam = 0L;

        for (Reservasi r : semuaReservasi) {
            if (r.getTanggalCheckin() == null || r.getTanggalCheckout() == null || r.getTotalHarga() == null) {
                continue;
            }
            if (r.getStatus() == StatusReservasi.DIBATALKAN || r.getStatus() == StatusReservasi.DITOLAK) {
                continue;
            }
            YearMonth ym = YearMonth.from(r.getTanggalCheckin());
            if (!ym.isBefore(awal) && !ym.isAfter(akhir)) {
                long malam = ChronoUnit.DAYS.between(r.getTanggalCheckin(), r.getTanggalCheckout());
                if (malam <= 0) {
                    malam = 1;
                }
                totalNominal = totalNominal.add(r.getTotalHarga());
                totalMalam += malam;
            }
        }

        if (totalMalam == 0) {
            if (!petaTipeKamar.isEmpty()) {
                BigDecimal sumHarga = BigDecimal.ZERO;
                for (TipeKamar tk : petaTipeKamar.values()) {
                    if (tk.getHargaDasar() != null) {
                        sumHarga = sumHarga.add(tk.getHargaDasar());
                    }
                }
                return sumHarga.divide(BigDecimal.valueOf(petaTipeKamar.size()), 0, RoundingMode.HALF_UP);
            }
            return BigDecimal.ZERO;
        }

        return totalNominal.divide(BigDecimal.valueOf(totalMalam), 0, RoundingMode.HALF_UP);
    }

    private void perbaruiLabelTipeTerlaris(YearMonth awal, YearMonth akhir) {
        if (lblTipeTerlaris == null) {
            return;
        }
        Map<String, Integer> hitunganTipe = new HashMap<>();
        for (Reservasi r : semuaReservasi) {
            if (r.getStatus() == StatusReservasi.DIBATALKAN || r.getStatus() == StatusReservasi.DITOLAK) {
                continue;
            }
            LocalDate refTanggal = r.getTanggalCheckin() != null
                    ? r.getTanggalCheckin()
                    : (r.getCreatedAt() != null ? r.getCreatedAt().toLocalDate() : null);
            if (refTanggal == null) {
                continue;
            }
            YearMonth ym = YearMonth.from(refTanggal);
            if (ym.isBefore(awal) || ym.isAfter(akhir)) {
                continue;
            }
            String namaTipe = ambilNamaTipeKamarReservasi(r.getIdReservasi());
            if (!namaTipe.isEmpty()) {
                hitunganTipe.merge(namaTipe, 1, Integer::sum);
            }
        }
        if (hitunganTipe.isEmpty()) {
            lblTipeTerlaris.setText("• Terlaris: belum ada data");
            return;
        }
        Map.Entry<String, Integer> terlaris = hitunganTipe.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);
        lblTipeTerlaris.setText(terlaris != null
                ? "• Terlaris: " + terlaris.getKey() + " (" + terlaris.getValue() + "x)"
                : "");
    }

    private void muatGrafikBulanan(YearMonth bulanAkhir, int jumlahBulan) {
        chartPendapatanPengeluaran.getData().clear();

        XYChart.Series<String, Number> seriesPendapatan = new XYChart.Series<>();
        seriesPendapatan.setName("Pendapatan");

        XYChart.Series<String, Number> seriesPengeluaran = new XYChart.Series<>();
        seriesPengeluaran.setName("Est. Perawatan");

        for (int i = jumlahBulan - 1; i >= 0; i--) {
            YearMonth ym = bulanAkhir.minusMonths(i);
            String labelBulan = ym.format(formatBulanPendek);

            BigDecimal pendapatan = hitungPendapatanBulan(ym);
            BigDecimal pengeluaran = hitungPengeluaranBulan(ym);

            seriesPendapatan.getData().add(new XYChart.Data<>(labelBulan, pendapatan.doubleValue()));
            seriesPengeluaran.getData().add(new XYChart.Data<>(labelBulan, pengeluaran.doubleValue()));
        }

        chartPendapatanPengeluaran.getData().add(seriesPendapatan);
        chartPendapatanPengeluaran.getData().add(seriesPengeluaran);

        Platform.runLater(() -> {
            for (XYChart.Data<String, Number> data : seriesPendapatan.getData()) {
                if (data.getNode() != null) {
                    data.getNode().setStyle("-fx-bar-fill: #466948; -fx-background-radius: 5 5 0 0;");
                }
            }
            for (XYChart.Data<String, Number> data : seriesPengeluaran.getData()) {
                if (data.getNode() != null) {
                    data.getNode().setStyle("-fx-bar-fill: #A89279; -fx-background-radius: 5 5 0 0;");
                }
            }
        });
    }

    private void bangunDaftarTransaksi() {
        semuaTransaksi.clear();
        LocalDate batasAwal = YearMonth.now().minusMonths(jumlahBulanPeriode - 1L).atDay(1);

        for (Pembayaran p : semuaPembayaran) {
            if (p.getStatusVerifikasi() != StatusPembayaran.DITERIMA) {
                continue;
            }
            Reservasi res = petaReservasiById.get(p.getIdReservasi());
            if (res != null && (res.getStatus() == StatusReservasi.DIBATALKAN
                    || res.getStatus() == StatusReservasi.DITOLAK)) {
                continue;
            }
            LocalDateTime waktu = p.getWaktuVerifikasi() != null ? p.getWaktuVerifikasi() : p.getWaktuTransfer();
            if (waktu == null) {
                continue;
            }
            if (waktu.toLocalDate().isBefore(batasAwal)) {
                continue;
            }

            String kodeRes = res != null && res.getKodeReservasi() != null
                    ? res.getKodeReservasi()
                    : "RVS-" + p.getIdReservasi();
            String namaTipe = ambilNamaTipeKamarReservasi(p.getIdReservasi());
            String keterangan = namaTipe.isEmpty() ? kodeRes : kodeRes + " · " + namaTipe;

            semuaTransaksi.add(new BarisTransaksi(
                    waktu,
                    waktu.format(formatTanggalPendek),
                    keterangan,
                    "Reservasi",
                    p.getJumlah() != null ? p.getJumlah() : BigDecimal.ZERO,
                    true,
                    "Diterima",
                    "#2E7D32",
                    "#E8F5E9"
            ));
        }

        for (LaporanKerusakan lk : semuaKerusakan) {
            LocalDateTime waktu = lk.getCreatedAt();
            if (waktu == null || waktu.toLocalDate().isBefore(batasAwal)) {
                continue;
            }
            Kamar kamar = petaKamar.get(lk.getIdKamar());
            String noKamar = kamar != null ? kamar.getNomorKamar() : String.valueOf(lk.getIdKamar());
            String judulMasalah = (lk.getKategori() != null && !lk.getKategori().isBlank() ? lk.getKategori() : "Perbaikan")
                    + " Kamar " + noKamar;

            boolean selesai = lk.getStatus() == StatusLaporanKerusakan.SELESAI;
            semuaTransaksi.add(new BarisTransaksi(
                    waktu,
                    waktu.format(formatTanggalPendek),
                    judulMasalah,
                    "Est. Perawatan",
                    estimasiBiayaKerusakan(lk.getTingkat()),
                    false,
                    selesai ? "Selesai" : "Proses",
                    selesai ? "#2E7D32" : "#B27B16",
                    selesai ? "#E8F5E9" : "#F7EEDB"
            ));
        }

        semuaTransaksi.sort(Comparator.comparing(BarisTransaksi::waktu).reversed());
    }

    private String ambilNamaTipeKamarReservasi(long idReservasi) {
        List<DetailReservasi> details = petaDetailReservasi.get(idReservasi);
        if (details != null && !details.isEmpty() && details.get(0).getIdKamar() != null) {
            Kamar kamar = petaKamar.get(details.get(0).getIdKamar());
            if (kamar != null) {
                TipeKamar tipe = petaTipeKamar.get(kamar.getIdTipeKamar());
                if (tipe != null && tipe.getNamaTipe() != null) {
                    return tipe.getNamaTipe();
                }
            }
        }
        return "";
    }

    private void renderTabelTransaksi(List<BarisTransaksi> daftar) {
        vboxDaftarTransaksi.getChildren().clear();

        if (daftar.isEmpty()) {
            lblKosongTransaksi.setVisible(true);
            lblKosongTransaksi.setManaged(true);
            return;
        }

        lblKosongTransaksi.setVisible(false);
        lblKosongTransaksi.setManaged(false);

        List<BarisTransaksi> tampil = modeLihatSemua ? daftar : daftar.stream().limit(5).toList();
        for (BarisTransaksi item : tampil) {
            vboxDaftarTransaksi.getChildren().add(buatBarisTransaksiNode(item));
        }
    }

    private GridPane buatBarisTransaksiNode(BarisTransaksi item) {
        GridPane row = new GridPane();
        row.setStyle("-fx-border-color: #F2ECE3; -fx-border-width: 0 0 1 0; -fx-padding: 13 14;");

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(16.0);
        col1.setHalignment(HPos.CENTER);

        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(28.0);
        col2.setHalignment(HPos.CENTER);

        ColumnConstraints col3 = new ColumnConstraints();
        col3.setPercentWidth(18.0);
        col3.setHalignment(HPos.CENTER);

        ColumnConstraints col4 = new ColumnConstraints();
        col4.setPercentWidth(20.0);
        col4.setHalignment(HPos.CENTER);

        ColumnConstraints col5 = new ColumnConstraints();
        col5.setPercentWidth(18.0);
        col5.setHalignment(HPos.CENTER);

        row.getColumnConstraints().addAll(col1, col2, col3, col4, col5);
        row.getRowConstraints().add(new RowConstraints());

        Label lblTanggal = new Label(item.tanggalTeks());
        lblTanggal.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #3D332B;");

        Label lblKeterangan = new Label(item.keterangan());
        lblKeterangan.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #3D332B;");

        Label lblKategori = new Label(item.kategori());
        lblKategori.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #5C554D;");

        String tanda = item.pemasukan() ? "+ " : "− ";
        Label lblJumlah = new Label(tanda + rupiahFormat.format(item.nominal()));
        lblJumlah.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #3D332B;");

        Label lblStatus = new Label("● " + item.statusTeks());
        lblStatus.setAlignment(Pos.CENTER);
        lblStatus.setStyle("-fx-background-color: " + item.warnaBgStatus()
                + "; -fx-text-fill: " + item.warnaTeksStatus()
                + "; -fx-background-radius: 12; -fx-padding: 4 12; -fx-font-size: 11px; -fx-font-weight: bold;");

        row.add(lblTanggal, 0, 0);
        row.add(lblKeterangan, 1, 0);
        row.add(lblKategori, 2, 0);
        row.add(lblJumlah, 3, 0);
        row.add(lblStatus, 4, 0);

        return row;
    }

    private String formatNominalRingkas(BigDecimal nominal) {
        if (nominal == null) {
            return "Rp 0";
        }
        long val = nominal.longValue();
        long absVal = Math.abs(val);
        String prefix = val < 0 ? "-Rp " : "Rp ";

        if (absVal >= 1_000_000) {
            double jt = absVal / 1_000_000.0;
            return prefix + String.format(localeId, "%.1f jt", jt).replace(",0", "");
        }
        if (absVal >= 1_000) {
            double rb = absVal / 1_000.0;
            return prefix + String.format(localeId, "%.0frb", rb);
        }
        return rupiahFormat.format(nominal);
    }

    private String formatPersentasePerbandingan(BigDecimal sekarang, BigDecimal sebelumnya, String namaBulanLalu) {
        if (sebelumnya == null || sebelumnya.compareTo(BigDecimal.ZERO) == 0) {
            return "↑ Data bulan " + namaBulanLalu;
        }
        BigDecimal selisih = sekarang.subtract(sebelumnya);
        BigDecimal persen = selisih.multiply(BigDecimal.valueOf(100))
                .divide(sebelumnya.abs(), 0, RoundingMode.HALF_UP);
        long pVal = persen.longValue();
        if (pVal >= 0) {
            return "↑ " + pVal + "% dari " + namaBulanLalu;
        }
        return "↓ " + Math.abs(pVal) + "% dari " + namaBulanLalu;
    }

    @FXML
    public void ubahPeriode(ActionEvent event) {
        String pilihan = cbPeriode.getValue();
        if (pilihan == null) {
            return;
        }
        if (pilihan.startsWith("Bulan")) {
            jumlahBulanPeriode = 1;
        } else if (pilihan.startsWith("3")) {
            jumlahBulanPeriode = 3;
        } else if (pilihan.startsWith("12")) {
            jumlahBulanPeriode = 12;
        } else {
            jumlahBulanPeriode = 6;
        }
        perbaruiTampilanKeuangan();
    }

    @FXML
    public void lihatSemuaTransaksi(ActionEvent event) {
        modeLihatSemua = !modeLihatSemua;
        btnLihatSemua.setText(modeLihatSemua ? "Tampilkan Ringkas" : "Lihat Semua");
        renderTabelTransaksi(semuaTransaksi);
    }

    @FXML
    public void unduhCsv(ActionEvent event) {
        if (semuaTransaksi.isEmpty()) {
            tampilkanAlert(Alert.AlertType.INFORMATION, "Belum ada transaksi untuk diekspor pada periode ini.");
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Simpan Laporan Keuangan (CSV)");
        chooser.setInitialFileName("laporan-keuangan-" + YearMonth.now() + ".csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV (*.csv)", "*.csv"));
        File tujuan = chooser.showSaveDialog(btnEksporCsv.getScene().getWindow());
        if (tujuan == null) {
            return;
        }
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(tujuan), StandardCharsets.UTF_8))) {
            writer.write('\uFEFF');
            writer.write("Tanggal,Keterangan,Kategori,Tipe,Nominal,Status\n");
            for (BarisTransaksi item : semuaTransaksi) {
                writer.write(String.join(",",
                        csvQuote(item.waktu() != null ? item.waktu().toLocalDate().toString() : item.tanggalTeks()),
                        csvQuote(item.keterangan()),
                        csvQuote(item.kategori()),
                        csvQuote(item.pemasukan() ? "Pemasukan" : "Pengeluaran"),
                        item.nominal() != null ? item.nominal().toPlainString() : "0",
                        csvQuote(item.statusTeks())
                ));
                writer.write('\n');
            }
            tampilkanAlert(Alert.AlertType.INFORMATION, "Laporan CSV berhasil disimpan ke:\n" + tujuan.getAbsolutePath());
        } catch (Exception e) {
            tampilkanAlert(Alert.AlertType.ERROR, "Gagal mengekspor CSV: " + e.getMessage());
        }
    }

    private String csvQuote(String teks) {
        if (teks == null) {
            return "\"\"";
        }
        return "\"" + teks.replace("\"", "\"\"") + "\"";
    }

    @FXML
    public void unduhPdf(ActionEvent event) {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Pilih Direktori Penyimpanan Laporan PDF");
        Path folderDefault = Paths.get(System.getProperty("user.home"), "Documents");
        if (Files.isDirectory(folderDefault)) {
            chooser.setInitialDirectory(folderDefault.toFile());
        } else {
            Path home = Paths.get(System.getProperty("user.home"));
            if (Files.isDirectory(home)) {
                chooser.setInitialDirectory(home.toFile());
            }
        }

        File folderTujuan = chooser.showDialog(btnUnduhPdf.getScene().getWindow());
        if (folderTujuan == null) {
            return;
        }

        String namaFile = "laporan-keuangan-umah-hewika-"
                + LocalDate.now() + "-"
                + LocalTime.now().format(DateTimeFormatter.ofPattern("HHmmss"))
                + ".pdf";
        File fileTujuan = new File(folderTujuan, namaFile);

        try {
            Pengguna user = Session.getUser();
            String namaOwner = user != null
                    ? (user.getNamaLengkap() != null ? user.getNamaLengkap() : user.getUsername())
                    : "Owner";
            String periodeTeks = cbPeriode.getValue() != null ? cbPeriode.getValue() : "6 Bulan Terakhir";
            String infoTerlaris = lblTipeTerlaris != null ? lblTipeTerlaris.getText() : "";

            List<PdfLaporanExporter.KartuRingkasanPdf> kpi = List.of(
                    new PdfLaporanExporter.KartuRingkasanPdf(
                            lblJudulPendapatan.getText(), lblNilaiPendapatan.getText(), lblSubPendapatan.getText()),
                    new PdfLaporanExporter.KartuRingkasanPdf(
                            lblJudulPengeluaran.getText(), lblNilaiPengeluaran.getText(), lblSubPengeluaran.getText()),
                    new PdfLaporanExporter.KartuRingkasanPdf(
                            "Laba Bersih", lblNilaiLabaBersih.getText(), lblSubLabaBersih.getText()),
                    new PdfLaporanExporter.KartuRingkasanPdf(
                            "Rata-rata / Malam", lblNilaiRataMalam.getText(), lblSubRataMalam.getText())
            );

            YearMonth bulanAkhir = YearMonth.now();
            int jumlahBulanGrafik = jumlahBulanPeriode == 1 ? 6 : jumlahBulanPeriode;
            List<PdfLaporanExporter.RingkasanBulananPdf> bulanan = new ArrayList<>();
            DateTimeFormatter fmtBulanTahun = DateTimeFormatter.ofPattern("MMM yyyy", localeId);
            for (int i = jumlahBulanGrafik - 1; i >= 0; i--) {
                YearMonth ym = bulanAkhir.minusMonths(i);
                BigDecimal pend = hitungPendapatanBulan(ym);
                BigDecimal peng = hitungPengeluaranBulan(ym);
                bulanan.add(new PdfLaporanExporter.RingkasanBulananPdf(
                        ym.format(fmtBulanTahun),
                        pend,
                        peng,
                        pend.subtract(peng)
                ));
            }

            List<PdfLaporanExporter.BarisTransaksiPdf> transaksiPdf = new ArrayList<>();
            for (BarisTransaksi item : semuaTransaksi) {
                transaksiPdf.add(new PdfLaporanExporter.BarisTransaksiPdf(
                        item.tanggalTeks(),
                        item.keterangan(),
                        item.kategori(),
                        item.nominal(),
                        item.pemasukan(),
                        item.statusTeks()
                ));
            }

            PdfLaporanExporter.simpanLaporanKeuangan(
                    fileTujuan,
                    namaOwner,
                    periodeTeks,
                    infoTerlaris,
                    kpi,
                    bulanan,
                    transaksiPdf
            );

            tampilkanAlert(Alert.AlertType.INFORMATION,
                    "Laporan keuangan PDF berhasil disimpan ke:\n" + fileTujuan.getAbsolutePath());
        } catch (Exception e) {
            tampilkanAlert(Alert.AlertType.ERROR, "Gagal mengekspor laporan PDF: " + e.getMessage());
        }
    }

    private void tampilkanAlert(Alert.AlertType tipe, String pesan) {
        Alert alert = new Alert(tipe, pesan, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}