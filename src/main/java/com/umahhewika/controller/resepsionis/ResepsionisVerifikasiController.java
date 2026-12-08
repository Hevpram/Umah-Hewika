package com.umahhewika.controller.resepsionis;

import com.umahhewika.dao.kamar.KamarDao;
import com.umahhewika.dao.kamar.TipeKamarDao;
import com.umahhewika.dao.pengguna.TamuDao;
import com.umahhewika.dao.reservasi.DetailReservasiDao;
import com.umahhewika.dao.reservasi.PembayaranDao;
import com.umahhewika.dao.reservasi.ReservasiDao;
import com.umahhewika.model.kamar.Kamar;
import com.umahhewika.model.kamar.TipeKamar;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.model.pengguna.Tamu;
import com.umahhewika.model.reservasi.DetailReservasi;
import com.umahhewika.model.reservasi.Pembayaran;
import com.umahhewika.model.reservasi.Reservasi;
import com.umahhewika.model.reservasi.enums.StatusPembayaran;
import com.umahhewika.service.PembayaranService;
import com.umahhewika.util.Session;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

public class ResepsionisVerifikasiController {

    @FXML private VBox sidebar;
    @FXML private TextField tfCari;
    @FXML private Button btnNotifikasi;
    @FXML private ImageView imgAvatarTopbar;
    @FXML private Label lblNamaTopbar;
    @FXML private Label lblRoleTopbar;

    @FXML private Label lblJumlahMenunggu;
    @FXML private Label lblSubMenunggu;
    @FXML private Label lblTerverifikasiHariIni;
    @FXML private Label lblSubTerverifikasi;
    @FXML private Label lblTotalDiterima;
    @FXML private Label lblSubTotalDiterima;

    @FXML private Button btnLihatSemua;
    @FXML private VBox vboxDaftarPembayaran;
    @FXML private Label lblKosongPembayaran;

    @FXML private VBox cardDetailTransfer;
    @FXML private Label lblJudulDetailTransfer;
    @FXML private ImageView imgBuktiTransfer;
    @FXML private Label lblPlaceholderBukti;
    @FXML private Button btnPerbesarBukti;
    @FXML private Button btnUnduhBukti;

    @FXML private ImageView imgKamarDetail;
    @FXML private Label lblInfoKamarDetail;
    @FXML private Label lblInfoTanggalDetail;
    @FXML private Label lblDetailPengirim;
    @FXML private Label lblDetailBankAsal;
    @FXML private Label lblDetailRekeningTujuan;
    @FXML private Label lblDetailWaktu;
    @FXML private Label lblDetailBerita;
    @FXML private Label lblDetailJumlah;
    @FXML private Button btnTolakDetail;
    @FXML private Button btnTerimaDetail;
    @FXML private Button btnLihatMutasi;

    private final PembayaranService pembayaranService = new PembayaranService();
    private final PembayaranDao pembayaranDao = new PembayaranDao();
    private final ReservasiDao reservasiDao = new ReservasiDao();
    private final DetailReservasiDao detailReservasiDao = new DetailReservasiDao();
    private final KamarDao kamarDao = new KamarDao();
    private final TipeKamarDao tipeKamarDao = new TipeKamarDao();
    private final TamuDao tamuDao = new TamuDao();

    private final List<Pembayaran> semuaAntrian = new ArrayList<>();
    private Pembayaran pembayaranTerpilih;
    private boolean modeLihatSemua = false;

    private final Locale localeId = Locale.of("id", "ID");
    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(localeId);
    private final DateTimeFormatter formatTanggalPendek = DateTimeFormatter.ofPattern("d MMM yyyy", localeId);
    private final DateTimeFormatter formatTanggalHari = DateTimeFormatter.ofPattern("d", localeId);
    private final DateTimeFormatter formatWaktuTransfer = DateTimeFormatter.ofPattern("d MMM yyyy, HH.mm", localeId);

    @FXML
    public void initialize() {
        rupiahFormat.setMaximumFractionDigits(0);
        muatDataResepsionisSession();
        aturClipGambar();
        muatStatistik();
        muatDaftarPembayaran();
    }

    private void aturClipGambar() {
        if (imgBuktiTransfer != null && imgBuktiTransfer.getParent() instanceof StackPane parentBukti) {
            imgBuktiTransfer.fitWidthProperty().bind(parentBukti.widthProperty());
            imgBuktiTransfer.fitHeightProperty().bind(parentBukti.heightProperty());
            Rectangle clipBukti = new Rectangle();
            clipBukti.widthProperty().bind(parentBukti.widthProperty());
            clipBukti.heightProperty().bind(parentBukti.heightProperty());
            clipBukti.setArcWidth(22);
            clipBukti.setArcHeight(22);
            parentBukti.setClip(clipBukti);
        }

        if (imgKamarDetail != null && imgKamarDetail.getParent() instanceof StackPane parentKamar) {
            imgKamarDetail.fitWidthProperty().bind(parentKamar.widthProperty());
            imgKamarDetail.fitHeightProperty().bind(parentKamar.heightProperty());
            Rectangle clipKamar = new Rectangle();
            clipKamar.widthProperty().bind(parentKamar.widthProperty());
            clipKamar.heightProperty().bind(parentKamar.heightProperty());
            clipKamar.setArcWidth(16);
            clipKamar.setArcHeight(16);
            parentKamar.setClip(clipKamar);
        }
    }

    private void muatDataResepsionisSession() {
        Pengguna user = Session.getUser();
        if (user != null) {
            lblNamaTopbar.setText(user.getNamaLengkap() != null ? user.getNamaLengkap() : user.getUsername());
            lblRoleTopbar.setText("Resepsionis");
        }
    }

    private void muatStatistik() {
        try {
            List<Pembayaran> semua = pembayaranDao.findAll();
            LocalDate hariIni = LocalDate.now();
            LocalDate kemarin = hariIni.minusDays(1);

            long menunggu = semua.stream()
                    .filter(p -> p.getStatusVerifikasi() == StatusPembayaran.MENUNGGU)
                    .count();

            long verifHariIni = semua.stream()
                    .filter(p -> p.getStatusVerifikasi() == StatusPembayaran.DITERIMA
                            && p.getWaktuVerifikasi() != null
                            && p.getWaktuVerifikasi().toLocalDate().equals(hariIni))
                    .count();

            long verifKemarin = semua.stream()
                    .filter(p -> p.getStatusVerifikasi() == StatusPembayaran.DITERIMA
                            && p.getWaktuVerifikasi() != null
                            && p.getWaktuVerifikasi().toLocalDate().equals(kemarin))
                    .count();

            BigDecimal totalDiterima = pembayaranDao.getTotalPendapatan();

            lblJumlahMenunggu.setText(String.valueOf(menunggu));
            lblSubMenunggu.setText(menunggu > 0 ? "↑ " + menunggu + " antrian aktif" : "Semua sudah terverifikasi");

            lblTerverifikasiHariIni.setText(String.valueOf(verifHariIni));
            long selisihVerif = verifHariIni - verifKemarin;
            lblSubTerverifikasi.setText(selisihVerif >= 0
                    ? "↑ " + selisihVerif + " dari kemarin"
                    : "↓ " + Math.abs(selisihVerif) + " dari kemarin");

            lblTotalDiterima.setText(formatNominalRingkas(totalDiterima));
            lblSubTotalDiterima.setText("↑ Terverifikasi masuk");
        } catch (Exception e) {
            tampilkanAlertError("Gagal memuat statistik pembayaran: " + e.getMessage());
        }
    }

    private String formatNominalRingkas(BigDecimal nominal) {
        if (nominal == null) {
            return "Rp 0";
        }
        long val = nominal.longValue();
        if (val >= 1_000_000) {
            double jt = val / 1_000_000.0;
            return String.format(localeId, "Rp %.1f jt", jt).replace(",0", "");
        }
        return rupiahFormat.format(nominal);
    }

    private void muatDaftarPembayaran() {
        semuaAntrian.clear();
        try {
            if (modeLihatSemua) {
                semuaAntrian.addAll(pembayaranDao.findAll());
            } else {
                semuaAntrian.addAll(pembayaranService.getAntrianVerifikasi());
            }
        } catch (Exception e) {
            tampilkanAlertError("Gagal memuat daftar pembayaran: " + e.getMessage());
        }
        renderTabelPembayaran(semuaAntrian);

        if (!semuaAntrian.isEmpty()) {
            if (pembayaranTerpilih != null) {
                Optional<Pembayaran> masihAda = semuaAntrian.stream()
                        .filter(p -> p.getIdPembayaran() == pembayaranTerpilih.getIdPembayaran())
                        .findFirst();
                tampilkanDetailPembayaran(masihAda.orElse(semuaAntrian.get(0)));
            } else {
                tampilkanDetailPembayaran(semuaAntrian.get(0));
            }
        } else {
            pembayaranTerpilih = null;
            kosongkanPanelDetail();
        }
    }

    private void renderTabelPembayaran(List<Pembayaran> daftar) {
        vboxDaftarPembayaran.getChildren().clear();

        if (daftar.isEmpty()) {
            lblKosongPembayaran.setVisible(true);
            lblKosongPembayaran.setManaged(true);
            return;
        }

        lblKosongPembayaran.setVisible(false);
        lblKosongPembayaran.setManaged(false);

        for (Pembayaran p : daftar) {
            vboxDaftarPembayaran.getChildren().add(buatBarisPembayaran(p));
        }
    }

    private GridPane buatBarisPembayaran(Pembayaran p) {
        GridPane row = new GridPane();
        row.setStyle("-fx-border-color: #F2ECE3; -fx-border-width: 0 0 1 0; -fx-padding: 12 10; -fx-cursor: hand;");

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(20.0);
        col1.setHalignment(javafx.geometry.HPos.CENTER);

        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(20.0);
        col2.setHalignment(javafx.geometry.HPos.CENTER);

        ColumnConstraints col3 = new ColumnConstraints();
        col3.setPercentWidth(14.0);
        col3.setHalignment(javafx.geometry.HPos.CENTER);

        ColumnConstraints col4 = new ColumnConstraints();
        col4.setPercentWidth(16.0);
        col4.setHalignment(javafx.geometry.HPos.CENTER);

        ColumnConstraints col5 = new ColumnConstraints();
        col5.setPercentWidth(13.0);
        col5.setHalignment(javafx.geometry.HPos.CENTER);

        ColumnConstraints col6 = new ColumnConstraints();
        col6.setPercentWidth(17.0);
        col6.setHalignment(javafx.geometry.HPos.CENTER);

        row.getColumnConstraints().addAll(col1, col2, col3, col4, col5, col6);
        row.getRowConstraints().add(new RowConstraints());

        String namaTamu = ambilNamaTamu(p);
        String infoReservasi = ambilInfoReservasiSingkat(p);
        String metodeTeks = formatMetodeTabel(p);
        String jumlahTeks = p.getJumlah() != null ? rupiahFormat.format(p.getJumlah()) : "Rp 0";

        Label lblTamu = new Label(namaTamu);
        lblTamu.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #3D332B;");

        Label lblReservasi = new Label(infoReservasi);
        lblReservasi.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #5C554D;");

        Label lblMetode = new Label(metodeTeks);
        lblMetode.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #3D332B;");

        Label lblJumlah = new Label(jumlahTeks);
        lblJumlah.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #3D332B;");

        Button btnLihat = new Button("Lihat");
        btnLihat.setStyle("-fx-background-color: transparent; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #5B3A28; -fx-cursor: hand; -fx-padding: 4 8;");
        Group iconMata = new Group();
        SVGPath mataLuar = new SVGPath();
        mataLuar.setContent("M2.18342 10.1972C1.6168 9.46108 1.3335 9.09301 1.3335 8.00008C1.3335 6.90715 1.6168 6.5391 2.18342 5.80297C3.3148 4.33312 5.21224 2.66675 8.00016 2.66675C10.7881 2.66675 12.6855 4.33312 13.8169 5.80297C14.3835 6.5391 14.6668 6.90715 14.6668 8.00008C14.6668 9.09301 14.3835 9.46108 13.8169 10.1972C12.6855 11.667 10.7881 13.3334 8.00016 13.3334C5.21224 13.3334 3.3148 11.667 2.18342 10.1972Z");
        mataLuar.setFill(javafx.scene.paint.Color.TRANSPARENT);
        mataLuar.setOpacity(0.5);
        mataLuar.setStroke(javafx.scene.paint.Color.web("#5B3A28"));
        mataLuar.setStrokeLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        SVGPath mataDalam = new SVGPath();
        mataDalam.setContent("M10 8C10 9.1046 9.1046 10 8 10C6.8954 10 6 9.1046 6 8C6 6.8954 6.8954 6 8 6C9.1046 6 10 6.8954 10 8Z");
        mataDalam.setFill(javafx.scene.paint.Color.TRANSPARENT);
        mataDalam.setStroke(javafx.scene.paint.Color.web("#5B3A28"));
        mataDalam.setStrokeLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        iconMata.getChildren().addAll(mataLuar, mataDalam);
        btnLihat.setGraphic(iconMata);
        btnLihat.setOnAction(e -> tampilkanDetailPembayaran(p));

        HBox boxAksi = new HBox(8.0);
        boxAksi.setAlignment(Pos.CENTER);

        if (p.getStatusVerifikasi() == StatusPembayaran.MENUNGGU) {
            Button btnTerima = new Button("Terima");
            btnTerima.setStyle("-fx-background-color: #E8F5E9; -fx-border-color: #A5D6A7; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 4 12; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: #2E7D32; -fx-cursor: hand;");
            btnTerima.setOnAction(e -> prosesTerimaPembayaran(p));

            Button btnTolak = new Button("Tolak");
            btnTolak.setStyle("-fx-background-color: #FBE9E7; -fx-border-color: #EF9A9A; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 4 12; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: #C62828; -fx-cursor: hand;");
            btnTolak.setOnAction(e -> prosesTolakPembayaran(p));

            boxAksi.getChildren().addAll(btnTerima, btnTolak);
        } else {
            boolean diterima = p.getStatusVerifikasi() == StatusPembayaran.DITERIMA;
            Label lblStatus = new Label(diterima ? "Diterima" : "Ditolak");
            lblStatus.setStyle(diterima
                    ? "-fx-background-color: #E8F5E9; -fx-text-fill: #2E7D32; -fx-background-radius: 6; -fx-padding: 4 12; -fx-font-size: 11.5px; -fx-font-weight: bold;"
                    : "-fx-background-color: #FBE9E7; -fx-text-fill: #C62828; -fx-background-radius: 6; -fx-padding: 4 12; -fx-font-size: 11.5px; -fx-font-weight: bold;");
            boxAksi.getChildren().add(lblStatus);
        }

        row.add(lblTamu, 0, 0);
        row.add(lblReservasi, 1, 0);
        row.add(lblMetode, 2, 0);
        row.add(lblJumlah, 3, 0);
        row.add(btnLihat, 4, 0);
        row.add(boxAksi, 5, 0);

        row.setOnMouseClicked(e -> tampilkanDetailPembayaran(p));
        return row;
    }

    private void tampilkanDetailPembayaran(Pembayaran p) {
        this.pembayaranTerpilih = p;
        if (p == null) {
            kosongkanPanelDetail();
            return;
        }

        String kodeReservasi = "RVS-" + p.getIdReservasi();
        String namaTipeKamar = "Deluxe";
        String nomorKamar = "-";
        String rentangTanggal = "-";

        try {
            Reservasi res = reservasiDao.findById(p.getIdReservasi());
            if (res.getKodeReservasi() != null) {
                kodeReservasi = res.getKodeReservasi();
            }
            if (res.getTanggalCheckin() != null && res.getTanggalCheckout() != null) {
                rentangTanggal = res.getTanggalCheckin().format(formatTanggalHari) + " – "
                        + res.getTanggalCheckout().format(formatTanggalPendek);
            }
            List<DetailReservasi> details = detailReservasiDao.findByIdReservasi(res.getIdReservasi());
            if (!details.isEmpty() && details.get(0).getIdKamar() != null) {
                Kamar kamar = kamarDao.findById(details.get(0).getIdKamar());
                nomorKamar = kamar.getNomorKamar();
                TipeKamar tipe = tipeKamarDao.findById(kamar.getIdTipeKamar());
                namaTipeKamar = tipe.getNamaTipe();
            }
        } catch (Exception ignored) {
        }

        lblJudulDetailTransfer.setText("Detail Transfer · " + kodeReservasi);
        lblInfoKamarDetail.setText(namaTipeKamar + " · Kamar " + nomorKamar);
        lblInfoTanggalDetail.setText(kodeReservasi + " · " + rentangTanggal);

        String namaPengirim = p.getNamaPengirim() != null && !p.getNamaPengirim().isBlank()
                ? p.getNamaPengirim()
                : ambilNamaTamu(p);
        lblDetailPengirim.setText(namaPengirim);

        String bank = p.getBankPengirim() != null && !p.getBankPengirim().isBlank() ? p.getBankPengirim() : "-";
        String rek = p.getRekeningPengirim() != null && !p.getRekeningPengirim().isBlank() ? p.getRekeningPengirim() : "";
        lblDetailBankAsal.setText(rek.isEmpty() ? bank : bank + " · " + rek);

        lblDetailRekeningTujuan.setText("Umah Hewika · " + (bank.equals("-") ? "BCA" : bank));
        lblDetailWaktu.setText(p.getWaktuTransfer() != null ? p.getWaktuTransfer().format(formatWaktuTransfer) : "-");
        lblDetailBerita.setText(p.getNoReferensi() != null && !p.getNoReferensi().isBlank() ? p.getNoReferensi() : kodeReservasi);
        lblDetailJumlah.setText(p.getJumlah() != null ? rupiahFormat.format(p.getJumlah()) : "Rp 0");

        muatGambarKamar(imgKamarDetail, "/com/umahhewika/images/kamar/" + namaTipeKamar.toLowerCase() + ".png");
        muatGambarBukti(p.getBuktiTransfer());

        boolean bisaVerifikasi = p.getStatusVerifikasi() == StatusPembayaran.MENUNGGU;
        btnTerimaDetail.setDisable(!bisaVerifikasi);
        btnTolakDetail.setDisable(!bisaVerifikasi);
    }

    private void kosongkanPanelDetail() {
        lblJudulDetailTransfer.setText("Detail Transfer");
        lblInfoKamarDetail.setText("-");
        lblInfoTanggalDetail.setText("-");
        lblDetailPengirim.setText("-");
        lblDetailBankAsal.setText("-");
        lblDetailRekeningTujuan.setText("-");
        lblDetailWaktu.setText("-");
        lblDetailBerita.setText("-");
        lblDetailJumlah.setText("Rp 0");
        imgBuktiTransfer.setImage(null);
        lblPlaceholderBukti.setVisible(true);
        btnTerimaDetail.setDisable(true);
        btnTolakDetail.setDisable(true);
    }

    private void muatGambarBukti(String pathBukti) {
        imgBuktiTransfer.setImage(null);
        lblPlaceholderBukti.setVisible(true);
        if (pathBukti == null || pathBukti.isBlank()) {
            return;
        }
        try {
            File fileLokal = new File(pathBukti);
            if (fileLokal.exists()) {
                imgBuktiTransfer.setImage(new Image(fileLokal.toURI().toString()));
                lblPlaceholderBukti.setVisible(false);
                return;
            }
            try (InputStream is = getClass().getResourceAsStream(pathBukti.startsWith("/") ? pathBukti : "/" + pathBukti)) {
                if (is != null) {
                    imgBuktiTransfer.setImage(new Image(is));
                    lblPlaceholderBukti.setVisible(false);
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void muatGambarKamar(ImageView imageView, String path) {
        try (InputStream is = getClass().getResourceAsStream(path)) {
            if (is != null) {
                imageView.setImage(new Image(is));
            }
        } catch (Exception ignored) {
        }
    }

    private String ambilNamaTamu(Pembayaran p) {
        try {
            Reservasi res = reservasiDao.findById(p.getIdReservasi());
            Tamu tamu = tamuDao.findById(res.getIdTamu());
            if (tamu.getNamaLengkap() != null && !tamu.getNamaLengkap().isBlank()) {
                return tamu.getNamaLengkap();
            }
        } catch (Exception ignored) {
        }
        if (p.getNamaPengirim() != null && !p.getNamaPengirim().isBlank()) {
            return p.getNamaPengirim();
        }
        return "Tamu #" + p.getIdReservasi();
    }

    private String ambilInfoReservasiSingkat(Pembayaran p) {
        String kode = "RVS-" + p.getIdReservasi();
        String namaTipe = "";
        try {
            Reservasi res = reservasiDao.findById(p.getIdReservasi());
            if (res.getKodeReservasi() != null) {
                kode = res.getKodeReservasi();
            }
            List<DetailReservasi> details = detailReservasiDao.findByIdReservasi(res.getIdReservasi());
            if (!details.isEmpty() && details.get(0).getIdKamar() != null) {
                Kamar kamar = kamarDao.findById(details.get(0).getIdKamar());
                TipeKamar tipe = tipeKamarDao.findById(kamar.getIdTipeKamar());
                namaTipe = " · " + tipe.getNamaTipe();
            }
        } catch (Exception ignored) {
        }
        return kode + namaTipe;
    }

    private String formatMetodeTabel(Pembayaran p) {
        if (p.getBankPengirim() != null && !p.getBankPengirim().isBlank()) {
            return p.getBankPengirim();
        }
        if (p.getMetode() != null) {
            return switch (p.getMetode()) {
                case QRIS -> "QRIS";
                case TRANSFER -> "Transfer";
                case TUNAI -> "Tunai";
            };
        }
        return "-";
    }

    private void prosesTerimaPembayaran(Pembayaran p) {
        if (p == null) {
            return;
        }
        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION,
                "Terima pembayaran sebesar " + rupiahFormat.format(p.getJumlah()) + " dari " + ambilNamaTamu(p) + "?",
                ButtonType.OK, ButtonType.CANCEL);
        konfirmasi.setHeaderText(null);
        Optional<ButtonType> hasil = konfirmasi.showAndWait();
        if (hasil.isPresent() && hasil.get() == ButtonType.OK) {
            try {
                if (Session.getUser() == null || Session.getUser().getIdUser() <= 0) {
                    tampilkanAlertError("Sesi resepsionis tidak valid. Silakan login ulang.");
                    return;
                }
                long idVerifikator = Session.getUser().getIdUser();
                pembayaranService.verifikasiPembayaran(p.getIdPembayaran(), StatusPembayaran.DITERIMA, idVerifikator, "Pembayaran valid dan terverifikasi");
                muatStatistik();
                muatDaftarPembayaran();
            } catch (Exception e) {
                tampilkanAlertError("Gagal memverifikasi pembayaran: " + e.getMessage());
            }
        }
    }

    private void prosesTolakPembayaran(Pembayaran p) {
        if (p == null) {
            return;
        }
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Tolak Pembayaran");
        dialog.setHeaderText(null);
        dialog.setContentText("Alasan penolakan:");
        Optional<String> alasan = dialog.showAndWait();
        if (alasan.isPresent()) {
            try {
                if (Session.getUser() == null || Session.getUser().getIdUser() <= 0) {
                    tampilkanAlertError("Sesi resepsionis tidak valid. Silakan login ulang.");
                    return;
                }
                long idVerifikator = Session.getUser().getIdUser();
                pembayaranService.verifikasiPembayaran(p.getIdPembayaran(), StatusPembayaran.DITOLAK, idVerifikator, alasan.get().trim());
                muatStatistik();
                muatDaftarPembayaran();
            } catch (Exception e) {
                tampilkanAlertError("Gagal menolak pembayaran: " + e.getMessage());
            }
        }
    }

    @FXML
    public void terimaPembayaranTerpilih(ActionEvent event) {
        prosesTerimaPembayaran(pembayaranTerpilih);
    }

    @FXML
    public void tolakPembayaranTerpilih(ActionEvent event) {
        prosesTolakPembayaran(pembayaranTerpilih);
    }

    @FXML
    public void filterDaftarPembayaran(KeyEvent event) {
        String kataKunci = tfCari.getText() != null ? tfCari.getText().trim().toLowerCase() : "";
        if (kataKunci.isEmpty()) {
            renderTabelPembayaran(semuaAntrian);
            return;
        }
        List<Pembayaran> tersaring = semuaAntrian.stream()
                .filter(p -> ambilNamaTamu(p).toLowerCase().contains(kataKunci)
                        || ambilInfoReservasiSingkat(p).toLowerCase().contains(kataKunci)
                        || formatMetodeTabel(p).toLowerCase().contains(kataKunci))
                .collect(Collectors.toList());
        renderTabelPembayaran(tersaring);
    }

    @FXML
    public void lihatSemuaPembayaran(ActionEvent event) {
        modeLihatSemua = !modeLihatSemua;
        btnLihatSemua.setText(modeLihatSemua ? "Menunggu Saja" : "Lihat Semua");
        muatDaftarPembayaran();
    }

    @FXML
    public void perbesarBukti(ActionEvent event) {
        if (pembayaranTerpilih == null && imgBuktiTransfer.getImage() == null) {
            tampilkanAlertError("Belum ada bukti transfer yang dipilih.");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/umahhewika/view/component/dialog-bukti-transfer.fxml"));
            Parent root = loader.load();
            DialogBuktiTransferController dialogCtrl = loader.getController();
            String kodeRes = lblJudulDetailTransfer != null ? lblJudulDetailTransfer.getText().replace("Detail Transfer · ", "") : null;
            String namaTamu = pembayaranTerpilih != null ? ambilNamaTamu(pembayaranTerpilih) : "-";
            dialogCtrl.setDataPembayaran(pembayaranTerpilih, kodeRes, namaTamu, imgBuktiTransfer.getImage());

            Stage popup = new Stage();
            popup.initModality(Modality.APPLICATION_MODAL);
            popup.setTitle("Bukti Transfer");
            popup.setScene(new Scene(root));
            popup.showAndWait();
        } catch (Exception e) {
            tampilkanAlertError("Gagal membuka pratinjau bukti transfer: " + e.getMessage());
        }
    }

    @FXML
    public void unduhBukti(ActionEvent event) {
        if (pembayaranTerpilih == null || pembayaranTerpilih.getBuktiTransfer() == null) {
            tampilkanAlertError("Tidak ada file bukti transfer untuk diunduh.");
            return;
        }
        File sumber = new File(pembayaranTerpilih.getBuktiTransfer());
        if (!sumber.exists()) {
            tampilkanAlertError("File bukti transfer tidak ditemukan di penyimpanan lokal.");
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setInitialFileName(sumber.getName());
        File tujuan = chooser.showSaveDialog(btnUnduhBukti.getScene().getWindow());
        if (tujuan != null) {
            try {
                Files.copy(sumber.toPath(), tujuan.toPath(), StandardCopyOption.REPLACE_EXISTING);
                Alert sukses = new Alert(Alert.AlertType.INFORMATION, "Bukti transfer berhasil disimpan.", ButtonType.OK);
                sukses.setHeaderText(null);
                sukses.showAndWait();
            } catch (Exception e) {
                tampilkanAlertError("Gagal mengunduh file: " + e.getMessage());
            }
        }
    }

    @FXML
    public void lihatMutasi(ActionEvent event) {
        modeLihatSemua = true;
        btnLihatSemua.setText("Menunggu Saja");
        muatDaftarPembayaran();
    }

    private void tampilkanAlertError(String pesan) {
        Alert alert = new Alert(Alert.AlertType.ERROR, pesan, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}