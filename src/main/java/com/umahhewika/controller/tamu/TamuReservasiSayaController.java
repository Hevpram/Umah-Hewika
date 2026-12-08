package com.umahhewika.controller.tamu;

import com.umahhewika.App;
import com.umahhewika.dao.member.JenisMemberDao;
import com.umahhewika.dao.pengguna.TamuDao;
import com.umahhewika.model.kamar.Kamar;
import com.umahhewika.model.kamar.TipeKamar;
import com.umahhewika.model.member.JenisMember;
import com.umahhewika.model.member.KartuMember;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.model.pengguna.Tamu;
import com.umahhewika.model.reservasi.DetailReservasi;
import com.umahhewika.model.reservasi.Reservasi;
import com.umahhewika.model.reservasi.enums.StatusReservasi;
import com.umahhewika.service.KamarService;
import com.umahhewika.service.MemberService;
import com.umahhewika.service.ReservasiService;
import com.umahhewika.util.Session;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Font;

import java.io.InputStream;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class TamuReservasiSayaController {

    @FXML private VBox sidebar;
    @FXML private SidebarTamuController sidebarController;
    @FXML private Button btnToggleSidebar;
    @FXML private Button btnNotifikasi;
    @FXML private ImageView imgAvatarTopbar;
    @FXML private Label lblNamaTopbar;
    @FXML private Label lblMemberTopbar;

    @FXML private ToggleGroup groupFilterStatus;
    @FXML private ToggleButton btnFilterSemua;
    @FXML private ToggleButton btnFilterMenunggu;
    @FXML private ToggleButton btnFilterDikonfirmasi;
    @FXML private ToggleButton btnFilterBerlangsung;

    @FXML private VBox boxKosong;
    @FXML private VBox vboxDaftarReservasi;

    private final ReservasiService reservasiService = new ReservasiService();
    private final KamarService kamarService = new KamarService();
    private final MemberService memberService = new MemberService();
    private final TamuDao tamuDao = new TamuDao();
    private final JenisMemberDao jenisMemberDao = new JenisMemberDao();

    private Tamu tamuLogin;
    private List<Reservasi> semuaReservasiAktif = new ArrayList<>();

    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));
    private final DateTimeFormatter formatTanggalPendek = DateTimeFormatter.ofPattern("d MMM", Locale.of("id", "ID"));
    private final DateTimeFormatter formatTanggalLengkap = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.of("id", "ID"));

    @FXML
    public void initialize() {
        if (sidebarController != null) {
            sidebarController.setAktif("reservasi-saya");
        }
        rupiahFormat.setMaximumFractionDigits(0);
        muatDataPenggunaSession();
        perbaruiGayaPillFilter();
        muatDataReservasiAktif();
    }

    private void muatDataPenggunaSession() {
        Pengguna user = Session.getUser();
        if (user == null) {
            return;
        }

        lblNamaTopbar.setText(user.getNamaLengkap() != null ? user.getNamaLengkap() : user.getUsername());

        if (user instanceof Tamu t) {
            this.tamuLogin = t;
        } else {
            try {
                this.tamuLogin = tamuDao.findByIdUser(user.getIdUser());
            } catch (Exception ignored) {
            }
        }

        if (tamuLogin != null) {
            try {
                KartuMember kartu = memberService.getKartuByIdTamu(tamuLogin.getIdTamu());
                JenisMember jenis = jenisMemberDao.findById(kartu.getIdJenisMember());
                lblMemberTopbar.setText("Member " + jenis.getNamaJenis());
            } catch (Exception e) {
                lblMemberTopbar.setText("Tamu Reguler");
            }
        }
    }

    private void muatDataReservasiAktif() {
        semuaReservasiAktif.clear();
        if (tamuLogin == null) {
            tampilkanDaftarReservasi(semuaReservasiAktif);
            return;
        }

        try {
            List<Reservasi> daftar = reservasiService.getReservasiTamu(tamuLogin.getIdTamu());
            semuaReservasiAktif = daftar.stream()
                    .filter(r -> r.getStatus() != StatusReservasi.CHECK_OUT
                            && r.getStatus() != StatusReservasi.DIBATALKAN
                            && r.getStatus() != StatusReservasi.DITOLAK)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }

        terapkanFilterAktif();
    }

    @FXML
    public void filterStatus(ActionEvent event) {
        if (groupFilterStatus.getSelectedToggle() == null && event.getSource() instanceof ToggleButton tb) {
            tb.setSelected(true);
        }
        perbaruiGayaPillFilter();
        terapkanFilterAktif();
    }

    private void perbaruiGayaPillFilter() {
        ToggleButton[] pills = {btnFilterSemua, btnFilterMenunggu, btnFilterDikonfirmasi, btnFilterBerlangsung};
        for (ToggleButton pill : pills) {
            if (pill == null) {
                continue;
            }
            if (pill.isSelected()) {
                pill.setStyle("-fx-background-color: #5B3A28; -fx-text-fill: #FFFFFF; -fx-background-radius: 20; -fx-padding: 8 18; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-cursor: hand;");
            } else {
                pill.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #3D332B; -fx-border-color: #E2D9CC; -fx-border-radius: 20; -fx-background-radius: 20; -fx-padding: 8 18; -fx-font-size: 12.5px; -fx-cursor: hand;");
            }
        }
    }

    private void terapkanFilterAktif() {
        List<Reservasi> hasilFilter;
        if (btnFilterMenunggu != null && btnFilterMenunggu.isSelected()) {
            hasilFilter = semuaReservasiAktif.stream()
                    .filter(r -> r.getStatus() == StatusReservasi.MENUNGGU_PEMBAYARAN
                            || r.getStatus() == StatusReservasi.MENUNGGU_VERIFIKASI)
                    .collect(Collectors.toList());
        } else if (btnFilterDikonfirmasi != null && btnFilterDikonfirmasi.isSelected()) {
            hasilFilter = semuaReservasiAktif.stream()
                    .filter(r -> r.getStatus() == StatusReservasi.DIKONFIRMASI)
                    .collect(Collectors.toList());
        } else if (btnFilterBerlangsung != null && btnFilterBerlangsung.isSelected()) {
            hasilFilter = semuaReservasiAktif.stream()
                    .filter(r -> r.getStatus() == StatusReservasi.CHECK_IN)
                    .collect(Collectors.toList());
        } else {
            hasilFilter = new ArrayList<>(semuaReservasiAktif);
        }

        tampilkanDaftarReservasi(hasilFilter);
    }

    private void tampilkanDaftarReservasi(List<Reservasi> daftar) {
        vboxDaftarReservasi.getChildren().clear();

        if (daftar == null || daftar.isEmpty()) {
            boxKosong.setVisible(true);
            boxKosong.setManaged(true);
            return;
        }

        boxKosong.setVisible(false);
        boxKosong.setManaged(false);

        for (Reservasi reservasi : daftar) {
            vboxDaftarReservasi.getChildren().add(buatKartuReservasi(reservasi));
        }
    }

    private HBox buatKartuReservasi(Reservasi reservasi) {
        HBox card = new HBox(18.0);
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("card");
        card.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 12; -fx-border-color: #EAE2D6; -fx-border-radius: 12;");
        card.setPadding(new Insets(16.0, 22.0, 16.0, 18.0));

        String namaTipe = "Kamar";
        String nomorKamar = "-";
        try {
            List<DetailReservasi> details = reservasiService.getDetailReservasi(reservasi.getIdReservasi());
            if (!details.isEmpty() && details.get(0).getIdKamar() != null) {
                Kamar kamar = kamarService.cariById(details.get(0).getIdKamar());
                nomorKamar = kamar.getNomorKamar();
                TipeKamar tipe = kamarService.getTipeKamarById(kamar.getIdTipeKamar());
                namaTipe = tipe.getNamaTipe();
            }
        } catch (Exception ignored) {
        }

        StackPane thumbBox = new StackPane();
        thumbBox.setMinSize(135.0, 88.0);
        thumbBox.setPrefSize(135.0, 88.0);
        thumbBox.setMaxSize(135.0, 88.0);
        thumbBox.setStyle("-fx-background-color: #E6D7C3; -fx-background-radius: 8;");

        ImageView imgKamar = new ImageView();
        imgKamar.setFitWidth(135.0);
        imgKamar.setFitHeight(88.0);
        imgKamar.setPreserveRatio(false);
        muatGambarTipe(imgKamar, namaTipe);
        thumbBox.getChildren().add(imgKamar);

        VBox infoBox = new VBox(6.0);
        HBox.setHgrow(infoBox, Priority.ALWAYS);

        HBox barisKodeBadge = new HBox(10.0);
        barisKodeBadge.setAlignment(Pos.CENTER_LEFT);

        Label lblKode = new Label(reservasi.getKodeReservasi() != null ? reservasi.getKodeReservasi() : "-");
        lblKode.setStyle("-fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: #5C554D;");

        HBox badgeStatus = buatBadgeStatus(reservasi.getStatus());
        barisKodeBadge.getChildren().addAll(lblKode, badgeStatus);

        Label lblJudulKamar = new Label(namaTipe + " · Kamar " + nomorKamar);
        lblJudulKamar.setStyle("-fx-text-fill: #3D332B;");
        lblJudulKamar.setFont(Font.font("Cormorant Garamond Bold", 19.0));

        HBox barisMeta = new HBox(16.0);
        barisMeta.setAlignment(Pos.CENTER_LEFT);

        long malam = (reservasi.getTanggalCheckin() != null && reservasi.getTanggalCheckout() != null)
                ? ChronoUnit.DAYS.between(reservasi.getTanggalCheckin(), reservasi.getTanggalCheckout())
                : 1;
        String teksTanggal = "-";
        if (reservasi.getTanggalCheckin() != null && reservasi.getTanggalCheckout() != null) {
            teksTanggal = reservasi.getTanggalCheckin().format(formatTanggalPendek)
                    + " – " + reservasi.getTanggalCheckout().format(formatTanggalLengkap)
                    + " · " + malam + " malam";
        }

        HBox metaTanggal = new HBox(6.0);
        metaTanggal.setAlignment(Pos.CENTER_LEFT);
        SVGPath ikonKalender = new SVGPath();
        ikonKalender.setContent("M19 4H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6a2 2 0 0 0-2-2zM16 2v4M8 2v4M3 10h18");
        ikonKalender.setFill(Color.TRANSPARENT);
        ikonKalender.setStroke(Color.web("#5C554D"));
        ikonKalender.setStrokeWidth(1.8);
        ikonKalender.setScaleX(0.68);
        ikonKalender.setScaleY(0.68);
        Label lblTanggal = new Label(teksTanggal);
        lblTanggal.setStyle("-fx-font-size: 12px; -fx-text-fill: #5C554D;");
        metaTanggal.getChildren().addAll(ikonKalender, lblTanggal);

        HBox metaTamu = new HBox(6.0);
        metaTamu.setAlignment(Pos.CENTER_LEFT);
        SVGPath ikonTamu = new SVGPath();
        ikonTamu.setContent("M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2M9 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8z");
        ikonTamu.setFill(Color.TRANSPARENT);
        ikonTamu.setStroke(Color.web("#5C554D"));
        ikonTamu.setStrokeWidth(1.8);
        ikonTamu.setScaleX(0.68);
        ikonTamu.setScaleY(0.68);
        Label lblTamu = new Label(reservasi.getJumlahTamu() + " Tamu");
        lblTamu.setStyle("-fx-font-size: 12px; -fx-text-fill: #5C554D;");
        metaTamu.getChildren().addAll(ikonTamu, lblTamu);

        barisMeta.getChildren().addAll(metaTanggal, metaTamu);
        infoBox.getChildren().addAll(barisKodeBadge, lblJudulKamar, barisMeta);

        VBox hargaBox = new VBox(2.0);
        hargaBox.setAlignment(Pos.CENTER_RIGHT);
        Label lblCaptionTotal = new Label("Total");
        lblCaptionTotal.setStyle("-fx-font-size: 11px; -fx-text-fill: #5C554D;");
        BigDecimal total = reservasi.getTotalHarga() != null ? reservasi.getTotalHarga() : BigDecimal.ZERO;
        Label lblNominalTotal = new Label(rupiahFormat.format(total));
        lblNominalTotal.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #3D332B;");
        hargaBox.getChildren().addAll(lblCaptionTotal, lblNominalTotal);

        HBox aksiBox = new HBox(8.0);
        aksiBox.setAlignment(Pos.CENTER_RIGHT);

        if (reservasi.getStatus() != StatusReservasi.CHECK_IN
                && reservasiService.bisaUbahAtauBatal(reservasi.getTanggalCheckin())) {
            Button btnBatal = new Button("Batalkan");
            btnBatal.setStyle("-fx-background-color: #FDF2F2; -fx-border-color: #E2A9A9; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 9 14; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #B71C1C; -fx-cursor: hand;");
            btnBatal.setOnAction(e -> konfirmasiDanBatalkanReservasi(reservasi));
            aksiBox.getChildren().add(btnBatal);
        }

        String teksTombolDetail = (reservasi.getStatus() == StatusReservasi.MENUNGGU_PEMBAYARAN)
                ? "Bayar Sekarang"
                : "Lihat Pembayaran";
        Button btnDetail = new Button(teksTombolDetail);
        btnDetail.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D5C8B8; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 9 18; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #3D332B; -fx-cursor: hand;");
        btnDetail.setOnAction(e -> bukaPembayaranReservasi(reservasi.getIdReservasi()));
        aksiBox.getChildren().add(btnDetail);

        card.getChildren().addAll(thumbBox, infoBox, hargaBox, aksiBox);
        return card;
    }

    private void konfirmasiDanBatalkanReservasi(Reservasi reservasi) {
        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION,
                "Batalkan reservasi " + reservasi.getKodeReservasi() + "?",
                ButtonType.YES, ButtonType.NO);
        konfirmasi.setHeaderText(null);
        konfirmasi.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                try {
                    reservasiService.batalkanReservasi(reservasi.getIdReservasi());
                    muatDataReservasiAktif();
                } catch (Exception ex) {
                    Alert err = new Alert(Alert.AlertType.ERROR, "Gagal membatalkan reservasi: " + ex.getMessage(), ButtonType.OK);
                    err.setHeaderText(null);
                    err.showAndWait();
                }
            }
        });
    }

    private void bukaPembayaranReservasi(long idReservasi) {
        TamuPembayaranController.setSelectedReservasiId(idReservasi);
        lihatPembayaran(null);
    }

    private HBox buatBadgeStatus(StatusReservasi status) {
        HBox badge = new HBox(5.0);
        badge.setAlignment(Pos.CENTER);
        badge.getStyleClass().add("badge");

        String teks = "Menunggu";
        String bg = "#F7EFE0";
        String fg = "#8C6D32";
        String dot = "#B99A62";

        if (status != null) {
            switch (status) {
                case MENUNGGU_PEMBAYARAN -> {
                    teks = "Menunggu Pembayaran";
                    bg = "#FDECEA";
                    fg = "#B71C1C";
                    dot = "#D32F2F";
                }
                case MENUNGGU_VERIFIKASI -> {
                    teks = "Menunggu Verifikasi";
                    bg = "#F7EFE0";
                    fg = "#8C6D32";
                    dot = "#B99A62";
                }
                case DIKONFIRMASI -> {
                    teks = "Dikonfirmasi";
                    bg = "#E8F2E8";
                    fg = "#2E5E2E";
                    dot = "#6B8F6B";
                }
                case CHECK_IN -> {
                    teks = "Check-in";
                    bg = "#E6F0F7";
                    fg = "#1E567A";
                    dot = "#2B7CB3";
                }
                default -> teks = status.getDbValue();
            }
        }

        badge.setStyle("-fx-background-color: " + bg + "; -fx-background-radius: 12; -fx-padding: 3 10;");
        Circle circle = new Circle(3.5, Color.web(dot));
        Label lbl = new Label(teks);
        lbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + fg + ";");
        badge.getChildren().addAll(circle, lbl);
        return badge;
    }

    private void muatGambarTipe(ImageView imageView, String namaTipe) {
        String lower = namaTipe != null ? namaTipe.toLowerCase() : "deluxe";
        String path = "/com/umahhewika/images/kamar/deluxe.png";
        if (lower.contains("vvip")) {
            path = "/com/umahhewika/images/kamar/vvip.png";
        } else if (lower.contains("vip")) {
            path = "/com/umahhewika/images/kamar/vip.png";
        } else if (lower.contains("standard")) {
            path = "/com/umahhewika/images/kamar/standard.png";
        }

        try (InputStream is = getClass().getResourceAsStream(path)) {
            if (is != null) {
                imageView.setImage(new Image(is));
            }
        } catch (Exception ignored) {
        }
    }

    @FXML
    public void toggleSidebar(ActionEvent event) {
        if (sidebar != null) {
            boolean tampil = !sidebar.isVisible();
            sidebar.setVisible(tampil);
            sidebar.setManaged(tampil);
        }
    }

    @FXML
    public void lihatPembayaran(ActionEvent event) {
        try {
            App.setRoot("tamu/pembayaran");
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }
}