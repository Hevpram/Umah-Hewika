package com.umahhewika.controller.tamu;

import com.umahhewika.dao.kamar.KamarDao;
import com.umahhewika.dao.kamar.TipeKamarDao;
import com.umahhewika.dao.member.JenisMemberDao;
import com.umahhewika.dao.member.KartuMemberDao;
import com.umahhewika.dao.reservasi.DetailReservasiDao;
import com.umahhewika.dao.reservasi.ReservasiDao;
import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.kamar.Kamar;
import com.umahhewika.model.kamar.TipeKamar;
import com.umahhewika.model.member.JenisMember;
import com.umahhewika.model.member.KartuMember;
import com.umahhewika.model.pengguna.Tamu;
import com.umahhewika.model.reservasi.DetailReservasi;
import com.umahhewika.model.reservasi.Reservasi;
import com.umahhewika.model.reservasi.enums.StatusReservasi;
import com.umahhewika.util.Session;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;

import java.io.File;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Controller halaman Riwayat Menginap Tamu: hanya menampilkan reservasi milik tamu
 * yang sudah selesai (status check_out).
 */
public class TamuRiwayatController {

    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID"));
    private static final NumberFormat FORMAT_RUPIAH =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    @FXML private SidebarTamuController sidebarController;

    @FXML private TextField txtCariRiwayat;
    @FXML private ImageView imgAvatarTopbar;
    @FXML private Label lblNamaTopbar;
    @FXML private Label lblMemberTopbar;

    @FXML private Label lblPesan;
    @FXML private Label lblTotalKunjungan;
    @FXML private Label lblTotalMalam;
    @FXML private Label lblTotalPengeluaran;
    @FXML private Label lblJumlahBaris;

    @FXML private TableView<RiwayatRow> tblRiwayat;
    @FXML private TableColumn<RiwayatRow, String> colKode;
    @FXML private TableColumn<RiwayatRow, String> colKamar;
    @FXML private TableColumn<RiwayatRow, String> colCheckin;
    @FXML private TableColumn<RiwayatRow, String> colCheckout;
    @FXML private TableColumn<RiwayatRow, String> colMalamTamu;
    @FXML private TableColumn<RiwayatRow, String> colTotal;
    @FXML private TableColumn<RiwayatRow, String> colStatus;

    private final ReservasiDao reservasiDao = new ReservasiDao();
    private final DetailReservasiDao detailReservasiDao = new DetailReservasiDao();
    private final KamarDao kamarDao = new KamarDao();
    private final TipeKamarDao tipeKamarDao = new TipeKamarDao();
    private final KartuMemberDao kartuMemberDao = new KartuMemberDao();
    private final JenisMemberDao jenisMemberDao = new JenisMemberDao();

    private final ObservableList<RiwayatRow> semuaRiwayat = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        if (sidebarController != null) {
            sidebarController.setAktif("riwayat");
        }

        imgAvatarTopbar.setClip(new Circle(18, 18, 18));
        siapkanTabel();

        if (Session.getUser() instanceof Tamu tamu) {
            muatTopbar(tamu);
            muatRiwayatMenginap(tamu);
        } else {
            tampilkanError("Sesi tamu tidak ditemukan. Silakan masuk sebagai tamu terlebih dahulu.");
        }
    }

    private void muatTopbar(Tamu tamu) {
        lblNamaTopbar.setText(tamu.getNamaLengkap() != null ? tamu.getNamaLengkap() : "Tamu");

        try {
            KartuMember kartu = kartuMemberDao.findByIdTamu(tamu.getIdTamu());
            JenisMember jenis = jenisMemberDao.findById(kartu.getIdJenisMember());
            lblMemberTopbar.setText("Member " + jenis.getNamaJenis());
        } catch (DataTidakDitemukanException | SQLException e) {
            lblMemberTopbar.setText("Tamu Reguler");
        }

        Image image = null;
        String pathFoto = tamu.getFotoProfil();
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
        imgAvatarTopbar.setImage(image);
    }

    private void siapkanTabel() {
        colKode.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().kodeReservasi()));
        colKamar.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().infoKamar()));
        colCheckin.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().tanggalCheckin()));
        colCheckout.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().tanggalCheckout()));
        colMalamTamu.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().durasiTamu()));
        colTotal.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().totalHarga()));
        colStatus.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().statusTeks()));

        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label badge = new Label(item);
                badge.getStyleClass().addAll("badge", "badge-check-out");
                setGraphic(badge);
                setText(null);
            }
        });

        FilteredList<RiwayatRow> filtered = new FilteredList<>(semuaRiwayat, item -> true);
        txtCariRiwayat.textProperty().addListener((obs, lama, baru) -> {
            String kata = baru == null ? "" : baru.trim().toLowerCase(Locale.ROOT);
            filtered.setPredicate(row -> kata.isEmpty()
                    || row.kodeReservasi().toLowerCase(Locale.ROOT).contains(kata)
                    || row.infoKamar().toLowerCase(Locale.ROOT).contains(kata)
                    || row.tanggalCheckin().toLowerCase(Locale.ROOT).contains(kata));
            lblJumlahBaris.setText(filtered.size() + " riwayat");
        });

        tblRiwayat.setItems(filtered);
    }

    private void muatRiwayatMenginap(Tamu tamu) {
        semuaRiwayat.clear();
        try {
            Map<Long, Kamar> mapKamar = new HashMap<>();
            for (Kamar k : kamarDao.findAll()) {
                mapKamar.put(k.getIdKamar(), k);
            }
            Map<Long, TipeKamar> mapTipe = new HashMap<>();
            for (TipeKamar t : tipeKamarDao.findAll()) {
                mapTipe.put(t.getIdTipeKamar(), t);
            }

            List<Reservasi> semuaReservasi = reservasiDao.findByIdTamu(tamu.getIdTamu());
            int totalKunjungan = 0;
            long totalMalam = 0;
            BigDecimal totalPengeluaran = BigDecimal.ZERO;

            for (Reservasi r : semuaReservasi) {
                if (r.getStatus() != StatusReservasi.CHECK_OUT) {
                    continue;
                }

                totalKunjungan++;
                long malam = hitungMalam(r.getTanggalCheckin(), r.getTanggalCheckout());
                totalMalam += malam;
                if (r.getTotalHarga() != null) {
                    totalPengeluaran = totalPengeluaran.add(r.getTotalHarga());
                }

                String infoKamar = ambilInfoKamar(r.getIdReservasi(), mapKamar, mapTipe);
                semuaRiwayat.add(new RiwayatRow(
                        r.getKodeReservasi(),
                        infoKamar,
                        formatTanggal(r.getTanggalCheckin()),
                        formatTanggal(r.getTanggalCheckout()),
                        malam + " malam • " + r.getJumlahTamu() + " tamu",
                        formatRupiah(r.getTotalHarga())
                ));
            }

            lblTotalKunjungan.setText(String.valueOf(totalKunjungan));
            lblTotalMalam.setText(totalMalam + " malam");
            lblTotalPengeluaran.setText(formatRupiah(totalPengeluaran));
            lblJumlahBaris.setText(semuaRiwayat.size() + " riwayat");
        } catch (SQLException e) {
            tampilkanError("Gagal memuat riwayat menginap: " + e.getMessage());
        }
    }

    private String ambilInfoKamar(long idReservasi, Map<Long, Kamar> mapKamar, Map<Long, TipeKamar> mapTipe)
            throws SQLException {
        List<DetailReservasi> details = detailReservasiDao.findByIdReservasi(idReservasi);
        if (details.isEmpty()) {
            return "-";
        }
        List<String> labelKamar = new ArrayList<>();
        for (DetailReservasi detail : details) {
            Long idKamar = detail.getIdKamar();
            if (idKamar == null) {
                labelKamar.add("Kamar belum ditetapkan");
                continue;
            }
            Kamar kamar = mapKamar.get(idKamar);
            if (kamar == null) {
                labelKamar.add("Kamar #" + idKamar);
                continue;
            }
            TipeKamar tipe = mapTipe.get(kamar.getIdTipeKamar());
            String namaTipe = tipe != null ? tipe.getNamaTipe() : "Kamar";
            labelKamar.add(namaTipe + " • Kamar " + kamar.getNomorKamar());
        }
        return String.join(", ", labelKamar);
    }

    private long hitungMalam(LocalDate checkin, LocalDate checkout) {
        if (checkin == null || checkout == null) {
            return 1;
        }
        return Math.max(1, ChronoUnit.DAYS.between(checkin, checkout));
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

    private void tampilkanError(String pesan) {
        lblPesan.setText(pesan);
        lblPesan.getStyleClass().setAll("error-label");
        lblPesan.setStyle("-fx-background-color: #FCE8E6; -fx-padding: 10 14; -fx-background-radius: 8;");
        lblPesan.setVisible(true);
        lblPesan.setManaged(true);
    }

    public static class RiwayatRow {
        private final String kodeReservasi;
        private final String infoKamar;
        private final String tanggalCheckin;
        private final String tanggalCheckout;
        private final String durasiTamu;
        private final String totalHarga;

        public RiwayatRow(String kodeReservasi, String infoKamar, String tanggalCheckin,
                          String tanggalCheckout, String durasiTamu, String totalHarga) {
            this.kodeReservasi = kodeReservasi;
            this.infoKamar = infoKamar;
            this.tanggalCheckin = tanggalCheckin;
            this.tanggalCheckout = tanggalCheckout;
            this.durasiTamu = durasiTamu;
            this.totalHarga = totalHarga;
        }

        public String kodeReservasi() {
            return kodeReservasi;
        }

        public String infoKamar() {
            return infoKamar;
        }

        public String tanggalCheckin() {
            return tanggalCheckin;
        }

        public String tanggalCheckout() {
            return tanggalCheckout;
        }

        public String durasiTamu() {
            return durasiTamu;
        }

        public String totalHarga() {
            return totalHarga;
        }

        public String statusTeks() {
            return "Check-out";
        }
    }
}
