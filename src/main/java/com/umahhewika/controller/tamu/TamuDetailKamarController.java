package com.umahhewika.controller.tamu;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import com.umahhewika.App;
import com.umahhewika.dao.kamar.KamarDao;
import com.umahhewika.dao.kamar.TipeKamarDao;
import com.umahhewika.dao.member.JenisMemberDao;
import com.umahhewika.dao.member.KartuMemberDao;
import com.umahhewika.dao.pengguna.TamuDao;
import com.umahhewika.model.kamar.Fasilitas;
import com.umahhewika.model.kamar.Kamar;
import com.umahhewika.model.kamar.TipeKamar;
import com.umahhewika.model.member.JenisMember;
import com.umahhewika.model.member.KartuMember;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.model.pengguna.Tamu;
import com.umahhewika.util.Session;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.util.StringConverter;

public class TamuDetailKamarController {

    private final TipeKamarDao tipeKamarDao = new TipeKamarDao();
    private final KamarDao kamarDao = new KamarDao();
    private final TamuDao tamuDao = new TamuDao();
    private final KartuMemberDao kartuMemberDao = new KartuMemberDao();
    private final JenisMemberDao jenisMemberDao = new JenisMemberDao();

    private final Locale localeId = new Locale("id", "ID");
    private final NumberFormat formatRupiah = NumberFormat.getInstance(localeId);
    private final DateTimeFormatter formatTanggalTampil = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", localeId);
    private final DateTimeFormatter formatRentangPendek = DateTimeFormatter.ofPattern("d MMM yyyy", localeId);

    @FXML
    private VBox sidebarTamu;

    @FXML
    private TextField searchField;

    @FXML
    private Label avatarInitialLabel;

    @FXML
    private ImageView avatarImageView;

    @FXML
    private Label namaUserLabel;

    @FXML
    private Label statusMemberLabel;

    @FXML
    private Label lblJudulKamar;

    @FXML
    private Label lblBreadcrumbTipe;

    @FXML
    private Label lblRatingUlasan;

    @FXML
    private HBox badgeStatusHeader;

    @FXML
    private Circle dotStatusHeader;

    @FXML
    private Label lblStatusHeader;

    @FXML
    private Label lblJumlahKamarHeader;

    @FXML
    private Button btnSimpan;

    @FXML
    private SVGPath iconSimpan;

    @FXML
    private StackPane paneFotoUtama;

    @FXML
    private StackPane paneFotoKananAtas;

    @FXML
    private StackPane paneFotoKananBawah;

    @FXML
    private Label lblTentangJudul;

    @FXML
    private Label lblDeskripsiKamar;

    @FXML
    private FlowPane flowFasilitas;

    @FXML
    private Label lblSubKetersediaan;

    @FXML
    private FlowPane flowNomorKamar;

    @FXML
    private Label lblHargaPerMalam;

    @FXML
    private HBox boxCheckIn;

    @FXML
    private HBox boxCheckOut;

    @FXML
    private DatePicker dpCheckIn;

    @FXML
    private DatePicker dpCheckOut;

    @FXML
    private ComboBox<Integer> cbJumlahTamu;

    @FXML
    private Label lblKamarTerpilihPill;

    @FXML
    private Label lblRincianMalam;

    @FXML
    private Label lblSubtotalMalam;

    @FXML
    private Label lblTotalHarga;

    @FXML
    private Label lblPesanBooking;

    @FXML
    private Button btnPesanSekarang;

    @FXML
    private HBox boxProfilUser;

    private TipeKamar tipeKamarAktif;
    private List<Kamar> daftarSemuaKamarTipe = new ArrayList<>();
    private List<Kamar> daftarKamarTersedia = new ArrayList<>();
    private Kamar kamarDipilihManual = null;
    private boolean tersimpan = false;

    @FXML
    public void initialize() {
        aktifkanMenuSidebar("cari-kamar");
        muatProfilTopBar();
        pasangHoverTombolUtama(btnPesanSekarang);

        if (searchField != null) {
            searchField.setOnAction(e -> handleKembaliCariKamar());
        }

        muatTipeKamarTerpilih();
        aturFilterTanggal();
        aturComboJumlahTamu();
        muatKetersediaanDanHarga();

        if (boxProfilUser != null) {
            boxProfilUser.setOnMouseEntered(e -> boxProfilUser.setOpacity(0.8));
            boxProfilUser.setOnMouseExited(e -> boxProfilUser.setOpacity(1.0));
        }
    }

    private void aktifkanMenuSidebar(String targetKey) {
        if (sidebarTamu == null) {
            return;
        }
        for (Node node : sidebarTamu.getChildren()) {
            if (node instanceof Button btn && btn.getStyleClass().contains("sidebar-item")) {
                Object data = btn.getUserData();
                if (targetKey.equals(data)) {
                    if (!btn.getStyleClass().contains("active")) {
                        btn.getStyleClass().add("active");
                    }
                } else {
                    btn.getStyleClass().remove("active");
                }
            }
        }
    }

    private void muatProfilTopBar() {
        Pengguna user = Session.getUser();
        String nama = (user != null && user.getNamaLengkap() != null && !user.getNamaLengkap().isBlank())
                ? user.getNamaLengkap()
                : "Tamu Umah Hewika";
        namaUserLabel.setText(nama);
        String labelMember = "Tamu Reguler";
        if (user != null) {
            try {
                Tamu tamu = (user instanceof Tamu t) ? t : tamuDao.findByIdUser(user.getIdUser());
                if (tamu != null) {
                    KartuMember kartu = kartuMemberDao.findByIdTamu(tamu.getIdTamu());
                    JenisMember jenis = jenisMemberDao.findById(kartu.getIdJenisMember());
                    if (jenis != null && jenis.getNamaJenis() != null) {
                        labelMember = "Member " + jenis.getNamaJenis();
                    }
                }
            } catch (Exception ignored) {
            }
        }
        statusMemberLabel.setText(labelMember);

        if (avatarInitialLabel != null) {
            String[] bagian = nama.trim().split("\\s+");
            String inisial = bagian.length >= 2
                    ? ("" + bagian[0].charAt(0) + bagian[1].charAt(0)).toUpperCase()
                    : nama.substring(0, Math.min(2, nama.length())).toUpperCase();
            avatarInitialLabel.setText(inisial);
        }

        if (avatarImageView != null) {
            Circle clip = new Circle(19, 19, 19);
            avatarImageView.setClip(clip);
            URL avatarUrl = getClass().getResource("/com/umahhewika/images/foto_profil/man.png");
            if (avatarUrl != null) {
                avatarImageView.setImage(new Image(avatarUrl.toExternalForm()));
                if (avatarInitialLabel != null) {
                    avatarInitialLabel.setVisible(false);
                }
            }
        }
    }

    private void muatTipeKamarTerpilih() {
        long targetId = TamuDashboardController.getSelectedTipeKamarId();
        try {
            List<TipeKamar> semuaTipe = tipeKamarDao.findActive();
            if (!semuaTipe.isEmpty()) {
                this.tipeKamarAktif = semuaTipe.stream()
                        .filter(t -> t.getIdTipeKamar() == targetId)
                        .findFirst()
                        .orElse(semuaTipe.get(0));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            tampilkanPesanBooking("Gagal memuat detail tipe kamar dari database.");
        }

        if (tipeKamarAktif == null) {
            return;
        }

        String namaRaw = tipeKamarAktif.getNamaTipe() != null ? tipeKamarAktif.getNamaTipe().trim() : "Kamar";
        String namaPendek = namaRaw.toLowerCase().startsWith("kamar ")
                ? namaRaw.substring(6).trim()
                : namaRaw;
        String judulLengkap = namaRaw.toLowerCase().startsWith("kamar") ? namaRaw : "Kamar " + namaRaw;

        lblJudulKamar.setText(judulLengkap);
        lblBreadcrumbTipe.setText(namaPendek);
        lblTentangJudul.setText("Tentang " + judulLengkap);
        lblRatingUlasan.setText(resolveRatingText(namaPendek));

        String deskripsi = (tipeKamarAktif.getDeskripsi() != null && !tipeKamarAktif.getDeskripsi().isBlank())
                ? tipeKamarAktif.getDeskripsi()
                : "Kamar nyaman bernuansa tradisional Bali di jantung Ubud dengan pencahayaan alami dan sentuhan kayu jati.";
        lblDeskripsiKamar.setText(deskripsi);

        BigDecimal harga = tipeKamarAktif.getHargaDasar() != null ? tipeKamarAktif.getHargaDasar() : BigDecimal.ZERO;
        lblHargaPerMalam.setText("Rp " + formatRupiah.format(harga));

        renderGaleriFoto(tipeKamarAktif);
        renderChipsFasilitas(tipeKamarAktif);
    }

    private void renderGaleriFoto(TipeKamar tipe) {
        URL utamaUrl = resolveGambarUrl(tipe);
        URL kananAtasUrl = resolveGambarTambahanUrl(tipe, "bathroom", "bath", "mandi", "detail1");
        URL kananBawahUrl = resolveGambarTambahanUrl(tipe, "outdoor", "garden", "pool", "detail2");

        if (kananAtasUrl == null) {
            kananAtasUrl = utamaUrl;
        }
        if (kananBawahUrl == null) {
            kananBawahUrl = utamaUrl;
        }

        terapkanBackgroundFoto(paneFotoUtama, utamaUrl, "center 72%");
        terapkanBackgroundFoto(paneFotoKananAtas, kananAtasUrl, "center center");
        terapkanBackgroundFoto(paneFotoKananBawah, kananBawahUrl, "center center");
    }

    private void terapkanBackgroundFoto(StackPane pane, URL imgUrl, String position) {
        Rectangle clip = new Rectangle();
        clip.setArcWidth(24);
        clip.setArcHeight(24);
        clip.widthProperty().bind(pane.widthProperty());
        clip.heightProperty().bind(pane.heightProperty());
        pane.setClip(clip);

        if (imgUrl != null) {
            pane.setStyle(
                    "-fx-background-image: url('" + imgUrl.toExternalForm() + "');"
                            + " -fx-background-size: cover;"
                            + " -fx-background-position: " + position + ";"
                            + " -fx-background-radius: 12;");
        } else {
            pane.setStyle("-fx-background-color: #E6D7C3; -fx-background-radius: 12;");
        }
    }

    private void renderChipsFasilitas(TipeKamar tipe) {
        flowFasilitas.getChildren().clear();

        List<FasilitasItem> daftar = new ArrayList<>();
        Map<String, Fasilitas> fasilitasUnik = new LinkedHashMap<>();
        try {
            List<Kamar> kamarTipe = kamarDao.findByIdTipeKamar(tipe.getIdTipeKamar());
            this.daftarSemuaKamarTipe = kamarTipe;
            for (Kamar k : kamarTipe) {
                for (Fasilitas f : kamarDao.findFasilitasByIdKamar(k.getIdKamar())) {
                    if (f.getNamaFasilitas() != null && !f.getNamaFasilitas().isBlank()) {
                        fasilitasUnik.putIfAbsent(f.getNamaFasilitas().trim().toLowerCase(), f);
                    }
                }
            }
        } catch (Exception ignored) {
        }

        for (Fasilitas f : fasilitasUnik.values()) {
            daftar.add(buatFasilitasItemDariNama(f.getNamaFasilitas()));
        }

        // Fallback aman jika kamar tipe baru belum dipasangkan di tabel kamar_fasilitas
        if (daftar.isEmpty()) {
            daftar.add(buatFasilitasItemDariNama("AC"));
            daftar.add(buatFasilitasItemDariNama("Wi-Fi Cepat"));
            daftar.add(buatFasilitasItemDariNama(resolveInfoKasur(tipe)));
        } else {
            daftar.add(buatFasilitasItemDariNama(resolveInfoKasur(tipe)));
        }

        // Chip kapasitas tipe kamar
        daftar.add(new FasilitasItem("Maks. " + tipe.getKapasitas() + " Tamu", 16, 16, List.of(
                new PathSpec(
                        "M8.8125 3.5625C8.8125 5.21935 7.46935 6.5625 5.8125 6.5625C4.15565 6.5625 2.8125 5.21935 2.8125 3.5625C2.8125 1.90565 4.15565 0.5625 5.8125 0.5625C7.46935 0.5625 8.8125 1.90565 8.8125 3.5625Z",
                        1.0),
                new PathSpec(
                        "M8.50049 2.22858C8.91021 1.67294 9.56931 1.3125 10.3126 1.3125C11.5553 1.3125 12.5626 2.31986 12.5626 3.5625C12.5626 4.80514 11.5553 5.8125 10.3126 5.8125C9.56931 5.8125 8.91021 5.45206 8.50049 4.89642",
                        1.0),
                new PathSpec(
                        "M11.0625 11.8125C11.0625 13.4694 8.71199 14.8125 5.8125 14.8125C2.91301 14.8125 0.5625 13.4694 0.5625 11.8125C0.5625 10.1556 2.91301 8.8125 5.8125 8.8125C8.71199 8.8125 11.0625 10.1556 11.0625 11.8125Z",
                        1.0),
                new PathSpec(
                        "M12.5625 9.5625C13.8781 9.85103 14.8125 10.5817 14.8125 11.4375C14.8125 12.2095 14.0522 12.8797 12.9375 13.2153",
                        1.0))));

        for (FasilitasItem item : daftar) {
            HBox box = new HBox(8.0);
            box.setAlignment(Pos.CENTER_LEFT);
            box.setStyle(
                    "-fx-background-color: #F7F3E9; -fx-border-color: #E6D7C3; -fx-border-radius: 8;"
                            + " -fx-background-radius: 8; -fx-padding: 8 14 8 12;");

            Pane iconPane = new Pane();
            iconPane.setMinSize(item.width, item.height);
            iconPane.setPrefSize(item.width, item.height);
            iconPane.setMaxSize(item.width, item.height);

            for (PathSpec ps : item.paths) {
                SVGPath svg = new SVGPath();
                svg.setContent(ps.d);
                svg.setFill(Color.TRANSPARENT);
                svg.setStroke(Color.web("#5B3A28"));
                svg.setStrokeLineCap(StrokeLineCap.ROUND);
                svg.setStrokeWidth(1.125);
                svg.setOpacity(ps.opacity);
                iconPane.getChildren().add(svg);
            }

            Label lbl = new Label(item.label);
            lbl.setStyle(
                    "-fx-font-family: 'Montserrat'; -fx-font-size: 12.5px; -fx-font-weight: 500; -fx-text-fill: #3D332B;");

            box.getChildren().addAll(iconPane, lbl);
            flowFasilitas.getChildren().add(box);
        }
    }

    private FasilitasItem buatFasilitasItemDariNama(String namaFasilitas) {
        String lower = namaFasilitas != null ? namaFasilitas.toLowerCase() : "";
        if (lower.contains("ac") || lower.contains("pendingin")) {
            return new FasilitasItem(namaFasilitas, 16, 17, List.of(
                    new PathSpec("M7.5332 0.5625V3.5625M7.5332 3.5625V12.5625M7.5332 3.5625L9.7832 1.3125M7.5332 3.5625L5.2832 1.3125M7.5332 12.5625V15.5625M7.5332 12.5625L9.7832 14.8125M7.5332 12.5625L5.2832 14.8125", 1.0),
                    new PathSpec("M1.03813 4.31282L3.6362 5.81282M3.6362 5.81282L7.53325 8.0628M3.6362 5.81282L2.81264 2.73926M3.6362 5.81282L0.562643 6.63638M7.53325 8.0628L11.4304 10.3128M7.53325 8.0628L11.4302 5.81282M7.53325 8.0628L3.63605 10.3128M11.4304 10.3128L14.0285 11.8128M11.4304 10.3128L14.504 9.48923M11.4304 10.3128L12.254 13.3864M11.4302 5.81282L14.0283 4.31282M11.4302 5.81282L12.2538 2.73926M11.4302 5.81282L14.5038 6.63638M3.63605 10.3128L1.03798 11.8128M3.63605 10.3128L0.5625 9.48923M3.63605 10.3128L2.8125 13.3864", 1.0)));
        }
        if (lower.contains("wifi") || lower.contains("wi-fi") || lower.contains("internet")) {
            return new FasilitasItem(namaFasilitas, 17, 14, List.of(
                    new PathSpec("M0.5625 10.3125C0.5625 8.8983 0.5625 8.1912 1.00184 7.75185C1.44118 7.3125 2.14829 7.3125 3.5625 7.3125H12.5625C13.9767 7.3125 14.6838 7.3125 15.1231 7.75185C15.5625 8.1912 15.5625 8.8983 15.5625 10.3125C15.5625 11.7267 15.5625 12.4338 15.1231 12.8731C14.6838 13.3125 13.9767 13.3125 12.5625 13.3125H3.5625C2.14829 13.3125 1.44118 13.3125 1.00184 12.8731C0.5625 12.4338 0.5625 11.7267 0.5625 10.3125Z", 1.0),
                    new PathSpec("M4.3125 7.3125L1.3125 2.0625", 1.0),
                    new PathSpec("M11.8125 7.3125L14.8125 2.0625", 1.0),
                    new PathSpec("M9.5625 10.3125H12.5625", 1.0),
                    new PathSpec("M11.938 3.11026C11.3185 1.61464 9.84473 0.5625 8.1252 0.5625C6.40569 0.5625 4.9319 1.61464 4.3125 3.11026", 1.0),
                    new PathSpec("M10.2857 4.05608C10.0128 3.1208 9.14893 2.4375 8.12556 2.4375C7.10211 2.4375 6.23826 3.1208 5.96533 4.05608", 1.0)));
        }
        if (lower.contains("sarapan") || lower.contains("kopi") || lower.contains("kettle") || lower.contains("mini bar")) {
            return new FasilitasItem(namaFasilitas, 16, 17, List.of(
                    new PathSpec("M0.630424 7.55901C0.530464 6.05959 0.480484 5.30988 0.925084 4.83466C1.36968 4.35944 2.12105 4.35944 3.62378 4.35944H7.71049C9.21319 4.35944 9.96454 4.35944 10.4091 4.83466C10.8537 5.30988 10.8038 6.05959 10.7038 7.55901L10.4472 11.4088C10.3144 13.3999 10.248 14.3956 9.59929 15.0025C8.95054 15.6094 7.95274 15.6094 5.95714 15.6094H5.37711C3.38151 15.6094 2.38371 15.6094 1.73496 15.0025C1.0862 14.3956 1.01982 13.3999 0.887082 11.4088L0.630424 7.55901Z", 1.0),
                    new PathSpec("M10.3603 12.6094H0.974121", 1.0),
                    new PathSpec("M10.417 11.8594H11.6672C13.3241 11.8594 14.6672 10.5163 14.6672 8.85944C14.6672 7.20261 13.3241 5.85944 11.6672 5.85944H10.7639", 1.0)));
        }
        if (lower.contains("tv")) {
            return new FasilitasItem(namaFasilitas, 17, 17, List.of(
                    new PathSpec("M15.5625 11.0625C15.5625 13.1838 15.5625 14.2444 14.9035 14.9035C14.2444 15.5625 13.1838 15.5625 11.0625 15.5625H5.0625C2.94118 15.5625 1.88052 15.5625 1.22151 14.9035C0.5625 14.2444 0.5625 13.1838 0.5625 11.0625V8.0625C0.5625 5.94118 0.5625 4.88052 1.22151 4.22151C1.88052 3.5625 2.94118 3.5625 5.0625 3.5625H11.0625C13.1838 3.5625 14.2444 3.5625 14.9035 4.22151C15.5625 4.88052 15.5625 5.94118 15.5625 8.0625V11.0625Z", 1.0),
                    new PathSpec("M5.8125 0.5625L8.0625 3.1875L10.3125 0.5625", 1.0),
                    new PathSpec("M11.0625 3.5625V15.5625", 1.0)));
        }
        if (lower.contains("bed") || lower.contains("kasur")) {
            return new FasilitasItem(namaFasilitas, 17, 14, List.of(
                    new PathSpec("M13.3125 12.5625V11.4375M2.8125 12.5625V11.4375", 1.0),
                    new PathSpec("M0.5625 8.8125C0.5625 8.11357 0.5625 7.76415 0.67668 7.48845C0.828923 7.12095 1.12094 6.8289 1.48847 6.67665C1.76414 6.5625 2.11359 6.5625 2.8125 6.5625H13.3125C14.0114 6.5625 14.3608 6.5625 14.6365 6.67665C15.004 6.8289 15.2961 7.12095 15.4483 7.48845C15.5625 7.76415 15.5625 8.11357 15.5625 8.8125C15.5625 9.51143 15.5625 9.86085 15.4483 10.1365C15.2961 10.504 15.004 10.7961 14.6365 10.9483C14.3608 11.0625 14.0114 11.0625 13.3125 11.0625H2.8125C2.11359 11.0625 1.76414 11.0625 1.48847 10.9483C1.12094 10.7961 0.828923 10.504 0.67668 10.1365C0.5625 9.86085 0.5625 9.51143 0.5625 8.8125Z", 1.0),
                    new PathSpec("M14.8125 6.5625C14.8125 3.73407 14.8125 2.31986 13.9338 1.44118C13.0552 0.5625 11.6409 0.5625 8.8125 0.5625H7.3125C4.48407 0.5625 3.06986 0.5625 2.19118 1.44118C1.3125 2.31986 1.3125 3.73407 1.3125 6.5625", 1.0)));
        }
        return new FasilitasItem(namaFasilitas, 14, 17, List.of(
                new PathSpec("M6.5625 5.81258L9.88627 2.48883M6.5625 9.93759L11.5232 4.97688M6.5625 13.6876L12.4208 7.82934", 0.5),
                new PathSpec("M6.5625 15.5625C9.87623 15.5625 12.5625 12.8281 12.5625 9.45502C12.5625 6.1084 10.6475 2.20319 7.65968 0.806663C7.31145 0.64389 6.93698 0.5625 6.5625 0.5625M6.5625 15.5625C3.24879 15.5625 0.5625 12.8281 0.5625 9.45502C0.5625 6.1084 2.47749 2.20319 5.46532 0.806663C5.81355 0.64389 6.18802 0.5625 6.5625 0.5625M6.5625 15.5625V0.5625", 1.0)));
    }

    private void aturFilterTanggal() {
        StringConverter<LocalDate> dateConverter = new StringConverter<>() {
            @Override
            public String toString(LocalDate date) {
                return date != null ? formatTanggalTampil.format(date) : "";
            }

            @Override
            public LocalDate fromString(String string) {
                if (string == null || string.isBlank()) {
                    return null;
                }
                return LocalDate.parse(string, formatTanggalTampil);
            }
        };

        dpCheckIn.setConverter(dateConverter);
        dpCheckOut.setConverter(dateConverter);

        LocalDate initCheckIn = TamuDashboardController.getSelectedCheckIn() != null
                ? TamuDashboardController.getSelectedCheckIn()
                : LocalDate.now().plusDays(1);
        LocalDate initCheckOut = (TamuDashboardController.getSelectedCheckOut() != null
                && TamuDashboardController.getSelectedCheckOut().isAfter(initCheckIn))
                        ? TamuDashboardController.getSelectedCheckOut()
                        : initCheckIn.plusDays(1);

        dpCheckIn.setValue(initCheckIn);
        dpCheckOut.setValue(initCheckOut);

        if (boxCheckIn != null) {
            boxCheckIn.setOnMouseClicked(e -> dpCheckIn.show());
        }
        if (boxCheckOut != null) {
            boxCheckOut.setOnMouseClicked(e -> dpCheckOut.show());
        }

        Platform.runLater(() -> {
            rapikanDatePicker(dpCheckIn);
            rapikanDatePicker(dpCheckOut);
        });

        dpCheckIn.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item.isBefore(LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #EFECE6; -fx-text-fill: #A89F96;");
                }
            }
        });

        dpCheckOut.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                LocalDate minCheckOut = dpCheckIn.getValue() != null
                        ? dpCheckIn.getValue().plusDays(1)
                        : LocalDate.now().plusDays(1);
                if (empty || item.isBefore(minCheckOut)) {
                    setDisable(true);
                    setStyle("-fx-background-color: #EFECE6; -fx-text-fill: #A89F96;");
                }
            }
        });

        dpCheckIn.valueProperty().addListener((obs, lama, baru) -> {
            if (baru != null) {
                if (dpCheckOut.getValue() == null || !dpCheckOut.getValue().isAfter(baru)) {
                    dpCheckOut.setValue(baru.plusDays(1));
                }
                kamarDipilihManual = null;
                muatKetersediaanDanHarga();
            }
        });

        dpCheckOut.valueProperty().addListener((obs, lama, baru) -> {
            if (baru != null && dpCheckIn.getValue() != null && baru.isAfter(dpCheckIn.getValue())) {
                kamarDipilihManual = null;
                muatKetersediaanDanHarga();
            }
        });
    }

    private void rapikanDatePicker(DatePicker picker) {
        if (picker.getEditor() != null) {
            picker.getEditor().setStyle(
                    "-fx-background-color: transparent; -fx-border-color: transparent; -fx-padding: 0;"
                            + " -fx-min-height: 36px; -fx-pref-height: 36px; -fx-font-family: 'Montserrat';"
                            + " -fx-font-size: 13px; -fx-text-fill: #3D332B; -fx-cursor: hand;");
            picker.getEditor().setOnMouseClicked(e -> picker.show());
        }
        Node arrowBtn = picker.lookup(".arrow-button");
        if (arrowBtn != null) {
            arrowBtn.setStyle("-fx-background-color: transparent; -fx-padding: 0 2 0 4; -fx-cursor: hand;");
        }
    }

    private void aturComboJumlahTamu() {
        int maksKapasitas = (tipeKamarAktif != null && tipeKamarAktif.getKapasitas() > 0)
                ? tipeKamarAktif.getKapasitas()
                : 6;

        List<Integer> opsi = new ArrayList<>();
        for (int i = 1; i <= maksKapasitas; i++) {
            opsi.add(i);
        }
        cbJumlahTamu.getItems().setAll(opsi);

        cbJumlahTamu.setConverter(new StringConverter<>() {
            @Override
            public String toString(Integer jumlah) {
                return jumlah == null ? "2 Dewasa" : jumlah + " Dewasa";
            }

            @Override
            public Integer fromString(String string) {
                if (string == null || string.isBlank()) {
                    return 2;
                }
                return Integer.parseInt(string.replaceAll("\\D+", ""));
            }
        });

        int initTamu = Math.min(TamuDashboardController.getSelectedJumlahTamu(), maksKapasitas);
        cbJumlahTamu.setValue(Math.max(1, initTamu));
    }

    private void muatKetersediaanDanHarga() {
        if (tipeKamarAktif == null) {
            return;
        }

        LocalDate checkIn = dpCheckIn.getValue();
        LocalDate checkOut = dpCheckOut.getValue();
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
            return;
        }

        try {
            this.daftarSemuaKamarTipe = kamarDao.findByIdTipeKamar(tipeKamarAktif.getIdTipeKamar());
            this.daftarKamarTersedia = kamarDao.findTersediaByTipe(
                    tipeKamarAktif.getIdTipeKamar(),
                    checkIn,
                    checkOut);
        } catch (SQLException e) {
            e.printStackTrace();
            this.daftarSemuaKamarTipe = new ArrayList<>();
            this.daftarKamarTersedia = new ArrayList<>();
            tampilkanPesanBooking("Gagal memeriksa ketersediaan kamar.");
        }

        int jumlahTersedia = daftarKamarTersedia.size();
        int totalKamarTipe = Math.max(jumlahTersedia, daftarSemuaKamarTipe.size());
        boolean adaKamar = jumlahTersedia > 0;

        if (adaKamar) {
            badgeStatusHeader
                    .setStyle("-fx-background-color: #EBF5EC; -fx-background-radius: 999; -fx-padding: 0 14 0 11;");
            dotStatusHeader.setFill(Color.web("#2E7D32"));
            lblStatusHeader.setStyle(
                    "-fx-font-family: 'Montserrat'; -fx-font-size: 12px; -fx-font-weight: 600; -fx-text-fill: #2E7D32;");
            lblStatusHeader.setText("Tersedia");
        } else {
            badgeStatusHeader
                    .setStyle("-fx-background-color: #FCE8E6; -fx-background-radius: 999; -fx-padding: 0 14 0 11;");
            dotStatusHeader.setFill(Color.web("#C5221F"));
            lblStatusHeader.setStyle(
                    "-fx-font-family: 'Montserrat'; -fx-font-size: 12px; -fx-font-weight: 600; -fx-text-fill: #C5221F;");
            lblStatusHeader.setText("Penuh");
        }
        lblJumlahKamarHeader.setText(jumlahTersedia + " kamar");

        String namaPendek = getNamaTipePendek();
        String rentang = formatRentangPendek.format(checkIn) + " – " + formatRentangPendek.format(checkOut);
        lblSubKetersediaan.setText(namaPendek + " · " + rentang + " · " + jumlahTersedia + " dari " + totalKamarTipe + " kamar tersedia");

        if (kamarDipilihManual != null) {
            long idManual = kamarDipilihManual.getIdKamar();
            boolean masihAda = daftarKamarTersedia.stream().anyMatch(k -> k.getIdKamar() == idManual);
            if (!masihAda) {
                kamarDipilihManual = null;
            }
        }

        renderKartuNomorKamar();
        perbaruiRingkasanBooking();
    }

    private void renderKartuNomorKamar() {
        flowNomorKamar.getChildren().clear();

        List<Kamar> sumberGrid = !daftarSemuaKamarTipe.isEmpty() ? daftarSemuaKamarTipe : daftarKamarTersedia;
        if (sumberGrid.isEmpty()) {
            Label kosong = new Label("Belum ada nomor kamar yang terdaftar untuk tipe ini.");
            kosong.setStyle(
                    "-fx-font-family: 'Montserrat'; -fx-font-size: 13px; -fx-text-fill: #6E6259; -fx-padding: 8 0 8 0;");
            flowNomorKamar.getChildren().add(kosong);
            return;
        }

        Set<Long> idKamarTersediaSet = new HashSet<>();
        for (Kamar kt : daftarKamarTersedia) {
            idKamarTersediaSet.add(kt.getIdKamar());
        }

        for (Kamar kamar : sumberGrid) {
            boolean tersedia = idKamarTersediaSet.contains(kamar.getIdKamar());
            boolean terpilih = tersedia && kamarDipilihManual != null
                    && kamarDipilihManual.getIdKamar() == kamar.getIdKamar();

            VBox card = new VBox(12.0);
            card.setMinWidth(134.0);
            card.setPrefWidth(138.0);
            card.setPadding(new Insets(14, 16, 16, 16));

            if (!tersedia) {
                card.setOpacity(0.6);
                card.setStyle(
                        "-fx-background-color: #DFD5C5, #F7F3E9;"
                                + " -fx-background-insets: 0, 1 1 1 5;"
                                + " -fx-background-radius: 12, 11 11 11 8;");

                Label lblNomor = new Label(kamar.getNomorKamar());
                lblNomor.setStyle(
                        "-fx-font-family: 'Playfair Display', 'Georgia', serif; -fx-font-size: 18px;"
                                + " -fx-font-weight: 700; -fx-text-fill: #2C221E;");

                Label lblTidakTersedia = new Label("Tidak tersedia");
                lblTidakTersedia.setStyle(
                        "-fx-font-family: 'Montserrat'; -fx-font-size: 11px; -fx-font-weight: 500; -fx-text-fill: #8A7E74;");

                card.getChildren().addAll(lblNomor, lblTidakTersedia);
                flowNomorKamar.getChildren().add(card);
                continue;
            }

            // Gunakan layered -fx-background-color & -fx-background-insets agar garis kiri
            // menyatu mulus tanpa celah sudut
            if (terpilih) {
                card.setStyle(
                        "-fx-background-color: #5B3A28, #FAF6F0;"
                                + " -fx-background-insets: 0, 1.5 1.5 1.5 5;"
                                + " -fx-background-radius: 12, 10.5 10.5 10.5 8;"
                                + " -fx-cursor: hand;");
            } else {
                card.setStyle(
                        "-fx-background-color: #DFD5C5, #FFFFFF;"
                                + " -fx-background-insets: 0, 1 1 1 5;"
                                + " -fx-background-radius: 12, 11 11 11 8;"
                                + " -fx-cursor: hand;");
            }

            HBox topRow = new HBox(6.0);
            topRow.setAlignment(Pos.CENTER_LEFT);

            Label lblNomor = new Label(kamar.getNomorKamar());
            lblNomor.setStyle(
                    "-fx-font-family: 'Playfair Display', 'Georgia', serif; -fx-font-size: 18px;"
                            + " -fx-font-weight: 700; -fx-text-fill: #2C221E;");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            topRow.getChildren().addAll(lblNomor, spacer);

            if (terpilih) {
                StackPane checkCircle = new StackPane();
                checkCircle.setMinSize(18, 18);
                checkCircle.setPrefSize(18, 18);
                checkCircle.setMaxSize(18, 18);
                checkCircle.setStyle("-fx-background-color: #5B3A28; -fx-background-radius: 999;");

                SVGPath checkMark = new SVGPath();
                checkMark.setContent("M3.5 9.2L7 12.5L14 5.5");
                checkMark.setFill(Color.TRANSPARENT);
                checkMark.setStroke(Color.WHITE);
                checkMark.setStrokeLineCap(StrokeLineCap.ROUND);
                checkMark.setStrokeWidth(1.8);
                checkMark.setScaleX(0.65);
                checkMark.setScaleY(0.65);

                checkCircle.getChildren().add(checkMark);
                topRow.getChildren().add(checkCircle);
            }

            HBox statusPill = new HBox(6.0);
            statusPill.setAlignment(Pos.CENTER_LEFT);
            statusPill.setMaxSize(Region.USE_PREF_SIZE, 24.0);
            statusPill.setMinHeight(24.0);
            statusPill.setPrefHeight(24.0);

            Circle dot = new Circle(3.2);
            Label lblPill = new Label(terpilih ? "Dipilih" : "Tersedia");

            if (terpilih) {
                statusPill
                        .setStyle("-fx-background-color: #5B3A28; -fx-background-radius: 999; -fx-padding: 0 11 0 9;");
                dot.setFill(Color.WHITE);
                lblPill.setStyle(
                        "-fx-font-family: 'Montserrat'; -fx-font-size: 11px; -fx-font-weight: 600; -fx-text-fill: #FFFFFF;");
            } else {
                statusPill
                        .setStyle("-fx-background-color: #E7F0E6; -fx-background-radius: 999; -fx-padding: 0 11 0 9;");
                dot.setFill(Color.web("#4E7A4A"));
                lblPill.setStyle(
                        "-fx-font-family: 'Montserrat'; -fx-font-size: 11px; -fx-font-weight: 600; -fx-text-fill: #4E7A4A;");
            }

            statusPill.getChildren().addAll(dot, lblPill);
            card.getChildren().addAll(topRow, statusPill);

            card.setOnMouseClicked(e -> {
                if (kamarDipilihManual != null && kamarDipilihManual.getIdKamar() == kamar.getIdKamar()) {
                    kamarDipilihManual = null;
                } else {
                    kamarDipilihManual = kamar;
                }
                renderKartuNomorKamar();
                perbaruiRingkasanBooking();
            });

            flowNomorKamar.getChildren().add(card);
        }
    }

    private void perbaruiRingkasanBooking() {
        if (tipeKamarAktif == null) {
            return;
        }

        LocalDate checkIn = dpCheckIn.getValue();
        LocalDate checkOut = dpCheckOut.getValue();
        long jumlahMalam = (checkIn != null && checkOut != null && checkOut.isAfter(checkIn))
                ? ChronoUnit.DAYS.between(checkIn, checkOut)
                : 1;

        BigDecimal hargaDasar = tipeKamarAktif.getHargaDasar() != null ? tipeKamarAktif.getHargaDasar()
                : BigDecimal.ZERO;
        BigDecimal total = hargaDasar.multiply(BigDecimal.valueOf(jumlahMalam));

        String hargaSatuanStr = "Rp " + formatRupiah.format(hargaDasar);
        String totalStr = "Rp " + formatRupiah.format(total);

        lblRincianMalam.setText(hargaSatuanStr + " × " + jumlahMalam + " malam");
        lblSubtotalMalam.setText(totalStr);
        lblTotalHarga.setText(totalStr);

        String namaPendek = getNamaTipePendek();
        if (kamarDipilihManual != null) {
            lblKamarTerpilihPill.setText(namaPendek + " · Kamar " + kamarDipilihManual.getNomorKamar());
        } else if (!daftarKamarTersedia.isEmpty()) {
            lblKamarTerpilihPill
                    .setText(namaPendek + " · Kamar " + daftarKamarTersedia.get(0).getNomorKamar() + " (Otomatis)");
        } else {
            lblKamarTerpilihPill.setText(namaPendek + " · Tidak ada kamar tersedia");
        }

        boolean bisaPesan = !daftarKamarTersedia.isEmpty();
        btnPesanSekarang.setDisable(!bisaPesan);
        btnPesanSekarang.setOpacity(bisaPesan ? 1.0 : 0.55);
    }

    @FXML
    private void handleKembaliCariKamar() {
        try {
            App.setRoot("tamu/dashboard");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleToggleSimpan() {
        tersimpan = !tersimpan;
        if (tersimpan) {
            btnSimpan.setText("Tersimpan");
            btnSimpan.setStyle(
                    "-fx-background-color: #FAF6F0; -fx-border-color: #5B3A28; -fx-border-radius: 8;"
                            + " -fx-background-radius: 8; -fx-padding: 0 16 0 16; -fx-font-family: 'Montserrat';"
                            + " -fx-font-size: 13px; -fx-font-weight: 600; -fx-text-fill: #5B3A28; -fx-cursor: hand;");
            iconSimpan.setFill(Color.web("#5B3A28"));
            iconSimpan.setStroke(Color.web("#5B3A28"));
        } else {
            btnSimpan.setText("Simpan");
            btnSimpan.setStyle(
                    "-fx-background-color: #FFFFFF; -fx-border-color: #E6D7C3; -fx-border-radius: 8;"
                            + " -fx-background-radius: 8; -fx-padding: 0 16 0 16; -fx-font-family: 'Montserrat';"
                            + " -fx-font-size: 13px; -fx-font-weight: 600; -fx-text-fill: #3D332B; -fx-cursor: hand;");
            iconSimpan.setFill(Color.TRANSPARENT);
            iconSimpan.setStroke(Color.web("#3D332B"));
        }
    }

    @FXML
    private void handlePesanSekarang() {
        sembunyikanPesanBooking();

        LocalDate checkIn = dpCheckIn.getValue();
        LocalDate checkOut = dpCheckOut.getValue();
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
            tampilkanPesanBooking("Tanggal check-in dan check-out tidak valid.");
            return;
        }
        if (daftarKamarTersedia.isEmpty()) {
            tampilkanPesanBooking("Maaf, tidak ada kamar tersedia pada tanggal yang dipilih.");
            return;
        }

        if (tipeKamarAktif == null) {
            tampilkanPesanBooking("Data tipe kamar belum dimuat.");
            return;
        }
        int jumlahTamu = cbJumlahTamu.getValue() != null ? cbJumlahTamu.getValue() : 2;
        Long idKamarTerpilih = (kamarDipilihManual != null) ? kamarDipilihManual.getIdKamar() : null;
        TamuBuatReservasiController.setDataReservasiAwal(
                tipeKamarAktif.getIdTipeKamar(),
                idKamarTerpilih,
                checkIn,
                checkOut,
                jumlahTamu);

        try {
            App.setRoot("tamu/buat-reservasi");
        } catch (Exception e) {
            e.printStackTrace();
            tampilkanPesanBooking("Gagal membuka halaman Buat Reservasi.");
        }
    }

    private void pasangHoverTombolUtama(Button btn) {
        if (btn == null) {
            return;
        }
        String baseStyle = "-fx-background-color: #5B3A28; -fx-text-fill: #FFFFFF;"
                + " -fx-font-family: 'Montserrat'; -fx-font-size: 14px;"
                + " -fx-font-weight: 600; -fx-background-radius: 8; -fx-cursor: hand;";
        String hoverStyle = "-fx-background-color: #472B1D; -fx-text-fill: #FFFFFF;"
                + " -fx-font-family: 'Montserrat'; -fx-font-size: 14px;"
                + " -fx-font-weight: 600; -fx-background-radius: 8; -fx-cursor: hand;";
        btn.setStyle(baseStyle);
        btn.setOnMouseEntered(e -> btn.setStyle(hoverStyle));
        btn.setOnMouseExited(e -> btn.setStyle(baseStyle));
    }

    private String getNamaTipePendek() {
        if (tipeKamarAktif == null || tipeKamarAktif.getNamaTipe() == null) {
            return "Kamar";
        }
        String nama = tipeKamarAktif.getNamaTipe().trim();
        return nama.toLowerCase().startsWith("kamar ") ? nama.substring(6).trim() : nama;
    }

    private String resolveRatingText(String namaPendek) {
        String lower = namaPendek.toLowerCase();
        if (lower.contains("vvip")) {
            return "5.0 (94 ulasan)";
        }
        if (lower.contains("vip")) {
            return "4.9 (142 ulasan)";
        }
        if (lower.contains("deluxe")) {
            return "4.9 (218 ulasan)";
        }
        return "4.8 (312 ulasan)";
    }

    private String resolveInfoKasur(TipeKamar tipe) {
        String nama = tipe.getNamaTipe() != null ? tipe.getNamaTipe().toLowerCase() : "";
        if (nama.contains("vvip")) {
            return "1 King + Sofa Bed";
        }
        if (nama.contains("vip")) {
            return "1 King Bed";
        }
        if (nama.contains("deluxe")) {
            return "1 Queen Bed";
        }
        return "2 Single Bed";
    }

    private URL resolveGambarUrl(TipeKamar tipe) {
        List<String> kandidat = new ArrayList<>();
        if (tipe.getFoto() != null && !tipe.getFoto().isBlank()) {
            String foto = tipe.getFoto().trim();
            if (foto.startsWith("/")) {
                kandidat.add(foto);
            }
            kandidat.add("/com/umahhewika/images/" + foto);
            kandidat.add("/com/umahhewika/images/kamar/" + foto);
            kandidat.add("/com/umahhewika/images/rooms/" + foto);
        }

        String nama = tipe.getNamaTipe() != null ? tipe.getNamaTipe().toLowerCase() : "";
        String kunci = "standard";
        if (nama.contains("vvip")) {
            kunci = "vvip";
        } else if (nama.contains("vip")) {
            kunci = "vip";
        } else if (nama.contains("deluxe")) {
            kunci = "deluxe";
        }

        String[] folder = { "/com/umahhewika/images/kamar/img/", "/com/umahhewika/images/kamar/",
                "/com/umahhewika/images/rooms/", "/com/umahhewika/images/" };
        String[] pola = { kunci, "kamar_" + kunci, "kamar-" + kunci };
        String[] ekstensi = { ".png", ".jpg", ".jpeg" };

        for (String f : folder) {
            for (String p : pola) {
                for (String ext : ekstensi) {
                    kandidat.add(f + p + ext);
                }
            }
        }

        for (String path : kandidat) {
            URL url = getClass().getResource(path);
            if (url != null) {
                return url;
            }
        }
        return null;
    }

    private URL resolveGambarTambahanUrl(TipeKamar tipe, String... suffixes) {
        String nama = tipe.getNamaTipe() != null ? tipe.getNamaTipe().toLowerCase() : "";
        String kunci = "standard";
        if (nama.contains("vvip")) {
            kunci = "vvip";
        } else if (nama.contains("vip")) {
            kunci = "vip";
        } else if (nama.contains("deluxe")) {
            kunci = "deluxe";
        }

        String[] folder = { "/com/umahhewika/images/kamar/img/", "/com/umahhewika/images/kamar/",
                "/com/umahhewika/images/rooms/", "/com/umahhewika/images/" };
        String[] ekstensi = { ".png", ".jpg", ".jpeg" };

        for (String f : folder) {
            for (String suf : suffixes) {
                for (String ext : ekstensi) {
                    URL url = getClass().getResource(f + kunci + "_" + suf + ext);
                    if (url != null) {
                        return url;
                    }
                    URL urlGeneric = getClass().getResource(f + suf + ext);
                    if (urlGeneric != null) {
                        return urlGeneric;
                    }
                }
            }
        }
        return null;
    }

    private void tampilkanPesanBooking(String pesan) {
        lblPesanBooking.setText(pesan);
        lblPesanBooking.setVisible(true);
        lblPesanBooking.setManaged(true);
    }

    private void sembunyikanPesanBooking() {
        lblPesanBooking.setVisible(false);
        lblPesanBooking.setManaged(false);
        lblPesanBooking.setText("");
    }

    private static class PathSpec {
        final String d;
        final double opacity;

        PathSpec(String d, double opacity) {
            this.d = d;
            this.opacity = opacity;
        }
    }

    private static class FasilitasItem {
        final String label;
        final double width;
        final double height;
        final List<PathSpec> paths;

        FasilitasItem(String label, double width, double height, List<PathSpec> paths) {
            this.label = label;
            this.width = width;
            this.height = height;
            this.paths = paths;
        }
    }

    @FXML
    private void handleBukaProfil() {
        try {
            App.setRoot("tamu/profil");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}