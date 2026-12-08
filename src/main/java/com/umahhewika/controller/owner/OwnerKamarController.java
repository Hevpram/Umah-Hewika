package com.umahhewika.controller.owner;

import com.umahhewika.App;
import com.umahhewika.dao.kamar.KamarDao;
import com.umahhewika.dao.kamar.TipeKamarDao;
import com.umahhewika.exception.ValidasiException;
import com.umahhewika.model.kamar.Kamar;
import com.umahhewika.model.kamar.TipeKamar;
import com.umahhewika.model.kamar.enums.StatusKamar;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.util.Session;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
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
import javafx.util.StringConverter;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Controller Kelola Nomor Kamar (Owner).
 * Mengelola CRUD nomor kamar dan pemetaan ke TipeKamar, dengan validasi nomor tidak duplikat.
 * Status operasional kamar ditampilkan baca-saja.
 */
public class OwnerKamarController {

    private static final String STYLE_BTN_UBAH =
            "-fx-background-color: #FFFFFF; -fx-text-fill: #3D332B; -fx-border-color: #D2C3B0; -fx-border-width: 1px; "
            + "-fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 8px; -fx-border-radius: 8px; "
            + "-fx-padding: 5 12 5 12; -fx-cursor: hand;";

    @FXML private SidebarOwnerController sidebarController;

    @FXML private TextField txtCariKamar;
    @FXML private ImageView imgAvatarTopbar;
    @FXML private Label lblNamaTopbar;
    @FXML private Label lblPeranTopbar;
    @FXML private Label lblPesan;

    @FXML private VBox boxFormKamar;
    @FXML private Label lblJudulForm;
    @FXML private TextField txtNomorKamar;
    @FXML private ComboBox<TipeKamar> cbTipeKamar;
    @FXML private TextArea taKeterangan;
    @FXML private Label lblStatusOperasionalInfo;

    @FXML private TableView<BarisKamar> tblKamar;
    @FXML private TableColumn<BarisKamar, String> colNomor;
    @FXML private TableColumn<BarisKamar, String> colTipe;
    @FXML private TableColumn<BarisKamar, BarisKamar> colStatus;
    @FXML private TableColumn<BarisKamar, String> colKeterangan;
    @FXML private TableColumn<BarisKamar, BarisKamar> colAksi;

    private final KamarDao kamarDao = new KamarDao();
    private final TipeKamarDao tipeKamarDao = new TipeKamarDao();

    private final List<BarisKamar> semuaKamar = new ArrayList<>();
    private final Map<Long, TipeKamar> mapTipe = new HashMap<>();
    private Kamar kamarSedangDiedit = null;

    @FXML
    public void initialize() {
        if (sidebarController != null) {
            sidebarController.setAktif("tipe-kamar");
        }

        imgAvatarTopbar.setClip(new Circle(18, 18, 18));
        muatTopbarPengguna();
        siapkanComboTipe();
        siapkanTabel();

        txtCariKamar.textProperty().addListener((obs, lama, baru) -> terapkanFilter());
        muatData();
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

    private void siapkanComboTipe() {
        cbTipeKamar.setConverter(new StringConverter<>() {
            @Override
            public String toString(TipeKamar tipe) {
                if (tipe == null) {
                    return "";
                }
                return tipe.getNamaTipe() + (tipe.isActive() ? "" : " (Nonaktif)");
            }

            @Override
            public TipeKamar fromString(String s) {
                return null;
            }
        });
    }

    private void siapkanTabel() {
        tblKamar.setSelectionModel(null);

        colNomor.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().kamar.getNomorKamar()));
        colTipe.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().namaTipe));
        colKeterangan.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().kamar.getKeterangan() != null && !data.getValue().kamar.getKeterangan().isBlank()
                        ? data.getValue().kamar.getKeterangan()
                        : "-"
        ));

        colStatus.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue()));
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BarisKamar item, boolean empty) {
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
            protected void updateItem(BarisKamar item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                Button btnUbah = new Button("Ubah");
                btnUbah.setStyle(STYLE_BTN_UBAH);
                btnUbah.setOnAction(e -> bukaFormUbah(item.kamar));

                HBox box = new HBox(btnUbah);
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

    private void muatData() {
        semuaKamar.clear();
        mapTipe.clear();
        try {
            for (TipeKamar t : tipeKamarDao.findAll()) {
                mapTipe.put(t.getIdTipeKamar(), t);
            }
            List<TipeKamar> tipeAktif = tipeKamarDao.findActive();
            cbTipeKamar.setItems(FXCollections.observableArrayList(tipeAktif));

            for (Kamar k : kamarDao.findAll()) {
                TipeKamar t = mapTipe.get(k.getIdTipeKamar());
                String namaTipe = t != null ? t.getNamaTipe() : "-";
                semuaKamar.add(new BarisKamar(k, namaTipe, labelStatus(k.getStatus()), badgeClass(k.getStatus())));
            }
            terapkanFilter();
        } catch (SQLException e) {
            tampilkanPesan("Gagal memuat data kamar: " + e.getMessage(), true);
        }
    }

    private String labelStatus(StatusKamar status) {
        if (status == null) {
            return "-";
        }
        return switch (status) {
            case TERSEDIA -> "Tersedia";
            case TERISI -> "Terisi";
            case PERLU_DIBERSIHKAN -> "Perlu Dibersihkan";
            case RUSAK -> "Rusak";
        };
    }

    private String badgeClass(StatusKamar status) {
        if (status == null) {
            return "badge-tersedia";
        }
        return switch (status) {
            case TERSEDIA -> "badge-tersedia";
            case TERISI -> "badge-terisi";
            case PERLU_DIBERSIHKAN -> "badge-dibersihkan";
            case RUSAK -> "badge-rusak";
        };
    }

    private void terapkanFilter() {
        String kata = txtCariKamar.getText() == null
                ? ""
                : txtCariKamar.getText().trim().toLowerCase(Locale.ROOT);
        List<BarisKamar> hasil = new ArrayList<>();
        for (BarisKamar b : semuaKamar) {
            String nomor = b.kamar.getNomorKamar() != null ? b.kamar.getNomorKamar().toLowerCase(Locale.ROOT) : "";
            String ket = b.kamar.getKeterangan() != null ? b.kamar.getKeterangan().toLowerCase(Locale.ROOT) : "";
            if (kata.isEmpty() || nomor.contains(kata) || b.namaTipe.toLowerCase(Locale.ROOT).contains(kata) || ket.contains(kata)) {
                hasil.add(b);
            }
        }
        tblKamar.setItems(FXCollections.observableArrayList(hasil));
    }

    @FXML
    private void handleBukaFormTambah() {
        sembunyikanPesan();
        kamarSedangDiedit = null;
        lblJudulForm.setText("Tambah Kamar Baru");
        lblStatusOperasionalInfo.setText("Status awal kamar baru otomatis Tersedia. Perubahan status operasional dilakukan dari layar Resepsionis / Housekeeping.");
        txtNomorKamar.clear();
        taKeterangan.clear();
        if (!cbTipeKamar.getItems().isEmpty()) {
            cbTipeKamar.getSelectionModel().selectFirst();
        }
        tampilkanForm(true);
    }

    private void bukaFormUbah(Kamar kamar) {
        sembunyikanPesan();
        kamarSedangDiedit = kamar;
        lblJudulForm.setText("Ubah Kamar " + kamar.getNomorKamar());
        lblStatusOperasionalInfo.setText("Status saat ini: " + labelStatus(kamar.getStatus()) + " (diubah melalui operasional Resepsionis / Housekeeping).");
        txtNomorKamar.setText(kamar.getNomorKamar());
        cbTipeKamar.setValue(mapTipe.get(kamar.getIdTipeKamar()));
        taKeterangan.setText(kamar.getKeterangan());
        tampilkanForm(true);
    }

    @FXML
    private void handleTutupForm() {
        tampilkanForm(false);
        kamarSedangDiedit = null;
    }

    private void tampilkanForm(boolean tampil) {
        boxFormKamar.setVisible(tampil);
        boxFormKamar.setManaged(tampil);
    }

    @FXML
    private void handleSimpanKamar() {
        try {
            validasiInput();

            String nomor = txtNomorKamar.getText().trim();
            TipeKamar tipe = cbTipeKamar.getValue();
            String ket = taKeterangan.getText() != null ? taKeterangan.getText().trim() : "";

            if (kamarSedangDiedit == null) {
                Kamar baru = new Kamar(tipe.getIdTipeKamar(), nomor, StatusKamar.TERSEDIA, ket);
                kamarDao.insert(baru);
                tampilkanPesan("Kamar " + nomor + " berhasil ditambahkan.", false);
            } else {
                kamarSedangDiedit.setNomorKamar(nomor);
                kamarSedangDiedit.setIdTipeKamar(tipe.getIdTipeKamar());
                kamarSedangDiedit.setKeterangan(ket);
                kamarDao.update(kamarSedangDiedit);
                tampilkanPesan("Data kamar " + nomor + " berhasil diperbarui.", false);
            }

            tampilkanForm(false);
            kamarSedangDiedit = null;
            muatData();
        } catch (ValidasiException e) {
            tampilkanPesan(e.getMessage(), true);
        } catch (SQLException e) {
            tampilkanPesan("Gagal menyimpan data kamar: " + e.getMessage(), true);
        }
    }

    private void validasiInput() throws ValidasiException {
        String nomor = txtNomorKamar.getText() != null ? txtNomorKamar.getText().trim() : "";
        if (nomor.isEmpty()) {
            throw new ValidasiException("Nomor kamar wajib diisi.");
        }
        TipeKamar tipeDipilih = cbTipeKamar.getValue();
        if (tipeDipilih == null) {
            throw new ValidasiException("Tipe kamar wajib dipilih.");
        }
        if (!tipeDipilih.isActive()) {
            throw new ValidasiException("Tipe kamar \"" + tipeDipilih.getNamaTipe() + "\" sedang nonaktif. Pilih tipe kamar aktif.");
        }
        long idDiedit = kamarSedangDiedit != null ? kamarSedangDiedit.getIdKamar() : -1L;
        for (BarisKamar b : semuaKamar) {
            if (b.kamar.getIdKamar() != idDiedit
                    && b.kamar.getNomorKamar() != null
                    && b.kamar.getNomorKamar().equalsIgnoreCase(nomor)) {
                throw new ValidasiException("Nomor kamar " + nomor + " sudah terdaftar.");
            }
        }
    }

    @FXML
    private void handleLihatSemua() {
        txtCariKamar.clear();
        terapkanFilter();
    }

    @FXML
    private void handleBukaTipeKamar() {
        pindahHalaman("owner/tipe-kamar");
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
     * Model baris tabel nomor kamar.
     */
    public static class BarisKamar {
        final Kamar kamar;
        final String namaTipe;
        final String labelStatus;
        final String badgeClass;

        BarisKamar(Kamar kamar, String namaTipe, String labelStatus, String badgeClass) {
            this.kamar = kamar;
            this.namaTipe = namaTipe;
            this.labelStatus = labelStatus;
            this.badgeClass = badgeClass;
        }
    }
}
