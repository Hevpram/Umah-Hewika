package com.umahhewika.model.member;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PenggunaanVoucher {

    private long idPenggunaanVoucher;
    private long idVoucherMember;
    private long idReservasi;
    private BigDecimal nilaiPotongan;
    private LocalDateTime tanggalDigunakan;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public PenggunaanVoucher() {
    }

    public PenggunaanVoucher(long idVoucherMember, long idReservasi, BigDecimal nilaiPotongan, LocalDateTime tanggalDigunakan) {
        this.idVoucherMember = idVoucherMember;
        this.idReservasi = idReservasi;
        this.nilaiPotongan = nilaiPotongan;
        this.tanggalDigunakan = tanggalDigunakan;
    }

    public long getIdPenggunaanVoucher() {
        return idPenggunaanVoucher;
    }

    public void setIdPenggunaanVoucher(long idPenggunaanVoucher) {
        this.idPenggunaanVoucher = idPenggunaanVoucher;
    }

    public long getIdVoucherMember() {
        return idVoucherMember;
    }

    public void setIdVoucherMember(long idVoucherMember) {
        this.idVoucherMember = idVoucherMember;
    }

    public long getIdReservasi() {
        return idReservasi;
    }

    public void setIdReservasi(long idReservasi) {
        this.idReservasi = idReservasi;
    }

    public BigDecimal getNilaiPotongan() {
        return nilaiPotongan;
    }

    public void setNilaiPotongan(BigDecimal nilaiPotongan) {
        this.nilaiPotongan = nilaiPotongan;
    }

    public LocalDateTime getTanggalDigunakan() {
        return tanggalDigunakan;
    }

    public void setTanggalDigunakan(LocalDateTime tanggalDigunakan) {
        this.tanggalDigunakan = tanggalDigunakan;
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
