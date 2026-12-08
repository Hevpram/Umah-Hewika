package com.umahhewika.service;

import com.umahhewika.dao.kamar.KamarDao;
import com.umahhewika.dao.kamar.TipeKamarDao;
import com.umahhewika.dao.pengguna.TamuDao;
import com.umahhewika.dao.reservasi.DetailReservasiDao;
import com.umahhewika.dao.reservasi.ReservasiDao;
import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.exception.KamarTidakTersediaException;
import com.umahhewika.exception.PembatalanReservasiTidakValidException;
import com.umahhewika.exception.PerubahanReservasiTidakValidException;
import com.umahhewika.exception.TamuDiblokirException;
import com.umahhewika.exception.TanggalReservasiTidakValidException;
import com.umahhewika.model.kamar.Kamar;
import com.umahhewika.model.kamar.TipeKamar;
import com.umahhewika.model.kamar.enums.StatusKamar;
import com.umahhewika.model.pengguna.Tamu;
import com.umahhewika.model.reservasi.DetailReservasi;
import com.umahhewika.model.reservasi.Reservasi;
import com.umahhewika.model.reservasi.enums.JenisReservasi;
import com.umahhewika.model.reservasi.enums.StatusReservasi;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;


public class ReservasiService {

    private final ReservasiDao reservasiDao;
    private final DetailReservasiDao detailReservasiDao;
    private final KamarDao kamarDao;
    private final TipeKamarDao tipeKamarDao;
    private final TamuDao tamuDao;

    public ReservasiService() {
        this.reservasiDao = new ReservasiDao();
        this.detailReservasiDao = new DetailReservasiDao();
        this.kamarDao = new KamarDao();
        this.tipeKamarDao = new TipeKamarDao();
        this.tamuDao = new TamuDao();
    }

    public ReservasiService(ReservasiDao reservasiDao, DetailReservasiDao detailReservasiDao,
                            KamarDao kamarDao, TipeKamarDao tipeKamarDao) {
        this.reservasiDao = reservasiDao;
        this.detailReservasiDao = detailReservasiDao;
        this.kamarDao = kamarDao;
        this.tipeKamarDao = tipeKamarDao;
        this.tamuDao = new TamuDao();
    }

// ini untuk buat reservasi
    public Reservasi buatReservasi(long idTamu, long idKamar, LocalDate tanggalCheckin,
                                   LocalDate tanggalCheckout, int jumlahTamu,
                                   JenisReservasi jenis, BigDecimal totalDiskon)
            throws SQLException, DataTidakDitemukanException,
                   TamuDiblokirException, KamarTidakTersediaException, TanggalReservasiTidakValidException {

        Tamu tamu = tamuDao.findById(idTamu);
        if (tamu.isBlacklisted()) {
            throw new TamuDiblokirException("Akun tamu sedang diblokir (blacklist) dan tidak dapat membuat reservasi.");
        }

        validasiTanggal(tanggalCheckin, tanggalCheckout, jenis == JenisReservasi.WALK_IN);

        if (jumlahTamu <= 0) {
            throw new IllegalArgumentException("Jumlah tamu harus minimal 1 orang.");
        }

        // ngambil data kamar & tipe kamar untuk harga dan kapasitas
        Kamar kamar = kamarDao.findById(idKamar);
        TipeKamar tipeKamar = tipeKamarDao.findById(kamar.getIdTipeKamar());

        if (jumlahTamu > tipeKamar.getKapasitas()) {
            throw new IllegalArgumentException(
                    "Jumlah tamu (" + jumlahTamu + ") melebihi kapasitas maksimal kamar (" + tipeKamar.getKapasitas() + " orang)."
            );
        }

        // ngecek ketersediaan kamar pada rentang itu
        if (!isKamarTersedia(idKamar, tanggalCheckin, tanggalCheckout, null)) {
            throw new KamarTidakTersediaException(
                    "Kamar " + kamar.getNomorKamar() + " tidak tersedia pada tanggal yang dipilih.");
        }

        int jumlahMalam = (int) ChronoUnit.DAYS.between(tanggalCheckin, tanggalCheckout);
        BigDecimal hargaPerMalam = tipeKamar.getHargaDasar();
        BigDecimal subtotal = hargaPerMalam.multiply(BigDecimal.valueOf(jumlahMalam));
        BigDecimal diskon = (totalDiskon != null && totalDiskon.compareTo(BigDecimal.ZERO) > 0)
                ? totalDiskon
                : BigDecimal.ZERO;
        BigDecimal totalHarga = subtotal.subtract(diskon).max(BigDecimal.ZERO);

        StatusReservasi statusAwal = (jenis == JenisReservasi.WALK_IN)
                ? StatusReservasi.DIKONFIRMASI
                : StatusReservasi.MENUNGGU_PEMBAYARAN;

        Reservasi reservasi = new Reservasi();
        reservasi.setIdTamu(idTamu);
        reservasi.setKodeReservasi(generateKodeReservasi());
        reservasi.setTanggalCheckin(tanggalCheckin);
        reservasi.setTanggalCheckout(tanggalCheckout);
        reservasi.setJumlahTamu(jumlahTamu);
        reservasi.setJenis(jenis != null ? jenis : JenisReservasi.ONLINE);
        reservasi.setSubtotal(subtotal);
        reservasi.setTotalDiskon(diskon);
        reservasi.setTotalHarga(totalHarga);
        reservasi.setStatus(statusAwal);

        reservasiDao.insert(reservasi);

        // Simpan detail kamar
        DetailReservasi detail = new DetailReservasi(
                reservasi.getIdReservasi(),
                idKamar,
                hargaPerMalam,
                jumlahMalam,
                subtotal
        );
        detailReservasiDao.insert(detail);

        return reservasi;
    }


//ngubah reservasi h-1
    public Reservasi ubahReservasi(long idReservasi, long idKamarBaru,
                                   LocalDate checkinBaru, LocalDate checkoutBaru, int jumlahTamuBaru)
            throws SQLException, DataTidakDitemukanException,
                   PerubahanReservasiTidakValidException, KamarTidakTersediaException, TanggalReservasiTidakValidException {

        Reservasi existing = reservasiDao.findById(idReservasi);

        // Pastikan status masih boleh diubah
        if (existing.getStatus() == StatusReservasi.CHECK_IN
                || existing.getStatus() == StatusReservasi.CHECK_OUT
                || existing.getStatus() == StatusReservasi.DIBATALKAN
                || existing.getStatus() == StatusReservasi.DITOLAK) {
            throw new PerubahanReservasiTidakValidException(
                    "Reservasi dengan status " + existing.getStatus().getDbValue() + " tidak dapat diubah.");
        }

        // Validasi aturan H-1 terhadap tanggal check-in awal
        if (!bisaUbahAtauBatal(existing.getTanggalCheckin())) {
            throw new PerubahanReservasiTidakValidException(
                    "Batas waktu perubahan reservasi maksimal H-1 sebelum tanggal check-in ("
                            + existing.getTanggalCheckin() + ").");
        }

        // Validasi tanggal baru
        validasiTanggal(checkinBaru, checkoutBaru, false);

        Kamar kamarBaru = kamarDao.findById(idKamarBaru);
        TipeKamar tipeKamar = tipeKamarDao.findById(kamarBaru.getIdTipeKamar());

        if (jumlahTamuBaru <= 0 || jumlahTamuBaru > tipeKamar.getKapasitas()) {
            throw new IllegalArgumentException("Jumlah tamu tidak valid atau melebihi kapasitas kamar (" + tipeKamar.getKapasitas() + ").");
        }

        // Cek ketersediaan kamar baru (abaikan reservasi ini sendiri)
        if (!isKamarTersedia(idKamarBaru, checkinBaru, checkoutBaru, idReservasi)) {
            throw new KamarTidakTersediaException(
                    "Kamar " + kamarBaru.getNomorKamar() + " sudah dipesan pada tanggal baru tersebut.");
        }

        int jumlahMalam = (int) ChronoUnit.DAYS.between(checkinBaru, checkoutBaru);
        BigDecimal hargaPerMalam = tipeKamar.getHargaDasar();
        BigDecimal subtotalBaru = hargaPerMalam.multiply(BigDecimal.valueOf(jumlahMalam));
        BigDecimal diskon = existing.getTotalDiskon() != null ? existing.getTotalDiskon() : BigDecimal.ZERO;
        BigDecimal totalHargaBaru = subtotalBaru.subtract(diskon).max(BigDecimal.ZERO);

        existing.setTanggalCheckin(checkinBaru);
        existing.setTanggalCheckout(checkoutBaru);
        existing.setJumlahTamu(jumlahTamuBaru);
        existing.setSubtotal(subtotalBaru);
        existing.setTotalHarga(totalHargaBaru);

        reservasiDao.update(existing);

        // Perbarui detail_reservasi terkait
        List<DetailReservasi> daftarDetail = detailReservasiDao.findByIdReservasi(idReservasi);
        if (daftarDetail.isEmpty()) {
            DetailReservasi detailBaru = new DetailReservasi(idReservasi, idKamarBaru, hargaPerMalam, jumlahMalam, subtotalBaru);
            detailReservasiDao.insert(detailBaru);
        } else {
            DetailReservasi detailUtama = daftarDetail.get(0);
            detailUtama.setIdKamar(idKamarBaru);
            detailUtama.setHargaPerMalam(hargaPerMalam);
            detailUtama.setJumlahMalam(jumlahMalam);
            detailUtama.setSubtotal(subtotalBaru);
            detailReservasiDao.update(detailUtama);
        }

        return existing;
    }

//batal reservasi h-1
    public void batalkanReservasi(long idReservasi)
            throws SQLException, DataTidakDitemukanException, PembatalanReservasiTidakValidException {
        Reservasi reservasi = reservasiDao.findById(idReservasi);

        if (reservasi.getStatus() == StatusReservasi.DIBATALKAN
                || reservasi.getStatus() == StatusReservasi.DITOLAK) {
            throw new PembatalanReservasiTidakValidException(
                    "Reservasi sudah berstatus " + reservasi.getStatus().getDbValue() + ".");
        }

        if (reservasi.getStatus() == StatusReservasi.CHECK_IN
                || reservasi.getStatus() == StatusReservasi.CHECK_OUT) {
            throw new PembatalanReservasiTidakValidException(
                    "Reservasi yang sudah check-in atau check-out tidak dapat dibatalkan.");
        }

        // Validasi aturan H-1
        if (!bisaUbahAtauBatal(reservasi.getTanggalCheckin())) {
            throw new PembatalanReservasiTidakValidException(
                    "Batas waktu pembatalan reservasi maksimal H-1 sebelum tanggal check-in ("
                            + reservasi.getTanggalCheckin() + ").");
        }

        reservasiDao.updateStatus(idReservasi, StatusReservasi.DIBATALKAN);
    }


//konfirmasi dan penolakan
    public void konfirmasiReservasi(long idReservasi) throws SQLException, DataTidakDitemukanException {
        Reservasi reservasi = reservasiDao.findById(idReservasi);

        if (reservasi.getStatus() != StatusReservasi.MENUNGGU_VERIFIKASI
                && reservasi.getStatus() != StatusReservasi.MENUNGGU_PEMBAYARAN) {
            throw new IllegalStateException(
                    "Reservasi dengan status " + reservasi.getStatus().getDbValue() + " tidak dapat dikonfirmasi."
            );
        }

        reservasiDao.updateStatus(idReservasi, StatusReservasi.DIKONFIRMASI);
    }


    //tolak
    public void tolakReservasi(long idReservasi) throws SQLException, DataTidakDitemukanException {
        Reservasi reservasi = reservasiDao.findById(idReservasi);

        if (reservasi.getStatus() == StatusReservasi.CHECK_IN
                || reservasi.getStatus() == StatusReservasi.CHECK_OUT
                || reservasi.getStatus() == StatusReservasi.DIBATALKAN) {
            throw new IllegalStateException(
                    "Reservasi dengan status " + reservasi.getStatus().getDbValue() + " tidak dapat ditolak."
            );
        }

        reservasiDao.updateStatus(idReservasi, StatusReservasi.DITOLAK);
    }


    public void checkIn(long idReservasi) throws SQLException, DataTidakDitemukanException {
        Reservasi reservasi = reservasiDao.findById(idReservasi);
        if (reservasi.getStatus() != StatusReservasi.DIKONFIRMASI) {
            throw new IllegalStateException("Hanya reservasi berstatus DIKONFIRMASI yang dapat melakukan check-in.");
        }

        reservasiDao.updateStatus(idReservasi, StatusReservasi.CHECK_IN);
        for (DetailReservasi d : detailReservasiDao.findByIdReservasi(idReservasi)) {
            if (d.getIdKamar() != null) {
                kamarDao.updateStatus(d.getIdKamar(), StatusKamar.TERISI);
            }
        }
    }


    public void checkOut(long idReservasi) throws SQLException, DataTidakDitemukanException {
        Reservasi reservasi = reservasiDao.findById(idReservasi);
        if (reservasi.getStatus() != StatusReservasi.CHECK_IN) {
            throw new IllegalStateException("Hanya reservasi berstatus CHECK_IN yang dapat melakukan check-out.");
        }

        reservasiDao.updateStatus(idReservasi, StatusReservasi.CHECK_OUT);
        for (DetailReservasi d : detailReservasiDao.findByIdReservasi(idReservasi)) {
            if (d.getIdKamar() != null) {
                kamarDao.updateStatus(d.getIdKamar(), StatusKamar.PERLU_DIBERSIHKAN);
            }
        }
    }

    public boolean bisaUbahAtauBatal(LocalDate tanggalCheckin) {
        if (tanggalCheckin == null) {
            return false;
        }
        long selisihHari = ChronoUnit.DAYS.between(LocalDate.now(), tanggalCheckin);
        return selisihHari >= 1;
    }

    private void validasiTanggal(LocalDate checkin, LocalDate checkout, boolean bolehHariIni)
            throws TanggalReservasiTidakValidException {
        if (checkin == null || checkout == null) {
            throw new TanggalReservasiTidakValidException("Tanggal check-in dan check-out wajib diisi.");
        }
        LocalDate hariIni = LocalDate.now();
        if (bolehHariIni) {
            if (checkin.isBefore(hariIni)) {
                throw new TanggalReservasiTidakValidException("Tanggal check-in tidak boleh sebelum hari ini.");
            }
        } else {
            if (checkin.isBefore(hariIni)) {
                throw new TanggalReservasiTidakValidException("Tanggal check-in tidak boleh di masa lalu.");
            }
        }
        if (!checkout.isAfter(checkin)) {
            throw new TanggalReservasiTidakValidException("Tanggal check-out harus minimal 1 hari setelah tanggal check-in.");
        }
    }

    public boolean isKamarTersedia(long idKamar, LocalDate checkin, LocalDate checkout, Long ignoreReservasiId)
            throws SQLException, DataTidakDitemukanException {
        Kamar kamar = kamarDao.findById(idKamar);
        if (kamar.getStatus() == StatusKamar.RUSAK) {
            return false;
        }

        // Jika tidak sedang mengedit reservasi lama, cukup cek dari query KamarDao.findTersedia
        if (ignoreReservasiId == null) {
            List<Kamar> kamarTersedia = kamarDao.findTersedia(checkin, checkout);
            return kamarTersedia.stream().anyMatch(k -> k.getIdKamar() == idKamar);
        }

        // Jika sedang mengubah reservasi yang sudah ada, cek manual semua detail yang memakai idKamar tersebut
        for (DetailReservasi d : detailReservasiDao.findAll()) {
            if (d.getIdKamar() == null || d.getIdKamar() != idKamar) {
                continue;
            }
            if (ignoreReservasiId.equals(d.getIdReservasi())) {
                continue;
            }
            Reservasi r = reservasiDao.findById(d.getIdReservasi());
            if (r.getStatus() == StatusReservasi.CHECK_OUT
                    || r.getStatus() == StatusReservasi.DIBATALKAN
                    || r.getStatus() == StatusReservasi.DITOLAK) {
                continue;
            }
            boolean bentrok = checkin.isBefore(r.getTanggalCheckout()) && checkout.isAfter(r.getTanggalCheckin());
            if (bentrok) {
                return false;
            }
        }
        return true;
    }

    private String generateKodeReservasi() {
        String tanggal = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String acak = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        return "RSV-" + tanggal + "-" + acak;
    }

    public Reservasi getById(long idReservasi) throws SQLException, DataTidakDitemukanException {
        return reservasiDao.findById(idReservasi);
    }

    public Reservasi getByKode(String kodeReservasi) throws SQLException, DataTidakDitemukanException {
        return reservasiDao.findByKode(kodeReservasi);
    }

    public List<Reservasi> getSemuaReservasi() throws SQLException {
        return reservasiDao.findAll();
    }

    public List<Reservasi> getReservasiTamu(long idTamu) throws SQLException {
        return reservasiDao.findByIdTamu(idTamu);
    }

    public List<DetailReservasi> getDetailReservasi(long idReservasi) throws SQLException {
        return detailReservasiDao.findByIdReservasi(idReservasi);
    }
}