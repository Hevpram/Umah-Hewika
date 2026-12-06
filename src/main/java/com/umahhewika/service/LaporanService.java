package com.umahhewika.service;

import com.umahhewika.dao.kamar.KamarDao;
import com.umahhewika.dao.reservasi.PembayaranDao;
import com.umahhewika.dao.reservasi.ReservasiDao;
import com.umahhewika.model.kamar.Kamar;
import com.umahhewika.model.kamar.enums.StatusKamar;
import com.umahhewika.model.reservasi.Pembayaran;
import com.umahhewika.model.reservasi.Reservasi;
import com.umahhewika.model.reservasi.enums.StatusPembayaran;
import com.umahhewika.model.reservasi.enums.StatusReservasi;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


public class LaporanService {

    private final ReservasiDao reservasiDao;
    private final PembayaranDao pembayaranDao;
    private final KamarDao kamarDao;

    public LaporanService() {
        this.reservasiDao = new ReservasiDao();
        this.pembayaranDao = new PembayaranDao();
        this.kamarDao = new KamarDao();
    }

    public LaporanService(ReservasiDao reservasiDao, PembayaranDao pembayaranDao, KamarDao kamarDao) {
        this.reservasiDao = reservasiDao;
        this.pembayaranDao = pembayaranDao;
        this.kamarDao = kamarDao;
    }

    // laporan keuangan


    public BigDecimal getTotalPendapatan(LocalDate dari, LocalDate sampai) throws SQLException {
        validasiRentangTanggal(dari, sampai);
        return reservasiDao.hitungTotalPendapatan(dari, sampai);
    }

    public BigDecimal getTotalPendapatanKeseluruhan() throws SQLException {
        return pembayaranDao.getTotalPendapatan();
    }

    public List<Pembayaran> getDetailTransaksiKeuangan(LocalDate dari, LocalDate sampai) throws SQLException {
        validasiRentangTanggal(dari, sampai);
        return pembayaranDao.findAll().stream()
                .filter(p -> p.getStatusVerifikasi() == StatusPembayaran.DITERIMA)
                .filter(p -> p.getWaktuTransfer() != null)
                .filter(p -> {
                    LocalDate tgl = p.getWaktuTransfer().toLocalDate();
                    return !tgl.isBefore(dari) && !tgl.isAfter(sampai);
                })
                .collect(Collectors.toList());
    }

    public Map<LocalDate, BigDecimal> getPendapatanHarian(LocalDate dari, LocalDate sampai) throws SQLException {
        validasiRentangTanggal(dari, sampai);

        Map<LocalDate, BigDecimal> grafikHarian = new LinkedHashMap<>();
        LocalDate kursor = dari;
        while (!kursor.isAfter(sampai)) {
            grafikHarian.put(kursor, BigDecimal.ZERO);
            kursor = kursor.plusDays(1);
        }

        for (Pembayaran p : getDetailTransaksiKeuangan(dari, sampai)) {
            LocalDate tgl = p.getWaktuTransfer().toLocalDate();
            BigDecimal nilaiLama = grafikHarian.getOrDefault(tgl, BigDecimal.ZERO);
            grafikHarian.put(tgl, nilaiLama.add(p.getJumlah()));
        }

        return grafikHarian;
    }

    //laporan reservasi

    public int getJumlahReservasi(LocalDate dari, LocalDate sampai) throws SQLException {
        validasiRentangTanggal(dari, sampai);
        return reservasiDao.hitungJumlahReservasi(dari, sampai);
    }


    public List<Reservasi> getDaftarReservasiPeriode(LocalDate dari, LocalDate sampai) throws SQLException {
        validasiRentangTanggal(dari, sampai);
        return reservasiDao.findAll().stream()
                .filter(r -> !r.getTanggalCheckin().isBefore(dari) && !r.getTanggalCheckin().isAfter(sampai))
                .collect(Collectors.toList());
    }


    public Map<StatusReservasi, Long> getRekapStatusReservasi(LocalDate dari, LocalDate sampai) throws SQLException {
        return getDaftarReservasiPeriode(dari, sampai).stream()
                .collect(Collectors.groupingBy(Reservasi::getStatus, Collectors.counting()));
    }

    // kamar best seller

 
    public Map<String, Integer> getTipeKamarBestSeller() throws SQLException {
        return reservasiDao.findTipeTerlaris();
    }


    public String getNamaTipeKamarTerlarisUtama() throws SQLException {
        Map<String, Integer> peringkat = getTipeKamarBestSeller();
        return peringkat.isEmpty() ? "-" : peringkat.keySet().iterator().next();
    }

    //perhitungan okupansi

//persentase okupansi
    public double getOkupansiHarian(LocalDate tanggal) throws SQLException {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal okupansi wajib diisi.");
        }
        double persentase = reservasiDao.hitungOkupansi(tanggal);
        return BigDecimal.valueOf(persentase).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

//rat2 okupansi
    public double getRataRataOkupansi(LocalDate dari, LocalDate sampai) throws SQLException {
        validasiRentangTanggal(dari, sampai);

        long jumlahHari = ChronoUnit.DAYS.between(dari, sampai) + 1;
        double totalPersentase = 0.0;

        LocalDate kursor = dari;
        while (!kursor.isAfter(sampai)) {
            totalPersentase += reservasiDao.hitungOkupansi(kursor);
            kursor = kursor.plusDays(1);
        }

        double rataRata = totalPersentase / jumlahHari;
        return BigDecimal.valueOf(rataRata).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }


    public Map<StatusKamar, Long> getRingkasanStatusKamarSaatIni() throws SQLException {
        List<Kamar> semuaKamar = kamarDao.findAll();
        return semuaKamar.stream()
                .collect(Collectors.groupingBy(Kamar::getStatus, Collectors.counting()));
    }

    private void validasiRentangTanggal(LocalDate dari, LocalDate sampai) {
        if (dari == null || sampai == null) {
            throw new IllegalArgumentException("Tanggal awal dan tanggal akhir periode wajib diisi.");
        }
        if (sampai.isBefore(dari)) {
            throw new IllegalArgumentException("Tanggal akhir tidak boleh lebih awal dari tanggal awal.");
        }
    }
}