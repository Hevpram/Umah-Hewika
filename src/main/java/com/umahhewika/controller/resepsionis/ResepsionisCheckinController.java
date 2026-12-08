package com.umahhewika.controller.resepsionis;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import com.umahhewika.dao.kamar.KamarDao;
import com.umahhewika.dao.reservasi.ReservasiDao;
import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.kamar.enums.StatusKamar;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.model.reservasi.Reservasi;
import com.umahhewika.model.reservasi.enums.StatusReservasi;
import com.umahhewika.util.Koneksi;
import com.umahhewika.util.Session;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class ResepsionisCheckinController {

    private static final double TINGGI_HEADER_TABEL = 44.0;
    private static final double TINGGI_BARIS_TABEL = 64.0;

    private final ReservasiDao reservasiDao = new ReservasiDao();
    private final KamarDao kamarDao = new KamarDao();
    private final NumberFormat formatRupiah = NumberFormat.getInstance(new Locale("id", "ID"));

    @FXML
    private VBox sidebarResepsionis;

    @FXML
    private TextField searchField;

    @FXML
    private Label avatarInitialLabel;

    @FXML
    private ImageView avatarImageView;

    @FXML
    private Label namaUserLabel;

    @FXML
    private Label roleUserLabel;

    @FXML
    private Label lblStatCheckIn;

    @FXML
    private Label lblDeltaCheckIn;

    @FXML
    private Label lblStatCheckOut;

    @FXML
    private Label lblDeltaCheckOut;

    @FXML
    private Label lblStatMenginap;

    @FXML
    private Label lblDeltaMenginap;

    @FXML
    private HBox boxPesanStatus;

    @FXML
    private Circle dotPesanStatus;

    @FXML
    private Label lblPesanStatus;

    @FXML
    private Button btnLihatSemuaKedatangan;

    @FXML
    private Button btnLihatSemuaKeberangkatan;

    @FXML
    private TableView<ItemReservasi> tblKedatangan;

    @FXML
    private TableColumn<ItemReservasi, String> colKedatanganTamu;

    @FXML
    private TableColumn<ItemReservasi, String> colKedatanganKamar;

    @FXML
    private TableColumn<ItemReservasi, String> colKedatanganMalam;

    @FXML
    private TableColumn<ItemReservasi, String> colKedatanganPembayaran;

    @FXML
    private TableColumn<ItemReservasi, String> colKedatanganStatus;

    @FXML
    private TableColumn<ItemReservasi, Void> colKedatanganAksi;

    @FXML
    private TableView<ItemReservasi> tblKeberangkatan;

    @FXML
    private TableColumn<ItemReservasi, String> colKeberangkatanTamu;

    @FXML
    private TableColumn<ItemReservasi, String> colKeberangkatanKamar;

    @FXML
    private TableColumn<ItemReservasi, String> colKeberangkatanMalam;

    @FXML
    private TableColumn<ItemReservasi, String> colKeberangkatanTagihan;

    @FXML
    private TableColumn<ItemReservasi, String> colKeberangkatanStatus;

    @FXML
    private TableColumn<ItemReservasi, Void> colKeberangkatanAksi;

    private List<ItemReservasi> semuaItemReservasi = new ArrayList<>();
    private boolean tampilSemuaKedatangan = false;
    private boolean tampilSemuaKeberangkatan = false;

    @FXML
    public void initialize() {
        aktifkanMenuSidebar("checkin");
        muatProfilTopBar();
        konfigurasiTampilanTabel(tblKedatangan, "Tidak ada jadwal kedatangan tamu hari ini.");
        konfigurasiTampilanTabel(tblKeberangkatan, "Tidak ada jadwal keberangkatan tamu hari ini.");
        konfigurasiTabelKedatangan();
        konfigurasiTabelKeberangkatan();

        if (searchField != null) {
            searchField.textProperty().addListener((obs, lama, baru) -> cariReservasiByKodeAtauNama(baru));
            searchField.setOnAction(e -> cariReservasiByKodeAtauNama(searchField.getText()));
        }

        muatDataReservasi();
    }

    private void aktifkanMenuSidebar(String targetKey) {
        if (sidebarResepsionis == null) {
            return;
        }
        for (Node node : sidebarResepsionis.getChildren()) {
            if (node instanceof Button btn && btn.getStyleClass().contains("sidebar-item")) {
                Object data = btn.getUserData();
                if (targetKey.equals(data)) {
                    if (!btn.getStyleClass().contains("active")) {
                        btn.getStyleClass().add("active");
                    }
                } else {
                    btn.getStyleClass().remove("active");
                }
            }
        }
    }

    private void muatProfilTopBar() {
        Pengguna user = Session.getUser();
        String nama = (user != null && user.getNamaLengkap() != null && !user.getNamaLengkap().isBlank())
                ? user.getNamaLengkap()
                : "Made Ayu";
        namaUserLabel.setText(nama);
        roleUserLabel.setText("Resepsionis");

        if (avatarInitialLabel != null) {
            String[] bagian = nama.trim().split("\\s+");
            String inisial = bagian.length >= 2
                    ? ("" + bagian[0].charAt(0) + bagian[1].charAt(0)).toUpperCase()
                    : nama.substring(0, Math.min(2, nama.length())).toUpperCase();
            avatarInitialLabel.setText(inisial);
        }

        if (avatarImageView != null) {
            Circle clip = new Circle(19, 19, 19);
            avatarImageView.setClip(clip);
            URL avatarUrl = getClass().getResource("/com/umahhewika/images/foto_profil/staff.png");
            if (avatarUrl != null) {
                avatarImageView.setImage(new Image(avatarUrl.toExternalForm()));
                if (avatarInitialLabel != null) {
                    avatarInitialLabel.setVisible(false);
                }
            }
        }
    }

    private void konfigurasiTampilanTabel(TableView<ItemReservasi> table, String pesanKosong) {
        table.setFixedCellSize(TINGGI_BARIS_TABEL);
        Label placeholder = new Label(pesanKosong);
        placeholder.setStyle("-fx-font-family: 'Montserrat'; -fx-font-size: 13px; -fx-text-fill: #6E6259;");
        table.setPlaceholder(placeholder);

        table.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(ItemReservasi item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
                } else {
                    setStyle(
                            "-fx-background-color: #FFFFFF;"
                            + " -fx-border-color: transparent transparent #EDE5D8 transparent;"
                            + " -fx-border-width: 0 0 1 0;"
                    );
                }
            }
        });

        table.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            if (newSkin != null) {
                Platform.runLater(() -> rapikanHeaderTabel(table));
            }
        });
        Platform.runLater(() -> rapikanHeaderTabel(table));
    }

    private void aturHeaderKolomTengahBold(TableColumn<?, ?>... kolomList) {
        for (TableColumn<?, ?> col : kolomList) {
            String judul = col.getText();
            if (judul != null && !judul.isEmpty()) {
                Label lblHeader = new Label(judul);
                lblHeader.setMaxWidth(Double.MAX_VALUE);
                lblHeader.setAlignment(Pos.CENTER);
                lblHeader.setStyle(
                        "-fx-font-family: 'Montserrat';"
                        + " -fx-font-size: 13px;"
                        + " -fx-font-weight: bold;"
                        + " -fx-text-fill: #3D332B;"
                        + " -fx-alignment: center;"
                );
                col.setText("");
                col.setGraphic(lblHeader);
            }
        }
    }

    private void rapikanHeaderTabel(TableView<?> table) {
        Node headerBg = table.lookup(".column-header-background");
        if (headerBg != null) {
            headerBg.setStyle(
                    "-fx-background-color: #F7F3E9;"
                    + " -fx-background-radius: 8 8 0 0;"
                    + " -fx-border-color: transparent transparent #EDE5D8 transparent;"
                    + " -fx-border-width: 0 0 1 0;"
            );
        }
        Node filler = table.lookup(".filler");
        if (filler != null) {
            filler.setStyle("-fx-background-color: transparent;");
        }
        for (Node header : table.lookupAll(".column-header")) {
            header.setStyle(
                    "-fx-background-color: transparent;"
                    + " -fx-border-color: transparent;"
                    + " -fx-alignment: center;"
                    + " -fx-min-height: 44px;"
                    + " -fx-pref-height: 44px;"
            );
            Node label = header.lookup(".label");
            if (label instanceof Label lbl) {
                lbl.setMaxWidth(Double.MAX_VALUE);
                lbl.setAlignment(Pos.CENTER);
                lbl.setStyle(
                        "-fx-font-family: 'Montserrat';"
                        + " -fx-font-size: 13px;"
                        + " -fx-font-weight: bold;"
                        + " -fx-text-fill: #3D332B;"
                        + " -fx-alignment: center;"
                );
            }
        }
    }

    private void sesuaikanTinggiTabel(TableView<ItemReservasi> table, int jumlahBaris) {
        int barisTampil = Math.max(1, jumlahBaris);
        double tinggi = TINGGI_HEADER_TABEL + (barisTampil * TINGGI_BARIS_TABEL) + 4.0;
        table.setMinHeight(tinggi);
        table.setPrefHeight(tinggi);
        table.setMaxHeight(tinggi);
        Platform.runLater(() -> rapikanHeaderTabel(table));
    }

    private void muatDataReservasi() {
        try {
            List<Reservasi> daftarReservasi = reservasiDao.findAll();
            this.semuaItemReservasi = daftarReservasi.stream()
                    .map(this::lengkapiDataReservasi)
                    .collect(Collectors.toList());
            perbaruiStatistikDanTabel(semuaItemReservasi);
        } catch (SQLException e) {
            e.printStackTrace();
            tampilkanPesan("Gagal memuat data reservasi: " + e.getMessage(), true);
        }
    }

    /**
     * 1. Cari reservasi berdasarkan kode reservasi (via ReservasiDao.findByKode) atau nama tamu.
     */
    private void cariReservasiByKodeAtauNama(String keyword) {
        String kataKunci = keyword == null ? "" : keyword.trim();
        if (kataKunci.isEmpty()) {
            perbaruiStatistikDanTabel(semuaItemReservasi);
            return;
        }

        List<ItemReservasi> hasil = new ArrayList<>();
        try {
            Reservasi cocokKode = reservasiDao.findByKode(kataKunci.toUpperCase());
            hasil.add(lengkapiDataReservasi(cocokKode));
        } catch (DataTidakDitemukanException notFound) {
            String lower = kataKunci.toLowerCase();
            hasil = semuaItemReservasi.stream()
                    .filter(item -> (item.reservasi.getKodeReservasi() != null
                            && item.reservasi.getKodeReservasi().toLowerCase().contains(lower))
                            || (item.namaTamu != null && item.namaTamu.toLowerCase().contains(lower)))
                    .collect(Collectors.toList());
        } catch (SQLException e) {
            e.printStackTrace();
            tampilkanPesan("Terjadi kesalahan saat mencari reservasi: " + e.getMessage(), true);
            return;
        }

        perbaruiStatistikDanTabel(hasil);
    }

    private void perbaruiStatistikDanTabel(List<ItemReservasi> sumberData) {
        LocalDate hariIni = LocalDate.now();

        List<ItemReservasi> kedatangan = sumberData.stream()
                .filter(item -> {
                    StatusReservasi st = item.reservasi.getStatus();
                    return st != StatusReservasi.CHECK_IN
                            && st != StatusReservasi.CHECK_OUT
                            && st != StatusReservasi.DIBATALKAN
                            && st != StatusReservasi.DITOLAK;
                })
                .filter(item -> tampilSemuaKedatangan
                        || (item.reservasi.getTanggalCheckin() != null
                        && item.reservasi.getTanggalCheckin().isEqual(hariIni)))
                .collect(Collectors.toList());

        List<ItemReservasi> keberangkatan = sumberData.stream()
                .filter(item -> item.reservasi.getStatus() == StatusReservasi.CHECK_IN)
                .filter(item -> tampilSemuaKeberangkatan
                        || (item.reservasi.getTanggalCheckout() != null
                        && !item.reservasi.getTanggalCheckout().isAfter(hariIni)))
                .collect(Collectors.toList());

        long jumlahCheckInHariIni = semuaItemReservasi.stream()
                .filter(item -> item.reservasi.getTanggalCheckin() != null
                        && item.reservasi.getTanggalCheckin().isEqual(hariIni))
                .filter(item -> item.reservasi.getStatus() != StatusReservasi.DIBATALKAN
                        && item.reservasi.getStatus() != StatusReservasi.DITOLAK)
                .count();

        long jumlahCheckOutHariIni = semuaItemReservasi.stream()
                .filter(item -> item.reservasi.getTanggalCheckout() != null
                        && item.reservasi.getTanggalCheckout().isEqual(hariIni))
                .filter(item -> item.reservasi.getStatus() == StatusReservasi.CHECK_IN
                        || item.reservasi.getStatus() == StatusReservasi.CHECK_OUT)
                .count();

        long jumlahTamuMenginap = semuaItemReservasi.stream()
                .filter(item -> item.reservasi.getStatus() == StatusReservasi.CHECK_IN)
                .count();

        lblStatCheckIn.setText(String.valueOf(jumlahCheckInHariIni));
        lblStatCheckOut.setText(String.valueOf(jumlahCheckOutHariIni));
        lblStatMenginap.setText(String.valueOf(jumlahTamuMenginap));

        tblKedatangan.setItems(FXCollections.observableArrayList(kedatangan));
        tblKeberangkatan.setItems(FXCollections.observableArrayList(keberangkatan));
        sesuaikanTinggiTabel(tblKedatangan, kedatangan.size());
        sesuaikanTinggiTabel(tblKeberangkatan, keberangkatan.size());
    }

    /**
     * 2. Check-in hanya boleh dilakukan jika status reservasi sudah StatusReservasi.DIKONFIRMASI.
     * Jika belum dikonfirmasi, tampilkan pesan peringatan dan jangan dipaksa.
     * Jika sudah dikonfirmasi, ubah status reservasi ke CHECK_IN dan kamar.status ke TERISI.
     */
    private void prosesCheckIn(ItemReservasi item) {
        if (item == null || item.reservasi == null) {
            return;
        }

        Reservasi reservasi = item.reservasi;
        if (reservasi.getStatus() != StatusReservasi.DIKONFIRMASI) {
            String statusSaatIni = reservasi.getStatus() != null
                    ? formatLabelStatus(reservasi.getStatus())
                    : "Belum Dikonfirmasi";
            tampilkanPesan(
                    "Check-in ditolak untuk " + safeText(item.namaTamu) + " (" + safeText(reservasi.getKodeReservasi())
                    + "): Status reservasi masih \"" + statusSaatIni + "\". Reservasi harus berstatus DIKONFIRMASI terlebih dahulu.",
                    true
            );
            return;
        }

        try {
            if (item.daftarIdKamar.isEmpty()) {
                tampilkanPesan(
                        "Check-in ditolak untuk " + safeText(item.namaTamu) + " (" + safeText(reservasi.getKodeReservasi())
                        + "): Belum ada nomor kamar yang ditetapkan untuk reservasi ini.",
                        true
                );
                return;
            }
            for (Long idKamar : item.daftarIdKamar) {
                if (idKamar == null || idKamar <= 0) {
                    tampilkanPesan("Check-in ditolak: data kamar tidak valid.", true);
                    return;
                }
                var kamar = kamarDao.findById(idKamar);
                if (kamar.getStatus() != StatusKamar.TERSEDIA) {
                    tampilkanPesan(
                            "Check-in ditolak: Kamar " + safeText(kamar.getNomorKamar())
                            + " saat ini berstatus \"" + kamar.getStatus().getDbValue() + "\" (belum tersedia).",
                            true
                    );
                    return;
                }
            }

            reservasiDao.updateStatus(reservasi.getIdReservasi(), StatusReservasi.CHECK_IN);
            for (Long idKamar : item.daftarIdKamar) {
                kamarDao.updateStatus(idKamar, StatusKamar.TERISI);
            }

            tampilkanPesan(
                    "Check-in berhasil untuk " + safeText(item.namaTamu)
                    + " · Kamar " + safeText(item.infoKamar) + " kini berstatus TERISI.",
                    false
            );
            muatDataReservasi();
        } catch (SQLException | DataTidakDitemukanException e) {
            e.printStackTrace();
            tampilkanPesan("Gagal memproses check-in: " + e.getMessage(), true);
        }
    }

    /**
     * 3. Check-out: ubah status reservasi ke StatusReservasi.CHECK_OUT
     * dan kamar.status ke StatusKamar.PERLU_DIBERSIHKAN agar muncul di antrian housekeeping.
     */
    private void prosesCheckOut(ItemReservasi item) {
        if (item == null || item.reservasi == null) {
            return;
        }

        Reservasi reservasi = item.reservasi;
        if (reservasi.getStatus() != StatusReservasi.CHECK_IN) {
            tampilkanPesan("Check-out hanya dapat dilakukan untuk tamu yang sedang berstatus CHECK_IN.", true);
            return;
        }

        try {
            reservasiDao.updateStatus(reservasi.getIdReservasi(), StatusReservasi.CHECK_OUT);
            for (Long idKamar : item.daftarIdKamar) {
                if (idKamar != null && idKamar > 0) {
                    kamarDao.updateStatus(idKamar, StatusKamar.PERLU_DIBERSIHKAN);
                }
            }

            tampilkanPesan(
                    "Check-out berhasil untuk " + safeText(item.namaTamu)
                    + " · Kamar " + safeText(item.infoKamar) + " telah diubah ke PERLU_DIBERSIHKAN (antrian housekeeping).",
                    false
            );
            muatDataReservasi();
        } catch (SQLException | DataTidakDitemukanException e) {
            e.printStackTrace();
            tampilkanPesan("Gagal memproses check-out: " + e.getMessage(), true);
        }
    }

    private ItemReservasi lengkapiDataReservasi(Reservasi r) {
        ItemReservasi item = new ItemReservasi(r);
        try (Connection c = Koneksi.getConnection()) {
            String sqlTamu = "SELECT u.nama_lengkap FROM tamu t JOIN users u ON u.id_user = t.id_user WHERE t.id_tamu = ?";
            try (PreparedStatement ps = c.prepareStatement(sqlTamu)) {
                ps.setLong(1, r.getIdTamu());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        item.namaTamu = rs.getString("nama_lengkap");
                    }
                }
            } catch (SQLException ignored) {
                item.namaTamu = "Tamu #" + r.getIdTamu();
            }

            String sqlKamar = "SELECT d.id_kamar, k.nomor_kamar, t.nama_tipe "
                    + "FROM detail_reservasi d "
                    + "LEFT JOIN kamar k ON k.id_kamar = d.id_kamar "
                    + "LEFT JOIN tipe_kamar t ON t.id_tipe_kamar = k.id_tipe_kamar "
                    + "WHERE d.id_reservasi = ?";
            List<String> labelKamarList = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(sqlKamar)) {
                ps.setLong(1, r.getIdReservasi());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        long idKamar = rs.getLong("id_kamar");
                        if (!rs.wasNull() && idKamar > 0) {
                            item.daftarIdKamar.add(idKamar);
                        }
                        String tipe = rs.getString("nama_tipe");
                        String nomor = rs.getString("nomor_kamar");
                        if (tipe != null && nomor != null) {
                            String tipeRingkas = tipe.toLowerCase().startsWith("kamar ")
                                    ? tipe.substring(6).trim()
                                    : tipe;
                            labelKamarList.add(tipeRingkas + " · " + nomor);
                        } else if (nomor != null) {
                            labelKamarList.add("Kamar " + nomor);
                        }
                    }
                }
            } catch (SQLException ignored) {
            }

            if (!labelKamarList.isEmpty()) {
                item.infoKamar = String.join(", ", labelKamarList);
            }

            String sqlBayar = "SELECT COUNT(*) FROM pembayaran WHERE id_reservasi = ? AND status_verifikasi = 'diterima'";
            try (PreparedStatement ps = c.prepareStatement(sqlBayar)) {
                ps.setLong(1, r.getIdReservasi());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        item.sudahLunas = rs.getInt(1) > 0;
                    }
                }
            } catch (SQLException ignored) {
                item.sudahLunas = r.getStatus() == StatusReservasi.DIKONFIRMASI
                        || r.getStatus() == StatusReservasi.CHECK_IN;
            }

            item.tagihanTambahan = BigDecimal.ZERO;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return item;
    }

    private void konfigurasiTabelKedatangan() {
        aturHeaderKolomTengahBold(
                colKedatanganTamu,
                colKedatanganKamar,
                colKedatanganMalam,
                colKedatanganPembayaran,
                colKedatanganStatus,
                colKedatanganAksi
        );

        colKedatanganTamu.setCellValueFactory(data -> new SimpleStringProperty(safeText(data.getValue().namaTamu)));
        colKedatanganTamu.setCellFactory(col -> createTamuCell());

        colKedatanganKamar.setCellValueFactory(data -> new SimpleStringProperty(safeText(data.getValue().infoKamar)));
        colKedatanganKamar.setCellFactory(col -> createCenteredTextCell());

        colKedatanganMalam.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(hitungMalam(data.getValue().reservasi))));
        colKedatanganMalam.setCellFactory(col -> createCenteredTextCell());

        colKedatanganPembayaran.setCellValueFactory(data -> {
            ItemReservasi item = data.getValue();
            boolean lunas = item.sudahLunas
                    || item.reservasi.getStatus() == StatusReservasi.DIKONFIRMASI
                    || item.reservasi.getStatus() == StatusReservasi.CHECK_IN;
            return new SimpleStringProperty(lunas ? "Lunas" : "Menunggu");
        });
        colKedatanganPembayaran.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    return;
                }
                setAlignment(Pos.CENTER);
                boolean lunas = "Lunas".equalsIgnoreCase(item);
                setGraphic(buatBadgePill(
                        item,
                        lunas ? "#E5EFE6" : "#F3EAD3",
                        lunas ? "#4C774B" : "#9B7732"
                ));
            }
        });

        colKedatanganStatus.setCellValueFactory(data ->
                new SimpleStringProperty(formatLabelStatus(data.getValue().reservasi.getStatus())));
        colKedatanganStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    return;
                }
                setAlignment(Pos.CENTER);
                boolean dikonfirmasi = "Dikonfirmasi".equalsIgnoreCase(item);
                setGraphic(buatBadgePill(
                        item,
                        dikonfirmasi ? "#E5EFE6" : "#F3EAD3",
                        dikonfirmasi ? "#4C774B" : "#9B7732"
                ));
            }
        });

        colKedatanganAksi.setCellFactory(col -> new TableCell<>() {
            private final Button btnCheckIn = new Button("Check-in");
            private final Button btnPindah = new Button("Pindah");
            private final HBox box = new HBox(8.0, btnCheckIn, btnPindah);

            {
                box.setAlignment(Pos.CENTER);
                btnCheckIn.setStyle(
                        "-fx-background-color: #E8EFE7; -fx-border-color: #4C774B; -fx-border-width: 1; -fx-border-radius: 8;"
                        + " -fx-background-radius: 8; -fx-padding: 6 14 6 14; -fx-font-family: 'Montserrat';"
                        + " -fx-font-size: 12.5px; -fx-font-weight: 600; -fx-text-fill: #3D663C; -fx-cursor: hand;"
                );
                btnPindah.setStyle(
                        "-fx-background-color: #FFFFFF; -fx-border-color: #5B3A28; -fx-border-width: 1; -fx-border-radius: 8;"
                        + " -fx-background-radius: 8; -fx-padding: 6 14 6 14; -fx-font-family: 'Montserrat';"
                        + " -fx-font-size: 12.5px; -fx-font-weight: 600; -fx-text-fill: #5B3A28; -fx-cursor: hand;"
                );

                btnCheckIn.setOnAction(e -> {
                    int idx = getIndex();
                    if (idx >= 0 && idx < getTableView().getItems().size()) {
                        prosesCheckIn(getTableView().getItems().get(idx));
                    }
                });

                btnPindah.setOnAction(e -> {
                    int idx = getIndex();
                    if (idx >= 0 && idx < getTableView().getItems().size()) {
                        ItemReservasi item = getTableView().getItems().get(idx);
                        tampilkanPesan("Reservasi " + safeText(item.reservasi.getKodeReservasi())
                                + " dipilih untuk pindah kamar.", false);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getIndex() < 0 || getIndex() >= getTableView().getItems().size()) {
                    setGraphic(null);
                } else {
                    setAlignment(Pos.CENTER);
                    setGraphic(box);
                }
            }
        });
    }

    private void konfigurasiTabelKeberangkatan() {
        aturHeaderKolomTengahBold(
                colKeberangkatanTamu,
                colKeberangkatanKamar,
                colKeberangkatanMalam,
                colKeberangkatanTagihan,
                colKeberangkatanStatus,
                colKeberangkatanAksi
        );

        colKeberangkatanTamu.setCellValueFactory(data -> new SimpleStringProperty(safeText(data.getValue().namaTamu)));
        colKeberangkatanTamu.setCellFactory(col -> createTamuCell());

        colKeberangkatanKamar.setCellValueFactory(data -> new SimpleStringProperty(safeText(data.getValue().infoKamar)));
        colKeberangkatanKamar.setCellFactory(col -> createCenteredTextCell());

        colKeberangkatanMalam.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(hitungMalam(data.getValue().reservasi))));
        colKeberangkatanMalam.setCellFactory(col -> createCenteredTextCell());

        colKeberangkatanTagihan.setCellValueFactory(data -> {
            BigDecimal tagihan = data.getValue().tagihanTambahan;
            if (tagihan == null || tagihan.compareTo(BigDecimal.ZERO) <= 0) {
                return new SimpleStringProperty("—");
            }
            return new SimpleStringProperty("Rp " + formatRupiah.format(tagihan));
        });
        colKeberangkatanTagihan.setCellFactory(col -> createCenteredTextCell());

        colKeberangkatanStatus.setCellValueFactory(data -> new SimpleStringProperty("Menginap"));
        colKeberangkatanStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    return;
                }
                setAlignment(Pos.CENTER);
                setGraphic(buatBadgePill(item, "#E6EEF8", "#3B6698"));
            }
        });

        colKeberangkatanAksi.setCellFactory(col -> new TableCell<>() {
            private final Button btnCheckOut = new Button("Check-out");

            {
                btnCheckOut.setStyle(
                        "-fx-background-color: #5B3A28; -fx-text-fill: #FFFFFF; -fx-font-family: 'Montserrat';"
                        + " -fx-font-size: 12.5px; -fx-font-weight: 600; -fx-background-radius: 8;"
                        + " -fx-padding: 7 18 7 18; -fx-cursor: hand;"
                );
                btnCheckOut.setOnAction(e -> {
                    int idx = getIndex();
                    if (idx >= 0 && idx < getTableView().getItems().size()) {
                        prosesCheckOut(getTableView().getItems().get(idx));
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getIndex() < 0 || getIndex() >= getTableView().getItems().size()) {
                    setGraphic(null);
                } else {
                    setAlignment(Pos.CENTER);
                    setGraphic(btnCheckOut);
                }
            }
        });
    }

    private TableCell<ItemReservasi, String> createCenteredTextCell() {
        return new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(item);
                    setAlignment(Pos.CENTER);
                    setStyle(
                            "-fx-font-family: 'Montserrat';"
                            + " -fx-font-size: 13.5px;"
                            + " -fx-text-fill: #3D332B;"
                            + " -fx-alignment: center;"
                    );
                }
            }
        };
    }

    private TableCell<ItemReservasi, String> createTamuCell() {
        return new TableCell<>() {
            @Override
            protected void updateItem(String nama, boolean empty) {
                super.updateItem(nama, empty);
                if (empty || nama == null) {
                    setGraphic(null);
                    return;
                }
                setAlignment(Pos.CENTER);

                StackPane avatar = new StackPane();
                avatar.setMinSize(36, 36);
                avatar.setPrefSize(36, 36);
                avatar.setMaxSize(36, 36);
                avatar.setStyle("-fx-background-color: #E6D7C3; -fx-background-radius: 999;");

                String inisial = nama.isBlank() ? "T" : nama.substring(0, 1).toUpperCase();
                Label lblInit = new Label(inisial);
                lblInit.setStyle("-fx-font-family: 'Montserrat'; -fx-font-size: 13px; -fx-font-weight: 700; -fx-text-fill: #5B3A28;");
                avatar.getChildren().add(lblInit);

                Label lblNama = new Label(nama);
                lblNama.setStyle("-fx-font-family: 'Montserrat'; -fx-font-size: 13.5px; -fx-font-weight: 500; -fx-text-fill: #3D332B;");

                HBox container = new HBox(12.0, avatar, lblNama);
                container.setAlignment(Pos.CENTER);
                setGraphic(container);
            }
        };
    }

    private HBox buatBadgePill(String teks, String bgHex, String textHex) {
        Circle dot = new Circle(3.2, Color.web(textHex));
        Label lbl = new Label(teks);
        lbl.setStyle("-fx-font-family: 'Montserrat'; -fx-font-size: 12px; -fx-font-weight: 600; -fx-text-fill: " + textHex + ";");

        HBox pill = new HBox(6.0, dot, lbl);
        pill.setAlignment(Pos.CENTER);
        pill.setMaxSize(HBox.USE_PREF_SIZE, 26.0);
        pill.setStyle("-fx-background-color: " + bgHex + "; -fx-background-radius: 999; -fx-padding: 4 14 4 11;");
        return pill;
    }

    @FXML
    private void handleToggleSemuaKedatangan() {
        tampilSemuaKedatangan = !tampilSemuaKedatangan;
        btnLihatSemuaKedatangan.setText(tampilSemuaKedatangan ? "Hari Ini Saja" : "Lihat Semua");
        cariReservasiByKodeAtauNama(searchField != null ? searchField.getText() : "");
    }

    @FXML
    private void handleToggleSemuaKeberangkatan() {
        tampilSemuaKeberangkatan = !tampilSemuaKeberangkatan;
        btnLihatSemuaKeberangkatan.setText(tampilSemuaKeberangkatan ? "Hari Ini Saja" : "Lihat Semua");
        cariReservasiByKodeAtauNama(searchField != null ? searchField.getText() : "");
    }

    @FXML
    private void handleTutupPesan() {
        boxPesanStatus.setVisible(false);
        boxPesanStatus.setManaged(false);
    }

    private void tampilkanPesan(String pesan, boolean isError) {
        if (isError) {
            boxPesanStatus.setStyle("-fx-background-color: #FCE8E6; -fx-border-color: #F5C2C0; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 12 18 12 18;");
            dotPesanStatus.setFill(Color.web("#C5221F"));
            lblPesanStatus.setStyle("-fx-font-family: 'Montserrat'; -fx-font-size: 13px; -fx-font-weight: 600; -fx-text-fill: #C5221F;");
        } else {
            boxPesanStatus.setStyle("-fx-background-color: #E7F0E6; -fx-border-color: #C3DEC0; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 12 18 12 18;");
            dotPesanStatus.setFill(Color.web("#2E7D32"));
            lblPesanStatus.setStyle("-fx-font-family: 'Montserrat'; -fx-font-size: 13px; -fx-font-weight: 600; -fx-text-fill: #2E7D32;");
        }
        lblPesanStatus.setText(pesan);
        boxPesanStatus.setVisible(true);
        boxPesanStatus.setManaged(true);
    }

    private String formatLabelStatus(StatusReservasi status) {
        if (status == null) {
            return "Menunggu";
        }
        return switch (status) {
            case DIKONFIRMASI -> "Dikonfirmasi";
            case MENUNGGU_VERIFIKASI -> "Menunggu Verifikasi";
            case MENUNGGU_PEMBAYARAN -> "Menunggu Bayar";
            case CHECK_IN -> "Menginap";
            case CHECK_OUT -> "Selesai";
            case DIBATALKAN -> "Dibatalkan";
            case DITOLAK -> "Ditolak";
        };
    }

    private long hitungMalam(Reservasi r) {
        if (r.getTanggalCheckin() != null && r.getTanggalCheckout() != null) {
            long malam = ChronoUnit.DAYS.between(r.getTanggalCheckin(), r.getTanggalCheckout());
            return Math.max(1, malam);
        }
        return 1;
    }

    private String safeText(String text) {
        return (text == null || text.isBlank()) ? "-" : text;
    }

    private static class ItemReservasi {
        final Reservasi reservasi;
        final List<Long> daftarIdKamar = new ArrayList<>();
        String namaTamu;
        String infoKamar = "Belum ditentukan";
        boolean sudahLunas = false;
        BigDecimal tagihanTambahan = BigDecimal.ZERO;

        ItemReservasi(Reservasi reservasi) {
            this.reservasi = reservasi;
            this.namaTamu = "Tamu #" + reservasi.getIdTamu();
        }
    }
}