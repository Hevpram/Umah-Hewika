package com.umahhewika.controller.owner;

import com.umahhewika.App;
import com.umahhewika.dao.member.JenisMemberDao;
import com.umahhewika.dao.member.KartuMemberDao;
import com.umahhewika.dao.member.LanggananMemberDao;
import com.umahhewika.dao.pengguna.TamuDao;
import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.member.JenisMember;
import com.umahhewika.model.member.KartuMember;
import com.umahhewika.model.member.LanggananMember;
import com.umahhewika.model.member.enums.StatusLangganan;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.model.pengguna.Tamu;
import com.umahhewika.util.Session;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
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
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Controller Kelola Kartu Member (Owner).
 * Menampilkan pratinjau tingkatan kartu member, daftar kartu member milik tamu beserta status langganan,
 * serta navigasi ke pengelolaan Jenis Member.
 */
public class OwnerKartuMemberController {

    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID"));

    private static final String STYLE_PILL_AKTIF =
            "-fx-background-color: #5B3A28; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 12px; "
            + "-fx-background-radius: 999px; -fx-padding: 6 14 6 14; -fx-cursor: hand;";
    private static final String STYLE_PILL_NONAKTIF =
            "-fx-background-color: #FFFFFF; -fx-text-fill: #5C554D; -fx-border-color: #E6D7C3; -fx-font-size: 12px; "
            + "-fx-background-radius: 999px; -fx-border-radius: 999px; -fx-padding: 6 14 6 14; -fx-cursor: hand;";
    private static final String STYLE_BTN_DETAIL =
            "-fx-background-color: #FFFFFF; -fx-text-fill: #5B3A28; -fx-border-color: #5B3A28; -fx-border-width: 1px; "
            + "-fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 8px; -fx-border-radius: 8px; "
            + "-fx-padding: 5 12 5 12; -fx-cursor: hand;";

    @FXML private SidebarOwnerController sidebarController;

    @FXML private TextField txtCariKartu;
    @FXML private ImageView imgAvatarTopbar;
    @FXML private Label lblNamaTopbar;
    @FXML private Label lblPeranTopbar;
    @FXML private Label lblPesan;

    @FXML private Label lblJumlahJenisAktif;
    @FXML private FlowPane gridPratinjauKartu;

    @FXML private Button btnFilterSemua;
    @FXML private Button btnFilterAktif;
    @FXML private Button btnFilterKedaluwarsa;

    @FXML private TableView<BarisKartu> tblKartuMember;
    @FXML private TableColumn<BarisKartu, String> colNomorKartu;
    @FXML private TableColumn<BarisKartu, String> colNamaTamu;
    @FXML private TableColumn<BarisKartu, String> colJenisMember;
    @FXML private TableColumn<BarisKartu, String> colTanggalTerbit;
    @FXML private TableColumn<BarisKartu, BarisKartu> colStatusLangganan;
    @FXML private TableColumn<BarisKartu, BarisKartu> colAksi;

    private final KartuMemberDao kartuMemberDao = new KartuMemberDao();
    private final TamuDao tamuDao = new TamuDao();
    private final JenisMemberDao jenisMemberDao = new JenisMemberDao();
    private final LanggananMemberDao langgananMemberDao = new LanggananMemberDao();

    private final List<BarisKartu> semuaKartu = new ArrayList<>();
    private StatusLangganan filterStatusAktif = null;

    @FXML
    public void initialize() {
        if (sidebarController != null) {
            sidebarController.setAktif("kartu-member");
        }

        imgAvatarTopbar.setClip(new Circle(18, 18, 18));
        muatTopbarPengguna();
        siapkanTabel();

        txtCariKartu.textProperty().addListener((obs, lama, baru) -> terapkanFilter());
        muatDataKartuMember();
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
        tblKartuMember.setSelectionModel(null);

        colNomorKartu.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().kartu.getNomorKartu()));
        colNamaTamu.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().namaTamu));
        colJenisMember.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().namaJenis));
        colTanggalTerbit.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().labelTanggalTerbit));

        colStatusLangganan.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue()));
        colStatusLangganan.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BarisKartu item, boolean empty) {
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
            protected void updateItem(BarisKartu item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                Button btnDetail = new Button("Detail");
                btnDetail.setStyle(STYLE_BTN_DETAIL);
                btnDetail.setOnAction(e -> tampilkanDetailKartu(item));

                HBox box = new HBox(btnDetail);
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

    private void muatDataKartuMember() {
        sembunyikanPesan();
        semuaKartu.clear();

        try {
            List<JenisMember> semuaJenis = jenisMemberDao.findAll();
            Map<Long, JenisMember> mapJenis = new HashMap<>();
            List<JenisMember> jenisAktif = new ArrayList<>();
            for (JenisMember j : semuaJenis) {
                mapJenis.put(j.getIdJenisMember(), j);
                if (j.isActive()) {
                    jenisAktif.add(j);
                }
            }
            renderPratinjauKartu(jenisAktif);

            for (KartuMember kartu : kartuMemberDao.findAll()) {
                Tamu tamu = ambilTamu(kartu.getIdTamu());
                JenisMember jenis = mapJenis.get(kartu.getIdJenisMember());
                LanggananMember langganan = ambilLanggananTerbaru(kartu.getIdKartuMember());
                semuaKartu.add(bangunBarisKartu(kartu, tamu, jenis, langganan));
            }

            perbaruiGayaFilter();
            terapkanFilter();
        } catch (SQLException e) {
            tampilkanPesan("Gagal memuat data kartu member: " + e.getMessage(), true);
        }
    }

    private void renderPratinjauKartu(List<JenisMember> jenisAktif) {
        gridPratinjauKartu.getChildren().clear();
        lblJumlahJenisAktif.setText(jenisAktif.size() + " tingkatan aktif");

        if (jenisAktif.isEmpty()) {
            Label kosong = new Label("Belum ada tingkatan jenis member yang aktif.");
            kosong.getStyleClass().add("text-secondary");
            gridPratinjauKartu.getChildren().add(kosong);
            return;
        }

        for (JenisMember jenis : jenisAktif) {
            gridPratinjauKartu.getChildren().add(buatKartuPratinjau(jenis));
        }
    }

    static VBox buatKartuPratinjau(JenisMember jenis) {
        String gradient = tentukanGradientKartu(jenis.getNamaJenis());
        VBox card = new VBox(12.0);
        card.setPrefWidth(320.0);
        card.setMinWidth(290.0);
        card.setStyle("-fx-background-color: " + gradient + "; -fx-background-radius: 12px; -fx-padding: 18 20 18 20;");

        Label lblBrand = new Label("Umah Hewika");
        lblBrand.setStyle("-fx-font-family: 'Cormorant Garamond'; -fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        Label lblTier = new Label(jenis.getNamaJenis() != null ? jenis.getNamaJenis().toUpperCase(Locale.ROOT) : "MEMBER");
        lblTier.setStyle("-fx-background-color: rgba(255,255,255,0.22); -fx-text-fill: #FFFFFF; -fx-font-size: 11px; "
                + "-fx-font-weight: bold; -fx-background-radius: 999px; -fx-padding: 4 10 4 10;");

        HBox header = new HBox(10.0, lblBrand, spacer, lblTier);
        header.setAlignment(Pos.CENTER_LEFT);

        String benefitSingkat = jenis.getBenefit() != null && !jenis.getBenefit().isBlank()
                ? jenis.getBenefit()
                : "Benefit eksklusif member";
        Label lblMeta = new Label("Diskon " + jenis.getPersenDiskon() + "% · " + benefitSingkat);
        lblMeta.setWrapText(true);
        lblMeta.setStyle("-fx-font-size: 12px; -fx-text-fill: rgba(255,255,255,0.92);");

        Label lblKuota = new Label("Voucher : " + jenis.getKuotaVoucher() + "x Penginapan/bulan");
        lblKuota.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");

        Region middleSpacer = new Region();
        middleSpacer.setMinHeight(10.0);

        card.getChildren().addAll(header, middleSpacer, lblMeta, lblKuota);
        return card;
    }

    private static String tentukanGradientKartu(String namaJenis) {
        String lower = namaJenis != null ? namaJenis.toLowerCase(Locale.ROOT) : "";
        if (lower.contains("gold") || lower.contains("emas")) {
            return "linear-gradient(to bottom right, #D8BA73, #8F6822)";
        }
        if (lower.contains("diamond") || lower.contains("platinum")) {
            return "linear-gradient(to bottom right, #5FA4DF, #1B5393)";
        }
        return "linear-gradient(to bottom right, #9AA5AE, #5C6770)";
    }

    private Tamu ambilTamu(long idTamu) throws SQLException {
        try {
            return tamuDao.findById(idTamu);
        } catch (DataTidakDitemukanException e) {
            return null;
        }
    }

    private LanggananMember ambilLanggananTerbaru(long idKartuMember) throws SQLException {
        LanggananMember hasil = null;
        try {
            hasil = langgananMemberDao.findAktifByIdKartuMember(idKartuMember);
        } catch (DataTidakDitemukanException e) {
            List<LanggananMember> riwayat = langgananMemberDao.findByIdKartuMember(idKartuMember);
            if (!riwayat.isEmpty()) {
                riwayat.sort(Comparator.comparing(LanggananMember::getTanggalBerakhir,
                        Comparator.nullsLast(Comparator.reverseOrder())));
                hasil = riwayat.get(0);
            }
        }
        if (hasil != null
                && hasil.getStatus() == StatusLangganan.AKTIF
                && hasil.getTanggalBerakhir() != null
                && hasil.getTanggalBerakhir().isBefore(LocalDate.now())) {
            hasil.setStatus(StatusLangganan.KEDALUWARSA);
            try {
                langgananMemberDao.updateStatus(hasil.getIdLangganan(), StatusLangganan.KEDALUWARSA);
            } catch (DataTidakDitemukanException ignored) {
            }
        }
        return hasil;
    }

    private BarisKartu bangunBarisKartu(KartuMember kartu, Tamu tamu, JenisMember jenis, LanggananMember langganan) {
        String namaTamu = tamu != null && tamu.getNamaLengkap() != null ? tamu.getNamaLengkap() : "Tamu #" + kartu.getIdTamu();
        String namaJenis = jenis != null && jenis.getNamaJenis() != null ? jenis.getNamaJenis() : "-";
        String tglTerbit = kartu.getTanggalTerbit() != null ? kartu.getTanggalTerbit().format(FORMAT_TANGGAL) : "-";

        StatusLangganan status = langganan != null ? langganan.getStatus() : null;
        String labelStatus = "Belum Langganan";
        String badgeClass = "badge-menunggu";
        if (status == StatusLangganan.AKTIF) {
            labelStatus = "Aktif";
            badgeClass = "badge-tersedia";
        } else if (status == StatusLangganan.KEDALUWARSA) {
            labelStatus = "Kedaluwarsa";
            badgeClass = "badge-rusak";
        } else if (status == StatusLangganan.DIBATALKAN) {
            labelStatus = "Dibatalkan";
            badgeClass = "badge-dibatalkan";
        }

        return new BarisKartu(kartu, tamu, jenis, langganan, namaTamu, namaJenis, tglTerbit, status, labelStatus, badgeClass);
    }

    private void tampilkanDetailKartu(BarisKartu baris) {
        String emailTamu = baris.tamu != null && baris.tamu.getEmail() != null ? baris.tamu.getEmail() : "-";
        String periode = "-";
        if (baris.langganan != null && baris.langganan.getTanggalMulai() != null && baris.langganan.getTanggalBerakhir() != null) {
            periode = baris.langganan.getTanggalMulai().format(FORMAT_TANGGAL)
                    + " s/d " + baris.langganan.getTanggalBerakhir().format(FORMAT_TANGGAL);
        }
        String diskon = baris.jenis != null ? baris.jenis.getPersenDiskon() + "%" : "-";

        Alert info = new Alert(Alert.AlertType.INFORMATION);
        info.setTitle("Detail Kartu Member");
        info.setHeaderText(baris.kartu.getNomorKartu() + " — " + baris.namaTamu);
        info.setContentText(
                "Email Tamu       : " + emailTamu + "\n"
                + "Jenis Member     : " + baris.namaJenis + " (Diskon " + diskon + ")\n"
                + "Saldo Poin       : " + baris.kartu.getSaldoPoin() + " poin\n"
                + "Tanggal Terbit   : " + baris.labelTanggalTerbit + "\n"
                + "Status Langganan : " + baris.labelStatus + "\n"
                + "Periode Aktif    : " + periode
        );
        info.showAndWait();
    }

    private void terapkanFilter() {
        String kata = txtCariKartu.getText() == null
                ? ""
                : txtCariKartu.getText().trim().toLowerCase(Locale.ROOT);

        List<BarisKartu> hasil = new ArrayList<>();
        for (BarisKartu b : semuaKartu) {
            if (filterStatusAktif != null && b.statusLangganan != filterStatusAktif) {
                continue;
            }
            if (kata.isEmpty() || cocokPencarian(b, kata)) {
                hasil.add(b);
            }
        }
        tblKartuMember.setItems(FXCollections.observableArrayList(hasil));
    }

    private boolean cocokPencarian(BarisKartu b, String kata) {
        String nomor = b.kartu.getNomorKartu() != null ? b.kartu.getNomorKartu().toLowerCase(Locale.ROOT) : "";
        return nomor.contains(kata)
                || b.namaTamu.toLowerCase(Locale.ROOT).contains(kata)
                || b.namaJenis.toLowerCase(Locale.ROOT).contains(kata)
                || b.labelStatus.toLowerCase(Locale.ROOT).contains(kata);
    }

    private void perbaruiGayaFilter() {
        btnFilterSemua.setStyle(filterStatusAktif == null ? STYLE_PILL_AKTIF : STYLE_PILL_NONAKTIF);
        btnFilterAktif.setStyle(filterStatusAktif == StatusLangganan.AKTIF ? STYLE_PILL_AKTIF : STYLE_PILL_NONAKTIF);
        btnFilterKedaluwarsa.setStyle(filterStatusAktif == StatusLangganan.KEDALUWARSA ? STYLE_PILL_AKTIF : STYLE_PILL_NONAKTIF);
    }

    @FXML
    private void handleFilterSemua() {
        filterStatusAktif = null;
        perbaruiGayaFilter();
        terapkanFilter();
    }

    @FXML
    private void handleFilterAktif() {
        filterStatusAktif = StatusLangganan.AKTIF;
        perbaruiGayaFilter();
        terapkanFilter();
    }

    @FXML
    private void handleFilterKedaluwarsa() {
        filterStatusAktif = StatusLangganan.KEDALUWARSA;
        perbaruiGayaFilter();
        terapkanFilter();
    }

    @FXML
    private void handleLihatSemua() {
        txtCariKartu.clear();
        handleFilterSemua();
    }

    @FXML
    private void handleBukaJenisMember() {
        try {
            App.setRoot("owner/jenis-member");
        } catch (IOException e) {
            tampilkanPesan("Gagal membuka halaman jenis member: " + e.getMessage(), true);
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
     * Model baris tabel kartu member tamu.
     */
    public static class BarisKartu {
        final KartuMember kartu;
        final Tamu tamu;
        final JenisMember jenis;
        final LanggananMember langganan;
        final String namaTamu;
        final String namaJenis;
        final String labelTanggalTerbit;
        final StatusLangganan statusLangganan;
        final String labelStatus;
        final String badgeClass;

        BarisKartu(KartuMember kartu, Tamu tamu, JenisMember jenis, LanggananMember langganan,
                   String namaTamu, String namaJenis, String labelTanggalTerbit,
                   StatusLangganan statusLangganan, String labelStatus, String badgeClass) {
            this.kartu = kartu;
            this.tamu = tamu;
            this.jenis = jenis;
            this.langganan = langganan;
            this.namaTamu = namaTamu;
            this.namaJenis = namaJenis;
            this.labelTanggalTerbit = labelTanggalTerbit;
            this.statusLangganan = statusLangganan;
            this.labelStatus = labelStatus;
            this.badgeClass = badgeClass;
        }
    }
}
