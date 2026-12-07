package com.umahhewika.controller.resepsionis;

import com.umahhewika.model.reservasi.Pembayaran;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DialogBuktiTransferController {

    @FXML private Label lblDialogJudul;
    @FXML private Label lblDialogSubjudul;
    @FXML private Button btnTutupDialog;

    @FXML private ImageView imgBuktiFull;
    @FXML private Label lblDialogKosong;

    @FXML private Label lblDialogInfoWaktu;
    @FXML private Button btnDialogUnduh;
    @FXML private Button btnDialogSelesai;

    private Pembayaran pembayaran;
    private String kodeReservasi;
    private String namaPengirim;

    private final Locale localeId = Locale.of("id", "ID");
    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(localeId);
    private final DateTimeFormatter formatWaktuTransfer = DateTimeFormatter.ofPattern("d MMM yyyy, HH.mm", localeId);

    @FXML
    public void initialize() {
        rupiahFormat.setMaximumFractionDigits(0);

        if (btnTutupDialog != null) {
            btnTutupDialog.setOnAction(this::tutupDialog);
        }
        if (btnDialogSelesai != null) {
            btnDialogSelesai.setOnAction(this::tutupDialog);
        }
        if (btnDialogUnduh != null) {
            btnDialogUnduh.setOnAction(this::unduhBukti);
        }
    }

    public void setDataPembayaran(Pembayaran pembayaran, String kodeReservasi, String namaPengirim, Image gambarBukti) {
        this.pembayaran = pembayaran;
        this.kodeReservasi = (kodeReservasi != null && !kodeReservasi.isBlank())
                ? kodeReservasi
                : (pembayaran != null ? "RVS-" + pembayaran.getIdReservasi() : "-");
        this.namaPengirim = (namaPengirim != null && !namaPengirim.isBlank())
                ? namaPengirim
                : (pembayaran != null && pembayaran.getNamaPengirim() != null ? pembayaran.getNamaPengirim() : "Tamu");

        lblDialogJudul.setText("Bukti Transfer · " + this.kodeReservasi);

        String nominalTeks = (pembayaran != null && pembayaran.getJumlah() != null)
                ? rupiahFormat.format(pembayaran.getJumlah())
                : "Rp 0";
        lblDialogSubjudul.setText(this.namaPengirim + " · " + nominalTeks);

        String bank = (pembayaran != null && pembayaran.getBankPengirim() != null && !pembayaran.getBankPengirim().isBlank())
                ? pembayaran.getBankPengirim()
                : "Transfer";
        String waktu = (pembayaran != null && pembayaran.getWaktuTransfer() != null)
                ? pembayaran.getWaktuTransfer().format(formatWaktuTransfer)
                : "-";
        lblDialogInfoWaktu.setText(bank + " · " + waktu);

        if (gambarBukti != null) {
            imgBuktiFull.setImage(gambarBukti);
            imgBuktiFull.setVisible(true);
            imgBuktiFull.setManaged(true);
            lblDialogKosong.setVisible(false);
            lblDialogKosong.setManaged(false);
        } else if (pembayaran != null) {
            muatGambarDariPath(pembayaran.getBuktiTransfer());
        } else {
            tampilkanPlaceholderKosong();
        }
    }

    private void muatGambarDariPath(String pathBukti) {
        if (pathBukti == null || pathBukti.isBlank()) {
            tampilkanPlaceholderKosong();
            return;
        }
        try {
            File fileLokal = new File(pathBukti);
            if (fileLokal.exists()) {
                imgBuktiFull.setImage(new Image(fileLokal.toURI().toString()));
                imgBuktiFull.setVisible(true);
                imgBuktiFull.setManaged(true);
                lblDialogKosong.setVisible(false);
                lblDialogKosong.setManaged(false);
                return;
            }
            try (InputStream is = getClass().getResourceAsStream(pathBukti.startsWith("/") ? pathBukti : "/" + pathBukti)) {
                if (is != null) {
                    imgBuktiFull.setImage(new Image(is));
                    imgBuktiFull.setVisible(true);
                    imgBuktiFull.setManaged(true);
                    lblDialogKosong.setVisible(false);
                    lblDialogKosong.setManaged(false);
                    return;
                }
            }
        } catch (Exception ignored) {
        }
        tampilkanPlaceholderKosong();
    }

    private void tampilkanPlaceholderKosong() {
        imgBuktiFull.setImage(null);
        imgBuktiFull.setVisible(false);
        imgBuktiFull.setManaged(false);
        lblDialogKosong.setVisible(true);
        lblDialogKosong.setManaged(true);
    }

    @FXML
    public void unduhBukti(ActionEvent event) {
        if (pembayaran == null || pembayaran.getBuktiTransfer() == null || pembayaran.getBuktiTransfer().isBlank()) {
            tampilkanAlert(Alert.AlertType.ERROR, "Tidak ada file bukti transfer untuk diunduh.");
            return;
        }
        File sumber = new File(pembayaran.getBuktiTransfer());
        if (!sumber.exists()) {
            tampilkanAlert(Alert.AlertType.ERROR, "File bukti transfer tidak ditemukan di penyimpanan lokal.");
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Simpan Bukti Transfer");
        chooser.setInitialFileName(sumber.getName());
        File tujuan = chooser.showSaveDialog(btnDialogUnduh.getScene().getWindow());
        if (tujuan != null) {
            try {
                Files.copy(sumber.toPath(), tujuan.toPath(), StandardCopyOption.REPLACE_EXISTING);
                tampilkanAlert(Alert.AlertType.INFORMATION, "Bukti transfer berhasil disimpan.");
            } catch (Exception e) {
                tampilkanAlert(Alert.AlertType.ERROR, "Gagal mengunduh file: " + e.getMessage());
            }
        }
    }

    @FXML
    public void tutupDialog(ActionEvent event) {
        if (btnTutupDialog != null && btnTutupDialog.getScene() != null) {
            Stage stage = (Stage) btnTutupDialog.getScene().getWindow();
            stage.close();
        }
    }

    private void tampilkanAlert(Alert.AlertType tipe, String pesan) {
        Alert alert = new Alert(tipe, pesan, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}