package com.umahhewika.model.member;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.umahhewika.model.member.enums.StatusLangganan;

public class LanggananMember {
    private long idLangganan;
    private long idKartuMember;
    private LocalDate tanggalMulai;
    private LocalDate tanggalBerakhir;
    private BigDecimal biaya;
    private StatusLangganan status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public LanggananMember() {
    }

    public LanggananMember(long idKartuMember, LocalDate tanggalMulai, LocalDate tanggalBerakhir, BigDecimal biaya, StatusLangganan status) {
        this.idKartuMember = idKartuMember;
        this.tanggalMulai = tanggalMulai;
        this.tanggalBerakhir = tanggalBerakhir;
        this.biaya = biaya;
        this.status = status;
    }

    public long getIdLangganan() {
        return idLangganan;
    }

    public void setIdLangganan(long idLangganan) {
        this.idLangganan = idLangganan;
    }

    public long getIdKartuMember() {
        return idKartuMember;
    }

    public void setIdKartuMember(long idKartuMember) {
        this.idKartuMember = idKartuMember;
    }

    public LocalDate getTanggalMulai() {
        return tanggalMulai;
    }

    public void setTanggalMulai(LocalDate tanggalMulai) {
        this.tanggalMulai = tanggalMulai;
    }

    public LocalDate getTanggalBerakhir() {
        return tanggalBerakhir;
    }

    public void setTanggalBerakhir(LocalDate tanggalBerakhir) {
        this.tanggalBerakhir = tanggalBerakhir;
    }

    public BigDecimal getBiaya() {
        return biaya;
    }

    public void setBiaya(BigDecimal biaya) {
        this.biaya = biaya;
    }

    public StatusLangganan getStatus() {
        return status;
    }

    public void setStatus(StatusLangganan status) {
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
