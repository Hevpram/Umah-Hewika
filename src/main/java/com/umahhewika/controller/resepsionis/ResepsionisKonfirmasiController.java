package com.umahhewika.controller.resepsionis;

import com.umahhewika.dao.kamar.KamarDao;
import com.umahhewika.dao.pengguna.TamuDao;
import com.umahhewika.dao.reservasi.DetailReservasiDao;
import com.umahhewika.dao.reservasi.ReservasiDao;
import com.umahhewika.model.kamar.Kamar;
import com.umahhewika.model.kamar.TipeKamar;
import com.umahhewika.model.kamar.enums.StatusKamar;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.model.pengguna.Tamu;
import com.umahhewika.model.reservasi.DetailReservasi;
import com.umahhewika.model.reservasi.Reservasi;
import com.umahhewika.model.reservasi.enums.StatusReservasi;
import com.umahhewika.service.KamarService;
import com.umahhewika.service.PembayaranService;
import com.umahhewika.service.ReservasiService;
import com.umahhewika.util.Session;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class ResepsionisKonfirmasiController {

    @FXML
    private VBox sidebar;
    @FXML
    private Button btnToggleSidebar;
    @FXML
    private Button btnNotifikasi;
    @FXML
    private ImageView imgAvatarTopbar;
    @FXML
    private Label lblNamaTopbar;
    @FXML
    private Label lblRoleTopbar;

    @FXML
    private ToggleGroup groupFilterStatus;
    @FXML
    private ToggleButton btnFilterMenunggu;
    @FXML
    private ToggleButton btnFilterDikonfirmasi;
    @FXML
    private ToggleButton btnFilterDitolak;

    @FXML
    private Button btnLihatSemua;
    @FXML
    private VBox boxKosong;
    @FXML
    private VBox vboxDaftarReservasi;

    @FXML
    private VBox boxPanelPindahKamar;
    @FXML
    private Label lblJudulPindahKamar;
    @FXML
    private Label lblKamarSaatIni;
    @FXML
    private ComboBox<Kamar> cbKamarPengganti;
    @FXML
    private Button btnSimpanPindahKamar;
    @FXML
    private Label lblPesanPindahKamar;
    @FXML
    private Button btnAturAturan;

    private final ReservasiService reservasiService = new ReservasiService();
    private final KamarService kamarService = new KamarService();
    private final PembayaranService pembayaranService = new PembayaranService();
    private final ReservasiDao reservasiDao = new ReservasiDao();
    private final DetailReservasiDao detailReservasiDao = new DetailReservasiDao();
    private final KamarDao kamarDao = new KamarDao();
    private final TamuDao tamuDao = new TamuDao();

    private List<Reservasi> semuaReservasi = new ArrayList<>();
    private final Map<Long, Boolean> petaSudahLunas = new HashMap<>();
    private Reservasi reservasiSedangDipindah;
    private DetailReservasi detailSedangDipindah;
    private TipeKamar tipeSedangDipindah;
    private boolean tampilkanSemuaMode = false;

    private final DateTimeFormatter formatTanggalPendek = DateTimeFormatter.ofPattern("d", Locale.of("id", "ID"));
    private final DateTimeFormatter formatTanggalBulan = DateTimeFormatter.ofPattern("d MMM", Locale.of("id", "ID"));

    @FXML
    public void initialize() {
        muatDataResepsionisSession();
        konfigurasiComboBoxKamar();
        perbaruiGayaPillFilter();
        muatSemuaDataReservasi();
    }

    private void muatDataResepsionisSession() {
        Pengguna user = Session.getUser();
        if (user != null) {
            lblNamaTopbar.setText(user.getNamaLengkap() != null ? user.getNamaLengkap() : user.getUsername());
            lblRoleTopbar.setText("Resepsionis");
        }
    }

    private void konfigurasiComboBoxKamar() {
        cbKamarPengganti.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Kamar item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String namaTipe = tipeSedangDipindah != null ? tipeSedangDipindah.getNamaTipe() : "Kamar";
                    setText(namaTipe + " · Kamar " + item.getNomorKamar() + " (Tersedia)");
                }
            }
        });
        cbKamarPengganti.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Kamar item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("Pilih kamar tersedia");
                } else {
                    String namaTipe = tipeSedangDipindah != null ? tipeSedangDipindah.getNamaTipe() : "Kamar";
                    setText(namaTipe + " · Kamar " + item.getNomorKamar() + " (Tersedia)");
                }
            }
        });
    }

    private void muatSemuaDataReservasi() {
        semuaReservasi.clear();
        petaSudahLunas.clear();
        try {
            semuaReservasi = reservasiDao.findAll();
            for (Reservasi r : semuaReservasi) {
                try {
                    petaSudahLunas.put(r.getIdReservasi(), pembayaranService.isLunas(r.getIdReservasi()));
                } catch (Exception ignored) {
                    petaSudahLunas.put(r.getIdReservasi(), false);
                }
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }

        long jumlahMenunggu = semuaReservasi.stream()
                .filter(r -> r.getStatus() == StatusReservasi.MENUNGGU_PEMBAYARAN
                        || r.getStatus() == StatusReservasi.MENUNGGU_VERIFIKASI)
                .count();
        btnFilterMenunggu.setText("Menunggu (" + jumlahMenunggu + ")");

        terapkanFilter();
    }

    @FXML
    public void filterStatus(ActionEvent event) {
        tampilkanSemuaMode = false;
        if (groupFilterStatus.getSelectedToggle() == null && event.getSource() instanceof ToggleButton tb) {
            tb.setSelected(true);
        }
        perbaruiGayaPillFilter();
        terapkanFilter();
    }

    @FXML
    public void lihatSemua(ActionEvent event) {
        tampilkanSemuaMode = true;
        if (groupFilterStatus.getSelectedToggle() != null) {
            groupFilterStatus.getSelectedToggle().setSelected(false);
        }
        perbaruiGayaPillFilter();
        tampilkanDaftarReservasi(semuaReservasi);
    }

    private void perbaruiGayaPillFilter() {
        ToggleButton[] pills = { btnFilterMenunggu, btnFilterDikonfirmasi, btnFilterDitolak };
        for (ToggleButton pill : pills) {
            if (pill == null) {
                continue;
            }
            if (pill.isSelected()) {
                pill.setStyle(
                        "-fx-background-color: #5B3A28; -fx-text-fill: #FFFFFF; -fx-background-radius: 20; -fx-padding: 8 18; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-cursor: hand;");
            } else {
                pill.setStyle(
                        "-fx-background-color: #FFFFFF; -fx-text-fill: #3D332B; -fx-border-color: #E2D9CC; -fx-border-radius: 20; -fx-background-radius: 20; -fx-padding: 8 18; -fx-font-size: 12.5px; -fx-cursor: hand;");
            }
        }
    }

    private void terapkanFilter() {
        if (tampilkanSemuaMode) {
            tampilkanDaftarReservasi(semuaReservasi);
            return;
        }

        List<Reservasi> hasil;
        if (btnFilterDikonfirmasi != null && btnFilterDikonfirmasi.isSelected()) {
            hasil = semuaReservasi.stream()
                    .filter(r -> r.getStatus() == StatusReservasi.DIKONFIRMASI)
                    .collect(Collectors.toList());
        } else if (btnFilterDitolak != null && btnFilterDitolak.isSelected()) {
            hasil = semuaReservasi.stream()
                    .filter(r -> r.getStatus() == StatusReservasi.DITOLAK)
                    .collect(Collectors.toList());
        } else {
            hasil = semuaReservasi.stream()
                    .filter(r -> r.getStatus() == StatusReservasi.MENUNGGU_PEMBAYARAN
                            || r.getStatus() == StatusReservasi.MENUNGGU_VERIFIKASI)
                    .collect(Collectors.toList());
        }

        tampilkanDaftarReservasi(hasil);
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

        for (int i = 0; i < daftar.size(); i++) {
            Reservasi r = daftar.get(i);
            vboxDaftarReservasi.getChildren().add(buatBarisReservasi(r));
            if (i == 0 && reservasiSedangDipindah == null) {
                muatPanelPindahKamar(r);
            }
        }
    }

    private HBox buatBarisReservasi(Reservasi reservasi) {
        HBox row = new HBox(12.0);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle(
                "-fx-background-color: #FFFFFF; -fx-border-color: #EAE2D6; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 12 16;");

        String namaTamu = "Tamu #" + reservasi.getIdTamu();
        try {
            Tamu tamu = tamuDao.findById(reservasi.getIdTamu());
            if (tamu != null && tamu.getNamaLengkap() != null) {
                namaTamu = tamu.getNamaLengkap();
            }
        } catch (Exception ignored) {
        }

        String namaTipe = "-";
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

        HBox colTamu = new HBox(10.0);
        colTamu.setAlignment(Pos.CENTER_LEFT);
        colTamu.setMinWidth(210.0);
        colTamu.setPrefWidth(220.0);

        StackPane avatar = new StackPane();
        avatar.setMinSize(34.0, 34.0);
        avatar.setPrefSize(34.0, 34.0);
        avatar.setMaxSize(34.0, 34.0);
        avatar.setStyle("-fx-background-color: #E6D7C3; -fx-background-radius: 17;");
        Label lblInisial = new Label(ambilInisial(namaTamu));
        lblInisial.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #5B3A28;");
        avatar.getChildren().add(lblInisial);

        Label lblNamaTamu = new Label(namaTamu);
        lblNamaTamu.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #3D332B;");
        colTamu.getChildren().addAll(avatar, lblNamaTamu);

        Label colTipe = new Label(namaTipe);
        colTipe.setAlignment(Pos.CENTER);
        colTipe.setMinWidth(110.0);
        colTipe.setPrefWidth(120.0);
        colTipe.setStyle("-fx-font-size: 13px; -fx-text-fill: #3D332B;");

        HBox colKamar = new HBox(8.0);
        colKamar.setAlignment(Pos.CENTER);
        colKamar.setMinWidth(135.0);
        colKamar.setPrefWidth(145.0);

        Label lblNoKamar = new Label(nomorKamar);
        lblNoKamar.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #3D332B;");

        Button btnPindah = new Button("Pindah");
        boolean bolehPindah = reservasi.getStatus() != StatusReservasi.CHECK_OUT
                && reservasi.getStatus() != StatusReservasi.DIBATALKAN
                && reservasi.getStatus() != StatusReservasi.DITOLAK;
        btnPindah.setDisable(!bolehPindah);
        btnPindah.setStyle(bolehPindah
                ? "-fx-background-color: #FFFFFF; -fx-border-color: #D5C8B8; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 3 10; -fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #3D332B; -fx-cursor: hand;"
                : "-fx-background-color: #F4EFE8; -fx-border-color: #E2D9CC; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 3 10; -fx-font-size: 11px; -fx-text-fill: #9E9489;");
        btnPindah.setOnAction(e -> muatPanelPindahKamar(reservasi));
        colKamar.getChildren().addAll(lblNoKamar, btnPindah);

        String teksTanggal = "-";
        if (reservasi.getTanggalCheckin() != null && reservasi.getTanggalCheckout() != null) {
            if (reservasi.getTanggalCheckin().getMonth() == reservasi.getTanggalCheckout().getMonth()) {
                teksTanggal = reservasi.getTanggalCheckin().format(formatTanggalPendek)
                        + " – " + reservasi.getTanggalCheckout().format(formatTanggalBulan);
            } else {
                teksTanggal = reservasi.getTanggalCheckin().format(formatTanggalBulan)
                        + " – " + reservasi.getTanggalCheckout().format(formatTanggalBulan);
            }
        }
        Label colTanggal = new Label(teksTanggal);
        colTanggal.setAlignment(Pos.CENTER);
        colTanggal.setMinWidth(115.0);
        colTanggal.setPrefWidth(125.0);
        colTanggal.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #5C554D;");

        HBox colStatus = new HBox();
        colStatus.setAlignment(Pos.CENTER);
        colStatus.setMinWidth(125.0);
        colStatus.setPrefWidth(135.0);
        colStatus.getChildren().add(buatBadgeStatus(reservasi.getStatus()));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox colAksi = new HBox(8.0);
        colAksi.setAlignment(Pos.CENTER);
        colAksi.setMinWidth(165.0);
        colAksi.setPrefWidth(175.0);

        boolean bisaDiproses = reservasi.getStatus() == StatusReservasi.MENUNGGU_PEMBAYARAN
                || reservasi.getStatus() == StatusReservasi.MENUNGGU_VERIFIKASI;

        if (bisaDiproses) {
            boolean sudahLunas = petaSudahLunas.getOrDefault(reservasi.getIdReservasi(), false);
            Button btnKonfirmasi = new Button(sudahLunas ? "Konfirmasi" : "Belum Bayar");
            btnKonfirmasi.setStyle(sudahLunas
                    ? "-fx-background-color: #F1F8F1; -fx-border-color: #9CC59C; -fx-border-radius: 7; -fx-background-radius: 7; -fx-padding: 6 12; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: #2E5E2E; -fx-cursor: hand;"
                    : "-fx-background-color: #F6F2EC; -fx-border-color: #E2D9CC; -fx-border-radius: 7; -fx-background-radius: 7; -fx-padding: 6 12; -fx-font-size: 11.5px; -fx-text-fill: #8C8275; -fx-cursor: hand;");
            btnKonfirmasi.setOnAction(e -> konfirmasiReservasi(reservasi));

            Button btnTolak = new Button("Tolak");
            btnTolak.setStyle(
                    "-fx-background-color: #FDF2F2; -fx-border-color: #E2A9A9; -fx-border-radius: 7; -fx-background-radius: 7; -fx-padding: 6 12; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: #B71C1C; -fx-cursor: hand;");
            btnTolak.setOnAction(e -> tolakReservasi(reservasi));

            colAksi.getChildren().addAll(btnKonfirmasi, btnTolak);
        } else {
            Label lblSelesai = new Label("Selesai");
            lblSelesai.setStyle("-fx-font-size: 12px; -fx-text-fill: #8C8275;");
            colAksi.getChildren().add(lblSelesai);
        }

        row.getChildren().addAll(colTamu, colTipe, colKamar, colTanggal, colStatus, spacer, colAksi);
        return row;
    }

    private HBox buatBadgeStatus(StatusReservasi status) {
        HBox badge = new HBox(5.0);
        badge.setAlignment(Pos.CENTER);

        String teks = "Menunggu";
        String bg = "#F7EFE0";
        String fg = "#8C6D32";
        String dot = "#B99A62";

        if (status == StatusReservasi.DIKONFIRMASI) {
            teks = "Dikonfirmasi";
            bg = "#E8F2E8";
            fg = "#2E5E2E";
            dot = "#4E8D4E";
        } else if (status == StatusReservasi.DITOLAK) {
            teks = "Ditolak";
            bg = "#FDECEA";
            fg = "#B71C1C";
            dot = "#D32F2F";
        }

        badge.setStyle("-fx-background-color: " + bg + "; -fx-background-radius: 12; -fx-padding: 4 12;");
        Circle circle = new Circle(3.5, Color.web(dot));
        Label lbl = new Label(teks);
        lbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + fg + ";");
        badge.getChildren().addAll(circle, lbl);
        return badge;
    }

    private void muatPanelPindahKamar(Reservasi reservasi) {
        this.reservasiSedangDipindah = reservasi;
        lblPesanPindahKamar.setVisible(false);
        lblPesanPindahKamar.setManaged(false);

        String namaTamu = "Tamu";
        try {
            Tamu tamu = tamuDao.findById(reservasi.getIdTamu());
            if (tamu != null && tamu.getNamaLengkap() != null) {
                namaTamu = tamu.getNamaLengkap();
            }
        } catch (Exception ignored) {
        }
        lblJudulPindahKamar.setText("Pindah Kamar · " + namaTamu);

        try {
            List<DetailReservasi> details = reservasiService.getDetailReservasi(reservasi.getIdReservasi());
            if (!details.isEmpty()) {
                this.detailSedangDipindah = details.get(0);
                if (detailSedangDipindah.getIdKamar() != null) {
                    Kamar kamarSaatIni = kamarService.cariById(detailSedangDipindah.getIdKamar());
                    this.tipeSedangDipindah = kamarService.getTipeKamarById(kamarSaatIni.getIdTipeKamar());
                    lblKamarSaatIni
                            .setText(tipeSedangDipindah.getNamaTipe() + " · Kamar " + kamarSaatIni.getNomorKamar());

                    List<Kamar> kamarTersedia = kamarService.cariKamarTersedia(
                            reservasi.getTanggalCheckin(),
                            reservasi.getTanggalCheckout()).stream()
                            .filter(k -> k.getIdTipeKamar() == kamarSaatIni.getIdTipeKamar())
                            .filter(k -> k.getIdKamar() != kamarSaatIni.getIdKamar())
                            .sorted(Comparator.comparing(Kamar::getNomorKamar))
                            .collect(Collectors.toList());

                    cbKamarPengganti.setItems(FXCollections.observableArrayList(kamarTersedia));
                    if (!kamarTersedia.isEmpty()) {
                        cbKamarPengganti.getSelectionModel().selectFirst();
                    }
                }
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    @FXML
    public void simpanPindahKamar(ActionEvent event) {
        if (reservasiSedangDipindah == null || detailSedangDipindah == null) {
            return;
        }
        StatusReservasi st = reservasiSedangDipindah.getStatus();
        if (st == StatusReservasi.CHECK_OUT || st == StatusReservasi.DIBATALKAN || st == StatusReservasi.DITOLAK) {
            tampilkanPesanPindah("Reservasi berstatus " + st.getDbValue() + " tidak dapat dipindah kamar.", true);
            return;
        }
        Kamar kamarBaru = cbKamarPengganti.getValue();
        if (kamarBaru == null) {
            tampilkanPesanPindah("Pilih kamar tujuan terlebih dahulu.", true);
            return;
        }

        try {
            Long idKamarLama = detailSedangDipindah.getIdKamar();
            detailReservasiDao.assignKamar(detailSedangDipindah.getIdDetailReservasi(), kamarBaru.getIdKamar());
            if (st == StatusReservasi.CHECK_IN) {
                if (idKamarLama != null && idKamarLama > 0) {
                    kamarDao.updateStatus(idKamarLama, StatusKamar.PERLU_DIBERSIHKAN);
                }
                kamarDao.updateStatus(kamarBaru.getIdKamar(), StatusKamar.TERISI);
            }
            tampilkanPesanPindah("Kamar berhasil dipindahkan ke Kamar " + kamarBaru.getNomorKamar() + ".", false);
            muatSemuaDataReservasi();
            muatPanelPindahKamar(reservasiSedangDipindah);
        } catch (Exception e) {
            tampilkanPesanPindah("Gagal memindahkan kamar: " + e.getMessage(), true);
        }
    }

    private void konfirmasiReservasi(Reservasi reservasi) {
        try {
            if (!pembayaranService.isLunas(reservasi.getIdReservasi())) {
                tampilkanAlert("Pembayaran Belum Terverifikasi",
                        "Reservasi " + reservasi.getKodeReservasi()
                        + " belum memiliki pembayaran yang diverifikasi (Diterima). "
                        + "Silakan verifikasi bukti pembayaran di menu Verifikasi Pembayaran terlebih dahulu.");
                return;
            }
            reservasiDao.updateStatus(reservasi.getIdReservasi(), StatusReservasi.DIKONFIRMASI);
            muatSemuaDataReservasi();
        } catch (Exception e) {
            tampilkanAlert("Gagal Konfirmasi", e.getMessage());
        }
    }

    private void tolakReservasi(Reservasi reservasi) {
        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION,
                "Tolak reservasi " + reservasi.getKodeReservasi() + "?",
                ButtonType.YES, ButtonType.NO);
        konfirmasi.setHeaderText(null);
        konfirmasi.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                try {
                    reservasiDao.updateStatus(reservasi.getIdReservasi(), StatusReservasi.DITOLAK);
                    muatSemuaDataReservasi();
                } catch (Exception e) {
                    tampilkanAlert("Gagal Menolak", e.getMessage());
                }
            }
        });
    }

    @FXML
    public void aturAturanOtomatis(ActionEvent event) {
        tampilkanAlert("Penetapan Otomatis",
                "Aturan aktif: Sistem menetapkan kamar tersedia dengan nomor terkecil sesuai tipe kamar yang dipesan.");
    }

    private void tampilkanPesanPindah(String teks, boolean error) {
        lblPesanPindahKamar.setText(teks);
        lblPesanPindahKamar.setStyle(error
                ? "-fx-font-size: 12px; -fx-text-fill: #B71C1C;"
                : "-fx-font-size: 12px; -fx-text-fill: #2E5E2E;");
        lblPesanPindahKamar.setVisible(true);
        lblPesanPindahKamar.setManaged(true);
    }

    private void tampilkanAlert(String judul, String isi) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, isi, ButtonType.OK);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private String ambilInisial(String nama) {
        if (nama == null || nama.isBlank()) {
            return "TM";
        }
        String[] bagian = nama.trim().split("\\s+");
        if (bagian.length == 1) {
            return bagian[0].substring(0, Math.min(2, bagian[0].length())).toUpperCase();
        }
        return ("" + bagian[0].charAt(0) + bagian[1].charAt(0)).toUpperCase();
    }

    @FXML
    public void toggleSidebar(ActionEvent event) {
        if (sidebar != null) {
            boolean tampil = !sidebar.isVisible();
            sidebar.setVisible(tampil);
            sidebar.setManaged(tampil);
        }
    }
}