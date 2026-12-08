package com.umahhewika.service;

import com.umahhewika.dao.kamar.KamarDao;
import com.umahhewika.dao.reservasi.PembayaranDao;
import com.umahhewika.dao.reservasi.ReservasiDao;
import com.umahhewika.service.kontrak.BuatLaporan;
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


public class LaporanService implements BuatLaporan {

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
                .filter(p -> {
                    java.time.LocalDateTime waktu = p.getWaktuVerifikasi() != null
                            ? p.getWaktuVerifikasi()
                            : p.getWaktuTransfer();
                    if (waktu == null) {
                        return false;
                    }
                    LocalDate tgl = waktu.toLocalDate();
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
            java.time.LocalDateTime waktu = p.getWaktuVerifikasi() != null
                    ? p.getWaktuVerifikasi()
                    : p.getWaktuTransfer();
            if (waktu != null && p.getJumlah() != null) {
                LocalDate tgl = waktu.toLocalDate();
                BigDecimal nilaiLama = grafikHarian.getOrDefault(tgl, BigDecimal.ZERO);
                grafikHarian.put(tgl, nilaiLama.add(p.getJumlah()));
            }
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

    @Override
    public BigDecimal laporanKeuangan(LocalDate dari, LocalDate sampai) {
        try {
            return getTotalPendapatan(dari, sampai);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyusun laporan keuangan: " + e.getMessage(), e);
        }
    }

    @Override
    public Map<String, Integer> laporanReservasi(LocalDate dari, LocalDate sampai) {
        try {
            Map<String, Integer> hasil = new LinkedHashMap<>();
            for (Map.Entry<StatusReservasi, Long> entry : getRekapStatusReservasi(dari, sampai).entrySet()) {
                hasil.put(entry.getKey().getDbValue(), entry.getValue().intValue());
            }
            return hasil;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyusun laporan reservasi: " + e.getMessage(), e);
        }
    }

    @Override
    public Map<String, Integer> bestSeller(LocalDate dari, LocalDate sampai) {
        validasiRentangTanggal(dari, sampai);
        try {
            return getTipeKamarBestSeller();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat kamar terlaris: " + e.getMessage(), e);
        }
    }

    @Override
    public double hitungOkupansi(LocalDate tanggal) {
        try {
            return getOkupansiHarian(tanggal);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghitung okupansi: " + e.getMessage(), e);
        }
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