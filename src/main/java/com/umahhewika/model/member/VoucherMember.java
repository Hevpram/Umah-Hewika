package com.umahhewika.model.member;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.umahhewika.model.member.enums.StatusVoucher;

public class VoucherMember {
    private long idVoucherMember;
    private long idKartuMember;
    private long idPromo;
    private String kodeVoucher;
    private LocalDate tanggalBerlaku;
    private LocalDate tanggalKedaluwarsa;
    private StatusVoucher status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public VoucherMember() {
    }

    public VoucherMember(long idKartuMember, long idPromo, String kodeVoucher, LocalDate tanggalBerlaku, LocalDate tanggalKedaluwarsa, StatusVoucher status) {
        this.idKartuMember = idKartuMember;
        this.idPromo = idPromo;
        this.kodeVoucher = kodeVoucher;
        this.tanggalBerlaku = tanggalBerlaku;
        this.tanggalKedaluwarsa = tanggalKedaluwarsa;
        this.status = status;
    }

    public long getIdVoucherMember() {
        return idVoucherMember;
    }

    public void setIdVoucherMember(long idVoucherMember) {
        this.idVoucherMember = idVoucherMember;
    }

    public long getIdKartuMember() {
        return idKartuMember;
    }

    public void setIdKartuMember(long idKartuMember) {
        this.idKartuMember = idKartuMember;
    }

    public long getIdPromo() {
        return idPromo;
    }

    public void setIdPromo(long idPromo) {
        this.idPromo = idPromo;
    }

    public String getKodeVoucher() {
        return kodeVoucher;
    }

    public void setKodeVoucher(String kodeVoucher) {
        this.kodeVoucher = kodeVoucher;
    }

    public LocalDate getTanggalBerlaku() {
        return tanggalBerlaku;
    }

    public void setTanggalBerlaku(LocalDate tanggalBerlaku) {
        this.tanggalBerlaku = tanggalBerlaku;
    }

    public LocalDate getTanggalKedaluwarsa() {
        return tanggalKedaluwarsa;
    }

    public void setTanggalKedaluwarsa(LocalDate tanggalKedaluwarsa) {
        this.tanggalKedaluwarsa = tanggalKedaluwarsa;
    }

    public StatusVoucher getStatus() {
        return status;
    }

    public void setStatus(StatusVoucher status) {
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
