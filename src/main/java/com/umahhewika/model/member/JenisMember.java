package com.umahhewika.model.member;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class JenisMember {
    private long idJenisMember;
    private String namaJenis;
    private int persenDiskon;
    private String benefit;
    private BigDecimal biaya;
    private int kuotaVoucher;
    private boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public JenisMember() {
        this.isActive = true;
    }

    public JenisMember(String namaJenis, int persenDiskon, String benefit, BigDecimal biaya, int kuotaVoucher) { 
        this.namaJenis = namaJenis;
        this.persenDiskon = persenDiskon;
        this.benefit = benefit;
        this.biaya = biaya;
        this.kuotaVoucher = kuotaVoucher;
        this.isActive = true;
    }

    public long getIdJenisMember() {
        return idJenisMember;
    }

    public void setIdJenisMember(long idJenisMember) {
        this.idJenisMember = idJenisMember;
    }

    public String getNamaJenis() {
        return namaJenis;
    }

    public void setNamaJenis(String namaJenis) {
        this.namaJenis = namaJenis;
    }

    public int getPersenDiskon() {
        return persenDiskon;
    }

    public void setPersenDiskon(int persenDiskon) {
        this.persenDiskon = persenDiskon;
    }

    public String getBenefit() {
        return benefit;
    }

    public void setBenefit(String benefit) {
        this.benefit = benefit;
    }

    public BigDecimal getBiaya() {
        return biaya;
    }

    public void setBiaya(BigDecimal biaya) {
        this.biaya = biaya;
    }

    public int getKuotaVoucher() {
        return kuotaVoucher;
    }

    public void setKuotaVoucher(int kuotaVoucher) {
        this.kuotaVoucher = kuotaVoucher;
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
