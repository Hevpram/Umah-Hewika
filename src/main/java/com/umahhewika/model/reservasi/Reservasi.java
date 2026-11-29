package com.umahhewika.model.reservasi;


import com.umahhewika.model.reservasi.enums.JenisReservasi;
import com.umahhewika.model.reservasi.enums.StatusReservasi;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Reservasi {
    private long idReservasi;
    private long idTamu;
    private String kodeReservasi;
    private LocalDate tanggalCheckin;
    private LocalDate tanggalCheckout;
    private int jumlahTamu;
    private JenisReservasi jenis;
    private BigDecimal subtotal;
    private BigDecimal totalDiskon;
    private BigDecimal totalHarga;
    private StatusReservasi status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Reservasi(){
    }

    public Reservasi(long idTamu, String kodeReservasi, LocalDate tanggalCheckin, LocalDate tanggalCheckout, int jumlahTamu, JenisReservasi jenis, BigDecimal subtotal, BigDecimal totalDiskon, BigDecimal totalHarga, StatusReservasi status){
        this.idTamu = idTamu;
        this.kodeReservasi = kodeReservasi;
        this.tanggalCheckin = tanggalCheckin;
        this.tanggalCheckout = tanggalCheckout;
        this.jumlahTamu = jumlahTamu;
        this.jenis = jenis;
        this.subtotal = subtotal;
        this.totalDiskon = totalDiskon;
        this.totalHarga = totalHarga;
        this.status = status;
    }
    
    public long getIdReservasi(){
        return idReservasi;
    }

    public void setIdReservasi(long idReservasi){
        this.idReservasi = idReservasi;
    }

    public long getIdTamu(){
        return idTamu;
    }

    public void setIdTamu(long idTamu){
        this.idTamu = idTamu;
    }

    public String getKodeReservasi(){
        return kodeReservasi;
    }

    public void setKodeReservasi(String kodeReservasi){
        this.kodeReservasi = kodeReservasi;
    }

    public LocalDate getTanggalCheckin(){
        return tanggalCheckin;
    }

    public void setTanggalCheckin(LocalDate tanggalCheckin){
        this.tanggalCheckin = tanggalCheckin;
    }

    public LocalDate getTanggalCheckout(){
        return tanggalCheckout;
    }

    public void setTanggalCheckout(LocalDate tanggalCheckout){
        this.tanggalCheckout = tanggalCheckout;
    }

    public int getJumlahTamu(){
        return jumlahTamu;
    }

    public void setJumlahTamu(int jumlahTamu){
        this.jumlahTamu = jumlahTamu;
    }

    public JenisReservasi getJenis(){
        return jenis;
    }

    public void setJenis(JenisReservasi jenis){
        this.jenis = jenis;
    }

    public BigDecimal getSubtotal(){
        return subtotal;
    }
    
    public void setSubtotal(BigDecimal subtotal){
        this.subtotal = subtotal;
    }

    public BigDecimal getTotalDiskon(){
        return totalDiskon;
    }

    public void setTotalDiskon(BigDecimal totalDiskon){
        this.totalDiskon = totalDiskon;
    }

    public BigDecimal getTotalHarga(){
        return totalHarga;
    }

    public void setTotalHarga(BigDecimal totalHarga){
        this.totalHarga = totalHarga;
    }

    public StatusReservasi getStatus(){
        return status;
    }
    
    public void setStatus(StatusReservasi status){
        this.status = status;
    }

    public LocalDateTime getCreatedAt(){
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt){
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt(){
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt){
        this.updatedAt = updatedAt;
    }
}
