package com.umahhewika.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.umahhewika.dao.member.PromoDao;
import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.exception.HargaPromoTidakValidException;
import com.umahhewika.exception.KamarTidakTersediaException;
import com.umahhewika.exception.PromoTidakBerlakuException;
import com.umahhewika.exception.TamuDiblokirException;
import com.umahhewika.exception.TanggalPromoTidakValidException;
import com.umahhewika.exception.TanggalReservasiTidakValidException;
import com.umahhewika.exception.VoucherTelahDigunakanException;
import com.umahhewika.model.kamar.TipeKamar;
import com.umahhewika.model.member.Promo;
import com.umahhewika.model.member.VoucherMember;
import com.umahhewika.model.member.enums.StatusVoucher;
import com.umahhewika.service.kontrak.DiskonPromo;
import com.umahhewika.service.kontrak.TabelValidasi;

public class PromoService implements DiskonPromo, TabelValidasi {

    private final PromoDao promoDao;

    public PromoService() {
        this.promoDao = new PromoDao();
    }

    public PromoService(PromoDao promoDao) {
        this.promoDao = promoDao;
    }

    public Promo tambahPromo(Promo promo)
            throws TanggalPromoTidakValidException, HargaPromoTidakValidException {
        validasiPromo(promo);
        try {
            promoDao.insert(promo);
            return promo;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan promo baru ke database.", e);
        }
    }

    public void ubahPromo(Promo promo)
            throws TanggalPromoTidakValidException, HargaPromoTidakValidException, DataTidakDitemukanException {
        validasiPromo(promo);
        try {
            promoDao.update(promo);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui data promo di database.", e);
        }
    }

    public void nonaktifkanPromo(long idPromo) throws DataTidakDitemukanException {
        try {
            Promo promo = promoDao.findById(idPromo);
            promo.setActive(false);
            promoDao.update(promo);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menonaktifkan promo di database.", e);
        }
    }

    public Promo cariById(long idPromo) throws DataTidakDitemukanException {
        try {
            return promoDao.findById(idPromo);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil data promo berdasarkan ID.", e);
        }
    }

    public List<Promo> getSemuaPromo() {
        try {
            return promoDao.findAll();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil seluruh daftar promo dari database.", e);
        }
    }

    public List<Promo> getPromoAktif() {
        List<Promo> aktif = new ArrayList<>();
        for (Promo promo : getSemuaPromo()) {
            if (promo.isActive()) {
                aktif.add(promo);
            }
        }
        return aktif;
    }

    @Override
    public void validasiPromo(Promo promo)
            throws TanggalPromoTidakValidException, HargaPromoTidakValidException {
        if (promo == null) {
            throw new TanggalPromoTidakValidException("Data promo tidak boleh kosong.");
        }
        if (promo.getKodePromo() == null || promo.getKodePromo().isBlank()) {
            throw new HargaPromoTidakValidException("Kode promo wajib diisi.");
        }
        if (promo.getTanggalMulai() == null || promo.getTanggalSelesai() == null) {
            throw new TanggalPromoTidakValidException("Tanggal mulai dan tanggal selesai promo wajib diisi.");
        }
        if (promo.getTanggalMulai().isAfter(promo.getTanggalSelesai())) {
            throw new TanggalPromoTidakValidException(
                    "Tanggal mulai promo tidak boleh setelah tanggal selesai.");
        }
        if (promo.getPersenDiskon() <= 0 || promo.getPersenDiskon() > 100) {
            throw new HargaPromoTidakValidException(
                    "Persen diskon promo harus berada di antara 1% hingga 100%.");
        }
    }

    public void validasiHargaPromoTerhadapKamar(Promo promo, TipeKamar tipeKamar)
            throws TanggalPromoTidakValidException, HargaPromoTidakValidException {
        validasiPromo(promo);
        if (tipeKamar == null || tipeKamar.getHargaDasar() == null
                || tipeKamar.getHargaDasar().compareTo(BigDecimal.ZERO) <= 0) {
            throw new HargaPromoTidakValidException("Harga dasar tipe kamar tidak valid.");
        }

        BigDecimal potongan = hitungNominalPersen(tipeKamar.getHargaDasar(), promo.getPersenDiskon());
        BigDecimal hargaAkhir = tipeKamar.getHargaDasar().subtract(potongan);

        if (hargaAkhir.compareTo(BigDecimal.ZERO) < 0
                || hargaAkhir.compareTo(tipeKamar.getHargaDasar()) > 0) {
            throw new HargaPromoTidakValidException(
                    "Harga akhir promo tidak masuk akal terhadap harga dasar tipe kamar.");
        }
    }

    public void cekPromoBerlaku(Promo promo, LocalDate tanggalCek) throws PromoTidakBerlakuException {
        if (promo == null || !promo.isActive()) {
            throw new PromoTidakBerlakuException("Promo tidak ditemukan atau sudah dinonaktifkan.");
        }
        LocalDate acuan = (tanggalCek != null) ? tanggalCek : LocalDate.now();
        if (promo.getTanggalMulai() != null && acuan.isBefore(promo.getTanggalMulai())) {
            throw new PromoTidakBerlakuException("Promo belum memasuki periode berlaku.");
        }
        if (promo.getTanggalSelesai() != null && acuan.isAfter(promo.getTanggalSelesai())) {
            throw new PromoTidakBerlakuException("Periode berlaku promo sudah berakhir.");
        }
    }

    @Override
    public BigDecimal hitungPotongan(BigDecimal subtotal, Promo promo) throws PromoTidakBerlakuException {
        if (subtotal == null || subtotal.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        cekPromoBerlaku(promo, LocalDate.now());
        return hitungNominalPersen(subtotal, promo.getPersenDiskon());
    }

    @Override
    public BigDecimal hitungPotongan(BigDecimal subtotal, Promo promo, VoucherMember voucher)
            throws PromoTidakBerlakuException, VoucherTelahDigunakanException {
        if (subtotal == null || subtotal.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalPotongan = BigDecimal.ZERO;

        if (promo != null) {
            totalPotongan = totalPotongan.add(hitungPotongan(subtotal, promo));
        }

        if (voucher != null) {
            totalPotongan = totalPotongan.add(hitungPotonganVoucher(subtotal, voucher));
        }

        return totalPotongan.compareTo(subtotal) > 0 ? subtotal : totalPotongan;
    }

    public BigDecimal hitungPotonganVoucher(BigDecimal subtotal, VoucherMember voucher)
            throws PromoTidakBerlakuException, VoucherTelahDigunakanException {
        if (subtotal == null || subtotal.compareTo(BigDecimal.ZERO) <= 0 || voucher == null) {
            return BigDecimal.ZERO;
        }
        if (voucher.getStatus() == StatusVoucher.TERPAKAI) {
            throw new VoucherTelahDigunakanException(
                    "Voucher " + voucher.getKodeVoucher() + " sudah digunakan.");
        }
        LocalDate hariIni = LocalDate.now();
        if (voucher.getStatus() == StatusVoucher.KEDALUWARSA
                || (voucher.getTanggalKedaluwarsa() != null && hariIni.isAfter(voucher.getTanggalKedaluwarsa()))
                || (voucher.getTanggalBerlaku() != null && hariIni.isBefore(voucher.getTanggalBerlaku()))) {
            throw new PromoTidakBerlakuException(
                    "Voucher " + voucher.getKodeVoucher() + " tidak berlaku atau sudah kedaluwarsa.");
        }

        try {
            Promo promoVoucher = promoDao.findById(voucher.getIdPromo());
            return hitungNominalPersen(subtotal, promoVoucher.getPersenDiskon());
        } catch (DataTidakDitemukanException e) {
            throw new PromoTidakBerlakuException("Promo terkait voucher tidak ditemukan.", e);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal membaca data promo voucher dari database.", e);
        }
    }

    @Override
    public BigDecimal hitungTotalSetelahDiskon(BigDecimal subtotal, Promo promo, VoucherMember voucher)
            throws PromoTidakBerlakuException, VoucherTelahDigunakanException {
        if (subtotal == null || subtotal.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal potongan = hitungPotongan(subtotal, promo, voucher);
        BigDecimal totalAkhir = subtotal.subtract(potongan);
        return totalAkhir.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : totalAkhir;
    }

    private BigDecimal hitungNominalPersen(BigDecimal dasar, int persenDiskon) {
        return dasar.multiply(BigDecimal.valueOf(persenDiskon))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    @Override
    public void validasiReservasi(com.umahhewika.service.kontrak.Reservasi reservasi)
            throws TanggalReservasiTidakValidException, KamarTidakTersediaException, TamuDiblokirException {
        throw new UnsupportedOperationException("Validasi reservasi ditangani oleh ReservasiService.");
    }
}