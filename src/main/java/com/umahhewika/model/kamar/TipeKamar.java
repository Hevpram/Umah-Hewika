package com.umahhewika.model.kamar;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Model tabel tipe_kamar.
 */
public class TipeKamar {

    private long idTipeKamar;
    private String namaTipe;
    private String deskripsi;
    private int kapasitas;
    private BigDecimal hargaDasar;
    private String foto;
    private boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public TipeKamar() {
        this.isActive = true;
    }

    public TipeKamar(String namaTipe, String deskripsi, int kapasitas, BigDecimal hargaDasar, String foto) {
        this.namaTipe = namaTipe;
        this.deskripsi = deskripsi;
        this.kapasitas = kapasitas;
        this.hargaDasar = hargaDasar;
        this.foto = foto;
        this.isActive = true;
    }

    public long getIdTipeKamar() {
        return idTipeKamar;
    }

    public void setIdTipeKamar(long idTipeKamar) {
        this.idTipeKamar = idTipeKamar;
    }

    public String getNamaTipe() {
        return namaTipe;
    }

    public void setNamaTipe(String namaTipe) {
        this.namaTipe = namaTipe;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public int getKapasitas() {
        return kapasitas;
    }

    public void setKapasitas(int kapasitas) {
        this.kapasitas = kapasitas;
    }

    public BigDecimal getHargaDasar() {
        return hargaDasar;
    }

    public void setHargaDasar(BigDecimal hargaDasar) {
        this.hargaDasar = hargaDasar;
    }

    public String getFoto() {
        return foto;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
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
