package com.umahhewika.service;

import com.umahhewika.dao.reservasi.PembayaranDao;
import com.umahhewika.dao.reservasi.ReservasiDao;
import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.reservasi.Pembayaran;
import com.umahhewika.model.reservasi.Reservasi;
import com.umahhewika.model.reservasi.enums.MetodePembayaran;
import com.umahhewika.model.reservasi.enums.StatusPembayaran;
import com.umahhewika.model.reservasi.enums.StatusReservasi;

import java.io.File;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;


public class PembayaranService {

    private final PembayaranDao pembayaranDao;
    private final ReservasiDao reservasiDao;

    // Ekstensi file bukti pembayaran yang diizinkan dan batas ukuran maksimal (5 MB)
    private static final Set<String> FORMAT_BUKTI_VALID = Set.of("jpg", "jpeg", "png", "pdf");
    private static final long UKURAN_MAKSIMAL_BYTES = 5L * 1024 * 1024;

    public PembayaranService() {
        this.pembayaranDao = new PembayaranDao();
        this.reservasiDao = new ReservasiDao();
    }

    public PembayaranService(PembayaranDao pembayaranDao, ReservasiDao reservasiDao) {
        this.pembayaranDao = pembayaranDao;
        this.reservasiDao = reservasiDao;
    }

    // ngitung tagihan dan pelunasan
    public BigDecimal hitungTotalSudahDibayar(long idReservasi) throws SQLException {
        List<Pembayaran> daftarPembayaran = pembayaranDao.findByIdReservasi(idReservasi);
        BigDecimal totalDiterima = BigDecimal.ZERO;
        for (Pembayaran p : daftarPembayaran) {
            if (p.getStatusVerifikasi() == StatusPembayaran.DITERIMA && p.getJumlah() != null) {
                totalDiterima = totalDiterima.add(p.getJumlah());
            }
        }
        return totalDiterima;
    }

//sisa tagihan
    public BigDecimal hitungSisaTagihan(long idReservasi) throws SQLException, DataTidakDitemukanException {
        Reservasi reservasi = reservasiDao.findById(idReservasi);
        BigDecimal totalHarga = reservasi.getTotalHarga() != null ? reservasi.getTotalHarga() : BigDecimal.ZERO;
        BigDecimal sudahDibayar = hitungTotalSudahDibayar(idReservasi);
        return totalHarga.subtract(sudahDibayar).max(BigDecimal.ZERO);
    }

//cek tagihan
    public boolean isLunas(long idReservasi) throws SQLException, DataTidakDitemukanException {
        return hitungSisaTagihan(idReservasi).compareTo(BigDecimal.ZERO) == 0;
    }

    //AJUKAN PEMBAYARAN (ONLINE / TUNAI)
    public Pembayaran ajukanPembayaranTransfer(long idReservasi, MetodePembayaran metode, BigDecimal jumlah,
                                               String namaPengirim, String bankPengirim, String rekeningPengirim,
                                               String noReferensi, String pathBuktiTransfer,
                                               LocalDateTime waktuTransfer)
            throws SQLException, DataTidakDitemukanException {

        Reservasi reservasi = reservasiDao.findById(idReservasi);
        validasiStatusReservasiBisaBayar(reservasi);

        if (metode == null || metode == MetodePembayaran.TUNAI) {
            throw new IllegalArgumentException("Metode pembayaran non-tunai harus TRANSFER atau QRIS.");
        }

        BigDecimal sisaTagihan = hitungSisaTagihan(idReservasi);
        if (sisaTagihan.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException("Tagihan reservasi ini sudah lunas.");
        }
        boolean adaMenunggu = pembayaranDao.findByIdReservasi(idReservasi).stream()
                .anyMatch(p -> p.getStatusVerifikasi() == StatusPembayaran.MENUNGGU);
        if (adaMenunggu) {
            throw new IllegalStateException("Masih ada bukti pembayaran yang menunggu verifikasi resepsionis.");
        }
        if (jumlah == null || jumlah.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Nominal pembayaran harus lebih dari 0.");
        }
        if (jumlah.compareTo(sisaTagihan) > 0) {
            throw new IllegalArgumentException("Nominal pembayaran melebihi sisa tagihan (" + sisaTagihan + ").");
        }

        // Validasi format file bukti transfer
        validasiFormatBukti(pathBuktiTransfer);

        Pembayaran pembayaran = new Pembayaran(
                idReservasi,
                metode,
                jumlah,
                namaPengirim,
                bankPengirim,
                rekeningPengirim,
                noReferensi,
                pathBuktiTransfer,
                waktuTransfer != null ? waktuTransfer : LocalDateTime.now(),
                StatusPembayaran.MENUNGGU
        );

        pembayaranDao.insert(pembayaran);

        // Ubah status reservasi menjadi MENUNGGU_VERIFIKASI agar masuk antrian resepsionis
        if (reservasi.getStatus() == StatusReservasi.MENUNGGU_PEMBAYARAN) {
            reservasiDao.updateStatus(idReservasi, StatusReservasi.MENUNGGU_VERIFIKASI);
        }

        return pembayaran;
    }

//lunas langsung
    public Pembayaran catatPelunasanPenuh(long idReservasi, MetodePembayaran metode,
                                          long idVerifikator, String catatan)
            throws SQLException, DataTidakDitemukanException {

        Reservasi reservasi = reservasiDao.findById(idReservasi);
        validasiStatusReservasiBisaBayar(reservasi);

        BigDecimal sisaTagihan = hitungSisaTagihan(idReservasi);
        if (sisaTagihan.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException("Tagihan reservasi ini sudah lunas.");
        }
        boolean adaMenunggu = pembayaranDao.findByIdReservasi(idReservasi).stream()
                .anyMatch(p -> p.getStatusVerifikasi() == StatusPembayaran.MENUNGGU);
        if (adaMenunggu) {
            throw new IllegalStateException("Masih ada bukti pembayaran yang menunggu verifikasi resepsionis.");
        }

        LocalDateTime sekarang = LocalDateTime.now();

        Pembayaran pembayaran = new Pembayaran();
        pembayaran.setIdReservasi(idReservasi);
        pembayaran.setIdVerifikator(idVerifikator);
        pembayaran.setMetode(metode != null ? metode : MetodePembayaran.TUNAI);
        pembayaran.setJumlah(sisaTagihan);
        pembayaran.setWaktuTransfer(sekarang);
        pembayaran.setStatusVerifikasi(StatusPembayaran.DITERIMA);
        pembayaran.setWaktuVerifikasi(sekarang);
        pembayaran.setCatatan(catatan != null ? catatan : "Pelunasan penuh");

        pembayaranDao.insert(pembayaran);
        pembayaranDao.verifikasi(pembayaran.getIdPembayaran(), StatusPembayaran.DITERIMA, idVerifikator, pembayaran.getCatatan());

        // Otomatis konfirmasi reservasi karena sudah lunas
        if (reservasi.getStatus() == StatusReservasi.MENUNGGU_PEMBAYARAN
                || reservasi.getStatus() == StatusReservasi.MENUNGGU_VERIFIKASI) {
            reservasiDao.updateStatus(idReservasi, StatusReservasi.DIKONFIRMASI);
        }

        return pembayaran;
    }

//verifikasi pembayaran
    public void verifikasiPembayaran(long idPembayaran, StatusPembayaran statusBaru,
                                     long idVerifikator, String catatan)
            throws SQLException, DataTidakDitemukanException {

        if (statusBaru != StatusPembayaran.DITERIMA && statusBaru != StatusPembayaran.DITOLAK) {
            throw new IllegalArgumentException("Status verifikasi harus DITERIMA atau DITOLAK.");
        }
        if (statusBaru == StatusPembayaran.DITOLAK && (catatan == null || catatan.isBlank())) {
            throw new IllegalArgumentException("Catatan wajib diisi jika pembayaran ditolak.");
        }

        Pembayaran pembayaran = pembayaranDao.findById(idPembayaran);
        if (pembayaran.getStatusVerifikasi() != StatusPembayaran.MENUNGGU) {
            throw new IllegalStateException("Pembayaran ini sudah diverifikasi sebelumnya.");
        }

        pembayaranDao.verifikasi(idPembayaran, statusBaru, idVerifikator, catatan);

        Reservasi reservasi = reservasiDao.findById(pembayaran.getIdReservasi());
        if (statusBaru == StatusPembayaran.DITERIMA) {
            if (isLunas(reservasi.getIdReservasi())
                    && (reservasi.getStatus() == StatusReservasi.MENUNGGU_PEMBAYARAN
                    || reservasi.getStatus() == StatusReservasi.MENUNGGU_VERIFIKASI)) {
                reservasiDao.updateStatus(reservasi.getIdReservasi(), StatusReservasi.DIKONFIRMASI);
            }
        } else {
            // Jika ditolak dan belum ada pembayaran lain yang menunggu, kembalikan ke MENUNGGU_PEMBAYARAN
            boolean masihAdaMenunggu = pembayaranDao.findByIdReservasi(reservasi.getIdReservasi()).stream()
                    .anyMatch(p -> p.getStatusVerifikasi() == StatusPembayaran.MENUNGGU);
            if (!masihAdaMenunggu && reservasi.getStatus() == StatusReservasi.MENUNGGU_VERIFIKASI) {
                reservasiDao.updateStatus(reservasi.getIdReservasi(), StatusReservasi.MENUNGGU_PEMBAYARAN);
            }
        }
    }

//validasi bukti bayar
    public void validasiFormatBukti(String pathFile) {
        if (pathFile == null || pathFile.isBlank()) {
            throw new IllegalArgumentException("Bukti pembayaran wajib diunggah.");
        }

        int titikTerakhir = pathFile.lastIndexOf('.');
        if (titikTerakhir == -1 || titikTerakhir == pathFile.length() - 1) {
            throw new IllegalArgumentException("Format file bukti tidak valid (harus JPG, JPEG, PNG, atau PDF).");
        }

        String ekstensi = pathFile.substring(titikTerakhir + 1).toLowerCase();
        if (!FORMAT_BUKTI_VALID.contains(ekstensi)) {
            throw new IllegalArgumentException(
                    "Format file ." + ekstensi + " tidak didukung. Gunakan format JPG, JPEG, PNG, atau PDF."
            );
        }

        // Cek ukuran file jika path merujuk ke file lokal yang eksis
        File file = new File(pathFile);
        if (file.exists() && file.isFile() && file.length() > UKURAN_MAKSIMAL_BYTES) {
            throw new IllegalArgumentException("Ukuran file bukti pembayaran maksimal 5 MB.");
        }
    }

    public boolean isFormatBuktiValid(String pathFile) {
        try {
            validasiFormatBukti(pathFile);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private void validasiStatusReservasiBisaBayar(Reservasi reservasi) {
        if (reservasi.getStatus() == StatusReservasi.DIBATALKAN
                || reservasi.getStatus() == StatusReservasi.DITOLAK
                || reservasi.getStatus() == StatusReservasi.CHECK_OUT) {
            throw new IllegalStateException(
                    "Pembayaran tidak dapat diproses untuk reservasi berstatus " + reservasi.getStatus().getDbValue() + "."
            );
        }
    }

    public List<Pembayaran> getRiwayatPembayaranReservasi(long idReservasi) throws SQLException {
        return pembayaranDao.findByIdReservasi(idReservasi);
    }

    public List<Pembayaran> getAntrianVerifikasi() throws SQLException {
        return pembayaranDao.findMenunggu();
    }
}