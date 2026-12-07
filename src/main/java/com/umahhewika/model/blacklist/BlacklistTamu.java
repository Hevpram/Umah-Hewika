package com.umahhewika.model.blacklist;

import java.time.LocalDateTime;

import com.umahhewika.model.blacklist.enums.StatusBlacklist;

public class BlacklistTamu {

    private long idBlacklist;
    private long idTamu;
    private long idPengaju;
    private Long idPemutus;
    private String alasan;
    private StatusBlacklist status;
    private LocalDateTime tanggalPengajuan;
    private LocalDateTime tanggalKeputusan;
    private String catatanKeputusan;

    public BlacklistTamu() {
        this.status = StatusBlacklist.MENUNGGU;
    }

    public long getIdBlacklist() {
        return idBlacklist;
    }

    public void setIdBlacklist(long idBlacklist) {
        this.idBlacklist = idBlacklist;
    }

    public long getIdTamu() {
        return idTamu;
    }

    public void setIdTamu(long idTamu) {
        this.idTamu = idTamu;
    }

    public long getIdPengaju() {
        return idPengaju;
    }

    public void setIdPengaju(long idPengaju) {
        this.idPengaju = idPengaju;
    }

    public Long getIdPemutus() {
        return idPemutus;
    }

    public void setIdPemutus(Long idPemutus) {
        this.idPemutus = idPemutus;
    }

    public String getAlasan() {
        return alasan;
    }

    public void setAlasan(String alasan) {
        this.alasan = alasan;
    }

    public StatusBlacklist getStatus() {
        return status;
    }

    public void setStatus(StatusBlacklist status) {
        this.status = status;
    }

    public LocalDateTime getTanggalPengajuan() {
        return tanggalPengajuan;
    }

    public void setTanggalPengajuan(LocalDateTime tanggalPengajuan) {
        this.tanggalPengajuan = tanggalPengajuan;
    }

    public LocalDateTime getTanggalKeputusan() {
        return tanggalKeputusan;
    }

    public void setTanggalKeputusan(LocalDateTime tanggalKeputusan) {
        this.tanggalKeputusan = tanggalKeputusan;
    }

    public String getCatatanKeputusan() {
        return catatanKeputusan;
    }

    public void setCatatanKeputusan(String catatanKeputusan) {
        this.catatanKeputusan = catatanKeputusan;
    }
}