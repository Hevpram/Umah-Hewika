package com.umahhewika.controller.housekeeping;

import com.umahhewika.dao.kamar.KamarDao;
import com.umahhewika.dao.kamar.LaporanKerusakanDao;
import com.umahhewika.dao.kamar.TipeKamarDao;
import com.umahhewika.dao.pengguna.HousekeepingDao;
import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.kamar.Kamar;
import com.umahhewika.model.kamar.LaporanKerusakan;
import com.umahhewika.model.kamar.TipeKamar;
import com.umahhewika.model.kamar.enums.StatusKamar;
import com.umahhewika.model.kamar.enums.StatusLaporanKerusakan;
import com.umahhewika.model.kamar.enums.TingkatKerusakan;
import com.umahhewika.model.pengguna.Housekeeping;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.util.Session;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class HousekeepingLaporanKerusakanController {

    @FXML private VBox sidebar;
    @FXML private TextField tfCari;
    @FXML private Button btnNotifikasi;
    @FXML private ImageView imgAvatarTopbar;
    @FXML private Label lblNamaTopbar;
    @FXML private Label lblRoleTopbar;

    @FXML private ComboBox<KamarItem> cbKamar;
    @FXML private ComboBox<String> cbKategori;
    @FXML private ComboBox<UrgensiItem> cbUrgensi;
    @FXML private TextArea taDeskripsi;

    @FXML private StackPane boxUploadFoto;
    @FXML private VBox vboxPlaceholderUpload;
    @FXML private Label lblJudulUpload;
    @FXML private Label lblSubUpload;
    @FXML private ImageView imgPreviewKerusakan;
    @FXML private Button btnKirimLaporan;

    @FXML private VBox vboxRiwayatLaporan;
    @FXML private Label lblKosongRiwayat;

    private final LaporanKerusakanDao laporanKerusakanDao = new LaporanKerusakanDao();
    private final KamarDao kamarDao = new KamarDao();
    private final TipeKamarDao tipeKamarDao = new TipeKamarDao();
    private final HousekeepingDao housekeepingDao = new HousekeepingDao();

    private final List<LaporanKerusakan> semuaRiwayat = new ArrayList<>();
    private final Map<Long, Kamar> petaKamar = new HashMap<>();
    private final Map<Long, TipeKamar> petaTipeKamar = new HashMap<>();

    private static Long idKamarDipilih;

    public static void setIdKamarDipilih(Long idKamar) {
        idKamarDipilih = idKamar;
    }

    private File fileFotoTerpilih;

    private record KamarItem(long idKamar, String labelTampil) {
        @Override
        public String toString() {
            return labelTampil;
        }
    }

    private record UrgensiItem(TingkatKerusakan tingkat, String labelTampil) {
        @Override
        public String toString() {
            return labelTampil;
        }
    }

    @FXML
    public void initialize() {
        muatDataUserSession();
        muatReferensiKamar();
        inisialisasiDropdown();
        muatRiwayatLaporan();
    }

    private void muatDataUserSession() {
        Pengguna user = Session.getUser();
        if (user != null) {
            lblNamaTopbar.setText(user.getNamaLengkap() != null ? user.getNamaLengkap() : user.getUsername());
            lblRoleTopbar.setText("Housekeeping");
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

    private void muatReferensiKamar() {
        petaKamar.clear();
        petaTipeKamar.clear();
        try {
            for (TipeKamar tk : tipeKamarDao.findAll()) {
                petaTipeKamar.put(tk.getIdTipeKamar(), tk);
            }
            for (Kamar k : kamarDao.findAll()) {
                petaKamar.put(k.getIdKamar(), k);
            }
        } catch (Exception ignored) {
        }
    }

    private void inisialisasiDropdown() {
        List<KamarItem> daftarKamar = new ArrayList<>();
        for (Kamar k : petaKamar.values()) {
            TipeKamar tipe = petaTipeKamar.get(k.getIdTipeKamar());
            String namaTipe = tipe != null ? tipe.getNamaTipe() : "Kamar";
            daftarKamar.add(new KamarItem(k.getIdKamar(), namaTipe + " · Kamar " + k.getNomorKamar()));
        }
        daftarKamar.sort((a, b) -> a.labelTampil().compareToIgnoreCase(b.labelTampil()));
        cbKamar.setItems(FXCollections.observableArrayList(daftarKamar));
        if (idKamarDipilih != null) {
            for (KamarItem item : daftarKamar) {
                if (item.idKamar() == idKamarDipilih) {
                    cbKamar.getSelectionModel().select(item);
                    break;
                }
            }
            idKamarDipilih = null;
        }
        if (cbKamar.getSelectionModel().getSelectedItem() == null && !daftarKamar.isEmpty()) {
            cbKamar.getSelectionModel().selectFirst();
        }

        cbKategori.setItems(FXCollections.observableArrayList(
                "Elektronik / AC",
                "Sanitasi / Air & Pipa",
                "Furnitur & Pintu",
                "Kelistrikan & Lampu",
                "Kolam & Area Luar",
                "Lainnya"
        ));
        cbKategori.getSelectionModel().selectFirst();

        List<UrgensiItem> daftarUrgensi = List.of(
                new UrgensiItem(TingkatKerusakan.TINGGI, "Tinggi — kamar tidak bisa dipakai"),
                new UrgensiItem(TingkatKerusakan.SEDANG, "Sedang — perlu segera diperbaiki"),
                new UrgensiItem(TingkatKerusakan.RENDAH, "Rendah — gangguan minor")
        );
        cbUrgensi.setItems(FXCollections.observableArrayList(daftarUrgensi));
        cbUrgensi.getSelectionModel().selectFirst();

        cbKamar.setButtonCell(buatCellPolos());
        cbKategori.setButtonCell(buatCellPolosString());
        cbUrgensi.setButtonCell(buatCellUrgensiPolos());
    }

    private ListCell<KamarItem> buatCellPolos() {
        return new ListCell<>() {
            @Override
            protected void updateItem(KamarItem item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.labelTampil());
                setStyle("-fx-text-fill: #3D332B; -fx-font-size: 12.5px; -fx-background-color: transparent;");
            }
        };
    }

    private ListCell<String> buatCellPolosString() {
        return new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item);
                setStyle("-fx-text-fill: #3D332B; -fx-font-size: 12.5px; -fx-background-color: transparent;");
            }
        };
    }

    private ListCell<UrgensiItem> buatCellUrgensiPolos() {
        return new ListCell<>() {
            @Override
            protected void updateItem(UrgensiItem item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.labelTampil());
                setStyle("-fx-text-fill: #3D332B; -fx-font-size: 12.5px; -fx-background-color: transparent;");
            }
        };
    }

    private void muatRiwayatLaporan() {
        semuaRiwayat.clear();
        try {
            semuaRiwayat.addAll(laporanKerusakanDao.findAll());
        } catch (Exception ignored) {
        }
        renderRiwayat(semuaRiwayat);
    }

    private void renderRiwayat(List<LaporanKerusakan> daftar) {
        vboxRiwayatLaporan.getChildren().clear();

        if (daftar.isEmpty()) {
            lblKosongRiwayat.setVisible(true);
            lblKosongRiwayat.setManaged(true);
            return;
        }

        lblKosongRiwayat.setVisible(false);
        lblKosongRiwayat.setManaged(false);

        for (LaporanKerusakan laporan : daftar) {
            vboxRiwayatLaporan.getChildren().add(buatBarisRiwayat(laporan));
        }
    }

    private GridPane buatBarisRiwayat(LaporanKerusakan laporan) {
        GridPane row = new GridPane();
        row.setStyle("-fx-border-color: #F2ECE3; -fx-border-width: 0 0 1 0; -fx-padding: 12 8;");

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(34.0);
        col1.setHalignment(HPos.CENTER);

        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(36.0);
        col2.setHalignment(HPos.CENTER);

        ColumnConstraints col3 = new ColumnConstraints();
        col3.setPercentWidth(30.0);
        col3.setHalignment(HPos.CENTER);

        row.getColumnConstraints().addAll(col1, col2, col3);
        row.getRowConstraints().add(new RowConstraints());

        Kamar kamar = petaKamar.get(laporan.getIdKamar());
        TipeKamar tipe = kamar != null ? petaTipeKamar.get(kamar.getIdTipeKamar()) : null;
        String nomorKamar = kamar != null ? kamar.getNomorKamar() : String.valueOf(laporan.getIdKamar());
        String namaTipe = tipe != null ? tipe.getNamaTipe().toLowerCase() : "deluxe";

        HBox boxKamar = new HBox(8.0);
        boxKamar.setAlignment(Pos.CENTER_LEFT);

        StackPane thumbContainer = new StackPane();
        thumbContainer.setPrefSize(38.0, 28.0);
        thumbContainer.setMaxSize(38.0, 28.0);
        thumbContainer.setStyle("-fx-background-color: #EFE6DA; -fx-background-radius: 6;");

        ImageView imgThumb = new ImageView();
        imgThumb.setFitWidth(38.0);
        imgThumb.setFitHeight(28.0);
        imgThumb.setPreserveRatio(false);
        Rectangle clip = new Rectangle(38.0, 28.0);
        clip.setArcWidth(8.0);
        clip.setArcHeight(8.0);
        imgThumb.setClip(clip);
        muatGambarKamar(imgThumb, "/com/umahhewika/images/kamar/" + namaTipe + ".png");
        thumbContainer.getChildren().add(imgThumb);

        Label lblNomorKamar = new Label(nomorKamar);
        lblNomorKamar.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #3D332B;");

        boxKamar.getChildren().addAll(thumbContainer, lblNomorKamar);

        String ringkasanMasalah = ringkasDeskripsi(laporan.getDeskripsi(), laporan.getKategori());
        Label lblMasalah = new Label(ringkasanMasalah);
        lblMasalah.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #3D332B;");
        lblMasalah.setWrapText(true);

        Label lblBadgeStatus = buatBadgeStatus(laporan.getStatus());

        VBox boxStatus = new VBox(4.0);
        boxStatus.setAlignment(Pos.CENTER);
        boxStatus.getChildren().add(lblBadgeStatus);
        Button btnAksiStatus = buatTombolAksiStatus(laporan);
        if (btnAksiStatus != null) {
            boxStatus.getChildren().add(btnAksiStatus);
        }

        row.add(boxKamar, 0, 0);
        row.add(lblMasalah, 1, 0);
        row.add(boxStatus, 2, 0);

        return row;
    }

    private Button buatTombolAksiStatus(LaporanKerusakan laporan) {
        StatusLaporanKerusakan st = laporan.getStatus() != null ? laporan.getStatus() : StatusLaporanKerusakan.DILAPORKAN;
        if (st == StatusLaporanKerusakan.SELESAI) {
            return null;
        }
        StatusLaporanKerusakan targetStatus = (st == StatusLaporanKerusakan.DILAPORKAN)
                ? StatusLaporanKerusakan.DIPROSES
                : StatusLaporanKerusakan.SELESAI;
        String label = (st == StatusLaporanKerusakan.DILAPORKAN) ? "Proses" : "Selesai";
        Button btn = new Button(label);
        btn.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D9CCBD; -fx-border-radius: 6; "
                + "-fx-background-radius: 6; -fx-text-fill: #5B3A28; -fx-font-size: 10.5px; "
                + "-fx-font-weight: bold; -fx-padding: 2 10; -fx-cursor: hand;");
        btn.setOnAction(e -> perbaruiStatusLaporan(laporan, targetStatus));
        return btn;
    }

    private void perbaruiStatusLaporan(LaporanKerusakan laporan, StatusLaporanKerusakan statusBaru) {
        try {
            laporanKerusakanDao.updateStatus(laporan.getIdLaporan(), statusBaru);
            if (statusBaru == StatusLaporanKerusakan.SELESAI) {
                boolean masihAdaLaporanAktif = false;
                for (LaporanKerusakan item : laporanKerusakanDao.findAll()) {
                    if (item.getIdKamar() == laporan.getIdKamar()
                            && item.getIdLaporan() != laporan.getIdLaporan()
                            && item.getStatus() != StatusLaporanKerusakan.SELESAI) {
                        masihAdaLaporanAktif = true;
                        break;
                    }
                }
                if (!masihAdaLaporanAktif) {
                    kamarDao.updateStatus(laporan.getIdKamar(), StatusKamar.PERLU_DIBERSIHKAN);
                }
            }
            muatReferensiKamar();
            muatRiwayatLaporan();
        } catch (Exception e) {
            tampilkanAlert(Alert.AlertType.ERROR, "Gagal memperbarui status laporan: " + e.getMessage());
        }
    }

    private Label buatBadgeStatus(StatusLaporanKerusakan status) {
        StatusLaporanKerusakan st = status != null ? status : StatusLaporanKerusakan.DILAPORKAN;
        return switch (st) {
            case DILAPORKAN -> {
                Label lbl = new Label("● Rusak");
                lbl.setStyle("-fx-background-color: #FBE9E7; -fx-text-fill: #C62828; -fx-background-radius: 12; -fx-padding: 4 11; -fx-font-size: 11px; -fx-font-weight: bold;");
                yield lbl;
            }
            case DIPROSES -> {
                Label lbl = new Label("● Diproses");
                lbl.setStyle("-fx-background-color: #F7EEDB; -fx-text-fill: #B27B16; -fx-background-radius: 12; -fx-padding: 4 11; -fx-font-size: 11px; -fx-font-weight: bold;");
                yield lbl;
            }
            case SELESAI -> {
                Label lbl = new Label("● Selesai");
                lbl.setStyle("-fx-background-color: #E8F5E9; -fx-text-fill: #2E7D32; -fx-background-radius: 12; -fx-padding: 4 11; -fx-font-size: 11px; -fx-font-weight: bold;");
                yield lbl;
            }
        };
    }

    private String ringkasDeskripsi(String deskripsi, String kategori) {
        if (deskripsi != null && !deskripsi.isBlank()) {
            String bersih = deskripsi.trim();
            return bersih.length() > 22 ? bersih.substring(0, 22) + "..." : bersih;
        }
        return kategori != null ? kategori : "-";
    }

    private void muatGambarKamar(ImageView imageView, String path) {
        try (InputStream is = getClass().getResourceAsStream(path)) {
            if (is != null) {
                imageView.setImage(new Image(is));
            }
        } catch (Exception ignored) {
        }
    }

    @FXML
    public void pilihFotoKerusakan(MouseEvent event) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Pilih Foto Kerusakan");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Gambar (JPG, PNG)", "*.jpg", "*.jpeg", "*.png")
        );
        File dipilih = chooser.showOpenDialog(boxUploadFoto.getScene().getWindow());
        if (dipilih == null) {
            return;
        }

        long maksByte = 5L * 1024L * 1024L;
        if (dipilih.length() > maksByte) {
            tampilkanAlert(Alert.AlertType.ERROR, "Ukuran file melebihi batas maksimal 5 MB.");
            return;
        }

        fileFotoTerpilih = dipilih;
        imgPreviewKerusakan.setImage(new Image(dipilih.toURI().toString()));
        imgPreviewKerusakan.setVisible(true);
        imgPreviewKerusakan.setManaged(true);
        vboxPlaceholderUpload.setVisible(false);
        vboxPlaceholderUpload.setManaged(false);
    }

    private long ambilIdHousekeepingAktif() throws SQLException, DataTidakDitemukanException {
        Pengguna user = Session.getUser();
        if (user instanceof Housekeeping hk && hk.getIdHousekeeping() > 0) {
            return hk.getIdHousekeeping();
        }
        if (user != null && user.getIdUser() > 0) {
            return housekeepingDao.findByIdUser(user.getIdUser()).getIdHousekeeping();
        }
        throw new IllegalStateException("Sesi housekeeping tidak valid. Silakan login ulang.");
    }

    @FXML
    public void kirimLaporan(ActionEvent event) {
        KamarItem kamarDipilih = cbKamar.getValue();
        String kategoriDipilih = cbKategori.getValue();
        UrgensiItem urgensiDipilih = cbUrgensi.getValue();
        String deskripsi = taDeskripsi.getText() != null ? taDeskripsi.getText().trim() : "";

        if (kamarDipilih == null) {
            tampilkanAlert(Alert.AlertType.WARNING, "Pilih kamar terlebih dahulu.");
            return;
        }
        if (kategoriDipilih == null || kategoriDipilih.isBlank()) {
            tampilkanAlert(Alert.AlertType.WARNING, "Pilih kategori kerusakan terlebih dahulu.");
            return;
        }
        if (urgensiDipilih == null) {
            tampilkanAlert(Alert.AlertType.WARNING, "Pilih tingkat urgensi terlebih dahulu.");
            return;
        }
        if (deskripsi.isEmpty()) {
            tampilkanAlert(Alert.AlertType.WARNING, "Isi deskripsi kerusakan terlebih dahulu.");
            return;
        }

        try {
            long idHousekeeping = ambilIdHousekeepingAktif();
            String pathFotoTersimpan = simpanFotoKeStorage(fileFotoTerpilih);

            LaporanKerusakan laporanBaru = new LaporanKerusakan(
                    kamarDipilih.idKamar(),
                    idHousekeeping,
                    kategoriDipilih,
                    deskripsi,
                    pathFotoTersimpan,
                    urgensiDipilih.tingkat(),
                    StatusLaporanKerusakan.DILAPORKAN
            );

            laporanKerusakanDao.insert(laporanBaru);
            kamarDao.updateStatus(kamarDipilih.idKamar(), StatusKamar.RUSAK);
            muatReferensiKamar();
            resetForm();
            muatRiwayatLaporan();
            tampilkanAlert(Alert.AlertType.INFORMATION, "Laporan kerusakan berhasil dikirim dan status kamar diubah menjadi Rusak.");
        } catch (Exception e) {
            tampilkanAlert(Alert.AlertType.ERROR, "Gagal mengirim laporan kerusakan: " + e.getMessage());
        }
    }

    private String simpanFotoKeStorage(File sumber) throws Exception {
        if (sumber == null || !sumber.exists()) {
            return null;
        }
        Path folderTujuan = Paths.get("uploads", "kerusakan");
        Files.createDirectories(folderTujuan);

        String namaAsli = sumber.getName();
        String ekstensi = "";
        int titik = namaAsli.lastIndexOf('.');
        if (titik >= 0) {
            ekstensi = namaAsli.substring(titik);
        }
        String namaBaru = "kerusakan_" + UUID.randomUUID() + ekstensi;
        Path target = folderTujuan.resolve(namaBaru);
        Files.copy(sumber.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
        return target.toString().replace("\\", "/");
    }

    private void resetForm() {
        if (!cbKamar.getItems().isEmpty()) {
            cbKamar.getSelectionModel().selectFirst();
        }
        if (!cbKategori.getItems().isEmpty()) {
            cbKategori.getSelectionModel().selectFirst();
        }
        if (!cbUrgensi.getItems().isEmpty()) {
            cbUrgensi.getSelectionModel().selectFirst();
        }
        taDeskripsi.clear();
        fileFotoTerpilih = null;
        imgPreviewKerusakan.setImage(null);
        imgPreviewKerusakan.setVisible(false);
        imgPreviewKerusakan.setManaged(false);
        vboxPlaceholderUpload.setVisible(true);
        vboxPlaceholderUpload.setManaged(true);
    }

    @FXML
    public void filterRiwayatLaporan(KeyEvent event) {
        String kataKunci = tfCari.getText() != null ? tfCari.getText().trim().toLowerCase() : "";
        if (kataKunci.isEmpty()) {
            renderRiwayat(semuaRiwayat);
            return;
        }
        List<LaporanKerusakan> tersaring = semuaRiwayat.stream()
                .filter(l -> {
                    Kamar k = petaKamar.get(l.getIdKamar());
                    String noKamar = k != null && k.getNomorKamar() != null ? k.getNomorKamar().toLowerCase() : "";
                    String desk = l.getDeskripsi() != null ? l.getDeskripsi().toLowerCase() : "";
                    String kat = l.getKategori() != null ? l.getKategori().toLowerCase() : "";
                    return noKamar.contains(kataKunci) || desk.contains(kataKunci) || kat.contains(kataKunci);
                })
                .collect(Collectors.toList());
        renderRiwayat(tersaring);
    }

    private void tampilkanAlert(Alert.AlertType tipe, String pesan) {
        Alert alert = new Alert(tipe, pesan, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}