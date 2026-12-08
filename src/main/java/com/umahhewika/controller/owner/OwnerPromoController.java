package com.umahhewika.controller.owner;

import com.umahhewika.dao.member.PromoDao;
import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.exception.ValidasiException;
import com.umahhewika.model.member.Promo;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.util.Session;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

import java.io.File;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Controller Kelola Promo (Owner).
 * Mengelola CRUD promo homestay: tambah, ubah, dan aktif/nonaktifkan tanpa menghapus riwayat.
 */
public class OwnerPromoController {

    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID"));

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

    @FXML private TextField txtCariPromo;
    @FXML private ImageView imgAvatarTopbar;
    @FXML private Label lblNamaTopbar;
    @FXML private Label lblPeranTopbar;
    @FXML private Label lblPesan;

    @FXML private VBox boxFormPromo;
    @FXML private Label lblJudulForm;
    @FXML private TextField txtKodePromo;
    @FXML private TextField txtNamaPromo;
    @FXML private TextField txtPersenDiskon;
    @FXML private DatePicker dpTanggalMulai;
    @FXML private DatePicker dpTanggalSelesai;
    @FXML private TextField txtKeteranganPeriode;

    @FXML private TableView<Promo> tblPromo;
    @FXML private TableColumn<Promo, String> colKodePromo;
    @FXML private TableColumn<Promo, String> colNamaPromo;
    @FXML private TableColumn<Promo, String> colDiskon;
    @FXML private TableColumn<Promo, String> colPeriode;
    @FXML private TableColumn<Promo, Promo> colStatus;
    @FXML private TableColumn<Promo, Promo> colAksi;

    private final PromoDao promoDao = new PromoDao();
    private final List<Promo> semuaPromo = new ArrayList<>();
    private Promo promoSedangDiedit = null;

    @FXML
    public void initialize() {
        if (sidebarController != null) {
            sidebarController.setAktif("promo");
        }

        imgAvatarTopbar.setClip(new Circle(18, 18, 18));
        muatTopbarPengguna();
        siapkanTabel();

        txtCariPromo.textProperty().addListener((obs, lama, baru) -> terapkanFilter());
        muatDaftarPromo();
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
        tblPromo.setSelectionModel(null);

        colKodePromo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getKodePromo()));
        colNamaPromo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNamaPromo()));
        colDiskon.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPersenDiskon() + "%"));
        colPeriode.setCellValueFactory(data -> new SimpleStringProperty(formatPeriode(data.getValue())));

        colStatus.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue()));
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Promo item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                boolean aktif = item.isActive();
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
            protected void updateItem(Promo item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                Button btnUbah = new Button("Ubah");
                btnUbah.setStyle(STYLE_BTN_UBAH);
                btnUbah.setOnAction(e -> bukaFormUbah(item));

                boolean aktif = item.isActive();
                Button btnToggle = new Button(aktif ? "Nonaktifkan" : "Aktifkan");
                btnToggle.setStyle(aktif ? STYLE_BTN_NONAKTIFKAN : STYLE_BTN_AKTIFKAN);
                btnToggle.setOnAction(e -> toggleStatusPromo(item));

                HBox box = new HBox(8, btnUbah, btnToggle);
                box.setAlignment(Pos.CENTER_LEFT);
                setText(null);
                setGraphic(box);
            }
        });
    }

    private String formatPeriode(Promo promo) {
        if (promo.getKeteranganPeriode() != null && !promo.getKeteranganPeriode().isBlank()) {
            return promo.getKeteranganPeriode();
        }
        if (promo.getTanggalMulai() != null && promo.getTanggalSelesai() != null) {
            return promo.getTanggalMulai().format(FORMAT_TANGGAL) + " - " + promo.getTanggalSelesai().format(FORMAT_TANGGAL);
        }
        return "-";
    }

    private Label buatBadge(String teks, String badgeClass) {
        Region dot = new Region();
        dot.getStyleClass().add("badge-dot");
        Label badge = new Label(teks, dot);
        badge.getStyleClass().addAll("badge", badgeClass);
        return badge;
    }

    private void muatDaftarPromo() {
        semuaPromo.clear();
        try {
            semuaPromo.addAll(promoDao.findAll());
            terapkanFilter();
        } catch (SQLException e) {
            tampilkanPesan("Gagal memuat daftar promo: " + e.getMessage(), true);
        }
    }

    private void terapkanFilter() {
        String kata = txtCariPromo.getText() == null
                ? ""
                : txtCariPromo.getText().trim().toLowerCase(Locale.ROOT);
        List<Promo> hasil = new ArrayList<>();
        for (Promo p : semuaPromo) {
            if (kata.isEmpty() || cocokPencarian(p, kata)) {
                hasil.add(p);
            }
        }
        tblPromo.setItems(FXCollections.observableArrayList(hasil));
    }

    private boolean cocokPencarian(Promo p, String kata) {
        String kode = p.getKodePromo() != null ? p.getKodePromo().toLowerCase(Locale.ROOT) : "";
        String nama = p.getNamaPromo() != null ? p.getNamaPromo().toLowerCase(Locale.ROOT) : "";
        String periode = p.getKeteranganPeriode() != null ? p.getKeteranganPeriode().toLowerCase(Locale.ROOT) : "";
        return kode.contains(kata) || nama.contains(kata) || periode.contains(kata);
    }

    @FXML
    private void handleBukaFormTambah() {
        sembunyikanPesan();
        promoSedangDiedit = null;
        lblJudulForm.setText("Tambah Promo Baru");
        txtKodePromo.clear();
        txtNamaPromo.clear();
        txtPersenDiskon.clear();
        dpTanggalMulai.setValue(LocalDate.now());
        dpTanggalSelesai.setValue(LocalDate.now().plusDays(30));
        txtKeteranganPeriode.clear();
        tampilkanForm(true);
    }

    private void bukaFormUbah(Promo promo) {
        sembunyikanPesan();
        promoSedangDiedit = promo;
        lblJudulForm.setText("Ubah Promo " + promo.getKodePromo());
        txtKodePromo.setText(promo.getKodePromo());
        txtNamaPromo.setText(promo.getNamaPromo());
        txtPersenDiskon.setText(String.valueOf(promo.getPersenDiskon()));
        dpTanggalMulai.setValue(promo.getTanggalMulai());
        dpTanggalSelesai.setValue(promo.getTanggalSelesai());
        txtKeteranganPeriode.setText(promo.getKeteranganPeriode());
        tampilkanForm(true);
    }

    @FXML
    private void handleTutupForm() {
        tampilkanForm(false);
        promoSedangDiedit = null;
    }

    private void tampilkanForm(boolean tampil) {
        boxFormPromo.setVisible(tampil);
        boxFormPromo.setManaged(tampil);
    }

    @FXML
    private void handleSimpanPromo() {
        try {
            validasiInput();

            String kode = txtKodePromo.getText().trim().toUpperCase(Locale.ROOT);
            String nama = txtNamaPromo.getText().trim();
            int diskon = Integer.parseInt(txtPersenDiskon.getText().trim());
            LocalDate mulai = dpTanggalMulai.getValue();
            LocalDate selesai = dpTanggalSelesai.getValue();
            String periode = txtKeteranganPeriode.getText().trim();

            if (promoSedangDiedit == null) {
                Promo promoBaru = new Promo(kode, nama, diskon, mulai, selesai, periode);
                promoDao.insert(promoBaru);
                tampilkanPesan("Promo " + kode + " berhasil ditambahkan.", false);
            } else {
                promoSedangDiedit.setKodePromo(kode);
                promoSedangDiedit.setNamaPromo(nama);
                promoSedangDiedit.setPersenDiskon(diskon);
                promoSedangDiedit.setTanggalMulai(mulai);
                promoSedangDiedit.setTanggalSelesai(selesai);
                promoSedangDiedit.setKeteranganPeriode(periode);
                promoDao.update(promoSedangDiedit);
                tampilkanPesan("Promo " + kode + " berhasil diperbarui.", false);
            }

            tampilkanForm(false);
            promoSedangDiedit = null;
            muatDaftarPromo();
        } catch (ValidasiException e) {
            tampilkanPesan(e.getMessage(), true);
        } catch (SQLException | DataTidakDitemukanException e) {
            tampilkanPesan("Gagal menyimpan promo: " + e.getMessage(), true);
        }
    }

    private void validasiInput() throws ValidasiException {
        String kode = txtKodePromo.getText() != null ? txtKodePromo.getText().trim().toUpperCase(Locale.ROOT) : "";
        if (kode.isEmpty()) {
            throw new ValidasiException("Kode promo wajib diisi.");
        }
        if (kode.length() > 20) {
            throw new ValidasiException("Kode promo maksimal 20 karakter.");
        }
        long idDiedit = promoSedangDiedit != null ? promoSedangDiedit.getIdPromo() : -1L;
        for (Promo existing : semuaPromo) {
            if (existing.getIdPromo() != idDiedit
                    && existing.getKodePromo() != null
                    && existing.getKodePromo().equalsIgnoreCase(kode)) {
                throw new ValidasiException("Kode promo \"" + kode + "\" sudah terdaftar.");
            }
        }
        String nama = txtNamaPromo.getText() != null ? txtNamaPromo.getText().trim() : "";
        if (nama.isEmpty()) {
            throw new ValidasiException("Nama promo wajib diisi.");
        }
        if (nama.length() > 100) {
            throw new ValidasiException("Nama promo maksimal 100 karakter.");
        }
        int diskon;
        try {
            diskon = Integer.parseInt(txtPersenDiskon.getText() != null ? txtPersenDiskon.getText().trim() : "");
        } catch (NumberFormatException e) {
            throw new ValidasiException("Persen diskon harus berupa angka bulat.");
        }
        if (diskon < 1 || diskon > 100) {
            throw new ValidasiException("Persen diskon harus berada di rentang 1% - 100%.");
        }
        LocalDate mulai = dpTanggalMulai.getValue();
        LocalDate selesai = dpTanggalSelesai.getValue();
        if (mulai == null || selesai == null) {
            throw new ValidasiException("Tanggal mulai dan tanggal selesai promo wajib diisi.");
        }
        if (selesai.isBefore(mulai)) {
            throw new ValidasiException("Tanggal selesai tidak boleh lebih awal dari tanggal mulai.");
        }
        String periode = txtKeteranganPeriode.getText() != null ? txtKeteranganPeriode.getText().trim() : "";
        if (periode.isEmpty()) {
            throw new ValidasiException("Keterangan periode wajib diisi.");
        }
        if (periode.length() > 100) {
            throw new ValidasiException("Keterangan periode maksimal 100 karakter.");
        }
    }

    private void toggleStatusPromo(Promo promo) {
        boolean statusBaru = !promo.isActive();
        promo.setActive(statusBaru);
        try {
            promoDao.update(promo);
            tampilkanPesan(
                    "Promo " + promo.getKodePromo() + (statusBaru ? " diaktifkan." : " dinonaktifkan."),
                    false
            );
            muatDaftarPromo();
        } catch (SQLException | DataTidakDitemukanException e) {
            promo.setActive(!statusBaru);
            tampilkanPesan("Gagal mengubah status promo: " + e.getMessage(), true);
        }
    }

    @FXML
    private void handleLihatSemua() {
        txtCariPromo.clear();
        terapkanFilter();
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
