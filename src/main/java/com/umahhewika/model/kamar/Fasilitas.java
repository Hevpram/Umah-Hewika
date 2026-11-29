package com.umahhewika.model.kamar;

import java.time.LocalDateTime;

/**
 * Model tabel fasilitas.
 */
public class Fasilitas {

    private long idFasilitas;
    private String namaFasilitas;
    private String ikon;
    private String keterangan;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Fasilitas() {
    }

    public Fasilitas(String namaFasilitas, String ikon, String keterangan) {
        this.namaFasilitas = namaFasilitas;
        this.ikon = ikon;
        this.keterangan = keterangan;
    }

    public long getIdFasilitas() {
        return idFasilitas;
    }

    public void setIdFasilitas(long idFasilitas) {
        this.idFasilitas = idFasilitas;
    }

    public String getNamaFasilitas() {
        return namaFasilitas;
    }

    public void setNamaFasilitas(String namaFasilitas) {
        this.namaFasilitas = namaFasilitas;
    }

    public String getIkon() {
        return ikon;
    }

    public void setIkon(String ikon) {
        this.ikon = ikon;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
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
