package com.umahhewika.controller.tamu;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import com.umahhewika.App;
import com.umahhewika.dao.kamar.KamarDao;
import com.umahhewika.dao.kamar.TipeKamarDao;
import com.umahhewika.model.kamar.Kamar;
import com.umahhewika.model.kamar.TipeKamar;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.util.Session;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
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

public class TamuDashboardController {

    private static long selectedTipeKamarId;
    private static LocalDate selectedCheckIn;
    private static LocalDate selectedCheckOut;
    private static int selectedJumlahTamu = 2;

    private final TipeKamarDao tipeKamarDao = new TipeKamarDao();
    private final KamarDao kamarDao = new KamarDao();

    private final Locale localeId = new Locale("id", "ID");
    private final NumberFormat formatRupiah = NumberFormat.getInstance(localeId);
    private final DateTimeFormatter formatTanggalTampil = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", localeId);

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
    private Button btnCariKamar;

    @FXML
    private Label lblPesanFilter;

    @FXML
    private GridPane gridTipeKamar;
    
    @FXML
    private HBox boxProfilUser;

    private List<TipeKamarItem> daftarHasilTampil = new ArrayList<>();

    public static long getSelectedTipeKamarId() {
        return selectedTipeKamarId;
    }

    public static LocalDate getSelectedCheckIn() {
        return selectedCheckIn;
    }

    public static LocalDate getSelectedCheckOut() {
        return selectedCheckOut;
    }

    public static int getSelectedJumlahTamu() {
        return selectedJumlahTamu;
    }

    @FXML
    public void initialize() {
        aktifkanMenuSidebar("cari-kamar");
        muatProfilTopBar();
        aturFilterTanggal();
        aturComboJumlahTamu();
        pasangHoverTombolUtama(btnCariKamar, "0 22 0 22", 14);

        if (searchField != null) {
            searchField.textProperty().addListener((obs, lama, baru) -> renderGridKartu(baru));
        }

        muatDataTipeKamar();

        if (boxProfilUser != null) {
            boxProfilUser.setOnMouseEntered(e -> boxProfilUser.setOpacity(0.8));
            boxProfilUser.setOnMouseExited(e -> boxProfilUser.setOpacity(1.0));
        }
    }

    @FXML
    private void handleBukaProfil() {
        try {
            App.setRoot("tamu/profil");
        } catch (Exception e1) {
            try {
                App.setRoot("tamu/profile");
            } catch (Exception e2) {
                e2.printStackTrace();
            }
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
        statusMemberLabel.setText("Member Regular");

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
            URL avatarUrl = getClass().getResource("/com/umahhewika/images/avatar-default.png");
            if (avatarUrl != null) {
                avatarImageView.setImage(new Image(avatarUrl.toExternalForm()));
                if (avatarInitialLabel != null) {
                    avatarInitialLabel.setVisible(false);
                }
            }
        }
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

        LocalDate besok = LocalDate.now().plusDays(1);
        dpCheckIn.setValue(besok);
        dpCheckOut.setValue(besok.plusDays(1));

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
            if (baru != null && (dpCheckOut.getValue() == null || !dpCheckOut.getValue().isAfter(baru))) {
                dpCheckOut.setValue(baru.plusDays(1));
            }
        });
    }

    private void rapikanDatePicker(DatePicker picker) {
        if (picker.getEditor() != null) {
            picker.getEditor().setStyle(
                    "-fx-background-color: transparent; -fx-border-color: transparent; -fx-padding: 0;"
                    + " -fx-min-height: 36px; -fx-pref-height: 36px; -fx-font-family: 'Montserrat';"
                    + " -fx-font-size: 13px; -fx-text-fill: #3D332B; -fx-cursor: hand;"
            );
            picker.getEditor().setOnMouseClicked(e -> picker.show());
        }
        Node arrowBtn = picker.lookup(".arrow-button");
        if (arrowBtn != null) {
            arrowBtn.setStyle("-fx-background-color: transparent; -fx-padding: 0 2 0 4; -fx-cursor: hand;");
        }
    }

    private void aturComboJumlahTamu() {
        cbJumlahTamu.getItems().setAll(1, 2, 3, 4, 5, 6);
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
        cbJumlahTamu.setValue(2);
    }

    @FXML
    private void handleCariKamar() {
        LocalDate checkIn = dpCheckIn.getValue();
        LocalDate checkOut = dpCheckOut.getValue();

        if (checkIn == null || checkOut == null) {
            tampilkanPesanFilter("Tanggal check-in dan check-out wajib dipilih.");
            return;
        }
        if (checkIn.isBefore(LocalDate.now())) {
            tampilkanPesanFilter("Tanggal check-in tidak boleh sebelum hari ini.");
            return;
        }
        if (!checkOut.isAfter(checkIn)) {
            tampilkanPesanFilter("Tanggal check-out harus minimal 1 malam setelah check-in.");
            return;
        }

        sembunyikanPesanFilter();
        muatDataTipeKamar();
    }

    private void muatDataTipeKamar() {
        LocalDate checkIn = dpCheckIn.getValue();
        LocalDate checkOut = dpCheckOut.getValue();
        int jumlahTamu = cbJumlahTamu.getValue() != null ? cbJumlahTamu.getValue() : 2;

        try {
            List<TipeKamar> semuaTipe = tipeKamarDao.findActive();
            List<TipeKamarItem> hasil = new ArrayList<>();

            for (TipeKamar tipe : semuaTipe) {
                if (tipe.getKapasitas() < jumlahTamu) {
                    continue;
                }

                List<Kamar> kamarTersedia = kamarDao.findTersediaByTipe(
                        tipe.getIdTipeKamar(),
                        checkIn,
                        checkOut
                );

                hasil.add(new TipeKamarItem(tipe, kamarTersedia));
            }

            this.daftarHasilTampil = hasil;
            String kataKunci = searchField != null ? searchField.getText() : "";
            renderGridKartu(kataKunci);

        } catch (SQLException e) {
            e.printStackTrace();
            tampilkanPesanFilter("Gagal memuat data kamar dari database. Periksa koneksi MySQL Anda.");
        }
    }

    private void renderGridKartu(String kataKunci) {
        gridTipeKamar.getChildren().clear();

        String query = kataKunci != null ? kataKunci.trim().toLowerCase() : "";
        List<TipeKamarItem> terfilter = daftarHasilTampil.stream()
                .filter(item -> {
                    if (query.isEmpty()) {
                        return true;
                    }
                    String nama = item.tipe.getNamaTipe() != null ? item.tipe.getNamaTipe().toLowerCase() : "";
                    String deskripsi = item.tipe.getDeskripsi() != null ? item.tipe.getDeskripsi().toLowerCase() : "";
                    return nama.contains(query) || deskripsi.contains(query);
                })
                .collect(Collectors.toList());

        if (terfilter.isEmpty()) {
            Label kosongLabel = new Label("Tidak ada tipe kamar yang sesuai dengan kriteria pencarian Anda.");
            kosongLabel.setStyle("-fx-font-family: 'Montserrat'; -fx-font-size: 14px; -fx-text-fill: #5C554D; -fx-padding: 24 0 24 0;");
            gridTipeKamar.add(kosongLabel, 0, 0, 2, 1);
            return;
        }

        int kolom = 0;
        int baris = 0;
        for (TipeKamarItem item : terfilter) {
            VBox kartu = buatKartuTipeKamar(item);
            GridPane.setHgrow(kartu, Priority.ALWAYS);
            gridTipeKamar.add(kartu, kolom, baris);

            kolom++;
            if (kolom == 2) {
                kolom = 0;
                baris++;
            }
        }
    }

    private VBox buatKartuTipeKamar(TipeKamarItem item) {
        TipeKamar tipe = item.tipe;
        List<Kamar> daftarTersedia = item.kamarTersedia;
        int sisaKamar = daftarTersedia.size();
        boolean tersedia = sisaKamar > 0;

        VBox card = new VBox(14.0);
        card.setMaxWidth(Double.MAX_VALUE);
        card.getStyleClass().add("room-card");
        card.setStyle("-fx-background-color: #FFFFFF; -fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(92,59,41,0.07), 18, 0, 0, 4);");
        card.setPadding(new Insets(12, 12, 16, 12));

        // 1. Area Gambar + Badge Status (Tinggi 270px agar kasur dan interior terlihat penuh)
        StackPane imagePane = new StackPane();
        imagePane.setAlignment(Pos.TOP_RIGHT);
        imagePane.setMinHeight(270.0);
        imagePane.setPrefHeight(270.0);
        imagePane.setMaxHeight(270.0);
        imagePane.setPadding(new Insets(12, 12, 0, 0));

        Rectangle clip = new Rectangle();
        clip.setArcWidth(16);
        clip.setArcHeight(16);
        clip.widthProperty().bind(imagePane.widthProperty());
        clip.heightProperty().bind(imagePane.heightProperty());
        imagePane.setClip(clip);

        URL imgUrl = resolveGambarUrl(tipe);
        if (imgUrl != null) {
            imagePane.setStyle(
                    "-fx-min-height: 270; -fx-pref-height: 270; -fx-max-height: 270;"
                    + " -fx-background-image: url('" + imgUrl.toExternalForm() + "');"
                    + " -fx-background-size: cover;"
                    + " -fx-background-position: center 65%;"
                    + " -fx-background-radius: 8;"
            );
        } else {
            imagePane.setStyle(
                    "-fx-min-height: 270; -fx-pref-height: 270; -fx-max-height: 270;"
                    + " -fx-background-color: #E6D7C3; -fx-background-radius: 8;"
            );
        }

        HBox badge = new HBox(6.0);
        badge.setAlignment(Pos.CENTER_LEFT);
        badge.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        badge.getStyleClass().addAll("badge", tersedia ? "badge-tersedia" : "badge-rusak");

        Region dot = new Region();
        dot.getStyleClass().add("badge-dot");

        Label badgeText = new Label(tersedia ? "Tersedia" : "Penuh");
        badgeText.setStyle("-fx-text-fill: inherit; -fx-font-weight: 600; -fx-font-size: 12px;");
        badge.getChildren().addAll(dot, badgeText);
        imagePane.getChildren().add(badge);

        // 2. Body Kartu
        VBox body = new VBox(8.0);
        body.setPadding(new Insets(0, 4, 0, 4));

        // Baris Judul + SVG Tersedia & Jumlah Sisa Kamar
        HBox titleRow = new HBox(8.0);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        String namaTipeRaw = tipe.getNamaTipe() != null ? tipe.getNamaTipe().trim() : "Kamar";
        String judulTampil = namaTipeRaw.toLowerCase().startsWith("kamar") ? namaTipeRaw : "Kamar " + namaTipeRaw;
        Label titleLabel = new Label(judulTampil);
        titleLabel.getStyleClass().add("room-card-title");
        titleLabel.setStyle("-fx-font-weight: 700;");

        Region titleSpacer = new Region();
        HBox.setHgrow(titleSpacer, Priority.ALWAYS);

        HBox sisaBox = new HBox(6.0);
        sisaBox.setAlignment(Pos.CENTER_LEFT);

        Pane tersediaIcon = buatIconTersedia(tersedia ? "#4E7A4A" : "#C5221F");

        Label sisaLabel = new Label(tersedia ? "Tersedia " + sisaKamar + " kamar" : "Habis dipesan");
        sisaLabel.setStyle("-fx-font-family: 'Montserrat'; -fx-font-size: 12px; -fx-font-weight: 600; -fx-text-fill: "
                + (tersedia ? "#4E7A4A;" : "#C5221F;"));

        sisaBox.getChildren().addAll(tersediaIcon, sisaLabel);
        titleRow.getChildren().addAll(titleLabel, titleSpacer, sisaBox);

        // Daftar Nomor Kamar yang Tersedia
        String teksNomorKamar;
        if (tersedia) {
            String gabunganNomor = daftarTersedia.stream()
                    .map(Kamar::getNomorKamar)
                    .collect(Collectors.joining(", "));
            teksNomorKamar = "Tersedia: " + gabunganNomor;
        } else {
            teksNomorKamar = "Tidak ada nomor kamar kosong pada tanggal ini";
        }
        Label nomorKamarLabel = new Label(teksNomorKamar);
        nomorKamarLabel.getStyleClass().add("room-card-meta");
        nomorKamarLabel.setWrapText(true);

        // Ringkasan Deskripsi
        String deskripsi = (tipe.getDeskripsi() != null && !tipe.getDeskripsi().isBlank())
                ? tipe.getDeskripsi()
                : "Kamar nyaman bernuansa tradisional Bali di jantung Ubud";
        Label deskripsiLabel = new Label(deskripsi);
        deskripsiLabel.getStyleClass().add("room-card-meta");
        deskripsiLabel.setWrapText(true);

        // Baris Meta Ikon: Kapasitas Tamu & Tipe Kasur
        HBox metaRow = new HBox(16.0);
        metaRow.setAlignment(Pos.CENTER_LEFT);

        HBox tamuMeta = new HBox(6.0);
        tamuMeta.setAlignment(Pos.CENTER_LEFT);
        Pane personIcon = buatIconTamu();
        Label tamuMetaLabel = new Label(tipe.getKapasitas() + " Tamu");
        tamuMetaLabel.setStyle("-fx-font-family: 'Montserrat'; -fx-font-size: 12px; -fx-text-fill: #3D332B;");
        tamuMeta.getChildren().addAll(personIcon, tamuMetaLabel);

        HBox bedMeta = new HBox(6.0);
        bedMeta.setAlignment(Pos.CENTER_LEFT);
        Pane bedIcon = buatIconKasur();
        Label bedMetaLabel = new Label(resolveInfoKasur(tipe));
        bedMetaLabel.setStyle("-fx-font-family: 'Montserrat'; -fx-font-size: 12px; -fx-text-fill: #3D332B;");
        bedMeta.getChildren().addAll(bedIcon, bedMetaLabel);

        metaRow.getChildren().addAll(tamuMeta, bedMeta);

        // Baris Harga + Tombol Pesan Sekarang
        HBox footerRow = new HBox(8.0);
        footerRow.setAlignment(Pos.CENTER_LEFT);
        footerRow.setPadding(new Insets(6, 0, 0, 0));

        HBox priceBox = new HBox(4.0);
        priceBox.setAlignment(Pos.BASELINE_LEFT);

        BigDecimal harga = tipe.getHargaDasar() != null ? tipe.getHargaDasar() : BigDecimal.ZERO;
        String hargaFormatted = "Rp " + formatRupiah.format(harga);
        Label priceLabel = new Label(hargaFormatted);
        priceLabel.getStyleClass().add("room-card-price");
        priceLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: 700; -fx-text-fill: #5B3A28;");

        Label unitLabel = new Label("/ malam");
        unitLabel.getStyleClass().add("room-card-unit");

        priceBox.getChildren().addAll(priceLabel, unitLabel);

        Region footerSpacer = new Region();
        HBox.setHgrow(footerSpacer, Priority.ALWAYS);

        Button btnPesan = new Button(tersedia ? "Pesan Sekarang" : "Lihat Detail");
        btnPesan.setMinHeight(40.0);
        btnPesan.setPrefHeight(40.0);
        btnPesan.getStyleClass().add("btn-primary");
        pasangHoverTombolUtama(btnPesan, "0 20 0 20", 13);
        btnPesan.setOnAction(e -> bukaDetailKamar(tipe));

        footerRow.getChildren().addAll(priceBox, footerSpacer, btnPesan);

        body.getChildren().addAll(titleRow, nomorKamarLabel, deskripsiLabel, metaRow, footerRow);
        card.getChildren().addAll(imagePane, body);

        card.setOnMouseClicked(e -> bukaDetailKamar(tipe));

        return card;
    }

    private Pane buatIconTersedia(String strokeHex) {
        Pane pane = new Pane();
        pane.setMinSize(15, 15);
        pane.setPrefSize(15, 15);
        pane.setMaxSize(15, 15);

        SVGPath p1 = buatPath(
                "M0.5 7.3026C0.5 5.77699 0.5 5.01419 0.846133 4.38183C1.19227 3.74947 1.82463 3.35701 3.08935 2.57209L4.42269 1.74458C5.75959 0.91486 6.42807 0.5 7.16667 0.5C7.90527 0.5 8.57373 0.91486 9.91067 1.74458L11.244 2.57208C12.5087 3.35701 13.1411 3.74947 13.4872 4.38183C13.8333 5.01419 13.8333 5.77699 13.8333 7.3026V8.31667C13.8333 10.9172 13.8333 12.2175 13.0523 13.0254C12.2713 13.8333 11.0141 13.8333 8.5 13.8333H5.83333C3.31917 13.8333 2.0621 13.8333 1.28105 13.0254C0.5 12.2175 0.5 10.9172 0.5 8.31667V7.3026Z",
                strokeHex, 1.0, 1.0
        );
        SVGPath p2 = buatPath(
                "M5.16675 9.83334C5.73367 10.2535 6.42315 10.5 7.16675 10.5C7.91035 10.5 8.59981 10.2535 9.16675 9.83334",
                strokeHex, 1.0, 1.0
        );

        pane.getChildren().addAll(p1, p2);
        return pane;
    }

    private Pane buatIconTamu() {
        Pane pane = new Pane();
        pane.setMinSize(16, 16);
        pane.setPrefSize(16, 16);
        pane.setMaxSize(16, 16);

        SVGPath p1 = buatPath(
                "M8.66659 3.99998C8.66659 5.47274 7.47268 6.66665 5.99992 6.66665C4.52716 6.66665 3.33325 5.47274 3.33325 3.99998C3.33325 2.52722 4.52716 1.33331 5.99992 1.33331C7.47268 1.33331 8.66659 2.52722 8.66659 3.99998Z",
                "#8B6F4E", 1.0, 1.0
        );
        SVGPath p2 = buatPath(
                "M8.38916 2.81429C8.75336 2.32039 9.33923 2 9.99996 2C11.1046 2 12 2.89543 12 4C12 5.10457 11.1046 6 9.99996 6C9.33923 6 8.75336 5.67961 8.38916 5.18571",
                "#8B6F4E", 1.0, 0.5
        );
        SVGPath p3 = buatPath(
                "M10.6666 11.3333C10.6666 12.8061 8.57725 14 5.99992 14C3.42259 14 1.33325 12.8061 1.33325 11.3333C1.33325 9.86053 3.42259 8.66663 5.99992 8.66663C8.57725 8.66663 10.6666 9.86053 10.6666 11.3333Z",
                "#8B6F4E", 1.0, 1.0
        );
        SVGPath p4 = buatPath(
                "M12 9.33331C13.1695 9.58978 14 10.2392 14 11C14 11.6862 13.3242 12.2819 12.3333 12.5802",
                "#8B6F4E", 1.0, 0.5
        );

        pane.getChildren().addAll(p1, p2, p3, p4);
        return pane;
    }

    private Pane buatIconKasur() {
        Pane pane = new Pane();
        pane.setMinSize(16, 16);
        pane.setPrefSize(16, 16);
        pane.setMaxSize(16, 16);

        SVGPath p1 = buatPath(
                "M12.6666 13.3334V12.3334M3.33325 13.3334V12.3334",
                "#8B6F4E", 1.0, 0.5
        );
        SVGPath p2 = buatPath(
                "M1.33325 10C1.33325 9.37873 1.33325 9.06813 1.43475 8.82307C1.57007 8.4964 1.82964 8.2368 2.15634 8.10147C2.40137 8 2.712 8 3.33325 8H12.6666C13.2879 8 13.5985 8 13.8435 8.10147C14.1702 8.2368 14.4298 8.4964 14.5651 8.82307C14.6666 9.06813 14.6666 9.37873 14.6666 10C14.6666 10.6213 14.6666 10.9319 14.5651 11.1769C14.4298 11.5036 14.1702 11.7632 13.8435 11.8985C13.5985 12 13.2879 12 12.6666 12H3.33325C2.712 12 2.40137 12 2.15634 11.8985C1.82964 11.7632 1.57007 11.5036 1.43475 11.1769C1.33325 10.9319 1.33325 10.6213 1.33325 10Z",
                "#8B6F4E", 1.0, 1.0
        );
        SVGPath p3 = buatPath(
                "M14 8.00002C14 5.48586 14 4.22879 13.2189 3.44773C12.4379 2.66669 11.1808 2.66669 8.66667 2.66669H7.33333C4.81917 2.66669 3.5621 2.66669 2.78105 3.44773C2 4.22879 2 5.48586 2 8.00002",
                "#8B6F4E", 1.0, 1.0
        );
        SVGPath p4 = buatPath(
                "M12.3332 8.00004V7.00004C12.3332 5.74296 12.3332 5.11442 11.9426 4.7239C11.5521 4.33337 10.9236 4.33337 9.6665 4.33337H6.33317C5.07609 4.33337 4.44755 4.33337 4.05703 4.7239C3.6665 5.11442 3.6665 5.74296 3.6665 7.00004V8.00004M7.99984 4.66671V8.00004",
                "#8B6F4E", 1.0, 0.5
        );

        pane.getChildren().addAll(p1, p2, p3, p4);
        return pane;
    }

    private SVGPath buatPath(String content, String strokeHex, double strokeWidth, double opacity) {
        SVGPath svg = new SVGPath();
        svg.setContent(content);
        svg.setFill(Color.TRANSPARENT);
        svg.setStroke(Color.web(strokeHex));
        svg.setStrokeLineCap(StrokeLineCap.ROUND);
        svg.setStrokeWidth(strokeWidth);
        svg.setOpacity(opacity);
        return svg;
    }

    private void pasangHoverTombolUtama(Button btn, String padding, int fontSize) {
        if (btn == null) {
            return;
        }
        String baseStyle = "-fx-background-color: #5B3A28; -fx-text-fill: #FFFFFF;"
                + " -fx-font-family: 'Montserrat'; -fx-font-size: " + fontSize + "px;"
                + " -fx-font-weight: 600; -fx-background-radius: 8; -fx-padding: " + padding + "; -fx-cursor: hand;";
        String hoverStyle = "-fx-background-color: #472B1D; -fx-text-fill: #FFFFFF;"
                + " -fx-font-family: 'Montserrat'; -fx-font-size: " + fontSize + "px;"
                + " -fx-font-weight: 600; -fx-background-radius: 8; -fx-padding: " + padding + "; -fx-cursor: hand;";
        btn.setStyle(baseStyle);
        btn.setOnMouseEntered(e -> btn.setStyle(hoverStyle));
        btn.setOnMouseExited(e -> btn.setStyle(baseStyle));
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

    private void bukaDetailKamar(TipeKamar tipe) {
        selectedTipeKamarId = tipe.getIdTipeKamar();
        selectedCheckIn = dpCheckIn.getValue();
        selectedCheckOut = dpCheckOut.getValue();
        selectedJumlahTamu = cbJumlahTamu.getValue() != null ? cbJumlahTamu.getValue() : 2;

        try {
            App.setRoot("tamu/detail-kamar");
        } catch (Exception e) {
            e.printStackTrace();
            tampilkanPesanFilter("Gagal membuka halaman Detail Kamar.");
        }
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
            kandidat.add("/com/umahhewika/images/tipe_kamar/" + foto);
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

        String[] folder = {
            "/com/umahhewika/images/kamar/",
            "/com/umahhewika/images/rooms/",
            "/com/umahhewika/images/tipe_kamar/",
            "/com/umahhewika/images/"
        };
        String[] polaNama = {kunci, "kamar_" + kunci, "kamar-" + kunci};
        String[] ekstensi = {".png", ".jpg", ".jpeg"};

        for (String f : folder) {
            for (String p : polaNama) {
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

    private void tampilkanPesanFilter(String pesan) {
        lblPesanFilter.setText(pesan);
        lblPesanFilter.setVisible(true);
        lblPesanFilter.setManaged(true);
    }

    private void sembunyikanPesanFilter() {
        lblPesanFilter.setVisible(false);
        lblPesanFilter.setManaged(false);
        lblPesanFilter.setText("");
    }

    private static class TipeKamarItem {
        final TipeKamar tipe;
        final List<Kamar> kamarTersedia;

        TipeKamarItem(TipeKamar tipe, List<Kamar> kamarTersedia) {
            this.tipe = tipe;
            this.kamarTersedia = kamarTersedia;
        }
    }
}