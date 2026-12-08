package com.umahhewika.controller.resepsionis;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.umahhewika.dao.reservasi.BlacklistTamuDao;
import com.umahhewika.exception.ValidasiException;
import com.umahhewika.model.reservasi.BlacklistTamu;
import com.umahhewika.model.reservasi.enums.StatusBlacklist;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.util.Koneksi;
import com.umahhewika.util.Session;

import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.OverrunStyle;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;

public class ResepsionisAjukanBlacklistController {

    private static final double TINGGI_BARIS_PENGAJUAN = 72.0;
    private static final long MAX_UKURAN_BUKTI_BYTES = 5L * 1024L * 1024L;

    private final BlacklistTamuDao blacklistDao = new BlacklistTamuDao();

    @FXML
    private VBox sidebarResepsionis;

    @FXML
    private ScrollPane mainScrollPane;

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
    private HBox boxPesanStatus;

    @FXML
    private Circle dotPesanStatus;

    @FXML
    private Label lblPesanStatus;

    @FXML
    private GridPane gridFormPengajuan;

    @FXML
    private ComboBox<OpsiTamu> cbNamaTamu;

    @FXML
    private ComboBox<OpsiReservasiTamu> cbReservasi;

    @FXML
    private ComboBox<String> cbKategoriPelanggaran;

    @FXML
    private TextArea txtAlasanKronologi;

    @FXML
    private StackPane paneUploadBukti;

    @FXML
    private VBox boxPlaceholderBukti;

    @FXML
    private VBox boxPreviewBukti;

    @FXML
    private Label lblNamaFileBukti;

    @FXML
    private Button btnAjukanBlacklist;

    @FXML
    private Label lblJumlahMenunggu;

    @FXML
    private TableView<ItemPengajuanView> tblPengajuanBlacklist;

    @FXML
    private TableColumn<ItemPengajuanView, ItemPengajuanView> colItemPengajuan;

    private final Map<Long, OpsiTamu> petaTamu = new HashMap<>();
    private List<ItemPengajuanView> semuaPengajuan = new ArrayList<>();
    private File fileBuktiTerpilih;

    @FXML
    public void initialize() {
        aktifkanMenuSidebar("ajukan-blacklist");
        muatProfilTopBar();
        konfigurasiTabelPengajuan();
        muatKategoriPelanggaran();
        muatDaftarTamu();

        if (cbNamaTamu != null) {
            cbNamaTamu.valueProperty().addListener((obs, lama, baru) -> {
                if (baru != null) {
                    muatReservasiTamu(baru.idTamu);
                } else {
                    cbReservasi.setItems(FXCollections.observableArrayList());
                }
            });
        }

        if (searchField != null) {
            searchField.textProperty().addListener((obs, lama, baru) -> filterDaftarPengajuan(baru));
        }

        muatDaftarPengajuan();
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
            var avatarUrl = getClass().getResource("/com/umahhewika/images/foto_profil/staff.png");
            if (avatarUrl != null) {
                avatarImageView.setImage(new Image(avatarUrl.toExternalForm()));
                if (avatarInitialLabel != null) {
                    avatarInitialLabel.setVisible(false);
                }
            }
        }
    }

    private void muatKategoriPelanggaran() {
        cbKategoriPelanggaran.setItems(FXCollections.observableArrayList(
                "Merusak fasilitas kamar",
                "Merokok di dalam kamar",
                "Membuat keributan & mengganggu tamu lain",
                "Menolak pembayaran / kabur",
                "Pelanggaran tata tertib penginapan"
        ));
        cbKategoriPelanggaran.getSelectionModel().selectFirst();
    }

    private void muatDaftarTamu() {
        petaTamu.clear();
        List<OpsiTamu> daftarTamu = new ArrayList<>();

        String sql = "SELECT tm.id_tamu, u.nama_lengkap, u.foto_profil, tm.is_blacklisted "
                + "FROM tamu tm "
                + "JOIN users u ON u.id_user = tm.id_user "
                + "WHERE u.is_active = TRUE "
                + "ORDER BY u.nama_lengkap ASC";

        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                long idTamu = rs.getLong("id_tamu");
                String nama = rs.getString("nama_lengkap");
                String foto = rs.getString("foto_profil");
                boolean sudahBlacklist = rs.getBoolean("is_blacklisted");

                OpsiTamu opsi = new OpsiTamu(idTamu, nama, foto, sudahBlacklist);
                petaTamu.put(idTamu, opsi);
                daftarTamu.add(opsi);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            tampilkanPesan("Gagal memuat daftar tamu: " + e.getMessage(), true);
        }

        cbNamaTamu.setItems(FXCollections.observableArrayList(daftarTamu));
    }

    private void muatReservasiTamu(long idTamu) {
        List<OpsiReservasiTamu> daftarRes = new ArrayList<>();
        daftarRes.add(new OpsiReservasiTamu(null, "Tanpa reservasi spesifik (opsional)"));

        String sql = "SELECT r.id_reservasi, r.kode_reservasi, "
                + "GROUP_CONCAT(DISTINCT CONCAT(tk.nama_tipe, ' · ', k.nomor_kamar) SEPARATOR ', ') AS info_kamar "
                + "FROM reservasi r "
                + "LEFT JOIN detail_reservasi dr ON dr.id_reservasi = r.id_reservasi "
                + "LEFT JOIN kamar k ON k.id_kamar = dr.id_kamar "
                + "LEFT JOIN tipe_kamar tk ON tk.id_tipe_kamar = k.id_tipe_kamar "
                + "WHERE r.id_tamu = ? "
                + "GROUP BY r.id_reservasi, r.kode_reservasi, r.created_at "
                + "ORDER BY r.created_at DESC";

        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, idTamu);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long idRes = rs.getLong("id_reservasi");
                    String kode = rs.getString("kode_reservasi");
                    String infoKamar = rs.getString("info_kamar");
                    String label = (infoKamar != null && !infoKamar.isBlank())
                            ? kode + " · " + infoKamar
                            : kode;
                    daftarRes.add(new OpsiReservasiTamu(idRes, label));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        cbReservasi.setItems(FXCollections.observableArrayList(daftarRes));
        if (daftarRes.size() > 1) {
            cbReservasi.getSelectionModel().select(1);
        } else {
            cbReservasi.getSelectionModel().selectFirst();
        }
    }

    private void muatDaftarPengajuan() {
        long idResepsionis = ambilIdResepsionisAktif();
        try {
            List<BlacklistTamu> daftar = idResepsionis > 0
                    ? blacklistDao.findByPengaju(idResepsionis)
                    : List.of();

            this.semuaPengajuan = daftar.stream()
                    .map(this::bangunItemPengajuan)
                    .collect(Collectors.toList());

            perbaruiTabelPengajuan(semuaPengajuan);
        } catch (SQLException e) {
            e.printStackTrace();
            tampilkanPesan("Gagal memuat daftar pengajuan blacklist: " + e.getMessage(), true);
        }
    }

    private ItemPengajuanView bangunItemPengajuan(BlacklistTamu data) {
        OpsiTamu tamu = petaTamu.get(data.getIdTamu());
        String namaTamu = (tamu != null) ? tamu.namaLengkap : "Tamu #" + data.getIdTamu();
        String fotoProfil = (tamu != null) ? tamu.fotoProfil : null;
        return new ItemPengajuanView(data, namaTamu, fotoProfil);
    }

    private void filterDaftarPengajuan(String keyword) {
        String lower = keyword == null ? "" : keyword.trim().toLowerCase();
        if (lower.isEmpty()) {
            perbaruiTabelPengajuan(semuaPengajuan);
            return;
        }
        List<ItemPengajuanView> hasil = semuaPengajuan.stream()
                .filter(i -> (i.namaTamu != null && i.namaTamu.toLowerCase().contains(lower))
                        || (i.pengajuan.getAlasan() != null && i.pengajuan.getAlasan().toLowerCase().contains(lower)))
                .collect(Collectors.toList());
        perbaruiTabelPengajuan(hasil);
    }

    private void perbaruiTabelPengajuan(List<ItemPengajuanView> sumber) {
        long menungguCount = semuaPengajuan.stream()
                .filter(i -> i.pengajuan.getStatus() == StatusBlacklist.MENUNGGU)
                .count();

        if (lblJumlahMenunggu != null) {
            if (menungguCount > 0) {
                lblJumlahMenunggu.setText(menungguCount + " menunggu");
                lblJumlahMenunggu.setVisible(true);
                lblJumlahMenunggu.setManaged(true);
            } else {
                lblJumlahMenunggu.setVisible(false);
                lblJumlahMenunggu.setManaged(false);
            }
        }

        tblPengajuanBlacklist.setItems(FXCollections.observableArrayList(sumber));
        sesuaikanTinggiTabel(sumber.size());
    }

    private long ambilIdResepsionisAktif() {
        Pengguna userLogin = Session.getUser();
        if (userLogin != null && userLogin.getIdUser() > 0) {
            String sql = "SELECT id_resepsionis FROM resepsionis WHERE id_user = ?";
            try (Connection c = Koneksi.getConnection();
                 PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setLong(1, userLogin.getIdUser());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getLong("id_resepsionis");
                    }
                }
            } catch (SQLException ignored) {
            }
        }
        return -1L;
    }

    @FXML
    private void handleAjukanBlacklist() {
        try {
            OpsiTamu tamuDipilih = cbNamaTamu.getValue();
            if (tamuDipilih == null) {
                cbNamaTamu.requestFocus();
                throw new ValidasiException("Pilih tamu yang akan diajukan blacklist terlebih dahulu.");
            }

            if (tamuDipilih.sudahBlacklisted) {
                throw new ValidasiException("Tamu \"" + tamuDipilih.namaLengkap + "\" sudah berstatus blacklist aktif.");
            }
            boolean sudahMenunggu = blacklistDao.findAll().stream()
                    .anyMatch(b -> b.getIdTamu() == tamuDipilih.idTamu && b.getStatus() == StatusBlacklist.MENUNGGU);
            if (sudahMenunggu) {
                throw new ValidasiException("Tamu \"" + tamuDipilih.namaLengkap + "\" masih memiliki pengajuan blacklist yang menunggu keputusan Owner.");
            }

            String kronologi = txtAlasanKronologi.getText() == null ? "" : txtAlasanKronologi.getText().trim();
            if (kronologi.isEmpty()) {
                txtAlasanKronologi.requestFocus();
                throw new ValidasiException("Alasan / kronologi pelanggaran wajib diisi sebelum mengajukan.");
            }

            String kategori = cbKategoriPelanggaran.getValue();
            OpsiReservasiTamu resDipilih = cbReservasi.getValue();
            String pathBukti = simpanBuktiKeDisk();

            StringBuilder alasanLengkap = new StringBuilder();
            if (kategori != null && !kategori.isBlank()) {
                alasanLengkap.append("[").append(kategori).append("] ");
            }
            alasanLengkap.append(kronologi);
            if (resDipilih != null && resDipilih.idReservasi != null) {
                alasanLengkap.append(" (Reservasi: ").append(resDipilih.label).append(")");
            }
            if (pathBukti != null) {
                alasanLengkap.append(" [Lampiran bukti: ").append(pathBukti).append("]");
            }

            long idPengaju = ambilIdResepsionisAktif();
            if (idPengaju <= 0) {
                throw new ValidasiException("Sesi resepsionis tidak valid. Silakan login ulang.");
            }

            BlacklistTamu pengajuanBaru = new BlacklistTamu();
            pengajuanBaru.setIdTamu(tamuDipilih.idTamu);
            pengajuanBaru.setIdPengaju(idPengaju);
            pengajuanBaru.setIdPemutus(null);
            pengajuanBaru.setAlasan(alasanLengkap.toString());
            pengajuanBaru.setStatus(StatusBlacklist.MENUNGGU);
            pengajuanBaru.setTanggalPengajuan(LocalDateTime.now());

            blacklistDao.insert(pengajuanBaru);

            resetFormPengajuan();
            tampilkanPesan(
                    "Pengajuan blacklist untuk \"" + tamuDipilih.namaLengkap
                    + "\" berhasil dikirim dan menunggu peninjauan Owner.",
                    false
            );
            muatDaftarPengajuan();
        } catch (ValidasiException ve) {
            tampilkanPesan(ve.getMessage(), true);
        } catch (SQLException e) {
            e.printStackTrace();
            tampilkanPesan("Gagal menyimpan pengajuan blacklist: " + e.getMessage(), true);
        }
    }

    @FXML
    private void handlePilihBukti() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Pilih Bukti Pelanggaran (Foto / Dokumen)");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Foto atau Dokumen (JPG, PNG, PDF)", "*.jpg", "*.jpeg", "*.png", "*.pdf")
        );
        File dipilih = chooser.showOpenDialog(paneUploadBukti.getScene().getWindow());
        if (dipilih == null) {
            return;
        }

        if (dipilih.length() > MAX_UKURAN_BUKTI_BYTES) {
            tampilkanPesan("Ukuran file bukti melebihi batas maksimal 5 MB.", true);
            return;
        }

        this.fileBuktiTerpilih = dipilih;
        lblNamaFileBukti.setText(dipilih.getName());
        boxPlaceholderBukti.setVisible(false);
        boxPlaceholderBukti.setManaged(false);
        boxPreviewBukti.setVisible(true);
        boxPreviewBukti.setManaged(true);
    }

    private String simpanBuktiKeDisk() {
        if (fileBuktiTerpilih == null || !fileBuktiTerpilih.exists()) {
            return null;
        }
        try {
            Path folderTujuan = Paths.get("uploads", "blacklist");
            Files.createDirectories(folderTujuan);
            String namaUnik = System.currentTimeMillis() + "_" + fileBuktiTerpilih.getName().replaceAll("\\s+", "_");
            Path tujuan = folderTujuan.resolve(namaUnik);
            Files.copy(fileBuktiTerpilih.toPath(), tujuan, StandardCopyOption.REPLACE_EXISTING);
            return tujuan.toString().replace("\\", "/");
        } catch (IOException e) {
            e.printStackTrace();
            return fileBuktiTerpilih.getAbsolutePath().replace("\\", "/");
        }
    }

    private void resetFormPengajuan() {
        cbNamaTamu.getSelectionModel().clearSelection();
        cbReservasi.setItems(FXCollections.observableArrayList());
        cbKategoriPelanggaran.getSelectionModel().selectFirst();
        txtAlasanKronologi.clear();
        fileBuktiTerpilih = null;
        boxPreviewBukti.setVisible(false);
        boxPreviewBukti.setManaged(false);
        boxPlaceholderBukti.setVisible(true);
        boxPlaceholderBukti.setManaged(true);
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

    private void konfigurasiTabelPengajuan() {
        tblPengajuanBlacklist.setFixedCellSize(TINGGI_BARIS_PENGAJUAN);
        Label placeholder = new Label("Belum ada riwayat pengajuan blacklist.");
        placeholder.setStyle("-fx-font-family: 'Montserrat'; -fx-font-size: 13px; -fx-text-fill: #6E6259;");
        tblPengajuanBlacklist.setPlaceholder(placeholder);

        tblPengajuanBlacklist.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(ItemPengajuanView item, boolean empty) {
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

        colItemPengajuan.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue()));
        colItemPengajuan.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(ItemPengajuanView item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                setAlignment(Pos.CENTER_LEFT);
                setStyle(
                        "-fx-background-color: transparent;"
                        + " -fx-border-color: transparent;"
                        + " -fx-padding: 0 2 0 2;"
                        + " -fx-alignment: center-left;"
                        + " -fx-content-display: graphic-only;"
                );

                HBox rowBox = new HBox(10.0);
                rowBox.setAlignment(Pos.CENTER_LEFT);

                // Avatar Tamu
                StackPane avatarBox = buatAvatarTamu(item.namaTamu, item.fotoProfil);

                // Nama Tamu & Waktu Pengajuan
                VBox infoBox = new VBox(2.0);
                infoBox.setAlignment(Pos.CENTER_LEFT);
                infoBox.setMinWidth(0);
                HBox.setHgrow(infoBox, Priority.ALWAYS);

                Label lblNama = new Label(item.namaTamu);
                lblNama.setTextOverrun(OverrunStyle.ELLIPSIS);
                lblNama.setStyle("-fx-font-family: 'Montserrat'; -fx-font-size: 13px; -fx-font-weight: 700; -fx-text-fill: #2C221E;");

                Label lblWaktu = new Label(formatWaktuRelatif(item.pengajuan.getTanggalPengajuan()));
                lblWaktu.setStyle("-fx-font-family: 'Montserrat'; -fx-font-size: 11.5px; -fx-text-fill: #6E6259;");

                infoBox.getChildren().addAll(lblNama, lblWaktu);

                // Status Badge Pill (tidak boleh menyusut)
                HBox badge = buatStatusBadge(item.pengajuan.getStatus());
                badge.setMinWidth(Region.USE_PREF_SIZE);

                rowBox.getChildren().addAll(avatarBox, infoBox, badge);
                setGraphic(rowBox);
            }
        });

        tblPengajuanBlacklist.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            if (newSkin != null) {
                Platform.runLater(() -> {
                    sembunyikanHeaderTabelPengajuan();
                    sesuaikanTinggiTabel(tblPengajuanBlacklist.getItems().size());
                });
            }
        });
        Platform.runLater(this::sembunyikanHeaderTabelPengajuan);
    }

    private void sembunyikanHeaderTabelPengajuan() {
        Node headerBg = tblPengajuanBlacklist.lookup(".column-header-background");
        if (headerBg != null) {
            if (headerBg instanceof Region region) {
                region.setMinHeight(0);
                region.setPrefHeight(0);
                region.setMaxHeight(0);
            }
            headerBg.setVisible(false);
            headerBg.setManaged(false);
        }
    }

    private void sesuaikanTinggiTabel(int jumlahBaris) {
        sembunyikanHeaderTabelPengajuan();
        int barisTampil = Math.max(1, jumlahBaris);
        double tinggi = (barisTampil * TINGGI_BARIS_PENGAJUAN) + 6.0;
        tblPengajuanBlacklist.setMinHeight(tinggi);
        tblPengajuanBlacklist.setPrefHeight(tinggi);
        tblPengajuanBlacklist.setMaxHeight(tinggi);
        Platform.runLater(this::sembunyikanHeaderTabelPengajuan);
    }

    private StackPane buatAvatarTamu(String nama, String fotoPath) {
        StackPane circleBox = new StackPane();
        circleBox.setMinSize(40, 40);
        circleBox.setPrefSize(40, 40);
        circleBox.setMaxSize(40, 40);
        circleBox.setStyle("-fx-background-color: #EFE5D8; -fx-background-radius: 999; -fx-border-color: #E6D7C3; -fx-border-radius: 999;");

        String[] parts = (nama == null ? "TM" : nama.trim()).split("\\s+");
        String inisial = parts.length >= 2
                ? ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase()
                : (nama != null && !nama.isBlank() ? nama.substring(0, Math.min(2, nama.length())).toUpperCase() : "TM");

        Label lblInisial = new Label(inisial);
        lblInisial.setStyle("-fx-font-family: 'Montserrat'; -fx-font-size: 12px; -fx-font-weight: 700; -fx-text-fill: #5B3A28;");
        circleBox.getChildren().add(lblInisial);

        if (fotoPath != null && !fotoPath.isBlank()) {
            try {
                File f = new File(fotoPath);
                Image img = f.exists()
                        ? new Image(f.toURI().toString(), 40, 40, false, true)
                        : null;
                if (img != null && !img.isError()) {
                    ImageView iv = new ImageView(img);
                    iv.setFitWidth(38);
                    iv.setFitHeight(38);
                    iv.setClip(new Circle(19, 19, 19));
                    circleBox.getChildren().add(iv);
                    lblInisial.setVisible(false);
                }
            } catch (Exception ignored) {
            }
        }
        return circleBox;
    }

    private HBox buatStatusBadge(StatusBlacklist status) {
        String teks;
        String bgHex;
        String textHex;

        if (status == StatusBlacklist.DISETUJUI) {
            teks = "Disetujui";
            bgHex = "#E5EFE6";
            textHex = "#4C774B";
        } else if (status == StatusBlacklist.DITOLAK) {
            teks = "Ditolak";
            bgHex = "#FCE8E6";
            textHex = "#C5221F";
        } else if (status == StatusBlacklist.DICABUT) {
            teks = "Dicabut";
            bgHex = "#EFECE6";
            textHex = "#6E6259";
        } else {
            teks = "Ditinjau";
            bgHex = "#F3EAD3";
            textHex = "#9B7732";
        }

        Circle dot = new Circle(3.2, Color.web(textHex));
        Label lbl = new Label(teks);
        lbl.setStyle("-fx-font-family: 'Montserrat'; -fx-font-size: 11.5px; -fx-font-weight: 600; -fx-text-fill: " + textHex + ";");

        HBox pill = new HBox(6.0, dot, lbl);
        pill.getStyleClass().add("badge");
        pill.setAlignment(Pos.CENTER);
        pill.setMaxSize(HBox.USE_PREF_SIZE, 26.0);
        pill.setStyle("-fx-background-color: " + bgHex + "; -fx-background-radius: 999; -fx-padding: 4 12 4 10;");
        return pill;
    }

    private String formatWaktuRelatif(LocalDateTime waktu) {
        if (waktu == null) {
            return "Baru diajukan";
        }
        long selisihHari = ChronoUnit.DAYS.between(waktu.toLocalDate(), LocalDate.now());
        if (selisihHari <= 0) {
            return "Diajukan hari ini";
        }
        if (selisihHari == 1) {
            return "Diajukan kemarin";
        }
        return "Diajukan " + selisihHari + " hari lalu";
    }

    private static class OpsiTamu {
        final long idTamu;
        final String namaLengkap;
        final String fotoProfil;
        final boolean sudahBlacklisted;

        OpsiTamu(long idTamu, String namaLengkap, String fotoProfil, boolean sudahBlacklisted) {
            this.idTamu = idTamu;
            this.namaLengkap = namaLengkap;
            this.fotoProfil = fotoProfil;
            this.sudahBlacklisted = sudahBlacklisted;
        }

        @Override
        public String toString() {
            return sudahBlacklisted ? namaLengkap + " (Sudah Blacklist)" : namaLengkap;
        }
    }

    private static class OpsiReservasiTamu {
        final Long idReservasi;
        final String label;

        OpsiReservasiTamu(Long idReservasi, String label) {
            this.idReservasi = idReservasi;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static class ItemPengajuanView {
        final BlacklistTamu pengajuan;
        final String namaTamu;
        final String fotoProfil;

        ItemPengajuanView(BlacklistTamu pengajuan, String namaTamu, String fotoProfil) {
            this.pengajuan = pengajuan;
            this.namaTamu = namaTamu;
            this.fotoProfil = fotoProfil;
        }
    }
}