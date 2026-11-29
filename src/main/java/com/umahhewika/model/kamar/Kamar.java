package com.umahhewika.model.kamar;

import com.umahhewika.model.kamar.enums.StatusKamar;
import java.time.LocalDateTime;

/**
 * Model tabel kamar.
 * Relasi many-to-many ke fasilitas melalui tabel join kamar_fasilitas
 * ditangani langsung di KamarDao, tidak dibuatkan kelas model tersendiri.
 */
public class Kamar {

    private long idKamar;
    private long idTipeKamar;
    private String nomorKamar;
    private StatusKamar status;
    private String keterangan;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Kamar() {
    }

    public Kamar(long idTipeKamar, String nomorKamar, StatusKamar status, String keterangan) {
        this.idTipeKamar = idTipeKamar;
        this.nomorKamar = nomorKamar;
        this.status = status;
        this.keterangan = keterangan;
    }

    public long getIdKamar() {
        return idKamar;
    }

    public void setIdKamar(long idKamar) {
        this.idKamar = idKamar;
    }

    public long getIdTipeKamar() {
        return idTipeKamar;
    }

    public void setIdTipeKamar(long idTipeKamar) {
        this.idTipeKamar = idTipeKamar;
    }

    public String getNomorKamar() {
        return nomorKamar;
    }

    public void setNomorKamar(String nomorKamar) {
        this.nomorKamar = nomorKamar;
    }

    public StatusKamar getStatus() {
        return status;
    }

    public void setStatus(StatusKamar status) {
        this.status = status;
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
