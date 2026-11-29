package com.umahhewika.model.kamar;

import com.umahhewika.model.kamar.enums.StatusLaporanKerusakan;
import com.umahhewika.model.kamar.enums.TingkatKerusakan;
import java.time.LocalDateTime;

/**
 * Model tabel laporan_kerusakan.
 */
public class LaporanKerusakan {

    private long idLaporan;
    private long idKamar;
    private long idHousekeeping;
    private String kategori;
    private String deskripsi;
    private String foto;
    private TingkatKerusakan tingkat;
    private StatusLaporanKerusakan status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public LaporanKerusakan() {
    }

    public LaporanKerusakan(long idKamar, long idHousekeeping, String kategori, String deskripsi, String foto,
            TingkatKerusakan tingkat, StatusLaporanKerusakan status) {
        this.idKamar = idKamar;
        this.idHousekeeping = idHousekeeping;
        this.kategori = kategori;
        this.deskripsi = deskripsi;
        this.foto = foto;
        this.tingkat = tingkat;
        this.status = status;
    }

    public long getIdLaporan() {
        return idLaporan;
    }

    public void setIdLaporan(long idLaporan) {
        this.idLaporan = idLaporan;
    }

    public long getIdKamar() {
        return idKamar;
    }

    public void setIdKamar(long idKamar) {
        this.idKamar = idKamar;
    }

    public long getIdHousekeeping() {
        return idHousekeeping;
    }

    public void setIdHousekeeping(long idHousekeeping) {
        this.idHousekeeping = idHousekeeping;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public String getFoto() {
        return foto;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }

    public TingkatKerusakan getTingkat() {
        return tingkat;
    }

    public void setTingkat(TingkatKerusakan tingkat) {
        this.tingkat = tingkat;
    }

    public StatusLaporanKerusakan getStatus() {
        return status;
    }

    public void setStatus(StatusLaporanKerusakan status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
