package com.umahhewika.model.member;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class KartuMember {

    private long idKartuMember;
    private long idTamu;
    private long idJenisMember;
    private String nomorKartu;
    private LocalDate tanggalTerbit;
    private int saldoPoin;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public KartuMember() {
        this.saldoPoin = 0;
    }

    public KartuMember(long idTamu, long idJenisMember, String nomorKartu, LocalDate tanggalTerbit) {
        this.idTamu = idTamu;
        this.idJenisMember = idJenisMember;
        this.nomorKartu = nomorKartu;
        this.tanggalTerbit = tanggalTerbit;
        this.saldoPoin = 0;
    }

    public long getIdKartuMember() {
        return idKartuMember;
    }

    public void setIdKartuMember(long idKartuMember) {
        this.idKartuMember = idKartuMember;
    }

    public long getIdTamu() {
        return idTamu;
    }

    public void setIdTamu(long idTamu) {
        this.idTamu = idTamu;
    }

    public long getIdJenisMember() {
        return idJenisMember;
    }

    public void setIdJenisMember(long idJenisMember) {
        this.idJenisMember = idJenisMember;
    }

    public String getNomorKartu() {
        return nomorKartu;
    }

    public void setNomorKartu(String nomorKartu) {
        this.nomorKartu = nomorKartu;
    }

    public LocalDate getTanggalTerbit() {
        return tanggalTerbit;
    }

    public void setTanggalTerbit(LocalDate tanggalTerbit) {
        this.tanggalTerbit = tanggalTerbit;
    }

    public int getSaldoPoin() {
        return saldoPoin;
    }

    public void setSaldoPoin(int saldoPoin) {
        this.saldoPoin = saldoPoin;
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
