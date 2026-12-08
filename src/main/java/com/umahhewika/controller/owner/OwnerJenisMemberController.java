package com.umahhewika.controller.owner;

import com.umahhewika.App;
import com.umahhewika.dao.member.JenisMemberDao;
import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.exception.ValidasiException;
import com.umahhewika.model.member.JenisMember;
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
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Controller Kelola Jenis Member (Owner).
 * Mengelola CRUD tingkatan member (nama, diskon, biaya BigDecimal, kuota voucher, benefit, dan status aktif).
 */
public class OwnerJenisMemberController {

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

    @FXML private TextField txtCariJenis;
    @FXML private ImageView imgAvatarTopbar;
    @FXML private Label lblNamaTopbar;
    @FXML private Label lblPeranTopbar;
    @FXML private Label lblPesan;

    @FXML private FlowPane gridPratinjauKartu;

    @FXML private VBox boxFormJenis;
    @FXML private Label lblJudulForm;
    @FXML private TextField txtNamaJenis;
    @FXML private TextField txtPersenDiskon;
    @FXML private TextField txtBiaya;
    @FXML private TextField txtKuotaVoucher;
    @FXML private TextArea taBenefit;

    @FXML private TableView<JenisMember> tblJenisMember;
    @FXML private TableColumn<JenisMember, String> colTingkatan;
    @FXML private TableColumn<JenisMember, String> colKuota;
    @FXML private TableColumn<JenisMember, String> colDiskon;
    @FXML private TableColumn<JenisMember, String> colBiaya;
    @FXML private TableColumn<JenisMember, String> colBenefit;
    @FXML private TableColumn<JenisMember, JenisMember> colStatus;
    @FXML private TableColumn<JenisMember, JenisMember> colAksi;

    private final JenisMemberDao jenisMemberDao = new JenisMemberDao();
    private final List<JenisMember> semuaJenis = new ArrayList<>();
    private JenisMember jenisSedangDiedit = null;

    @FXML
    public void initialize() {
        if (sidebarController != null) {
            sidebarController.setAktif("kartu-member");
        }

        imgAvatarTopbar.setClip(new Circle(18, 18, 18));
        muatTopbarPengguna();
        siapkanTabel();

        txtCariJenis.textProperty().addListener((obs, lama, baru) -> terapkanFilter());
        muatDaftarJenis();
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
        tblJenisMember.setSelectionModel(null);

        colTingkatan.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNamaJenis()));
        colKuota.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getKuotaVoucher() + "x Penginapan/bulan"));
        colDiskon.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPersenDiskon() + "%"));
        colBiaya.setCellValueFactory(data -> new SimpleStringProperty(formatRupiah(data.getValue().getBiaya())));
        colBenefit.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getBenefit()));

        colStatus.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue()));
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(JenisMember item, boolean empty) {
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
            protected void updateItem(JenisMember item, boolean empty) {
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
                btnToggle.setOnAction(e -> toggleStatusJenis(item));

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

    private void muatDaftarJenis() {
        semuaJenis.clear();
        try {
            semuaJenis.addAll(jenisMemberDao.findAll());
            renderPratinjau();
            terapkanFilter();
        } catch (SQLException e) {
            tampilkanPesan("Gagal memuat jenis member: " + e.getMessage(), true);
        }
    }

    private void renderPratinjau() {
        gridPratinjauKartu.getChildren().clear();
        for (JenisMember j : semuaJenis) {
            if (j.isActive()) {
                gridPratinjauKartu.getChildren().add(OwnerKartuMemberController.buatKartuPratinjau(j));
            }
        }
    }

    private void terapkanFilter() {
        String kata = txtCariJenis.getText() == null
                ? ""
                : txtCariJenis.getText().trim().toLowerCase(Locale.ROOT);
        List<JenisMember> hasil = new ArrayList<>();
        for (JenisMember j : semuaJenis) {
            String nama = j.getNamaJenis() != null ? j.getNamaJenis().toLowerCase(Locale.ROOT) : "";
            String benefit = j.getBenefit() != null ? j.getBenefit().toLowerCase(Locale.ROOT) : "";
            if (kata.isEmpty() || nama.contains(kata) || benefit.contains(kata)) {
                hasil.add(j);
            }
        }
        tblJenisMember.setItems(FXCollections.observableArrayList(hasil));
    }

    @FXML
    private void handleBukaFormTambah() {
        sembunyikanPesan();
        jenisSedangDiedit = null;
        lblJudulForm.setText("Tambah Tingkatan Member");
        txtNamaJenis.clear();
        txtPersenDiskon.clear();
        txtBiaya.clear();
        txtKuotaVoucher.clear();
        taBenefit.clear();
        tampilkanForm(true);
    }

    private void bukaFormUbah(JenisMember jenis) {
        sembunyikanPesan();
        jenisSedangDiedit = jenis;
        lblJudulForm.setText("Ubah Tingkatan " + jenis.getNamaJenis());
        txtNamaJenis.setText(jenis.getNamaJenis());
        txtPersenDiskon.setText(String.valueOf(jenis.getPersenDiskon()));
        txtBiaya.setText(jenis.getBiaya() != null ? jenis.getBiaya().toPlainString() : "0");
        txtKuotaVoucher.setText(String.valueOf(jenis.getKuotaVoucher()));
        taBenefit.setText(jenis.getBenefit());
        tampilkanForm(true);
    }

    @FXML
    private void handleTutupForm() {
        tampilkanForm(false);
        jenisSedangDiedit = null;
    }

    private void tampilkanForm(boolean tampil) {
        boxFormJenis.setVisible(tampil);
        boxFormJenis.setManaged(tampil);
    }

    @FXML
    private void handleSimpanJenis() {
        try {
            validasiInput();

            String nama = txtNamaJenis.getText().trim();
            int diskon = Integer.parseInt(txtPersenDiskon.getText().trim());
            BigDecimal biaya = new BigDecimal(txtBiaya.getText().trim());
            int kuota = Integer.parseInt(txtKuotaVoucher.getText().trim());
            String benefit = taBenefit.getText().trim();

            if (jenisSedangDiedit == null) {
                JenisMember baru = new JenisMember(nama, diskon, benefit, biaya, kuota);
                jenisMemberDao.insert(baru);
                tampilkanPesan("Tingkatan member " + nama + " berhasil ditambahkan.", false);
            } else {
                jenisSedangDiedit.setNamaJenis(nama);
                jenisSedangDiedit.setPersenDiskon(diskon);
                jenisSedangDiedit.setBiaya(biaya);
                jenisSedangDiedit.setKuotaVoucher(kuota);
                jenisSedangDiedit.setBenefit(benefit);
                jenisMemberDao.update(jenisSedangDiedit);
                tampilkanPesan("Tingkatan member " + nama + " berhasil diperbarui.", false);
            }

            tampilkanForm(false);
            jenisSedangDiedit = null;
            muatDaftarJenis();
        } catch (ValidasiException e) {
            tampilkanPesan(e.getMessage(), true);
        } catch (SQLException | DataTidakDitemukanException e) {
            tampilkanPesan("Gagal menyimpan jenis member: " + e.getMessage(), true);
        }
    }

    private void validasiInput() throws ValidasiException {
        String nama = txtNamaJenis.getText() != null ? txtNamaJenis.getText().trim() : "";
        if (nama.isEmpty()) {
            throw new ValidasiException("Nama tingkatan member wajib diisi.");
        }
        long idDiedit = jenisSedangDiedit != null ? jenisSedangDiedit.getIdJenisMember() : -1L;
        for (JenisMember j : semuaJenis) {
            if (j.getIdJenisMember() != idDiedit
                    && j.getNamaJenis() != null
                    && j.getNamaJenis().equalsIgnoreCase(nama)) {
                throw new ValidasiException("Tingkatan member \"" + nama + "\" sudah terdaftar.");
            }
        }
        int diskon;
        try {
            diskon = Integer.parseInt(txtPersenDiskon.getText() != null ? txtPersenDiskon.getText().trim() : "");
        } catch (NumberFormatException e) {
            throw new ValidasiException("Persen diskon harus berupa angka bulat.");
        }
        if (diskon < 0 || diskon > 100) {
            throw new ValidasiException("Persen diskon harus di rentang 0% - 100%.");
        }
        BigDecimal biaya;
        try {
            biaya = new BigDecimal(txtBiaya.getText() != null ? txtBiaya.getText().trim() : "");
        } catch (NumberFormatException e) {
            throw new ValidasiException("Biaya langganan harus berupa angka valid.");
        }
        if (biaya.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidasiException("Biaya langganan harus lebih besar dari 0.");
        }
        int kuota;
        try {
            kuota = Integer.parseInt(txtKuotaVoucher.getText() != null ? txtKuotaVoucher.getText().trim() : "");
        } catch (NumberFormatException e) {
            throw new ValidasiException("Kuota voucher harus berupa angka bulat.");
        }
        if (kuota < 0) {
            throw new ValidasiException("Kuota voucher tidak boleh negatif.");
        }
        if (taBenefit.getText() == null || taBenefit.getText().isBlank()) {
            throw new ValidasiException("Benefit member wajib diisi.");
        }
    }

    private void toggleStatusJenis(JenisMember jenis) {
        boolean statusBaru = !jenis.isActive();
        jenis.setActive(statusBaru);
        try {
            jenisMemberDao.update(jenis);
            tampilkanPesan(
                    "Tingkatan " + jenis.getNamaJenis() + (statusBaru ? " diaktifkan." : " dinonaktifkan."),
                    false
            );
            muatDaftarJenis();
        } catch (SQLException | DataTidakDitemukanException e) {
            jenis.setActive(!statusBaru);
            tampilkanPesan("Gagal mengubah status jenis member: " + e.getMessage(), true);
        }
    }

    @FXML
    private void handleLihatSemua() {
        txtCariJenis.clear();
        terapkanFilter();
    }

    @FXML
    private void handleKembaliKartuMember() {
        try {
            App.setRoot("owner/kartu-member");
        } catch (IOException e) {
            tampilkanPesan("Gagal kembali ke kartu member: " + e.getMessage(), true);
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
