package com.umahhewika.service;

import com.umahhewika.dao.kamar.KamarDao;
import com.umahhewika.dao.reservasi.DetailReservasiDao;
import com.umahhewika.dao.reservasi.ReservasiDao;
import com.umahhewika.exception.CheckInBelumDilakukanException;
import com.umahhewika.exception.CheckInTidakValidException;
import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.exception.KamarTidakSiapException;
import com.umahhewika.model.kamar.Kamar;
import com.umahhewika.model.kamar.enums.StatusKamar;
import com.umahhewika.model.reservasi.DetailReservasi;
import com.umahhewika.model.reservasi.Reservasi;
import com.umahhewika.model.reservasi.enums.StatusReservasi;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class CheckInService {

    // Aturan jam operasional hotel Umah Hewika
    public static final LocalTime JAM_STANDAR_CHECKIN = LocalTime.of(14, 0);         // 14:00
    public static final LocalTime JAM_TOLERANSI_EARLY_CHECKIN = LocalTime.of(12, 0); // 12:00
    public static final LocalTime JAM_STANDAR_CHECKOUT = LocalTime.of(12, 0);        // 12:00
    public static final LocalTime JAM_TOLERANSI_LATE_CHECKOUT = LocalTime.of(12, 30); // 12:30
    public static final BigDecimal PERSEN_DENDA_LATE_CHECKOUT = new BigDecimal("0.25"); // 25%

    private final ReservasiDao reservasiDao;
    private final DetailReservasiDao detailReservasiDao;
    private final KamarDao kamarDao;

    public CheckInService() {
        this.reservasiDao = new ReservasiDao();
        this.detailReservasiDao = new DetailReservasiDao();
        this.kamarDao = new KamarDao();
    }

    public CheckInService(ReservasiDao reservasiDao, DetailReservasiDao detailReservasiDao, KamarDao kamarDao) {
        this.reservasiDao = reservasiDao;
        this.detailReservasiDao = detailReservasiDao;
        this.kamarDao = kamarDao;
    }

    /**
     * Memproses Check-In berdasarkan ID Reservasi.
     */
    public Reservasi prosesCheckIn(long idReservasi)
            throws DataTidakDitemukanException, CheckInTidakValidException, KamarTidakSiapException {
        try {
            Reservasi reservasi = reservasiDao.findById(idReservasi);
            return eksekusiCheckIn(reservasi);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memproses check-in: " + e.getMessage(), e);
        }
    }

    /**
     * Memproses Check-In berdasarkan Kode Reservasi (misal: "RSV-20261206-001").
     */
    public Reservasi prosesCheckInByKode(String kodeReservasi)
            throws DataTidakDitemukanException, CheckInTidakValidException, KamarTidakSiapException {
        try {
            Reservasi reservasi = reservasiDao.findByKode(kodeReservasi);
            return eksekusiCheckIn(reservasi);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memproses check-in kode " + kodeReservasi + ": " + e.getMessage(), e);
        }
    }

    private Reservasi eksekusiCheckIn(Reservasi reservasi)
            throws SQLException, DataTidakDitemukanException, CheckInTidakValidException, KamarTidakSiapException {
        validasiBisaCheckIn(reservasi, LocalDate.now(), LocalTime.now());

        List<DetailReservasi> daftarDetail = detailReservasiDao.findByIdReservasi(reservasi.getIdReservasi());
        if (daftarDetail.isEmpty()) {
            throw new CheckInTidakValidException("Detail kamar pada reservasi ini belum tersedia.");
        }

        // Pastikan setiap detail reservasi memiliki id_kamar; jika masih null, assign otomatis
        for (DetailReservasi detail : daftarDetail) {
            Long idKamar = detail.getIdKamar();
            if (idKamar == null || idKamar <= 0) {
                List<Kamar> tersedia = kamarDao.findTersedia(
                        reservasi.getTanggalCheckin(),
                        reservasi.getTanggalCheckout()
                );
                if (tersedia.isEmpty()) {
                    throw new KamarTidakSiapException("Tidak ada kamar kosong yang tersedia untuk check-in.");
                }
                idKamar = tersedia.get(0).getIdKamar();
                detail.setIdKamar(idKamar);
                detailReservasiDao.assignKamar(detail.getIdDetailReservasi(), idKamar);
            } else {
                // Pastikan kamar yang ditetapkan benar-benar dalam status TERSEDIA
                Kamar kamar = kamarDao.findById(idKamar);
                if (kamar.getStatus() != StatusKamar.TERSEDIA) {
                    throw new KamarTidakSiapException(
                            "Kamar " + kamar.getNomorKamar() + " saat ini berstatus "
                                    + kamar.getStatus().getDbValue() + " dan belum siap digunakan."
                    );
                }
            }

            // Ubah status fisik kamar menjadi TERISI
            kamarDao.updateStatus(idKamar, StatusKamar.TERISI);
        }

        // Ubah status reservasi menjadi CHECK_IN
        reservasi.setStatus(StatusReservasi.CHECK_IN);
        reservasiDao.updateStatus(reservasi.getIdReservasi(), StatusReservasi.CHECK_IN);

        return reservasi;
    }

    /**
     * Memproses Check-Out tamu berdasarkan ID Reservasi.
     * - Menghitung denda keterlambatan jika melewati batas waktu check-out.
     * - Mengubah status reservasi menjadi CHECK_OUT.
     * - Menandai kamar terkait menjadi PERLU_DIBERSIHKAN agar masuk antrian housekeeping.
     */
    public Reservasi prosesCheckOut(long idReservasi)
            throws DataTidakDitemukanException, CheckInBelumDilakukanException {
        try {
            Reservasi reservasi = reservasiDao.findById(idReservasi);

            if (reservasi.getStatus() != StatusReservasi.CHECK_IN) {
                throw new CheckInBelumDilakukanException(
                        "Check-out ditolak: status reservasi saat ini adalah " + reservasi.getStatus().getDbValue()
                                + " (harus check_in)."
                );
            }

            List<DetailReservasi> daftarDetail = detailReservasiDao.findByIdReservasi(idReservasi);

            // Hitung denda keterlambatan jika ada
            BigDecimal denda = hitungDendaKeterlambatan(reservasi, daftarDetail, LocalDate.now(), LocalTime.now());
            if (denda.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal totalBaru = reservasi.getTotalHarga().add(denda);
                reservasi.setTotalHarga(totalBaru);
                reservasi.setStatus(StatusReservasi.CHECK_OUT);
                reservasiDao.update(reservasi);
            } else {
                reservasi.setStatus(StatusReservasi.CHECK_OUT);
                reservasiDao.updateStatus(idReservasi, StatusReservasi.CHECK_OUT);
            }

            // Tandai seluruh kamar yang baru ditinggalkan menjadi PERLU_DIBERSIHKAN (alur housekeeping)
            for (DetailReservasi detail : daftarDetail) {
                if (detail.getIdKamar() != null && detail.getIdKamar() > 0) {
                    kamarDao.updateStatus(detail.getIdKamar(), StatusKamar.PERLU_DIBERSIHKAN);
                }
            }

            return reservasi;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memproses check-out: " + e.getMessage(), e);
        }
    }

    /**
     * Validasi aturan sebelum tamu diizinkan Check-In.
     */
    public void validasiBisaCheckIn(Reservasi reservasi, LocalDate tanggalSekarang, LocalTime waktuSekarang)
            throws CheckInTidakValidException {
        if (reservasi.getStatus() != StatusReservasi.DIKONFIRMASI) {
            throw new CheckInTidakValidException(
                    "Check-in ditolak: status reservasi saat ini adalah " + reservasi.getStatus().getDbValue()
                            + " (harus dikonfirmasi)."
            );
        }

        if (tanggalSekarang.isBefore(reservasi.getTanggalCheckin())) {
            throw new CheckInTidakValidException(
                    "Check-in belum dapat dilakukan sebelum tanggal " + reservasi.getTanggalCheckin() + "."
            );
        }

        if (!tanggalSekarang.isBefore(reservasi.getTanggalCheckout())) {
            throw new CheckInTidakValidException(
                    "Reservasi sudah melewati tanggal check-out (" + reservasi.getTanggalCheckout() + ")."
            );
        }
    }

    /**
     * Menghitung denda keterlambatan check-out:
     * - Lewat hari dari tanggal_checkout: dikenakan tarif penuh per malam dikali jumlah hari terlambat.
     * - Di hari check-out tetapi lewat jam 12:30: dikenakan denda 25% dari tarif per malam.
     */
    public BigDecimal hitungDendaKeterlambatan(Reservasi reservasi, List<DetailReservasi> daftarDetail,
                                               LocalDate tanggalAktual, LocalTime waktuAktual) {

        BigDecimal tarifPerMalam = hitungTotalTarifPerMalam(reservasi, daftarDetail);

        if (tanggalAktual.isAfter(reservasi.getTanggalCheckout())) {
            long hariTerlambat = ChronoUnit.DAYS.between(reservasi.getTanggalCheckout(), tanggalAktual);
            return tarifPerMalam.multiply(BigDecimal.valueOf(hariTerlambat));
        }

        if (tanggalAktual.isEqual(reservasi.getTanggalCheckout())
                && waktuAktual.isAfter(JAM_TOLERANSI_LATE_CHECKOUT)) {
            return tarifPerMalam.multiply(PERSEN_DENDA_LATE_CHECKOUT).setScale(2, RoundingMode.HALF_UP);
        }

        return BigDecimal.ZERO;
    }

    private BigDecimal hitungTotalTarifPerMalam(Reservasi reservasi, List<DetailReservasi> daftarDetail) {
        if (daftarDetail != null && !daftarDetail.isEmpty()) {
            BigDecimal total = BigDecimal.ZERO;
            for (DetailReservasi d : daftarDetail) {
                if (d.getHargaPerMalam() != null) {
                    total = total.add(d.getHargaPerMalam());
                }
            }
            if (total.compareTo(BigDecimal.ZERO) > 0) {
                return total;
            }
        }

        long malam = ChronoUnit.DAYS.between(reservasi.getTanggalCheckin(), reservasi.getTanggalCheckout());
        if (malam <= 0) {
            return reservasi.getTotalHarga();
        }
        return reservasi.getTotalHarga().divide(BigDecimal.valueOf(malam), 2, RoundingMode.HALF_UP);
    }
}