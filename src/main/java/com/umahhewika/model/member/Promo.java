package com.umahhewika.model.member;

import java.time.LocalDateTime;

public class Promo {

    private long idPromo;
    private String kodePromo;
    private String namaPromo;
    private int persenDiskon;
    private String keteranganPeriode;
    private boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Promo() {
        this.isActive = true;
    }

    public Promo(String kodePromo, String namaPromo, int persenDiskon, String keteranganPeriode) {
        this.kodePromo = kodePromo;
        this.namaPromo = namaPromo;
        this.persenDiskon = persenDiskon;
        this.keteranganPeriode = keteranganPeriode;
        this.isActive = true;
    }

    public long getIdPromo() {
        return idPromo;
    }

    public void setIdPromo(long idPromo) {
        this.idPromo = idPromo;
    }

    public String getKodePromo() {
        return kodePromo;
    }

    public void setKodePromo(String kodePromo) {
        this.kodePromo = kodePromo;
    }

    public String getNamaPromo() {
        return namaPromo;
    }

    public void setNamaPromo(String namaPromo) {
        this.namaPromo = namaPromo;
    }

    public int getPersenDiskon() {
        return persenDiskon;
    }

    public void setPersenDiskon(int persenDiskon) {
        this.persenDiskon = persenDiskon;
    }

    public String getKeteranganPeriode() {
        return keteranganPeriode;
    }

    public void setKeteranganPeriode(String keteranganPeriode) {
        this.keteranganPeriode = keteranganPeriode;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        this.isActive = active;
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
