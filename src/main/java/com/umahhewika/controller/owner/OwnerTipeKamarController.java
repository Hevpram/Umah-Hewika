package com.umahhewika.controller.owner;

import com.umahhewika.App;
import com.umahhewika.dao.kamar.KamarDao;
import com.umahhewika.dao.kamar.TipeKamarDao;
import com.umahhewika.exception.ValidasiException;
import com.umahhewika.model.kamar.Kamar;
import com.umahhewika.model.kamar.TipeKamar;
import com.umahhewika.model.pengguna.Pengguna;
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
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Controller Kelola Tipe Kamar (Owner).
 * Mengelola CRUD tipe kamar (nama, deskripsi, kapasitas, harga BigDecimal, foto, aktif/nonaktif)
 * serta akses ke layar Kelola Nomor Kamar dan Kelola Fasilitas.
 */
public class OwnerTipeKamarController {

    private static final String STYLE_BTN_UBAH =
            "-fx-background-color: #FFFFFF; -fx-text-fill: #3D332B; -fx-border-color: #D2C3B0; -fx-border-width: 1px; "
            + "-fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 8px; -fx-border-radius: 8px; "
            + "-fx-padding: 5 12 5 12; -fx-cursor: hand;";
    private static final String STYLE_BTN_NONAKTIFKAN =
            "-fx-background-color: #FDE7E9; -fx-text-fill: #B91C1C; -fx-border-color: #E8A6AA; -fx-border-width: 1px; "
            + "-fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 8px; -fx-border-radius: 8px; "
            + "-fx-padding: 5 12 5 12; -fx-cursor: hand;";
    private static final String STYLE_BTN_AKTIFKAN =
            "-fx-background-color: #E3EDE1; -fx-text-fill: #3B6E4C; -fx-border-color: #B4D1AF; -fx-border-width: 1px; "
            + "-fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 8px; -fx-border-radius: 8px; "
            + "-fx-padding: 5 12 5 12; -fx-cursor: hand;";

    @FXML private SidebarOwnerController sidebarController;

    @FXML private TextField txtCariTipe;
    @FXML private ImageView imgAvatarTopbar;
    @FXML private Label lblNamaTopbar;
    @FXML private Label lblPeranTopbar;
    @FXML private Label lblPesan;

    @FXML private VBox boxFormTipe;
    @FXML private Label lblJudulForm;
    @FXML private TextField txtNamaTipe;
    @FXML private TextField txtKapasitas;
    @FXML private TextField txtHargaDasar;
    @FXML private TextArea taDeskripsi;
    @FXML private ImageView imgPreviewFoto;
    @FXML private Label lblNamaFoto;

    @FXML private TableView<BarisTipeKamar> tblTipeKamar;
    @FXML private TableColumn<BarisTipeKamar, BarisTipeKamar> colFoto;
    @FXML private TableColumn<BarisTipeKamar, String> colNamaTipe;
    @FXML private TableColumn<BarisTipeKamar, String> colHarga;
    @FXML private TableColumn<BarisTipeKamar, String> colJumlahKamar;
    @FXML private TableColumn<BarisTipeKamar, BarisTipeKamar> colStatus;
    @FXML private TableColumn<BarisTipeKamar, BarisTipeKamar> colAksi;

    private final TipeKamarDao tipeKamarDao = new TipeKamarDao();
    private final KamarDao kamarDao = new KamarDao();

    private final List<BarisTipeKamar> semuaTipe = new ArrayList<>();
    private TipeKamar tipeSedangDiedit = null;
    private String pathFotoTerpilih = null;

    @FXML
    public void initialize() {
        if (sidebarController != null) {
            sidebarController.setAktif("tipe-kamar");
        }

        imgAvatarTopbar.setClip(new Circle(18, 18, 18));
        Rectangle previewClip = new Rectangle(96, 64);
        previewClip.setArcWidth(8);
        previewClip.setArcHeight(8);
        imgPreviewFoto.setClip(previewClip);

        muatTopbarPengguna();
        siapkanTabel();

        txtCariTipe.textProperty().addListener((obs, lama, baru) -> terapkanFilter());
        muatDaftarTipeKamar();
    }

    private void muatTopbarPengguna() {
        Pengguna user = Session.getUser();
        if (user != null) {
            lblNamaTopbar.setText(user.getNamaLengkap() != null ? user.getNamaLengkap() : "Owner");
            lblPeranTopbar.setText(user.getRoleLabel());
            muatAvatar(user.getFotoProfil());
        } else {
            lblNamaTopbar.setText("Owner");
            lblPeranTopbar.setText("Owner");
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
        tblTipeKamar.setSelectionModel(null);

        colFoto.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue()));
        colFoto.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BarisTipeKamar item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                ImageView thumb = new ImageView(item.thumbnail);
                thumb.setFitWidth(56);
                thumb.setFitHeight(38);
                thumb.setPreserveRatio(false);
                Rectangle clip = new Rectangle(56, 38);
                clip.setArcWidth(8);
                clip.setArcHeight(8);
                thumb.setClip(clip);

                HBox box = new HBox(thumb);
                box.setAlignment(Pos.CENTER_LEFT);
                setText(null);
                setGraphic(box);
            }
        });

        colNamaTipe.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().tipe.getNamaTipe()));
        colHarga.setCellValueFactory(data -> new SimpleStringProperty(formatRupiah(data.getValue().tipe.getHargaDasar())));
        colJumlahKamar.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().jumlahUnit)));

        colStatus.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue()));
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BarisTipeKamar item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                boolean aktif = item.tipe.isActive();
                Label badge = buatBadge(aktif ? "Aktif" : "Nonaktif", aktif ? "badge-tersedia" : "badge-rusak");
                HBox box = new HBox(badge);
                box.setAlignment(Pos.CENTER_LEFT);
                setText(null);
                setGraphic(box);
            }
        });

        colAksi.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue()));
        colAksi.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BarisTipeKamar item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                Button btnUbah = new Button("Ubah");
                btnUbah.setStyle(STYLE_BTN_UBAH);
                btnUbah.setOnAction(e -> bukaFormUbah(item));

                boolean aktif = item.tipe.isActive();
                Button btnToggle = new Button(aktif ? "Nonaktifkan" : "Aktifkan");
                btnToggle.setStyle(aktif ? STYLE_BTN_NONAKTIFKAN : STYLE_BTN_AKTIFKAN);
                btnToggle.setOnAction(e -> toggleStatusTipe(item));

                HBox box = new HBox(8, btnUbah, btnToggle);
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

    private String formatRupiah(BigDecimal nominal) {
        if (nominal == null) {
            return "Rp 0";
        }
        NumberFormat fmt = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        fmt.setMaximumFractionDigits(0);
        return fmt.format(nominal);
    }

    private void muatDaftarTipeKamar() {
        semuaTipe.clear();
        try {
            List<TipeKamar> daftarTipe = tipeKamarDao.findAll();
            Map<Long, Integer> jumlahPerTipe = hitungJumlahUnitPerTipe(kamarDao.findAll());

            for (TipeKamar tipe : daftarTipe) {
                int unit = jumlahPerTipe.getOrDefault(tipe.getIdTipeKamar(), 0);
                String fallbackFoto = defaultFotoUntukTipe(tipe.getNamaTipe());
                Image thumb = muatGambar(tipe.getFoto(), fallbackFoto);
                semuaTipe.add(new BarisTipeKamar(tipe, unit, thumb));
            }
            terapkanFilter();
        } catch (SQLException e) {
            tampilkanPesan("Gagal memuat daftar tipe kamar: " + e.getMessage(), true);
        }
    }

    private Map<Long, Integer> hitungJumlahUnitPerTipe(List<Kamar> daftarKamar) {
        Map<Long, Integer> map = new HashMap<>();
        for (Kamar k : daftarKamar) {
            map.merge(k.getIdTipeKamar(), 1, Integer::sum);
        }
        return map;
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

    private void terapkanFilter() {
        String kata = txtCariTipe.getText() == null
                ? ""
                : txtCariTipe.getText().trim().toLowerCase(Locale.ROOT);

        List<BarisTipeKamar> hasil = new ArrayList<>();
        for (BarisTipeKamar b : semuaTipe) {
            String nama = b.tipe.getNamaTipe() != null ? b.tipe.getNamaTipe().toLowerCase(Locale.ROOT) : "";
            String desk = b.tipe.getDeskripsi() != null ? b.tipe.getDeskripsi().toLowerCase(Locale.ROOT) : "";
            if (kata.isEmpty() || nama.contains(kata) || desk.contains(kata)) {
                hasil.add(b);
            }
        }
        tblTipeKamar.setItems(FXCollections.observableArrayList(hasil));
    }

    @FXML
    private void handleBukaFormTambah() {
        sembunyikanPesan();
        tipeSedangDiedit = null;
        lblJudulForm.setText("Tambah Tipe Kamar");
        txtNamaTipe.clear();
        txtKapasitas.clear();
        txtHargaDasar.clear();
        taDeskripsi.clear();
        pathFotoTerpilih = "images/kamar/standard.png";
        lblNamaFoto.setText("images/kamar/standard.png");
        imgPreviewFoto.setImage(muatGambar(pathFotoTerpilih, "/com/umahhewika/images/kamar/standard.png"));
        tampilkanForm(true);
    }

    private void bukaFormUbah(BarisTipeKamar baris) {
        sembunyikanPesan();
        TipeKamar tipe = baris.tipe;
        tipeSedangDiedit = tipe;
        lblJudulForm.setText("Ubah Tipe Kamar " + tipe.getNamaTipe());
        txtNamaTipe.setText(tipe.getNamaTipe());
        txtKapasitas.setText(String.valueOf(tipe.getKapasitas()));
        txtHargaDasar.setText(tipe.getHargaDasar() != null ? tipe.getHargaDasar().toPlainString() : "0");
        taDeskripsi.setText(tipe.getDeskripsi());
        pathFotoTerpilih = tipe.getFoto();
        lblNamaFoto.setText(pathFotoTerpilih != null ? pathFotoTerpilih : "Default gambar tipe");
        imgPreviewFoto.setImage(baris.thumbnail);
        tampilkanForm(true);
    }

    @FXML
    private void handlePilihFoto() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Pilih Foto Tipe Kamar");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Gambar", "*.png", "*.jpg", "*.jpeg", "*.webp")
        );
        File fileDipilih = chooser.showOpenDialog(txtNamaTipe.getScene().getWindow());
        if (fileDipilih == null) {
            return;
        }
        try {
            Path folderUpload = Paths.get("uploads", "kamar");
            Files.createDirectories(folderUpload);
            String namaTujuan = System.currentTimeMillis() + "_" + fileDipilih.getName().replaceAll("\\s+", "_");
            Path tujuan = folderUpload.resolve(namaTujuan);
            Files.copy(fileDipilih.toPath(), tujuan, StandardCopyOption.REPLACE_EXISTING);

            pathFotoTerpilih = tujuan.toString().replace("\\", "/");
            lblNamaFoto.setText(fileDipilih.getName());
            imgPreviewFoto.setImage(new Image(tujuan.toUri().toString()));
        } catch (IOException e) {
            tampilkanPesan("Gagal menyalin file foto: " + e.getMessage(), true);
        }
    }

    @FXML
    private void handleTutupForm() {
        tampilkanForm(false);
        tipeSedangDiedit = null;
    }

    private void tampilkanForm(boolean tampil) {
        boxFormTipe.setVisible(tampil);
        boxFormTipe.setManaged(tampil);
    }

    @FXML
    private void handleSimpanTipe() {
        try {
            validasiInput();

            String nama = txtNamaTipe.getText().trim();
            int kapasitas = Integer.parseInt(txtKapasitas.getText().trim());
            BigDecimal harga = new BigDecimal(txtHargaDasar.getText().trim());
            String deskripsi = taDeskripsi.getText().trim();
            String foto = (pathFotoTerpilih != null && !pathFotoTerpilih.isBlank())
                    ? pathFotoTerpilih
                    : defaultFotoUntukTipe(nama).replaceFirst("^/com/umahhewika/", "");

            if (tipeSedangDiedit == null) {
                TipeKamar baru = new TipeKamar(nama, deskripsi, kapasitas, harga, foto);
                tipeKamarDao.insert(baru);
                tampilkanPesan("Tipe kamar " + nama + " berhasil ditambahkan.", false);
            } else {
                tipeSedangDiedit.setNamaTipe(nama);
                tipeSedangDiedit.setKapasitas(kapasitas);
                tipeSedangDiedit.setHargaDasar(harga);
                tipeSedangDiedit.setDeskripsi(deskripsi);
                tipeSedangDiedit.setFoto(foto);
                tipeKamarDao.update(tipeSedangDiedit);
                tampilkanPesan("Tipe kamar " + nama + " berhasil diperbarui.", false);
            }

            tampilkanForm(false);
            tipeSedangDiedit = null;
            muatDaftarTipeKamar();
        } catch (ValidasiException e) {
            tampilkanPesan(e.getMessage(), true);
        } catch (SQLException e) {
            tampilkanPesan("Gagal menyimpan tipe kamar: " + e.getMessage(), true);
        }
    }

    private void validasiInput() throws ValidasiException {
        String nama = txtNamaTipe.getText() != null ? txtNamaTipe.getText().trim() : "";
        if (nama.isEmpty()) {
            throw new ValidasiException("Nama tipe kamar wajib diisi.");
        }
        long idDiedit = tipeSedangDiedit != null ? tipeSedangDiedit.getIdTipeKamar() : -1L;
        for (BarisTipeKamar b : semuaTipe) {
            if (b.tipe.getIdTipeKamar() != idDiedit
                    && b.tipe.getNamaTipe() != null
                    && b.tipe.getNamaTipe().equalsIgnoreCase(nama)) {
                throw new ValidasiException("Tipe kamar \"" + nama + "\" sudah terdaftar.");
            }
        }
        int kapasitas;
        try {
            kapasitas = Integer.parseInt(txtKapasitas.getText() != null ? txtKapasitas.getText().trim() : "");
        } catch (NumberFormatException e) {
            throw new ValidasiException("Kapasitas harus berupa angka bulat.");
        }
        if (kapasitas <= 0) {
            throw new ValidasiException("Kapasitas kamar minimal 1 orang.");
        }
        BigDecimal harga;
        try {
            harga = new BigDecimal(txtHargaDasar.getText() != null ? txtHargaDasar.getText().trim() : "");
        } catch (NumberFormatException e) {
            throw new ValidasiException("Harga dasar harus berupa angka valid.");
        }
        if (harga.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidasiException("Harga dasar harus lebih besar dari 0.");
        }
        if (taDeskripsi.getText() == null || taDeskripsi.getText().isBlank()) {
            throw new ValidasiException("Deskripsi tipe kamar wajib diisi.");
        }
    }

    private void toggleStatusTipe(BarisTipeKamar baris) {
        boolean statusBaru = !baris.tipe.isActive();
        try {
            tipeKamarDao.setActive(baris.tipe.getIdTipeKamar(), statusBaru);
            tampilkanPesan(
                    "Tipe kamar " + baris.tipe.getNamaTipe() + (statusBaru ? " diaktifkan." : " dinonaktifkan."),
                    false
            );
            muatDaftarTipeKamar();
        } catch (SQLException e) {
            tampilkanPesan("Gagal mengubah status tipe kamar: " + e.getMessage(), true);
        }
    }

    @FXML
    private void handleLihatSemua() {
        txtCariTipe.clear();
        terapkanFilter();
    }

    @FXML
    private void handleBukaKamar() {
        pindahHalaman("owner/kamar");
    }

    @FXML
    private void handleBukaFasilitas() {
        pindahHalaman("owner/fasilitas");
    }

    private void pindahHalaman(String path) {
        try {
            App.setRoot(path);
        } catch (IOException e) {
            tampilkanPesan("Gagal membuka halaman " + path + ": " + e.getMessage(), true);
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
     * Model baris tabel tipe kamar beserta jumlah unit terdaftar.
     */
    public static class BarisTipeKamar {
        final TipeKamar tipe;
        final int jumlahUnit;
        final Image thumbnail;

        BarisTipeKamar(TipeKamar tipe, int jumlahUnit, Image thumbnail) {
            this.tipe = tipe;
            this.jumlahUnit = jumlahUnit;
            this.thumbnail = thumbnail;
        }
    }
}
