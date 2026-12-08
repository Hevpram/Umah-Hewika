package com.umahhewika.controller.owner;

import com.umahhewika.dao.pengguna.HousekeepingDao;
import com.umahhewika.dao.pengguna.PenggunaDao;
import com.umahhewika.dao.pengguna.ResepsionisDao;
import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.exception.ValidasiException;
import com.umahhewika.model.pengguna.Housekeeping;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.model.pengguna.Resepsionis;
import com.umahhewika.model.pengguna.enums.Role;
import com.umahhewika.model.pengguna.enums.Shift;
import com.umahhewika.util.Session;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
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
 * Controller Manajemen Akun Pegawai (Owner).
 * Mengelola akun resepsionis dan housekeeping (tambah, ubah, aktifkan/nonaktifkan).
 */
public class OwnerAkunPegawaiController {

    private static final DateTimeFormatter FORMAT_BULAN_TAHUN =
            DateTimeFormatter.ofPattern("MMM yyyy", Locale.forLanguageTag("id-ID"));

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

    @FXML private TextField txtCariPegawai;
    @FXML private ImageView imgAvatarTopbar;
    @FXML private Label lblNamaTopbar;
    @FXML private Label lblPeranTopbar;
    @FXML private Label lblPesan;

    @FXML private VBox boxFormPegawai;
    @FXML private Label lblJudulForm;
    @FXML private ComboBox<String> cbPeran;
    @FXML private TextField txtNamaLengkap;
    @FXML private TextField txtEmail;
    @FXML private TextField txtUsername;
    @FXML private TextField txtNoHp;
    @FXML private Label lblPasswordField;
    @FXML private PasswordField pfPassword;
    @FXML private TextField txtKodePegawai;
    @FXML private DatePicker dpTanggalBergabung;
    @FXML private ComboBox<Shift> cbShift;

    @FXML private TableView<BarisPegawai> tblPegawai;
    @FXML private TableColumn<BarisPegawai, String> colNama;
    @FXML private TableColumn<BarisPegawai, String> colEmail;
    @FXML private TableColumn<BarisPegawai, String> colPeran;
    @FXML private TableColumn<BarisPegawai, String> colBergabung;
    @FXML private TableColumn<BarisPegawai, BarisPegawai> colStatus;
    @FXML private TableColumn<BarisPegawai, BarisPegawai> colAksi;

    private final ResepsionisDao resepsionisDao = new ResepsionisDao();
    private final HousekeepingDao housekeepingDao = new HousekeepingDao();
    private final PenggunaDao penggunaDao = new PenggunaDao();

    private final List<BarisPegawai> semuaPegawai = new ArrayList<>();
    private BarisPegawai pegawaiSedangDiedit = null;

    @FXML
    public void initialize() {
        if (sidebarController != null) {
            sidebarController.setAktif("akun-pegawai");
        }

        imgAvatarTopbar.setClip(new Circle(18, 18, 18));
        muatTopbarPengguna();

        cbPeran.setItems(FXCollections.observableArrayList("Resepsionis", "Housekeeping"));
        cbShift.setItems(FXCollections.observableArrayList(Shift.PAGI, Shift.SIANG, Shift.MALAM));

        siapkanTabel();
        txtCariPegawai.textProperty().addListener((obs, lama, baru) -> terapkanFilter());
        muatDaftarPegawai();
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
        tblPegawai.setSelectionModel(null);

        colNama.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().pengguna.getNamaLengkap()));
        colEmail.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().pengguna.getEmail()));
        colPeran.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().labelPeran));
        colBergabung.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().labelBergabung));

        colStatus.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue()));
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BarisPegawai item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                boolean aktif = item.pengguna.isActive();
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
            protected void updateItem(BarisPegawai item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                Button btnUbah = new Button("Ubah");
                btnUbah.setStyle(STYLE_BTN_UBAH);
                btnUbah.setOnAction(e -> bukaFormUbah(item));

                boolean aktif = item.pengguna.isActive();
                Button btnToggle = new Button(aktif ? "Nonaktifkan" : "Aktifkan");
                btnToggle.setStyle(aktif ? STYLE_BTN_NONAKTIFKAN : STYLE_BTN_AKTIFKAN);
                btnToggle.setOnAction(e -> toggleStatusPegawai(item));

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

    private void muatDaftarPegawai() {
        semuaPegawai.clear();
        try {
            for (Resepsionis r : resepsionisDao.findAll()) {
                semuaPegawai.add(new BarisPegawai(
                        r,
                        "Resepsionis",
                        r.getKodePegawai(),
                        r.getTanggalBergabung(),
                        r.getShift()
                ));
            }
            for (Housekeeping h : housekeepingDao.findAll()) {
                semuaPegawai.add(new BarisPegawai(
                        h,
                        "Housekeeping",
                        h.getKodePegawai(),
                        h.getTanggalBergabung(),
                        h.getShift()
                ));
            }
            terapkanFilter();
        } catch (SQLException e) {
            tampilkanPesan("Gagal memuat daftar pegawai: " + e.getMessage(), true);
        }
    }

    private void terapkanFilter() {
        String kata = txtCariPegawai.getText() == null
                ? ""
                : txtCariPegawai.getText().trim().toLowerCase(Locale.ROOT);
        List<BarisPegawai> hasil = new ArrayList<>();
        for (BarisPegawai baris : semuaPegawai) {
            if (kata.isEmpty() || cocokPencarian(baris, kata)) {
                hasil.add(baris);
            }
        }
        tblPegawai.setItems(FXCollections.observableArrayList(hasil));
    }

    private boolean cocokPencarian(BarisPegawai baris, String kata) {
        String nama = baris.pengguna.getNamaLengkap() != null ? baris.pengguna.getNamaLengkap().toLowerCase(Locale.ROOT) : "";
        String email = baris.pengguna.getEmail() != null ? baris.pengguna.getEmail().toLowerCase(Locale.ROOT) : "";
        String kode = baris.kodePegawai != null ? baris.kodePegawai.toLowerCase(Locale.ROOT) : "";
        return nama.contains(kata)
                || email.contains(kata)
                || kode.contains(kata)
                || baris.labelPeran.toLowerCase(Locale.ROOT).contains(kata);
    }

    @FXML
    private void handleBukaFormTambah() {
        sembunyikanPesan();
        pegawaiSedangDiedit = null;
        lblJudulForm.setText("Tambah Akun Pegawai");
        lblPasswordField.setText("Password Awal *");
        pfPassword.setPromptText("Minimal 6 karakter");

        cbPeran.setDisable(false);
        cbPeran.setValue("Resepsionis");
        txtNamaLengkap.clear();
        txtEmail.clear();
        txtUsername.clear();
        txtNoHp.clear();
        pfPassword.clear();
        txtKodePegawai.clear();
        dpTanggalBergabung.setValue(LocalDate.now());
        cbShift.setValue(Shift.PAGI);

        tampilkanForm(true);
    }

    private void bukaFormUbah(BarisPegawai baris) {
        sembunyikanPesan();
        pegawaiSedangDiedit = baris;
        lblJudulForm.setText("Ubah Data Pegawai");
        lblPasswordField.setText("Password Baru (opsional)");
        pfPassword.setPromptText("Kosongkan jika tidak diganti");

        cbPeran.setValue(baris.labelPeran);
        cbPeran.setDisable(true);
        txtNamaLengkap.setText(baris.pengguna.getNamaLengkap());
        txtEmail.setText(baris.pengguna.getEmail());
        txtUsername.setText(baris.pengguna.getUsername());
        txtNoHp.setText(baris.pengguna.getNoHp());
        pfPassword.clear();
        txtKodePegawai.setText(baris.kodePegawai);
        dpTanggalBergabung.setValue(baris.tanggalBergabung);
        cbShift.setValue(baris.shift);

        tampilkanForm(true);
    }

    @FXML
    private void handleTutupForm() {
        tampilkanForm(false);
        pegawaiSedangDiedit = null;
    }

    private void tampilkanForm(boolean tampil) {
        boxFormPegawai.setVisible(tampil);
        boxFormPegawai.setManaged(tampil);
    }

    @FXML
    private void handleSimpanPegawai() {
        try {
            validasiInput();

            String nama = txtNamaLengkap.getText().trim();
            String email = txtEmail.getText().trim();
            String username = txtUsername.getText().trim();
            String noHp = txtNoHp.getText().trim();
            String passwordBaru = pfPassword.getText();
            String kodePegawai = txtKodePegawai.getText().trim();
            LocalDate tglGabung = dpTanggalBergabung.getValue();
            Shift shift = cbShift.getValue();

            if (pegawaiSedangDiedit == null) {
                simpanPegawaiBaru(cbPeran.getValue(), nama, email, username, noHp, passwordBaru, kodePegawai, tglGabung, shift);
                tampilkanPesan("Akun pegawai baru berhasil ditambahkan.", false);
            } else {
                perbaruiPegawai(pegawaiSedangDiedit, nama, email, username, noHp, passwordBaru, kodePegawai, tglGabung, shift);
                tampilkanPesan("Data pegawai berhasil diperbarui.", false);
            }

            tampilkanForm(false);
            pegawaiSedangDiedit = null;
            muatDaftarPegawai();
        } catch (ValidasiException e) {
            tampilkanPesan(e.getMessage(), true);
        } catch (SQLException | DataTidakDitemukanException e) {
            tampilkanPesan("Gagal menyimpan data pegawai: " + e.getMessage(), true);
        }
    }

    private void validasiInput() throws ValidasiException, SQLException {
        if (cbPeran.getValue() == null || cbPeran.getValue().isBlank()) {
            throw new ValidasiException("Peran pegawai wajib dipilih.");
        }
        if (txtNamaLengkap.getText() == null || txtNamaLengkap.getText().isBlank()) {
            throw new ValidasiException("Nama lengkap wajib diisi.");
        }
        String email = txtEmail.getText() != null ? txtEmail.getText().trim().toLowerCase(Locale.ROOT) : "";
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new ValidasiException("Format email tidak valid.");
        }
        String username = txtUsername.getText() != null ? txtUsername.getText().trim() : "";
        if (username.isEmpty()) {
            throw new ValidasiException("Username wajib diisi.");
        }
        String noHp = txtNoHp.getText() != null ? txtNoHp.getText().trim() : "";
        if (noHp.isEmpty() || !noHp.matches("^[0-9+\\s-]{9,18}$")) {
            throw new ValidasiException("Nomor HP wajib diisi dengan format yang valid.");
        }
        String pass = pfPassword.getText() != null ? pfPassword.getText() : "";
        if (pegawaiSedangDiedit == null && pass.length() < 8) {
            throw new ValidasiException("Password awal minimal 8 karakter.");
        }
        if (pegawaiSedangDiedit != null && !pass.isEmpty() && pass.length() < 8) {
            throw new ValidasiException("Password baru minimal 8 karakter.");
        }
        String kodePegawai = txtKodePegawai.getText() != null ? txtKodePegawai.getText().trim() : "";
        if (kodePegawai.isEmpty()) {
            throw new ValidasiException("Kode pegawai wajib diisi.");
        }
        if (dpTanggalBergabung.getValue() == null) {
            throw new ValidasiException("Tanggal bergabung wajib dipilih.");
        }
        if (cbShift.getValue() == null) {
            throw new ValidasiException("Shift kerja wajib dipilih.");
        }

        long idUserDiedit = pegawaiSedangDiedit != null ? pegawaiSedangDiedit.pengguna.getIdUser() : -1L;
        for (BarisPegawai b : semuaPegawai) {
            if (b.pengguna.getIdUser() != idUserDiedit
                    && b.kodePegawai != null
                    && b.kodePegawai.equalsIgnoreCase(kodePegawai)) {
                throw new ValidasiException("Kode pegawai \"" + kodePegawai + "\" sudah terdaftar.");
            }
        }
        try {
            Pengguna existingEmail = penggunaDao.findByEmail(email);
            if (existingEmail.getIdUser() != idUserDiedit) {
                throw new ValidasiException("Email \"" + email + "\" sudah terdaftar.");
            }
        } catch (DataTidakDitemukanException ignored) {
        }
        if (penggunaDao.isUsernameTerpakaiSelain(username, idUserDiedit)) {
            throw new ValidasiException("Username \"" + username + "\" sudah terdaftar.");
        }
        if (penggunaDao.isNoHpTerpakaiSelain(noHp, idUserDiedit)) {
            throw new ValidasiException("Nomor HP \"" + noHp + "\" sudah terdaftar.");
        }
    }

    private void simpanPegawaiBaru(String peran, String nama, String email, String username, String noHp,
                                   String password, String kodePegawai, LocalDate tglGabung, Shift shift) throws SQLException {
        if ("Resepsionis".equals(peran)) {
            Resepsionis r = new Resepsionis(username, email, password, nama, noHp, kodePegawai, tglGabung, shift);
            r.setRole(Role.RESEPSIONIS);
            resepsionisDao.insert(r);
        } else {
            Housekeeping h = new Housekeeping(username, email, password, nama, noHp, kodePegawai, tglGabung, shift);
            h.setRole(Role.HOUSEKEEPING);
            housekeepingDao.insert(h);
        }
    }

    private void perbaruiPegawai(BarisPegawai baris, String nama, String email, String username, String noHp,
                                 String passwordBaru, String kodePegawai, LocalDate tglGabung, Shift shift)
            throws SQLException, DataTidakDitemukanException {
        Pengguna p = baris.pengguna;
        String namaLama = p.getNamaLengkap();
        String emailLama = p.getEmail();
        String usernameLama = p.getUsername();
        String hpLama = p.getNoHp();
        String passLama = p.getPassword();

        p.setNamaLengkap(nama);
        p.setEmail(email.toLowerCase(Locale.ROOT));
        p.setUsername(username);
        p.setNoHp(noHp);
        if (passwordBaru != null && !passwordBaru.isEmpty()) {
            p.setPassword(passwordBaru);
        }

        try {
            if (p instanceof Resepsionis r) {
                r.setKodePegawai(kodePegawai);
                r.setTanggalBergabung(tglGabung);
                r.setShift(shift);
                resepsionisDao.update(r);
            } else if (p instanceof Housekeeping h) {
                h.setKodePegawai(kodePegawai);
                h.setTanggalBergabung(tglGabung);
                h.setShift(shift);
                housekeepingDao.update(h);
            }
        } catch (SQLException | DataTidakDitemukanException e) {
            p.setNamaLengkap(namaLama);
            p.setEmail(emailLama);
            p.setUsername(usernameLama);
            p.setNoHp(hpLama);
            p.setPassword(passLama);
            throw e;
        }
    }

    private void toggleStatusPegawai(BarisPegawai baris) {
        boolean statusBaru = !baris.pengguna.isActive();
        try {
            penggunaDao.ubahStatusAktif(baris.pengguna.getIdUser(), statusBaru);
            tampilkanPesan(
                    "Akun " + baris.pengguna.getNamaLengkap() + (statusBaru ? " berhasil diaktifkan." : " berhasil dinonaktifkan."),
                    false
            );
            muatDaftarPegawai();
        } catch (SQLException e) {
            tampilkanPesan("Gagal mengubah status akun pegawai: " + e.getMessage(), true);
        }
    }

    @FXML
    private void handleLihatSemua() {
        txtCariPegawai.clear();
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

    /**
     * Model baris tabel akun pegawai (Resepsionis / Housekeeping).
     */
    public static class BarisPegawai {
        final Pengguna pengguna;
        final String labelPeran;
        final String kodePegawai;
        final LocalDate tanggalBergabung;
        final Shift shift;
        final String labelBergabung;

        BarisPegawai(Pengguna pengguna, String labelPeran, String kodePegawai, LocalDate tanggalBergabung, Shift shift) {
            this.pengguna = pengguna;
            this.labelPeran = labelPeran;
            this.kodePegawai = kodePegawai;
            this.tanggalBergabung = tanggalBergabung;
            this.shift = shift;
            this.labelBergabung = tanggalBergabung != null ? tanggalBergabung.format(FORMAT_BULAN_TAHUN) : "-";
        }
    }
}
