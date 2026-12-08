package com.umahhewika.controller.tamu;

import com.umahhewika.dao.member.JenisMemberDao;
import com.umahhewika.dao.member.KartuMemberDao;
import com.umahhewika.dao.pengguna.PenggunaDao;
import com.umahhewika.dao.pengguna.TamuDao;
import com.umahhewika.dao.reservasi.ReservasiDao;
import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.exception.ValidasiException;
import com.umahhewika.model.member.JenisMember;
import com.umahhewika.model.member.KartuMember;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.model.pengguna.Tamu;
import com.umahhewika.model.pengguna.enums.JenisKelamin;
import com.umahhewika.model.reservasi.Reservasi;
import com.umahhewika.model.reservasi.enums.StatusReservasi;
import com.umahhewika.util.Session;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Controller halaman Profil Tamu sesuai desain Figma (ringkasan profil,
 * form informasi pribadi, dan perbarui kata sandi), tanpa Kontak Darurat maupun blacklist.
 */
public class TamuProfilController {

    private static final Pattern POLA_EMAIL = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final DateTimeFormatter FORMAT_GABUNG =
            DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("id-ID"));

    @FXML private SidebarTamuController sidebarController;

    @FXML private ImageView imgAvatarTopbar;
    @FXML private Label lblNamaTopbar;
    @FXML private Label lblMemberTopbar;

    @FXML private Label lblPesan;
    @FXML private ImageView imgFotoProfil;
    @FXML private Label lblRingkasanNama;
    @FXML private Label lblBadgeMember;
    @FXML private Label lblBergabungSejak;
    @FXML private Label lblNamaFileFoto;
    @FXML private Label lblTotalMenginap;
    @FXML private Label lblSaldoPoin;
    @FXML private Label lblJumlahKunjungan;

    @FXML private Button btnPilihFoto;
    @FXML private Button btnMuatUlang;
    @FXML private Button btnSimpan;
    @FXML private Button btnUbahPassword;

    @FXML private TextField txtNamaLengkap;
    @FXML private TextField txtEmail;
    @FXML private TextField txtNoHp;
    @FXML private DatePicker dpTanggalLahir;
    @FXML private TextField txtNik;
    @FXML private ComboBox<JenisKelamin> cbJenisKelamin;
    @FXML private TextField txtAlamat;

    @FXML private PasswordField txtPasswordLama;
    @FXML private PasswordField txtPasswordBaru;
    @FXML private PasswordField txtKonfirmasiPassword;

    private final TamuDao tamuDao = new TamuDao();
    private final KartuMemberDao kartuMemberDao = new KartuMemberDao();
    private final JenisMemberDao jenisMemberDao = new JenisMemberDao();
    private final ReservasiDao reservasiDao = new ReservasiDao();

    private Tamu tamuAktif;
    private File fileFotoBaru;

    @FXML
    public void initialize() {
        if (sidebarController != null) {
            sidebarController.setAktif("profil");
        }

        imgAvatarTopbar.setClip(new Circle(18, 18, 18));
        imgFotoProfil.setClip(new Circle(57, 57, 57));

        siapkanComboJenisKelamin();

        if (Session.getUser() instanceof Tamu tamuSession) {
            muatDataSegar(tamuSession);
        } else {
            tampilkanError("Sesi tamu tidak ditemukan. Silakan masuk sebagai tamu terlebih dahulu.");
            setFormDisabled(true);
        }
    }

    private void siapkanComboJenisKelamin() {
        cbJenisKelamin.setItems(FXCollections.observableArrayList(JenisKelamin.values()));
        cbJenisKelamin.setConverter(new StringConverter<>() {
            @Override
            public String toString(JenisKelamin jk) {
                if (jk == null) {
                    return "";
                }
                return jk == JenisKelamin.L ? "Laki-laki (L)" : "Perempuan (P)";
            }

            @Override
            public JenisKelamin fromString(String string) {
                return null;
            }
        });
    }

    private void muatDataSegar(Tamu tamuSession) {
        try {
            if (tamuSession.getIdTamu() > 0) {
                this.tamuAktif = tamuDao.findById(tamuSession.getIdTamu());
            } else {
                this.tamuAktif = tamuDao.findByIdUser(tamuSession.getIdUser());
            }
            Session.setUser(this.tamuAktif);
        } catch (SQLException | DataTidakDitemukanException e) {
            this.tamuAktif = tamuSession;
        }
        isiFormDariModel();
        muatRingkasanAkun();
    }

    private void isiFormDariModel() {
        if (tamuAktif == null) {
            return;
        }
        fileFotoBaru = null;
        txtNamaLengkap.setText(nilaiAman(tamuAktif.getNamaLengkap()));
        txtEmail.setText(nilaiAman(tamuAktif.getEmail()));
        txtNoHp.setText(nilaiAman(tamuAktif.getNoHp()));
        txtNik.setText(nilaiAman(tamuAktif.getNik()));
        txtAlamat.setText(nilaiAman(tamuAktif.getAlamat()));
        dpTanggalLahir.setValue(tamuAktif.getTanggalLahir());
        cbJenisKelamin.setValue(tamuAktif.getJenisKelamin());

        String nama = nilaiAman(tamuAktif.getNamaLengkap());
        lblRingkasanNama.setText(nama.isEmpty() ? "Tamu" : nama);
        lblNamaTopbar.setText(nama.isEmpty() ? "Tamu" : nama);

        if (tamuAktif.getCreatedAt() != null) {
            lblBergabungSejak.setText("Bergabung sejak " + tamuAktif.getCreatedAt().format(FORMAT_GABUNG));
        } else {
            lblBergabungSejak.setText("Akun Tamu Terdaftar");
        }

        String pathFoto = tamuAktif.getFotoProfil();
        lblNamaFileFoto.setText(pathFoto != null && !pathFoto.isBlank()
                ? Path.of(pathFoto).getFileName().toString() : "Belum ada foto");
        muatGambarProfil(pathFoto);
    }

    private void muatRingkasanAkun() {
        if (tamuAktif == null) {
            return;
        }
        try {
            KartuMember kartu = kartuMemberDao.findByIdTamu(tamuAktif.getIdTamu());
            JenisMember jenis = jenisMemberDao.findById(kartu.getIdJenisMember());
            String labelMember = "Member " + jenis.getNamaJenis();
            lblBadgeMember.setText(labelMember);
            lblMemberTopbar.setText(labelMember);
            lblSaldoPoin.setText(String.valueOf(kartu.getSaldoPoin()));
        } catch (DataTidakDitemukanException | SQLException e) {
            lblBadgeMember.setText("Tamu Reguler");
            lblMemberTopbar.setText("Tamu Reguler");
            lblSaldoPoin.setText("0");
        }

        try {
            long totalMalam = 0;
            int totalKunjungan = 0;
            for (Reservasi r : reservasiDao.findByIdTamu(tamuAktif.getIdTamu())) {
                if (r.getStatus() == StatusReservasi.CHECK_OUT) {
                    totalKunjungan++;
                    if (r.getTanggalCheckin() != null && r.getTanggalCheckout() != null) {
                        totalMalam += Math.max(1, ChronoUnit.DAYS.between(r.getTanggalCheckin(), r.getTanggalCheckout()));
                    }
                }
            }
            lblTotalMenginap.setText(totalMalam + " malam");
            lblJumlahKunjungan.setText(String.valueOf(totalKunjungan));
        } catch (SQLException e) {
            lblTotalMenginap.setText("0 malam");
            lblJumlahKunjungan.setText("0");
        }
    }

    private void muatGambarProfil(String pathFoto) {
        Image image = null;
        if (pathFoto != null && !pathFoto.isBlank()) {
            File fileLokal = new File(pathFoto);
            if (fileLokal.exists() && fileLokal.isFile()) {
                image = new Image(fileLokal.toURI().toString());
            } else {
                String resourcePath = pathFoto.startsWith("/") ? pathFoto : "/com/umahhewika/" + pathFoto;
                URL resourceUrl = getClass().getResource(resourcePath);
                if (resourceUrl != null) {
                    image = new Image(resourceUrl.toExternalForm());
                }
            }
        }

        if (image == null) {
            URL fallback = getClass().getResource("/com/umahhewika/images/foto_profil/woman.png");
            if (fallback != null) {
                image = new Image(fallback.toExternalForm());
            }
        }
        imgFotoProfil.setImage(image);
        imgAvatarTopbar.setImage(image);
    }

    @FXML
    private void handlePilihFoto() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Pilih Foto Profil");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("File Gambar", "*.png", "*.jpg", "*.jpeg")
        );

        File file = chooser.showOpenDialog(btnPilihFoto.getScene().getWindow());
        if (file == null) {
            return;
        }

        this.fileFotoBaru = file;
        lblNamaFileFoto.setText(file.getName());
        Image preview = new Image(file.toURI().toString());
        imgFotoProfil.setImage(preview);
    }

    @FXML
    private void handleMuatUlang() {
        sembunyikanPesan();
        if (tamuAktif != null) {
            muatDataSegar(tamuAktif);
        }
    }

    @FXML
    private void handleSimpan() {
        sembunyikanPesan();
        if (tamuAktif == null) {
            tampilkanError("Sesi tamu tidak valid.");
            return;
        }

        String namaLama = tamuAktif.getNamaLengkap();
        String emailLama = tamuAktif.getEmail();
        String hpLama = tamuAktif.getNoHp();
        String nikLama = tamuAktif.getNik();
        String alamatLama = tamuAktif.getAlamat();
        LocalDate tglLahirLama = tamuAktif.getTanggalLahir();
        JenisKelamin jkLama = tamuAktif.getJenisKelamin();
        String fotoLama = tamuAktif.getFotoProfil();
        String pathFotoBaru = null;

        try {
            String nama = ambilTeks(txtNamaLengkap);
            String email = ambilTeks(txtEmail).toLowerCase(Locale.ROOT);
            String noHp = ambilTeks(txtNoHp);
            String nik = ambilTeks(txtNik);
            String alamat = ambilTeks(txtAlamat);
            LocalDate tanggalLahir = dpTanggalLahir.getValue();
            JenisKelamin jenisKelamin = cbJenisKelamin.getValue();

            validasiInputProfil(nama, email, noHp, nik, tanggalLahir);
            pastikanEmailBelumDipakaiOrangLain(email);

            if (fileFotoBaru != null) {
                pathFotoBaru = salinFotoProfil(fileFotoBaru);
                tamuAktif.setFotoProfil(pathFotoBaru);
            }

            tamuAktif.setNamaLengkap(nama);
            tamuAktif.setEmail(email);
            tamuAktif.setNoHp(noHp);
            tamuAktif.setNik(nik.isEmpty() ? null : nik);
            tamuAktif.setAlamat(alamat.isEmpty() ? null : alamat);
            tamuAktif.setTanggalLahir(tanggalLahir);
            tamuAktif.setJenisKelamin(jenisKelamin);

            tamuDao.update(tamuAktif);
            Session.setUser(tamuAktif);
            isiFormDariModel();
            tampilkanSukses("Informasi pribadi berhasil diperbarui.");
        } catch (ValidasiException | DataTidakDitemukanException | SQLException | IOException e) {
            tamuAktif.setNamaLengkap(namaLama);
            tamuAktif.setEmail(emailLama);
            tamuAktif.setNoHp(hpLama);
            tamuAktif.setNik(nikLama);
            tamuAktif.setAlamat(alamatLama);
            tamuAktif.setTanggalLahir(tglLahirLama);
            tamuAktif.setJenisKelamin(jkLama);
            tamuAktif.setFotoProfil(fotoLama);
            if (pathFotoBaru != null) {
                try {
                    Files.deleteIfExists(Path.of(pathFotoBaru));
                } catch (IOException ignored) {
                }
            }
            tampilkanError("Gagal menyimpan profil: " + e.getMessage());
        }
    }

    private void pastikanEmailBelumDipakaiOrangLain(String email) throws ValidasiException, SQLException {
        PenggunaDao penggunaDao = new PenggunaDao();
        try {
            Pengguna terpakai = penggunaDao.findByEmail(email);
            if (terpakai.getIdUser() != tamuAktif.getIdUser()) {
                throw new ValidasiException("Email sudah digunakan oleh akun lain.");
            }
        } catch (DataTidakDitemukanException ignored) {
        }
    }

    @FXML
    private void handleUbahPassword() {
        sembunyikanPesan();
        if (tamuAktif == null) {
            tampilkanError("Sesi tamu tidak valid.");
            return;
        }

        try {
            String lama = txtPasswordLama.getText() != null ? txtPasswordLama.getText() : "";
            String baru = txtPasswordBaru.getText() != null ? txtPasswordBaru.getText() : "";
            String konfirmasi = txtKonfirmasiPassword.getText() != null ? txtKonfirmasiPassword.getText() : "";

            if (lama.isEmpty() || baru.isEmpty() || konfirmasi.isEmpty()) {
                throw new ValidasiException("Semua kolom kata sandi wajib diisi.");
            }
            if (!lama.equals(tamuAktif.getPassword())) {
                throw new ValidasiException("Kata sandi lama tidak sesuai.");
            }
            if (baru.length() < 8) {
                throw new ValidasiException("Kata sandi baru minimal 8 karakter.");
            }
            if (!baru.equals(konfirmasi)) {
                throw new ValidasiException("Konfirmasi kata sandi tidak cocok.");
            }

            tamuAktif.setPassword(baru);
            tamuDao.update(tamuAktif);
            Session.setUser(tamuAktif);

            txtPasswordLama.clear();
            txtPasswordBaru.clear();
            txtKonfirmasiPassword.clear();
            tampilkanSukses("Kata sandi berhasil diperbarui.");
        } catch (ValidasiException | DataTidakDitemukanException | SQLException e) {
            tampilkanError(e.getMessage());
        }
    }

    private void validasiInputProfil(String nama, String email, String noHp, String nik, LocalDate tanggalLahir)
            throws ValidasiException {
        if (nama.isEmpty()) {
            throw new ValidasiException("Nama lengkap wajib diisi.");
        }
        if (email.isEmpty() || !POLA_EMAIL.matcher(email).matches()) {
            throw new ValidasiException("Format email tidak valid.");
        }
        if (noHp.isEmpty() || !noHp.matches("^[0-9+\\s-]{9,18}$")) {
            throw new ValidasiException("Nomor HP wajib diisi dengan format yang valid.");
        }
        if (!nik.isEmpty() && !nik.matches("^\\d{16}$")) {
            throw new ValidasiException("NIK harus terdiri dari 16 digit angka.");
        }
        if (tanggalLahir != null && tanggalLahir.isAfter(LocalDate.now())) {
            throw new ValidasiException("Tanggal lahir tidak boleh di masa depan.");
        }
    }

    private String salinFotoProfil(File sumber) throws IOException {
        Path folderTujuan = Path.of("uploads", "profil");
        Files.createDirectories(folderTujuan);
        String namaBaru = "profil-" + tamuAktif.getIdTamu() + "-" + System.currentTimeMillis() + "-" + sumber.getName();
        Path tujuan = folderTujuan.resolve(namaBaru);
        Files.copy(sumber.toPath(), tujuan, StandardCopyOption.REPLACE_EXISTING);
        return tujuan.toString().replace('\\', '/');
    }

    private void setFormDisabled(boolean disabled) {
        btnPilihFoto.setDisable(disabled);
        btnMuatUlang.setDisable(disabled);
        btnSimpan.setDisable(disabled);
        btnUbahPassword.setDisable(disabled);
        txtNamaLengkap.setDisable(disabled);
        txtEmail.setDisable(disabled);
        txtNoHp.setDisable(disabled);
        txtNik.setDisable(disabled);
        dpTanggalLahir.setDisable(disabled);
        cbJenisKelamin.setDisable(disabled);
        txtAlamat.setDisable(disabled);
        txtPasswordLama.setDisable(disabled);
        txtPasswordBaru.setDisable(disabled);
        txtKonfirmasiPassword.setDisable(disabled);
    }

    private void tampilkanError(String pesan) {
        lblPesan.setText(pesan);
        lblPesan.getStyleClass().setAll("error-label");
        lblPesan.setStyle("-fx-background-color: #FCE8E6; -fx-padding: 10 14; -fx-background-radius: 8;");
        lblPesan.setVisible(true);
        lblPesan.setManaged(true);
    }

    private void tampilkanSukses(String pesan) {
        lblPesan.setText(pesan);
        lblPesan.getStyleClass().setAll("label");
        lblPesan.setStyle("-fx-background-color: #E6F4EA; -fx-text-fill: #1E7E34; -fx-padding: 10 14; -fx-background-radius: 8; -fx-font-weight: 600;");
        lblPesan.setVisible(true);
        lblPesan.setManaged(true);
    }

    private void sembunyikanPesan() {
        lblPesan.setVisible(false);
        lblPesan.setManaged(false);
    }

    private String ambilTeks(TextField field) {
        return field.getText() != null ? field.getText().trim() : "";
    }

    private String nilaiAman(String teks) {
        return teks != null ? teks : "";
    }
}
