package com.umahhewika.controller.resepsionis;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import com.umahhewika.dao.kamar.BarangTertinggalDao;
import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.kamar.BarangTertinggal;
import com.umahhewika.model.kamar.enums.StatusBarangTertinggal;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.util.Koneksi;
import com.umahhewika.util.Session;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.stage.FileChooser;

public class ResepsionisBarangTertinggalController {

    private static final double TINGGI_HEADER_TABEL = 44.0;
    private static final double TINGGI_BARIS_TABEL = 66.0;
    private static final long MAX_UKURAN_FOTO_BYTES = 5L * 1024L * 1024L;

    private static final String STYLE_CELL_GRAPHIC_CENTER =
            "-fx-alignment: center;"
            + " -fx-content-display: graphic-only;"
            + " -fx-padding: 0;"
            + " -fx-border-color: transparent;"
            + " -fx-background-color: transparent;";

    private static final String STYLE_CELL_TEXT_CENTER =
            "-fx-font-family: 'Montserrat';"
            + " -fx-font-size: 13px;"
            + " -fx-text-fill: #3D332B;"
            + " -fx-alignment: center;"
            + " -fx-padding: 0;"
            + " -fx-border-color: transparent;"
            + " -fx-background-color: transparent;";

    private final BarangTertinggalDao barangDao = new BarangTertinggalDao();
    private final DateTimeFormatter formatWaktu = DateTimeFormatter.ofPattern("dd MMM, HH.mm", new Locale("id", "ID"));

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
    private Label lblTotalBarang;

    @FXML
    private Label lblBelumDiambil;

    @FXML
    private Label lblSudahDiambil;

    @FXML
    private HBox boxPesanStatus;

    @FXML
    private Circle dotPesanStatus;

    @FXML
    private Label lblPesanStatus;

    @FXML
    private Button btnLihatSemuaBarang;

    @FXML
    private TableView<ItemBarangView> tblBarangTertinggal;

    @FXML
    private TableColumn<ItemBarangView, String> colFoto;

    @FXML
    private TableColumn<ItemBarangView, String> colNamaBarang;

    @FXML
    private TableColumn<ItemBarangView, String> colLokasiKamar;

    @FXML
    private TableColumn<ItemBarangView, String> colWaktuDitemukan;

    @FXML
    private TableColumn<ItemBarangView, String> colPemilik;

    @FXML
    private TableColumn<ItemBarangView, String> colStatus;

    @FXML
    private TableColumn<ItemBarangView, Void> colAksi;

    @FXML
    private VBox cardCatatBarang;

    @FXML
    private GridPane gridFormBarang;

    @FXML
    private TextField txtNamaBarang;

    @FXML
    private ComboBox<OpsiReservasi> cbPemilikReservasi;

    @FXML
    private ComboBox<String> cbLokasiKamar;

    @FXML
    private TextField txtNoWaPemilik;

    @FXML
    private TextField txtCatatan;

    @FXML
    private StackPane paneUploadFoto;

    @FXML
    private VBox boxPlaceholderFoto;

    @FXML
    private VBox boxPreviewFoto;

    @FXML
    private ImageView imgPreviewFoto;

    @FXML
    private Label lblNamaFileFoto;

    private final List<OpsiKamar> daftarOpsiKamar = new ArrayList<>();
    private List<ItemBarangView> semuaBarang = new ArrayList<>();
    private File fileFotoTerpilih;
    private boolean tampilSemua = false;

    @FXML
    public void initialize() {
        aktifkanMenuSidebar("barang-tertinggal");
        muatProfilTopBar();
        konfigurasiTampilanTabel();
        konfigurasiKolomTabel();
        muatOpsiKamarDanReservasi();

        if (searchField != null) {
            searchField.textProperty().addListener((obs, lama, baru) -> filterDaftarBarang(baru));
        }

        if (cbPemilikReservasi != null) {
            cbPemilikReservasi.valueProperty().addListener((obs, lama, baru) -> {
                if (baru != null && baru.noWa != null && !baru.noWa.isBlank()) {
                    txtNoWaPemilik.setText(baru.noWa);
                }
            });
        }

        muatDataBarang();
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

    private void muatOpsiKamarDanReservasi() {
        daftarOpsiKamar.clear();
        List<String> labelKamarList = new ArrayList<>();

        List<OpsiReservasi> opsiReservasiList = new ArrayList<>();
        opsiReservasiList.add(new OpsiReservasi(null, "Belum diketahui (Opsional)", null));

        try (Connection c = Koneksi.getConnection()) {
            String sqlKamar = "SELECT k.id_kamar, k.nomor_kamar, t.nama_tipe "
                    + "FROM kamar k "
                    + "LEFT JOIN tipe_kamar t ON t.id_tipe_kamar = k.id_tipe_kamar "
                    + "ORDER BY k.nomor_kamar";
            try (PreparedStatement ps = c.prepareStatement(sqlKamar);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long idKamar = rs.getLong("id_kamar");
                    String nomor = rs.getString("nomor_kamar");
                    String tipe = rs.getString("nama_tipe");
                    String tipeRingkas = (tipe != null && tipe.toLowerCase().startsWith("kamar "))
                            ? tipe.substring(6).trim()
                            : (tipe != null ? tipe : "Kamar");
                    String labelForm = tipeRingkas + " · Kamar " + nomor;
                    String labelTabel = tipeRingkas + " · " + nomor;
                    daftarOpsiKamar.add(new OpsiKamar(idKamar, labelForm, labelTabel));
                    labelKamarList.add(labelForm);
                }
            }

            String sqlRes = "SELECT r.id_reservasi, r.kode_reservasi, u.nama_lengkap, u.no_hp "
                    + "FROM reservasi r "
                    + "LEFT JOIN tamu tm ON tm.id_tamu = r.id_tamu "
                    + "LEFT JOIN users u ON u.id_user = tm.id_user "
                    + "ORDER BY r.created_at DESC LIMIT 50";
            try (PreparedStatement ps = c.prepareStatement(sqlRes);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long idRes = rs.getLong("id_reservasi");
                    String kode = rs.getString("kode_reservasi");
                    String namaTamu = rs.getString("nama_lengkap");
                    String noWa = rs.getString("no_hp");
                    String label = (namaTamu != null ? namaTamu : "Tamu") + " · " + (kode != null ? kode : "");
                    opsiReservasiList.add(new OpsiReservasi(idRes, label, noWa));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        labelKamarList.addAll(List.of("Area kolam", "Lobi utama", "Restoran", "Area parkir"));
        cbLokasiKamar.setItems(FXCollections.observableArrayList(labelKamarList));
        cbPemilikReservasi.setItems(FXCollections.observableArrayList(opsiReservasiList));
        cbPemilikReservasi.getSelectionModel().selectFirst();
    }

    private void muatDataBarang() {
        try {
            List<BarangTertinggal> daftar = barangDao.findAll();
            this.semuaBarang = daftar.stream()
                    .map(this::lengkapiDataBarang)
                    .collect(Collectors.toList());
            perbaruiStatistikDanTabel(semuaBarang);
        } catch (SQLException e) {
            e.printStackTrace();
            tampilkanPesan("Gagal memuat data barang tertinggal: " + e.getMessage(), true);
        }
    }

    private ItemBarangView lengkapiDataBarang(BarangTertinggal b) {
        ItemBarangView item = new ItemBarangView(b);
        try (Connection c = Koneksi.getConnection()) {
            if (b.getIdKamar() != null && (b.getLokasiDitemukan() == null || b.getLokasiDitemukan().isBlank())) {
                String sqlKamar = "SELECT k.nomor_kamar, t.nama_tipe FROM kamar k "
                        + "LEFT JOIN tipe_kamar t ON t.id_tipe_kamar = k.id_tipe_kamar "
                        + "WHERE k.id_kamar = ?";
                try (PreparedStatement ps = c.prepareStatement(sqlKamar)) {
                    ps.setLong(1, b.getIdKamar());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            String tipe = rs.getString("nama_tipe");
                            String nomor = rs.getString("nomor_kamar");
                            String tipeRingkas = (tipe != null && tipe.toLowerCase().startsWith("kamar "))
                                    ? tipe.substring(6).trim()
                                    : (tipe != null ? tipe : "Kamar");
                            item.lokasiTampil = tipeRingkas + " · " + nomor;
                        }
                    }
                }
            }

            if (b.getIdReservasi() != null) {
                String sqlPemilik = "SELECT u.nama_lengkap, u.no_hp FROM reservasi r "
                        + "LEFT JOIN tamu tm ON tm.id_tamu = r.id_tamu "
                        + "LEFT JOIN users u ON u.id_user = tm.id_user "
                        + "WHERE r.id_reservasi = ?";
                try (PreparedStatement ps = c.prepareStatement(sqlPemilik)) {
                    ps.setLong(1, b.getIdReservasi());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            String nama = rs.getString("nama_lengkap");
                            if (nama != null && !nama.isBlank()) {
                                item.namaPemilik = nama;
                            }
                            if ((b.getNoWaPemilik() == null || b.getNoWaPemilik().isBlank())
                                    && rs.getString("no_hp") != null) {
                                b.setNoWaPemilik(rs.getString("no_hp"));
                            }
                        }
                    }
                }
            }
        } catch (SQLException ignored) {
        }
        return item;
    }

    private void filterDaftarBarang(String keyword) {
        String lower = keyword == null ? "" : keyword.trim().toLowerCase();
        if (lower.isEmpty()) {
            perbaruiStatistikDanTabel(semuaBarang);
            return;
        }
        List<ItemBarangView> hasil = semuaBarang.stream()
                .filter(i -> (i.barang.getNamaBarang() != null && i.barang.getNamaBarang().toLowerCase().contains(lower))
                        || (i.lokasiTampil != null && i.lokasiTampil.toLowerCase().contains(lower))
                        || (i.namaPemilik != null && i.namaPemilik.toLowerCase().contains(lower)))
                .collect(Collectors.toList());
        perbaruiStatistikDanTabel(hasil);
    }

    private void perbaruiStatistikDanTabel(List<ItemBarangView> sumber) {
        long total = semuaBarang.size();
        long belumDiambil = semuaBarang.stream()
                .filter(i -> i.barang.getStatus() == StatusBarangTertinggal.BELUM_DIAMBIL)
                .count();
        long sudahDiambil = semuaBarang.stream()
                .filter(i -> i.barang.getStatus() == StatusBarangTertinggal.SUDAH_DIAMBIL)
                .count();

        lblTotalBarang.setText(String.valueOf(total));
        lblBelumDiambil.setText(String.valueOf(belumDiambil));
        lblSudahDiambil.setText(String.valueOf(sudahDiambil));

        List<ItemBarangView> tampil = (!tampilSemua && sumber.size() > 6)
                ? sumber.subList(0, 6)
                : sumber;

        tblBarangTertinggal.setItems(FXCollections.observableArrayList(tampil));
        sesuaikanTinggiTabel(tampil.size());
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
    private void handleSimpanBarang() {
        String namaBarang = txtNamaBarang.getText() == null ? "" : txtNamaBarang.getText().trim();
        if (namaBarang.isEmpty()) {
            tampilkanPesan("Nama barang wajib diisi sebelum menyimpan.", true);
            txtNamaBarang.requestFocus();
            return;
        }

        String lokasiInput = cbLokasiKamar.getEditor().getText() != null
                ? cbLokasiKamar.getEditor().getText().trim()
                : (cbLokasiKamar.getValue() != null ? cbLokasiKamar.getValue().trim() : "");
        if (lokasiInput.isEmpty()) {
            tampilkanPesan("Lokasi ditemukan atau kamar wajib diisi.", true);
            cbLokasiKamar.requestFocus();
            return;
        }

        Long idKamarNullable = null;
        String lokasiDb = lokasiInput;
        for (OpsiKamar opsi : daftarOpsiKamar) {
            if (opsi.labelForm.equalsIgnoreCase(lokasiInput) || opsi.labelTabel.equalsIgnoreCase(lokasiInput)) {
                idKamarNullable = opsi.idKamar;
                lokasiDb = opsi.labelTabel;
                break;
            }
        }

        OpsiReservasi opsiRes = cbPemilikReservasi.getValue();
        Long idReservasiNullable = (opsiRes != null) ? opsiRes.idReservasi : null;
        long idResepsionis = ambilIdResepsionisAktif();
        if (idResepsionis <= 0) {
            tampilkanPesan("Sesi resepsionis tidak valid. Silakan login ulang.", true);
            return;
        }

        String noWa = txtNoWaPemilik.getText() == null ? null : txtNoWaPemilik.getText().trim();
        if (noWa != null && noWa.isEmpty()) {
            noWa = null;
        }

        String catatan = txtCatatan.getText() == null ? null : txtCatatan.getText().trim();
        if (catatan != null && catatan.isEmpty()) {
            catatan = null;
        }

        String pathFotoTersimpan = simpanFotoKeDisk();

        BarangTertinggal baru = new BarangTertinggal();
        baru.setIdResepsionis(idResepsionis);
        baru.setIdKamar(idKamarNullable);
        baru.setIdReservasi(idReservasiNullable);
        baru.setNamaBarang(namaBarang);
        baru.setFoto(pathFotoTersimpan);
        baru.setLokasiDitemukan(lokasiDb);
        baru.setNoWaPemilik(noWa);
        baru.setStatus(StatusBarangTertinggal.BELUM_DIAMBIL);
        baru.setCatatan(catatan);

        try {
            barangDao.insert(baru);
            resetFormCatat();
            tampilkanPesan("Barang tertinggal \"" + namaBarang + "\" berhasil dicatat.", false);
            muatDataBarang();
        } catch (SQLException e) {
            e.printStackTrace();
            tampilkanPesan("Gagal menyimpan data barang tertinggal: " + e.getMessage(), true);
        }
    }

    private void ubahStatusBarang(ItemBarangView item, StatusBarangTertinggal statusBaru) {
        if (item == null || item.barang == null) {
            return;
        }
        BarangTertinggal barang = item.barang;
        barang.setStatus(statusBaru);

        try {
            barangDao.update(barang);
            String labelStatus = statusBaru == StatusBarangTertinggal.SUDAH_DIAMBIL ? "Sudah Diambil" : "Belum Diambil";
            tampilkanPesan(
                    "Status \"" + safeText(barang.getNamaBarang()) + "\" diperbarui menjadi " + labelStatus + ".",
                    false
            );
            muatDataBarang();
        } catch (SQLException | DataTidakDitemukanException e) {
            e.printStackTrace();
            tampilkanPesan("Gagal memperbarui status barang: " + e.getMessage(), true);
        }
    }

    private void hubungiPemilikViaWhatsApp(ItemBarangView item) {
        if (item == null || item.barang == null) {
            return;
        }
        String rawWa = item.barang.getNoWaPemilik();
        if (rawWa == null || rawWa.isBlank()) {
            tampilkanPesan(
                    "Nomor WhatsApp pemilik untuk \"" + safeText(item.barang.getNamaBarang())
                    + "\" belum tercatat. Silakan lengkapi nomor WA terlebih dahulu.",
                    true
            );
            return;
        }

        String nomorBersih = normalisasiNomorWhatsApp(rawWa);
        if (nomorBersih.isEmpty()) {
            tampilkanPesan("Format nomor WhatsApp \"" + rawWa + "\" tidak valid.", true);
            return;
        }

        String namaBarang = safeText(item.barang.getNamaBarang());
        String lokasi = safeText(item.lokasiTampil);
        String pesanWa = "Halo, kami dari Umah Hewika menginformasikan bahwa ditemukan barang tertinggal berupa *"
                + namaBarang + "* di area *" + lokasi
                + "*. Silakan hubungi resepsionis kami untuk pengambilan barang. Terima kasih.";

        String encodedPesan = URLEncoder.encode(pesanWa, StandardCharsets.UTF_8);
        String urlWa = "https://wa.me/" + nomorBersih + "?text=" + encodedPesan;

        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(urlWa));
            } else {
                String os = System.getProperty("os.name").toLowerCase();
                if (os.contains("win")) {
                    new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", urlWa).start();
                } else if (os.contains("mac")) {
                    new ProcessBuilder("open", urlWa).start();
                } else {
                    new ProcessBuilder("xdg-open", urlWa).start();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            tampilkanPesan("Tidak dapat membuka browser untuk tautan WhatsApp: " + urlWa, true);
        }
    }

    private String normalisasiNomorWhatsApp(String nomor) {
        String digits = nomor.replaceAll("[^0-9]", "");
        if (digits.startsWith("0")) {
            digits = "62" + digits.substring(1);
        }
        return digits;
    }

    @FXML
    private void handlePilihFoto() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Pilih Foto Barang Tertinggal");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Gambar (JPG, PNG)", "*.jpg", "*.jpeg", "*.png")
        );
        File dipilih = chooser.showOpenDialog(paneUploadFoto.getScene().getWindow());
        if (dipilih == null) {
            return;
        }

        if (dipilih.length() > MAX_UKURAN_FOTO_BYTES) {
            tampilkanPesan("Ukuran foto melebihi batas maksimal 5 MB.", true);
            return;
        }

        this.fileFotoTerpilih = dipilih;
        imgPreviewFoto.setImage(new Image(dipilih.toURI().toString()));
        lblNamaFileFoto.setText(dipilih.getName());
        boxPlaceholderFoto.setVisible(false);
        boxPlaceholderFoto.setManaged(false);
        boxPreviewFoto.setVisible(true);
        boxPreviewFoto.setManaged(true);
    }

    private String simpanFotoKeDisk() {
        if (fileFotoTerpilih == null || !fileFotoTerpilih.exists()) {
            return null;
        }
        try {
            Path folderTujuan = Paths.get("uploads", "barang-tertinggal");
            Files.createDirectories(folderTujuan);
            String namaUnik = System.currentTimeMillis() + "_" + fileFotoTerpilih.getName().replaceAll("\\s+", "_");
            Path tujuan = folderTujuan.resolve(namaUnik);
            Files.copy(fileFotoTerpilih.toPath(), tujuan, StandardCopyOption.REPLACE_EXISTING);
            return tujuan.toString().replace("\\", "/");
        } catch (IOException e) {
            e.printStackTrace();
            return fileFotoTerpilih.getAbsolutePath().replace("\\", "/");
        }
    }

    @FXML
    private void handleBatalForm() {
        resetFormCatat();
        handleTutupPesan();
    }

    private void resetFormCatat() {
        txtNamaBarang.clear();
        cbLokasiKamar.getSelectionModel().clearSelection();
        cbLokasiKamar.getEditor().clear();
        cbPemilikReservasi.getSelectionModel().selectFirst();
        txtNoWaPemilik.clear();
        txtCatatan.clear();
        fileFotoTerpilih = null;
        imgPreviewFoto.setImage(null);
        boxPreviewFoto.setVisible(false);
        boxPreviewFoto.setManaged(false);
        boxPlaceholderFoto.setVisible(true);
        boxPlaceholderFoto.setManaged(true);
    }

    @FXML
    private void handleFokusFormCatat() {
        if (mainScrollPane != null) {
            mainScrollPane.setVvalue(1.0);
        }
        if (txtNamaBarang != null) {
            txtNamaBarang.requestFocus();
        }
    }

    @FXML
    private void handleToggleLihatSemua() {
        tampilSemua = !tampilSemua;
        btnLihatSemuaBarang.setText(tampilSemua ? "Tampilkan Ringkas" : "Lihat Semua");
        filterDaftarBarang(searchField != null ? searchField.getText() : "");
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

    private void konfigurasiTampilanTabel() {
        tblBarangTertinggal.setFixedCellSize(TINGGI_BARIS_TABEL);
        Label placeholder = new Label("Belum ada data barang tertinggal yang tercatat.");
        placeholder.setStyle("-fx-font-family: 'Montserrat'; -fx-font-size: 13px; -fx-text-fill: #6E6259;");
        tblBarangTertinggal.setPlaceholder(placeholder);

        tblBarangTertinggal.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(ItemBarangView item, boolean empty) {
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

        tblBarangTertinggal.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            if (newSkin != null) {
                Platform.runLater(this::rapikanHeaderTabel);
            }
        });
        Platform.runLater(this::rapikanHeaderTabel);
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

    private void rapikanHeaderTabel() {
        Node headerBg = tblBarangTertinggal.lookup(".column-header-background");
        if (headerBg != null) {
            headerBg.setStyle(
                    "-fx-background-color: #F7F3E9;"
                    + " -fx-background-radius: 8 8 0 0;"
                    + " -fx-border-color: transparent transparent #EDE5D8 transparent;"
                    + " -fx-border-width: 0 0 1 0;"
            );
        }
        Node filler = tblBarangTertinggal.lookup(".filler");
        if (filler != null) {
            filler.setStyle("-fx-background-color: transparent;");
        }
        for (Node header : tblBarangTertinggal.lookupAll(".column-header")) {
            header.setStyle(
                    "-fx-background-color: transparent;"
                    + " -fx-border-color: transparent;"
                    + " -fx-alignment: center;"
                    + " -fx-min-height: 44px;"
                    + " -fx-pref-height: 44px;"
            );
        }
    }

    private void sesuaikanTinggiTabel(int jumlahBaris) {
        int barisTampil = Math.max(1, jumlahBaris);
        double tinggiHeader = TINGGI_HEADER_TABEL;
        Node headerNode = tblBarangTertinggal.lookup(".column-header-background");
        if (headerNode != null && headerNode.getBoundsInParent().getHeight() > 0) {
            tinggiHeader = headerNode.getBoundsInParent().getHeight();
        }
        double tinggi = tinggiHeader + (barisTampil * TINGGI_BARIS_TABEL) + 12.0;
        tblBarangTertinggal.setMinHeight(tinggi);
        tblBarangTertinggal.setPrefHeight(tinggi);
        tblBarangTertinggal.setMaxHeight(tinggi);
        Platform.runLater(this::rapikanHeaderTabel);
    }

    private void konfigurasiKolomTabel() {
        aturHeaderKolomTengahBold(
                colFoto,
                colNamaBarang,
                colLokasiKamar,
                colWaktuDitemukan,
                colPemilik,
                colStatus,
                colAksi
        );

        colFoto.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().barang.getFoto()));
        colFoto.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String fotoPath, boolean empty) {
                super.updateItem(fotoPath, empty);
                if (empty || getIndex() < 0 || getIndex() >= getTableView().getItems().size()) {
                    setGraphic(null);
                    return;
                }
                setStyle(STYLE_CELL_GRAPHIC_CENTER);
                setAlignment(Pos.CENTER);

                StackPane frame = new StackPane();
                frame.setMinSize(44, 44);
                frame.setPrefSize(44, 44);
                frame.setMaxSize(44, 44);
                frame.setStyle("-fx-background-color: #F2ECE1; -fx-background-radius: 8; -fx-border-color: #E6D7C3; -fx-border-radius: 8;");

                Image img = muatGambarDariPath(fotoPath);
                if (img != null && !img.isError()) {
                    ImageView iv = new ImageView(img);
                    iv.setFitWidth(42);
                    iv.setFitHeight(42);
                    iv.setPreserveRatio(false);
                    Rectangle clip = new Rectangle(42, 42);
                    clip.setArcWidth(14);
                    clip.setArcHeight(14);
                    iv.setClip(clip);
                    frame.getChildren().add(iv);
                } else {
                    SVGPath icon = new SVGPath();
                    icon.setContent("M3 4.5H13C14.1 4.5 15 5.4 15 6.5V12.5C15 13.6 14.1 14.5 13 14.5H3C1.9 14.5 1 13.6 1 12.5V6.5C1 5.4 1.9 4.5 3 4.5Z M5.5 8A1.2 1.2 0 1 0 5.5 5.6 M1.5 13L5.5 9.5L8.5 12L11 10L14.5 13");
                    icon.setFill(Color.TRANSPARENT);
                    icon.setStroke(Color.web("#8C7E72"));
                    icon.setStrokeWidth(1.2);
                    frame.getChildren().add(icon);
                }
                setGraphic(frame);
            }
        });

        colNamaBarang.setCellValueFactory(data -> new SimpleStringProperty(safeText(data.getValue().barang.getNamaBarang())));
        colNamaBarang.setCellFactory(col -> createCenteredTextCell(false));

        colLokasiKamar.setCellValueFactory(data -> new SimpleStringProperty(safeText(data.getValue().lokasiTampil)));
        colLokasiKamar.setCellFactory(col -> createCenteredTextCell(false));

        colWaktuDitemukan.setCellValueFactory(data -> {
            LocalDateTime waktu = data.getValue().barang.getCreatedAt();
            return new SimpleStringProperty(waktu != null ? waktu.format(formatWaktu) : "-");
        });
        colWaktuDitemukan.setCellFactory(col -> createCenteredTextCell(false));

        colPemilik.setCellValueFactory(data -> new SimpleStringProperty(safeText(data.getValue().namaPemilik)));
        colPemilik.setCellFactory(col -> createCenteredTextCell(true));

        colStatus.setCellValueFactory(data -> {
            StatusBarangTertinggal st = data.getValue().barang.getStatus();
            return new SimpleStringProperty(st == StatusBarangTertinggal.SUDAH_DIAMBIL ? "Sudah Diambil" : "Belum Diambil");
        });
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    return;
                }
                setStyle(STYLE_CELL_GRAPHIC_CENTER);
                setAlignment(Pos.CENTER);
                boolean sudah = "Sudah Diambil".equalsIgnoreCase(item);
                HBox badge = buatBadgePill(
                        item,
                        sudah ? "#E5EFE6" : "#F3EAD3",
                        sudah ? "#4C774B" : "#9B7732"
                );
                badge.getStyleClass().add("badge");
                setGraphic(badge);
            }
        });

        colAksi.setCellFactory(col -> new TableCell<>() {
            private final Button btnUbahStatus = new Button();
            private final Button btnHubungiWa = new Button("Hubungi WA");
            private final HBox box = new HBox(8.0, btnUbahStatus, btnHubungiWa);

            {
                box.setAlignment(Pos.CENTER);
                box.setMaxSize(HBox.USE_PREF_SIZE, HBox.USE_PREF_SIZE);

                SVGPath waIcon = new SVGPath();
                waIcon.setContent("M6 1.5A4.5 4.5 0 0 0 2.1 8.2L1.5 10.5L3.8 9.9A4.5 4.5 0 1 0 6 1.5Z");
                waIcon.setFill(Color.TRANSPARENT);
                waIcon.setStroke(Color.web("#5B3A28"));
                waIcon.setStrokeWidth(1.2);

                btnHubungiWa.setGraphic(waIcon);
                btnHubungiWa.setGraphicTextGap(6.0);
                btnHubungiWa.setStyle(
                        "-fx-background-color: #FFFFFF; -fx-border-color: #5B3A28; -fx-border-width: 1; -fx-border-radius: 8;"
                        + " -fx-background-radius: 8; -fx-padding: 5 12 5 11; -fx-font-family: 'Montserrat';"
                        + " -fx-font-size: 12px; -fx-font-weight: 600; -fx-text-fill: #5B3A28; -fx-cursor: hand;"
                );

                btnUbahStatus.setOnAction(e -> {
                    int idx = getIndex();
                    if (idx >= 0 && idx < getTableView().getItems().size()) {
                        ItemBarangView item = getTableView().getItems().get(idx);
                        StatusBarangTertinggal target = (item.barang.getStatus() == StatusBarangTertinggal.SUDAH_DIAMBIL)
                                ? StatusBarangTertinggal.BELUM_DIAMBIL
                                : StatusBarangTertinggal.SUDAH_DIAMBIL;
                        ubahStatusBarang(item, target);
                    }
                });

                btnHubungiWa.setOnAction(e -> {
                    int idx = getIndex();
                    if (idx >= 0 && idx < getTableView().getItems().size()) {
                        hubungiPemilikViaWhatsApp(getTableView().getItems().get(idx));
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getIndex() < 0 || getIndex() >= getTableView().getItems().size()) {
                    setGraphic(null);
                    return;
                }
                setStyle(STYLE_CELL_GRAPHIC_CENTER);
                setAlignment(Pos.CENTER);

                ItemBarangView baris = getTableView().getItems().get(getIndex());
                boolean sudahDiambil = baris.barang.getStatus() == StatusBarangTertinggal.SUDAH_DIAMBIL;
                if (sudahDiambil) {
                    btnUbahStatus.setText("Belum Diambil");
                    btnUbahStatus.setStyle(
                            "-fx-background-color: #FDF3E1; -fx-border-color: #C79A4B; -fx-border-width: 1; -fx-border-radius: 8;"
                            + " -fx-background-radius: 8; -fx-padding: 5 11 5 11; -fx-font-family: 'Montserrat';"
                            + " -fx-font-size: 12px; -fx-font-weight: 600; -fx-text-fill: #8E6A26; -fx-cursor: hand;"
                    );
                } else {
                    btnUbahStatus.setText("Tandai Diambil");
                    btnUbahStatus.setStyle(
                            "-fx-background-color: #E8EFE7; -fx-border-color: #4C774B; -fx-border-width: 1; -fx-border-radius: 8;"
                            + " -fx-background-radius: 8; -fx-padding: 5 12 5 12; -fx-font-family: 'Montserrat';"
                            + " -fx-font-size: 12px; -fx-font-weight: 600; -fx-text-fill: #3D663C; -fx-cursor: hand;"
                    );
                }
                setGraphic(box);
            }
        });
    }

    private TableCell<ItemBarangView, String> createCenteredTextCell(boolean cekBelumDiketahui) {
        return new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                setText(item);
                setWrapText(true);
                setAlignment(Pos.CENTER);
                if (cekBelumDiketahui && "Belum diketahui".equalsIgnoreCase(item)) {
                    setStyle(
                            "-fx-font-family: 'Montserrat'; -fx-font-size: 13px; -fx-font-style: italic;"
                            + " -fx-text-fill: #8C7E72; -fx-alignment: center; -fx-padding: 0;"
                            + " -fx-border-color: transparent; -fx-background-color: transparent;"
                    );
                } else {
                    setStyle(STYLE_CELL_TEXT_CENTER);
                }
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

    private Image muatGambarDariPath(String path) {
        if (path == null || path.isBlank()) {
            return null;
        }
        try {
            File file = new File(path);
            if (file.exists()) {
                return new Image(file.toURI().toString(), 44, 44, false, true);
            }
            var res = getClass().getResource(path.startsWith("/") ? path : "/" + path);
            if (res != null) {
                return new Image(res.toExternalForm(), 44, 44, false, true);
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private String safeText(String text) {
        return (text == null || text.isBlank()) ? "-" : text;
    }

    private static class OpsiKamar {
        final long idKamar;
        final String labelForm;
        final String labelTabel;

        OpsiKamar(long idKamar, String labelForm, String labelTabel) {
            this.idKamar = idKamar;
            this.labelForm = labelForm;
            this.labelTabel = labelTabel;
        }
    }

    private static class OpsiReservasi {
        final Long idReservasi;
        final String label;
        final String noWa;

        OpsiReservasi(Long idReservasi, String label, String noWa) {
            this.idReservasi = idReservasi;
            this.label = label;
            this.noWa = noWa;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static class ItemBarangView {
        final BarangTertinggal barang;
        String lokasiTampil;
        String namaPemilik = "Belum diketahui";

        ItemBarangView(BarangTertinggal barang) {
            this.barang = barang;
            this.lokasiTampil = (barang.getLokasiDitemukan() != null && !barang.getLokasiDitemukan().isBlank())
                    ? barang.getLokasiDitemukan()
                    : "-";
        }
    }
}