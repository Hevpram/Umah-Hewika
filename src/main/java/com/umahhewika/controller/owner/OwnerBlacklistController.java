package com.umahhewika.controller.owner;

import com.umahhewika.dao.pengguna.OwnerDao;
import com.umahhewika.dao.pengguna.PenggunaDao;
import com.umahhewika.dao.pengguna.ResepsionisDao;
import com.umahhewika.dao.pengguna.TamuDao;
import com.umahhewika.dao.reservasi.BlacklistTamuDao;
import com.umahhewika.model.pengguna.Owner;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.model.pengguna.Resepsionis;
import com.umahhewika.model.pengguna.Tamu;
import com.umahhewika.model.reservasi.BlacklistTamu;
import com.umahhewika.model.reservasi.enums.StatusBlacklist;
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
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class OwnerBlacklistController {

    @FXML private VBox sidebar;
    @FXML private SidebarOwnerController sidebarController;

    @FXML private Button btnNotifikasi;
    @FXML private ImageView imgAvatarTopbar;
    @FXML private Label lblNamaTopbar;
    @FXML private Label lblRoleTopbar;

    @FXML private ComboBox<String> cbFilterStatus;
    @FXML private Button btnLihatSemua;
    @FXML private VBox vboxDaftarBlacklist;
    @FXML private Label lblKosongBlacklist;

    @FXML private VBox vboxPanelKeputusan;
    @FXML private Button btnTutupDetail;
    @FXML private Label lblDetailNamaTamu;
    @FXML private Label lblDetailPengaju;
    @FXML private Label lblDetailStatus;
    @FXML private Label lblDetailAlasan;
    @FXML private TextArea taCatatanKeputusan;
    @FXML private Button btnCabut;
    @FXML private Button btnTolak;
    @FXML private Button btnSetujui;
    @FXML private Button btnLihatDetailCatatan;

    private final BlacklistTamuDao blacklistTamuDao = new BlacklistTamuDao();
    private final TamuDao tamuDao = new TamuDao();
    private final ResepsionisDao resepsionisDao = new ResepsionisDao();
    private final PenggunaDao penggunaDao = new PenggunaDao();
    private final OwnerDao ownerDao = new OwnerDao();

    private final List<ItemBlacklistView> semuaPengajuan = new ArrayList<>();
    private final Map<Long, String> cacheNamaTamu = new HashMap<>();
    private final Map<Long, String> cacheNamaPengaju = new HashMap<>();

    private ItemBlacklistView itemTerpilih;
    private boolean modeLihatSemua = false;

    private final Locale localeId = Locale.of("id", "ID");
    private final DateTimeFormatter formatTanggalPendek = DateTimeFormatter.ofPattern("d MMM", localeId);

    private record ItemBlacklistView(
            BlacklistTamu data,
            String tanggalTeks,
            String namaTamu,
            String namaPengaju
    ) {}

    @FXML
    public void initialize() {
        if (sidebarController != null) {
            sidebarController.setAktif("blacklist");
        }
        muatDataOwnerSession();
        inisialisasiFilterStatus();
        muatDataBlacklist();
    }

    private void muatDataOwnerSession() {
        Pengguna user = Session.getUser();
        if (user != null) {
            lblNamaTopbar.setText(user.getNamaLengkap() != null ? user.getNamaLengkap() : user.getUsername());
            lblRoleTopbar.setText("Owner");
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

    private void inisialisasiFilterStatus() {
        cbFilterStatus.setItems(FXCollections.observableArrayList(
                "Semua Status",
                "Menunggu",
                "Diblacklist",
                "Ditolak",
                "Dicabut"
        ));
        cbFilterStatus.getSelectionModel().selectFirst();
    }

    private void muatDataBlacklist() {
        semuaPengajuan.clear();
        List<BlacklistTamu> daftarDb = new ArrayList<>();

        try {
            daftarDb.addAll(blacklistTamuDao.findAll());
        } catch (Exception e) {
            tampilkanAlert(Alert.AlertType.ERROR, "Gagal memuat data pengajuan blacklist: " + e.getMessage());
        }

        daftarDb.sort(Comparator
                .comparingInt((BlacklistTamu b) -> prioritasStatus(b.getStatus()))
                .thenComparing(
                        (BlacklistTamu b) -> b.getTanggalPengajuan() != null ? b.getTanggalPengajuan() : LocalDateTime.MIN,
                        Comparator.<LocalDateTime>reverseOrder()
                ));

        for (BlacklistTamu bt : daftarDb) {
            LocalDateTime tgl = bt.getTanggalPengajuan() != null ? bt.getTanggalPengajuan() : LocalDateTime.now();
            String namaTamu = ambilNamaTamu(bt.getIdTamu());
            String namaPengaju = ambilNamaPengaju(bt.getIdPengaju());
            semuaPengajuan.add(new ItemBlacklistView(
                    bt,
                    tgl.format(formatTanggalPendek),
                    namaTamu,
                    namaPengaju
            ));
        }

        terapkanFilterDanRender();
    }

    private int prioritasStatus(StatusBlacklist status) {
        if (status == null) {
            return 4;
        }
        return switch (status) {
            case MENUNGGU -> 0;
            case DISETUJUI -> 1;
            case DITOLAK -> 2;
            case DICABUT -> 3;
        };
    }

    private String ambilNamaTamu(long idTamu) {
        if (cacheNamaTamu.containsKey(idTamu)) {
            return cacheNamaTamu.get(idTamu);
        }
        String hasil = "Tamu #" + idTamu;
        try {
            Tamu tamu = tamuDao.findById(idTamu);
            if (tamu != null && tamu.getNamaLengkap() != null && !tamu.getNamaLengkap().isBlank()) {
                hasil = tamu.getNamaLengkap();
            }
        } catch (Exception ignored) {
        }
        cacheNamaTamu.put(idTamu, hasil);
        return hasil;
    }

    private String ambilNamaPengaju(long idPengaju) {
        if (cacheNamaPengaju.containsKey(idPengaju)) {
            return cacheNamaPengaju.get(idPengaju);
        }
        String hasil = "Resepsionis #" + idPengaju;
        try {
            for (Resepsionis res : resepsionisDao.findAll()) {
                if (res.getIdResepsionis() == idPengaju || res.getIdUser() == idPengaju) {
                    if (res.getNamaLengkap() != null && !res.getNamaLengkap().isBlank()) {
                        hasil = res.getNamaLengkap();
                    }
                    break;
                }
            }
            if (hasil.startsWith("Resepsionis #")) {
                Pengguna p = penggunaDao.findById(idPengaju);
                if (p != null && p.getNamaLengkap() != null && !p.getNamaLengkap().isBlank()) {
                    hasil = p.getNamaLengkap();
                }
            }
        } catch (Exception ignored) {
        }
        cacheNamaPengaju.put(idPengaju, hasil);
        return hasil;
    }

    private void terapkanFilterDanRender() {
        String filterStatus = cbFilterStatus.getValue() != null ? cbFilterStatus.getValue() : "Semua Status";

        List<ItemBlacklistView> tersaring = semuaPengajuan.stream()
                .filter(item -> cocokStatus(item.data().getStatus(), filterStatus))
                .collect(Collectors.toList());

        renderTabelBlacklist(tersaring);
    }

    private boolean cocokStatus(StatusBlacklist status, String filter) {
        if ("Semua Status".equals(filter) || status == null) {
            return true;
        }
        return switch (filter) {
            case "Menunggu" -> status == StatusBlacklist.MENUNGGU;
            case "Diblacklist" -> status == StatusBlacklist.DISETUJUI;
            case "Ditolak" -> status == StatusBlacklist.DITOLAK;
            case "Dicabut" -> status == StatusBlacklist.DICABUT;
            default -> true;
        };
    }

    private void renderTabelBlacklist(List<ItemBlacklistView> daftar) {
        vboxDaftarBlacklist.getChildren().clear();

        if (daftar.isEmpty()) {
            lblKosongBlacklist.setVisible(true);
            lblKosongBlacklist.setManaged(true);
            return;
        }

        lblKosongBlacklist.setVisible(false);
        lblKosongBlacklist.setManaged(false);

        List<ItemBlacklistView> tampil = modeLihatSemua ? daftar : daftar.stream().limit(6).toList();
        for (ItemBlacklistView item : tampil) {
            vboxDaftarBlacklist.getChildren().add(buatBarisBlacklistNode(item));
        }
    }

    private GridPane buatBarisBlacklistNode(ItemBlacklistView item) {
        GridPane row = new GridPane();
        row.setStyle("-fx-border-color: #F2ECE3; -fx-border-width: 0 0 1 0; -fx-padding: 13 14;");

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(12.0);
        col1.setHalignment(HPos.CENTER);

        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(18.0);
        col2.setHalignment(HPos.CENTER);

        ColumnConstraints col3 = new ColumnConstraints();
        col3.setPercentWidth(16.0);
        col3.setHalignment(HPos.CENTER);

        ColumnConstraints col4 = new ColumnConstraints();
        col4.setPercentWidth(24.0);
        col4.setHalignment(HPos.CENTER);

        ColumnConstraints col5 = new ColumnConstraints();
        col5.setPercentWidth(14.0);
        col5.setHalignment(HPos.CENTER);

        ColumnConstraints col6 = new ColumnConstraints();
        col6.setPercentWidth(16.0);
        col6.setHalignment(HPos.CENTER);

        row.getColumnConstraints().addAll(col1, col2, col3, col4, col5, col6);
        row.getRowConstraints().add(new RowConstraints());

        Label lblTanggal = new Label(item.tanggalTeks());
        lblTanggal.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #3D332B;");

        Label lblNamaTamu = new Label(item.namaTamu());
        lblNamaTamu.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #3D332B;");

        Label lblPengaju = new Label(item.namaPengaju());
        lblPengaju.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #5C554D;");

        String alasan = item.data().getAlasan() != null ? item.data().getAlasan() : "-";
        Label lblAlasan = new Label(alasan);
        lblAlasan.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #3D332B;");

        Label lblStatus = buatBadgeStatus(item.data().getStatus());
        HBox boxAksi = buatTombolAksiBaris(item);

        row.add(lblTanggal, 0, 0);
        row.add(lblNamaTamu, 1, 0);
        row.add(lblPengaju, 2, 0);
        row.add(lblAlasan, 3, 0);
        row.add(lblStatus, 4, 0);
        row.add(boxAksi, 5, 0);

        return row;
    }

    private Label buatBadgeStatus(StatusBlacklist status) {
        String teks;
        String warnaTeks;
        String warnaBg;

        if (status == null) {
            teks = "● Menunggu";
            warnaTeks = "#B27B16";
            warnaBg = "#F7EEDB";
        } else {
            switch (status) {
                case DISETUJUI -> {
                    teks = "● Diblacklist";
                    warnaTeks = "#C62828";
                    warnaBg = "#FDECEA";
                }
                case DITOLAK -> {
                    teks = "● Ditolak";
                    warnaTeks = "#2E7D32";
                    warnaBg = "#E8F5E9";
                }
                case DICABUT -> {
                    teks = "● Dicabut";
                    warnaTeks = "#5C554D";
                    warnaBg = "#EFEAE2";
                }
                default -> {
                    teks = "● Menunggu";
                    warnaTeks = "#B27B16";
                    warnaBg = "#F7EEDB";
                }
            }
        }

        Label badge = new Label(teks);
        badge.setAlignment(Pos.CENTER);
        badge.setStyle("-fx-background-color: " + warnaBg
                + "; -fx-text-fill: " + warnaTeks
                + "; -fx-background-radius: 12; -fx-padding: 4 12; -fx-font-size: 11px; -fx-font-weight: bold;");
        return badge;
    }

    private HBox buatTombolAksiBaris(ItemBlacklistView item) {
        HBox box = new HBox(6.0);
        box.setAlignment(Pos.CENTER);

        StatusBlacklist status = item.data().getStatus();
        if (status == null || status == StatusBlacklist.MENUNGGU) {
            Button btnSetujuiBaris = new Button("Setujui");
            btnSetujuiBaris.setStyle("-fx-background-color: #FDECEA; -fx-border-color: #E5A9A5; -fx-border-radius: 7; -fx-background-radius: 7; -fx-padding: 4 11; -fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #B71C1C; -fx-cursor: hand;");
            btnSetujuiBaris.setOnAction(e -> bukaPanelKeputusan(item, StatusBlacklist.DISETUJUI));

            Button btnTolakBaris = new Button("Tolak");
            btnTolakBaris.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #8C8277; -fx-border-radius: 7; -fx-background-radius: 7; -fx-padding: 4 11; -fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #3D332B; -fx-cursor: hand;");
            btnTolakBaris.setOnAction(e -> bukaPanelKeputusan(item, StatusBlacklist.DITOLAK));

            box.getChildren().addAll(btnSetujuiBaris, btnTolakBaris);
        } else if (status == StatusBlacklist.DISETUJUI) {
            Button btnAktifkan = new Button("Aktifkan");
            btnAktifkan.setStyle("-fx-background-color: #E8F5E9; -fx-border-color: #6B8F6B; -fx-border-radius: 7; -fx-background-radius: 7; -fx-padding: 4 14; -fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #2E7D32; -fx-cursor: hand;");
            btnAktifkan.setOnAction(e -> bukaPanelKeputusan(item, StatusBlacklist.DICABUT));
            box.getChildren().add(btnAktifkan);
        } else {
            Button btnLihat = new Button("Lihat");
            btnLihat.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #8C8277; -fx-border-radius: 7; -fx-background-radius: 7; -fx-padding: 4 14; -fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #3D332B; -fx-cursor: hand;");
            btnLihat.setOnAction(e -> bukaPanelKeputusan(item, null));
            box.getChildren().add(btnLihat);
        }

        return box;
    }

    private void bukaPanelKeputusan(ItemBlacklistView item, StatusBlacklist saranAksi) {
        this.itemTerpilih = item;
        BlacklistTamu bt = item.data();

        lblDetailNamaTamu.setText(item.namaTamu());
        lblDetailPengaju.setText(item.namaPengaju());
        lblDetailAlasan.setText(bt.getAlasan() != null ? bt.getAlasan() : "-");
        lblDetailStatus.setText(formatTeksStatus(bt.getStatus()));
        taCatatanKeputusan.setText(bt.getCatatanKeputusan() != null ? bt.getCatatanKeputusan() : "");

        StatusBlacklist status = bt.getStatus();
        boolean menunggu = status == null || status == StatusBlacklist.MENUNGGU;
        boolean sedangDiblacklist = status == StatusBlacklist.DISETUJUI;

        btnSetujui.setVisible(menunggu);
        btnSetujui.setManaged(menunggu);
        btnTolak.setVisible(menunggu);
        btnTolak.setManaged(menunggu);

        btnCabut.setVisible(sedangDiblacklist);
        btnCabut.setManaged(sedangDiblacklist);

        taCatatanKeputusan.setEditable(menunggu || sedangDiblacklist);

        vboxPanelKeputusan.setVisible(true);
        vboxPanelKeputusan.setManaged(true);
        if (saranAksi != null) {
            taCatatanKeputusan.requestFocus();
        }
    }

    private String formatTeksStatus(StatusBlacklist status) {
        if (status == null) {
            return "Menunggu Keputusan";
        }
        return switch (status) {
            case MENUNGGU -> "Menunggu Keputusan";
            case DISETUJUI -> "Diblacklist";
            case DITOLAK -> "Ditolak";
            case DICABUT -> "Dicabut (Aktif Kembali)";
        };
    }

    private long ambilIdPemutusOwner() {
        Pengguna user = Session.getUser();
        if (user instanceof Owner owner && owner.getIdOwner() > 0) {
            return owner.getIdOwner();
        }
        if (user != null && user.getIdUser() > 0) {
            try {
                Owner ownerDb = ownerDao.findByIdUser(user.getIdUser());
                if (ownerDb != null && ownerDb.getIdOwner() > 0) {
                    return ownerDb.getIdOwner();
                }
            } catch (Exception ignored) {
            }
        }
        throw new IllegalStateException("Sesi Owner tidak valid. Silakan login ulang.");
    }

    private void prosesKeputusanBlacklist(StatusBlacklist keputusanBaru) {
        if (itemTerpilih == null) {
            return;
        }
        String catatan = taCatatanKeputusan.getText() != null ? taCatatanKeputusan.getText().trim() : "";
        if (keputusanBaru == StatusBlacklist.DITOLAK && catatan.isEmpty()) {
            tampilkanAlert(Alert.AlertType.WARNING, "Catatan keputusan wajib diisi saat menolak pengajuan blacklist.");
            return;
        }

        long idBlacklist = itemTerpilih.data().getIdBlacklist();
        String catatanFinal = catatan.isEmpty() ? "-" : catatan;

        try {
            long idPemutus = ambilIdPemutusOwner();
            blacklistTamuDao.putuskan(idBlacklist, keputusanBaru, idPemutus, catatanFinal);
            tutupPanelDetail(null);
            muatDataBlacklist();
            tampilkanAlert(Alert.AlertType.INFORMATION,
                    "Status blacklist tamu berhasil diperbarui menjadi " + formatTeksStatus(keputusanBaru) + ".");
        } catch (Exception e) {
            tampilkanAlert(Alert.AlertType.ERROR, "Gagal menyimpan keputusan blacklist: " + e.getMessage());
        }
    }

    @FXML
    public void setujuiBlacklist(ActionEvent event) {
        if (!konfirmasiAksi("Setujui Blacklist", "Tamu ini akan masuk daftar blacklist dan tidak dapat membuat reservasi baru. Lanjutkan?")) {
            return;
        }
        prosesKeputusanBlacklist(StatusBlacklist.DISETUJUI);
    }

    @FXML
    public void tolakBlacklist(ActionEvent event) {
        prosesKeputusanBlacklist(StatusBlacklist.DITOLAK);
    }

    @FXML
    public void cabutBlacklist(ActionEvent event) {
        if (!konfirmasiAksi("Cabut Blacklist", "Status blacklist tamu akan dicabut dan akun tamu diaktifkan kembali. Lanjutkan?")) {
            return;
        }
        prosesKeputusanBlacklist(StatusBlacklist.DICABUT);
    }

    @FXML
    public void tutupPanelDetail(ActionEvent event) {
        itemTerpilih = null;
        vboxPanelKeputusan.setVisible(false);
        vboxPanelKeputusan.setManaged(false);
    }

    @FXML
    public void ubahFilterStatus(ActionEvent event) {
        terapkanFilterDanRender();
    }


    @FXML
    public void lihatSemuaPengajuan(ActionEvent event) {
        modeLihatSemua = !modeLihatSemua;
        btnLihatSemua.setText(modeLihatSemua ? "Tampilkan Ringkas" : "Lihat Semua");
        terapkanFilterDanRender();
    }

    @FXML
    public void lihatDetailCatatan(ActionEvent event) {
        tampilkanAlert(Alert.AlertType.INFORMATION,
                "Kebijakan Blacklist Umah Hewika:\n"
                        + "1. Pengajuan dikirim oleh resepsionis dan berstatus Menunggu hingga diputus Owner.\n"
                        + "2. Jika disetujui, status tamu otomatis diblacklist dan tidak dapat melakukan login maupun reservasi baru.\n"
                        + "3. Riwayat pengajuan tetap tersimpan meskipun status blacklist dicabut kembali.");
    }

    private boolean konfirmasiAksi(String judul, String pesan) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, pesan, ButtonType.OK, ButtonType.CANCEL);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        Optional<ButtonType> hasil = alert.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    private void tampilkanAlert(Alert.AlertType tipe, String pesan) {
        Alert alert = new Alert(tipe, pesan, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}