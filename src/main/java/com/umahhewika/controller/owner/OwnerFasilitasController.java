package com.umahhewika.controller.owner;

import com.umahhewika.App;
import com.umahhewika.dao.kamar.FasilitasDao;
import com.umahhewika.dao.kamar.KamarDao;
import com.umahhewika.dao.kamar.TipeKamarDao;
import com.umahhewika.exception.ValidasiException;
import com.umahhewika.model.kamar.Fasilitas;
import com.umahhewika.model.kamar.Kamar;
import com.umahhewika.model.kamar.TipeKamar;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.util.Session;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.util.StringConverter;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Controller Kelola Fasilitas (Owner).
 * Mengelola CRUD master fasilitas lewat FasilitasDao dan pemasangan fasilitas ke kamar
 * melalui method join KamarDao (tambahFasilitas, hapusFasilitas, findFasilitasByIdKamar).
 */
public class OwnerFasilitasController {

    private static final String STYLE_BTN_UBAH =
            "-fx-background-color: #FFFFFF; -fx-text-fill: #3D332B; -fx-border-color: #D2C3B0; -fx-border-width: 1px; "
            + "-fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 8px; -fx-border-radius: 8px; "
            + "-fx-padding: 5 12 5 12; -fx-cursor: hand;";
    private static final String STYLE_BTN_HAPUS =
            "-fx-background-color: #FDE7E9; -fx-text-fill: #B91C1C; -fx-border-color: #E8A6AA; -fx-border-width: 1px; "
            + "-fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 8px; -fx-border-radius: 8px; "
            + "-fx-padding: 5 12 5 12; -fx-cursor: hand;";

    @FXML private SidebarOwnerController sidebarController;

    @FXML private TextField txtCariFasilitas;
    @FXML private ImageView imgAvatarTopbar;
    @FXML private Label lblNamaTopbar;
    @FXML private Label lblPeranTopbar;
    @FXML private Label lblPesan;

    @FXML private VBox boxFormFasilitas;
    @FXML private Label lblJudulForm;
    @FXML private TextField txtNamaFasilitas;
    @FXML private TextField txtIkon;
    @FXML private TextField txtKeterangan;

    @FXML private TableView<Fasilitas> tblFasilitas;
    @FXML private TableColumn<Fasilitas, String> colNama;
    @FXML private TableColumn<Fasilitas, String> colIkon;
    @FXML private TableColumn<Fasilitas, String> colKeterangan;
    @FXML private TableColumn<Fasilitas, Fasilitas> colAksi;

    @FXML private ComboBox<Kamar> cbPilihKamar;
    @FXML private Button btnSimpanRelasi;
    @FXML private FlowPane paneChecklistFasilitas;

    private final FasilitasDao fasilitasDao = new FasilitasDao();
    private final KamarDao kamarDao = new KamarDao();
    private final TipeKamarDao tipeKamarDao = new TipeKamarDao();

    private final List<Fasilitas> semuaFasilitas = new ArrayList<>();
    private final Map<Long, String> mapNamaTipe = new HashMap<>();
    private final Map<Long, CheckBox> mapCheckboxFasilitas = new HashMap<>();
    private final Set<Long> fasilitasTerpasangSaatIni = new HashSet<>();

    private Fasilitas fasilitasSedangDiedit = null;

    @FXML
    public void initialize() {
        if (sidebarController != null) {
            sidebarController.setAktif("tipe-kamar");
        }

        imgAvatarTopbar.setClip(new Circle(18, 18, 18));
        muatTopbarPengguna();
        siapkanTabel();
        siapkanComboKamar();

        txtCariFasilitas.textProperty().addListener((obs, lama, baru) -> terapkanFilter());
        muatDataAwal();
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

    private void siapkanTabel() {
        tblFasilitas.setSelectionModel(null);

        colNama.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNamaFasilitas()));
        colIkon.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getIkon() != null ? data.getValue().getIkon() : "-"
        ));
        colKeterangan.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getKeterangan() != null && !data.getValue().getKeterangan().isBlank()
                        ? data.getValue().getKeterangan()
                        : "-"
        ));

        colAksi.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue()));
        colAksi.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Fasilitas item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                Button btnUbah = new Button("Ubah");
                btnUbah.setStyle(STYLE_BTN_UBAH);
                btnUbah.setOnAction(e -> bukaFormUbah(item));

                Button btnHapus = new Button("Hapus");
                btnHapus.setStyle(STYLE_BTN_HAPUS);
                btnHapus.setOnAction(e -> hapusFasilitas(item));

                HBox box = new HBox(8, btnUbah, btnHapus);
                box.setAlignment(Pos.CENTER_LEFT);
                setText(null);
                setGraphic(box);
            }
        });
    }

    private void siapkanComboKamar() {
        cbPilihKamar.setConverter(new StringConverter<>() {
            @Override
            public String toString(Kamar kamar) {
                if (kamar == null) {
                    return "";
                }
                String tipe = mapNamaTipe.getOrDefault(kamar.getIdTipeKamar(), "-");
                return "Kamar " + kamar.getNomorKamar() + " (" + tipe + ")";
            }

            @Override
            public Kamar fromString(String s) {
                return null;
            }
        });
        cbPilihKamar.valueProperty().addListener((obs, lama, baru) -> muatChecklistUntukKamar(baru));
    }

    private void muatDataAwal() {
        semuaFasilitas.clear();
        mapNamaTipe.clear();
        try {
            for (TipeKamar t : tipeKamarDao.findAll()) {
                mapNamaTipe.put(t.getIdTipeKamar(), t.getNamaTipe());
            }
            semuaFasilitas.addAll(fasilitasDao.findAll());
            terapkanFilter();

            List<Kamar> daftarKamar = kamarDao.findAll();
            Kamar dipilihSebelumnya = cbPilihKamar.getValue();
            cbPilihKamar.setItems(FXCollections.observableArrayList(daftarKamar));
            if (dipilihSebelumnya != null) {
                for (Kamar k : daftarKamar) {
                    if (k.getIdKamar() == dipilihSebelumnya.getIdKamar()) {
                        cbPilihKamar.setValue(k);
                        break;
                    }
                }
            } else if (!daftarKamar.isEmpty()) {
                cbPilihKamar.getSelectionModel().selectFirst();
            }

            bangunChecklistFasilitas();
            muatChecklistUntukKamar(cbPilihKamar.getValue());
        } catch (SQLException e) {
            tampilkanPesan("Gagal memuat data fasilitas dan kamar: " + e.getMessage(), true);
        }
    }

    private void bangunChecklistFasilitas() {
        paneChecklistFasilitas.getChildren().clear();
        mapCheckboxFasilitas.clear();

        if (semuaFasilitas.isEmpty()) {
            Label kosong = new Label("Belum ada master fasilitas yang bisa dipasangkan.");
            kosong.getStyleClass().add("text-secondary");
            paneChecklistFasilitas.getChildren().add(kosong);
            return;
        }

        for (Fasilitas f : semuaFasilitas) {
            CheckBox cb = new CheckBox(f.getNamaFasilitas());
            cb.setStyle("-fx-font-size: 13px; -fx-text-fill: #3D332B; -fx-padding: 6 12 6 12; "
                    + "-fx-background-color: #FFFFFF; -fx-background-radius: 8px; -fx-border-color: #E6D7C3; -fx-border-radius: 8px;");
            mapCheckboxFasilitas.put(f.getIdFasilitas(), cb);
            paneChecklistFasilitas.getChildren().add(cb);
        }
    }

    private void muatChecklistUntukKamar(Kamar kamar) {
        fasilitasTerpasangSaatIni.clear();
        for (CheckBox cb : mapCheckboxFasilitas.values()) {
            cb.setSelected(false);
        }
        if (kamar == null) {
            btnSimpanRelasi.setDisable(true);
            return;
        }
        btnSimpanRelasi.setDisable(false);
        try {
            List<Fasilitas> terpasang = kamarDao.findFasilitasByIdKamar(kamar.getIdKamar());
            for (Fasilitas f : terpasang) {
                fasilitasTerpasangSaatIni.add(f.getIdFasilitas());
                CheckBox cb = mapCheckboxFasilitas.get(f.getIdFasilitas());
                if (cb != null) {
                    cb.setSelected(true);
                }
            }
        } catch (SQLException e) {
            tampilkanPesan("Gagal memuat fasilitas kamar " + kamar.getNomorKamar() + ": " + e.getMessage(), true);
        }
    }

    private void terapkanFilter() {
        String kata = txtCariFasilitas.getText() == null
                ? ""
                : txtCariFasilitas.getText().trim().toLowerCase(Locale.ROOT);
        List<Fasilitas> hasil = new ArrayList<>();
        for (Fasilitas f : semuaFasilitas) {
            String nama = f.getNamaFasilitas() != null ? f.getNamaFasilitas().toLowerCase(Locale.ROOT) : "";
            String ket = f.getKeterangan() != null ? f.getKeterangan().toLowerCase(Locale.ROOT) : "";
            if (kata.isEmpty() || nama.contains(kata) || ket.contains(kata)) {
                hasil.add(f);
            }
        }
        tblFasilitas.setItems(FXCollections.observableArrayList(hasil));
    }

    @FXML
    private void handleBukaFormTambah() {
        sembunyikanPesan();
        fasilitasSedangDiedit = null;
        lblJudulForm.setText("Tambah Fasilitas Baru");
        txtNamaFasilitas.clear();
        txtIkon.clear();
        txtKeterangan.clear();
        tampilkanForm(true);
    }

    private void bukaFormUbah(Fasilitas fasilitas) {
        sembunyikanPesan();
        fasilitasSedangDiedit = fasilitas;
        lblJudulForm.setText("Ubah Fasilitas " + fasilitas.getNamaFasilitas());
        txtNamaFasilitas.setText(fasilitas.getNamaFasilitas());
        txtIkon.setText(fasilitas.getIkon());
        txtKeterangan.setText(fasilitas.getKeterangan());
        tampilkanForm(true);
    }

    @FXML
    private void handleTutupForm() {
        tampilkanForm(false);
        fasilitasSedangDiedit = null;
    }

    private void tampilkanForm(boolean tampil) {
        boxFormFasilitas.setVisible(tampil);
        boxFormFasilitas.setManaged(tampil);
    }

    @FXML
    private void handleSimpanFasilitas() {
        try {
            validasiInput();

            String nama = txtNamaFasilitas.getText().trim();
            String ikonTeks = txtIkon.getText() != null ? txtIkon.getText().trim() : "";
            String ikon = ikonTeks.isEmpty() ? null : ikonTeks;
            String ket = txtKeterangan.getText() != null ? txtKeterangan.getText().trim() : "";

            if (fasilitasSedangDiedit == null) {
                fasilitasDao.insert(new Fasilitas(nama, ikon, ket));
                tampilkanPesan("Fasilitas " + nama + " berhasil ditambahkan.", false);
            } else {
                fasilitasSedangDiedit.setNamaFasilitas(nama);
                fasilitasSedangDiedit.setIkon(ikon);
                fasilitasSedangDiedit.setKeterangan(ket);
                fasilitasDao.update(fasilitasSedangDiedit);
                tampilkanPesan("Fasilitas " + nama + " berhasil diperbarui.", false);
            }

            tampilkanForm(false);
            fasilitasSedangDiedit = null;
            muatDataAwal();
        } catch (ValidasiException e) {
            tampilkanPesan(e.getMessage(), true);
        } catch (SQLException e) {
            tampilkanPesan("Gagal menyimpan fasilitas: " + e.getMessage(), true);
        }
    }

    private void validasiInput() throws ValidasiException {
        String nama = txtNamaFasilitas.getText() != null ? txtNamaFasilitas.getText().trim() : "";
        if (nama.isEmpty()) {
            throw new ValidasiException("Nama fasilitas wajib diisi.");
        }
        if (nama.length() > 100) {
            throw new ValidasiException("Nama fasilitas maksimal 100 karakter.");
        }
        long idDiedit = fasilitasSedangDiedit != null ? fasilitasSedangDiedit.getIdFasilitas() : -1L;
        for (Fasilitas f : semuaFasilitas) {
            if (f.getIdFasilitas() != idDiedit
                    && f.getNamaFasilitas() != null
                    && f.getNamaFasilitas().equalsIgnoreCase(nama)) {
                throw new ValidasiException("Fasilitas \"" + nama + "\" sudah terdaftar.");
            }
        }
    }

    private void hapusFasilitas(Fasilitas fasilitas) {
        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
        konfirmasi.setTitle("Hapus Fasilitas");
        konfirmasi.setHeaderText("Hapus fasilitas \"" + fasilitas.getNamaFasilitas() + "\"?");
        konfirmasi.setContentText("Fasilitas yang dihapus juga akan dilepas dari seluruh kamar yang menggunakannya.");
        if (konfirmasi.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        try {
            fasilitasDao.delete(fasilitas.getIdFasilitas());
            tampilkanPesan("Fasilitas " + fasilitas.getNamaFasilitas() + " berhasil dihapus.", false);
            muatDataAwal();
        } catch (SQLException e) {
            tampilkanPesan("Gagal menghapus fasilitas: " + e.getMessage(), true);
        }
    }

    @FXML
    private void handleSimpanFasilitasKamar() {
        Kamar kamar = cbPilihKamar.getValue();
        if (kamar == null) {
            tampilkanPesan("Pilih kamar terlebih dahulu.", true);
            return;
        }
        List<Long> baruDitambah = new ArrayList<>();
        List<Long> baruDihapus = new ArrayList<>();
        try {
            for (Map.Entry<Long, CheckBox> entry : mapCheckboxFasilitas.entrySet()) {
                long idFasilitas = entry.getKey();
                boolean dicentang = entry.getValue().isSelected();
                boolean sudahAda = fasilitasTerpasangSaatIni.contains(idFasilitas);

                if (dicentang && !sudahAda) {
                    kamarDao.tambahFasilitas(kamar.getIdKamar(), idFasilitas);
                    baruDitambah.add(idFasilitas);
                } else if (!dicentang && sudahAda) {
                    kamarDao.hapusFasilitas(kamar.getIdKamar(), idFasilitas);
                    baruDihapus.add(idFasilitas);
                }
            }
            muatChecklistUntukKamar(kamar);
            tampilkanPesan("Fasilitas untuk Kamar " + kamar.getNomorKamar() + " berhasil disimpan.", false);
        } catch (SQLException e) {
            for (Long id : baruDitambah) {
                try {
                    kamarDao.hapusFasilitas(kamar.getIdKamar(), id);
                } catch (SQLException ignored) {
                }
            }
            for (Long id : baruDihapus) {
                try {
                    kamarDao.tambahFasilitas(kamar.getIdKamar(), id);
                } catch (SQLException ignored) {
                }
            }
            muatChecklistUntukKamar(kamar);
            tampilkanPesan("Gagal memperbarui fasilitas kamar: " + e.getMessage(), true);
        }
    }

    @FXML
    private void handleLihatSemua() {
        txtCariFasilitas.clear();
        terapkanFilter();
    }

    @FXML
    private void handleBukaTipeKamar() {
        pindahHalaman("owner/tipe-kamar");
    }

    @FXML
    private void handleBukaKamar() {
        pindahHalaman("owner/kamar");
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
}
