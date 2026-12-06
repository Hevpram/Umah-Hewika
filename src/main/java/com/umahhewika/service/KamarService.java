package com.umahhewika.service;

import com.umahhewika.dao.kamar.KamarDao;
import com.umahhewika.dao.kamar.TipeKamarDao;
import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.kamar.Fasilitas;
import com.umahhewika.model.kamar.Kamar;
import com.umahhewika.model.kamar.TipeKamar;
import com.umahhewika.model.kamar.enums.StatusKamar;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class KamarService implements CariData<Kamar> {

    private final KamarDao kamarDao;
    private final TipeKamarDao tipeKamarDao;

    public KamarService() {
        this.kamarDao = new KamarDao();
        this.tipeKamarDao = new TipeKamarDao();
    }

    public KamarService(KamarDao kamarDao, TipeKamarDao tipeKamarDao) {
        this.kamarDao = kamarDao;
        this.tipeKamarDao = tipeKamarDao;
    }

    // ==================== IMPLEMENTASI CariData<Kamar> ====================

    @Override
    public List<Kamar> cariSemua() {
        try {
            return kamarDao.findAll();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil daftar semua kamar: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Kamar> cariByKeyword(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return cariSemua();
        }
        String key = keyword.trim().toLowerCase();

        try {
            // Map idTipeKamar -> namaTipe untuk memudahkan pencarian berdasarkan nama tipe
            Map<Long, String> mapNamaTipe = new HashMap<>();
            for (TipeKamar tipe : tipeKamarDao.findAll()) {
                mapNamaTipe.put(tipe.getIdTipeKamar(), tipe.getNamaTipe().toLowerCase());
            }

            return kamarDao.findAll().stream()
                    .filter(k -> {
                        boolean matchNomor = k.getNomorKamar() != null
                                && k.getNomorKamar().toLowerCase().contains(key);
                        boolean matchStatus = k.getStatus() != null
                                && k.getStatus().name().toLowerCase().contains(key);
                        boolean matchKeterangan = k.getKeterangan() != null
                                && k.getKeterangan().toLowerCase().contains(key);
                        String namaTipe = mapNamaTipe.getOrDefault(k.getIdTipeKamar(), "");
                        boolean matchTipe = namaTipe.contains(key);

                        return matchNomor || matchStatus || matchKeterangan || matchTipe;
                    })
                    .collect(Collectors.toList());
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari kamar dengan kata kunci '" + keyword + "': " + e.getMessage(), e);
        }
    }

    @Override
    public Kamar cariById(long idKamar) throws DataTidakDitemukanException {
        try {
            return kamarDao.findById(idKamar);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil data kamar id " + idKamar + ": " + e.getMessage(), e);
        }
    }

    // ==================== PENCARIAN & KETERSEDIAAN KAMAR ====================

    public List<TipeKamar> getSemuaTipeKamarAktif() {
        try {
            return tipeKamarDao.findActive();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil daftar tipe kamar aktif: " + e.getMessage(), e);
        }
    }

    public List<TipeKamar> getSemuaTipeKamar() {
        try {
            return tipeKamarDao.findAll();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil daftar tipe kamar: " + e.getMessage(), e);
        }
    }

    public TipeKamar getTipeKamarById(long idTipeKamar) throws DataTidakDitemukanException {
        try {
            return tipeKamarDao.findById(idTipeKamar);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil tipe kamar id " + idTipeKamar + ": " + e.getMessage(), e);
        }
    }

    public List<Fasilitas> getFasilitasKamar(long idKamar) {
        try {
            return kamarDao.findFasilitasByIdKamar(idKamar);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil fasilitas kamar: " + e.getMessage(), e);
        }
    }

    /**
     * Mencari semua kamar yang tersedia pada rentang tanggal check-in & check-out.
     * Menggunakan query anti-bentrok langsung dari KamarDao.findTersedia().
     */
    public List<Kamar> cariKamarTersedia(LocalDate tanggalCheckin, LocalDate tanggalCheckout) {
        validasiTanggalMenginap(tanggalCheckin, tanggalCheckout);
        try {
            return kamarDao.findTersedia(tanggalCheckin, tanggalCheckout);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari kamar tersedia: " + e.getMessage(), e);
        }
    }

    /**
     * Mencari kamar tersedia berdasarkan tipe kamar dan rentang tanggal.
     */
    public List<Kamar> cariKamarTersediaByTipe(long idTipeKamar, LocalDate tanggalCheckin, LocalDate tanggalCheckout) {
        validasiTanggalMenginap(tanggalCheckin, tanggalCheckout);
        try {
            return kamarDao.findTersediaByTipe(idTipeKamar, tanggalCheckin, tanggalCheckout);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari kamar tersedia untuk tipe tersebut: " + e.getMessage(), e);
        }
    }

    /**
     * Mengecek apakah satu kamar spesifik tersedia pada rentang tanggal tertentu.
     */
    public boolean cekKetersediaanKamar(long idKamar, LocalDate tanggalCheckin, LocalDate tanggalCheckout) {
        validasiTanggalMenginap(tanggalCheckin, tanggalCheckout);
        try {
            List<Kamar> tersedia = kamarDao.findTersedia(tanggalCheckin, tanggalCheckout);
            return tersedia.stream().anyMatch(k -> k.getIdKamar() == idKamar);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengecek ketersediaan kamar: " + e.getMessage(), e);
        }
    }

    /**
     * Memilih 1 kamar kosong pertama secara otomatis berdasarkan tipe kamar dan tanggal.
     * Mengembalikan null jika semua kamar pada tipe tersebut penuh.
     */
    public Kamar pilihKamarOtomatis(long idTipeKamar, LocalDate tanggalCheckin, LocalDate tanggalCheckout) {
        List<Kamar> tersedia = cariKamarTersediaByTipe(idTipeKamar, tanggalCheckin, tanggalCheckout);
        return tersedia.isEmpty() ? null : tersedia.get(0);
    }

    public int hitungJumlahKamarTersedia(long idTipeKamar, LocalDate tanggalCheckin, LocalDate tanggalCheckout) {
        return cariKamarTersediaByTipe(idTipeKamar, tanggalCheckin, tanggalCheckout).size();
    }

    public void ubahStatusKamar(long idKamar, StatusKamar statusBaru) {
        try {
            kamarDao.updateStatus(idKamar, statusBaru);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengubah status kamar: " + e.getMessage(), e);
        }
    }

    private void validasiTanggalMenginap(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null) {
            throw new IllegalArgumentException("Tanggal check-in dan check-out wajib diisi.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("Tanggal check-out harus setelah tanggal check-in.");
        }
    }
}