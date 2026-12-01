package com.umahhewika.model.reservasi;

import com.umahhewika.model.reservasi.enums.MetodePembayaran;
import com.umahhewika.model.reservasi.enums.StatusPembayaran;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Pembayaran {
    private long idPembayaran;
    private long idReservasi;
    private Long idVerifikator;
    private MetodePembayaran metode;
    private BigDecimal jumlah;
    private String namaPengirim;
    private String bankPengirim;
    private String rekeningPengirim;
    private String noReferensi;
    private String buktiTransfer;
    private LocalDateTime waktuTransfer;
    private StatusPembayaran statusVerifikasi;
    private LocalDateTime waktuVerifikasi;
    private String catatan;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;


    public Pembayaran(){
    }

    public Pembayaran(long idReservasi, MetodePembayaran metode, BigDecimal jumlah, StatusPembayaran statusVerifikasi){
        this.idReservasi = idReservasi;
        this.metode = metode;
        this.jumlah = jumlah;
        this.statusVerifikasi = statusVerifikasi;
    }

    public Pembayaran(long idReservasi, MetodePembayaran metode, BigDecimal jumlah, String namaPengirim, String bankPengirim, String rekeningPengirim, String noReferensi, String buktiTransfer, LocalDateTime waktuTransfer, StatusPembayaran statusVerifikasi){
        this(idReservasi, metode, jumlah, statusVerifikasi);
        this.namaPengirim = namaPengirim;
        this.bankPengirim = bankPengirim;
        this.rekeningPengirim = rekeningPengirim;
        this.noReferensi = noReferensi;
        this.buktiTransfer = buktiTransfer;
        this.waktuTransfer = waktuTransfer;
    }

    public long getIdPembayaran(){
        return idPembayaran;
    }

    public void setIdPembayaran(long idPembayaran){
        this.idPembayaran = idPembayaran;
    }

    public long getIdReservasi(){
        return idReservasi;
    }

    public void setIdReservasi(long idReservasi){
        this.idReservasi = idReservasi;
    }

    public Long getIdVerifikator(){
        return idVerifikator;
    }

    public void setIdVerifikator(Long idVerifikator){
        this.idVerifikator = idVerifikator;
    }

    public MetodePembayaran getMetode(){
        return metode;
    }

    public void setMetode(MetodePembayaran metode){
        this.metode = metode;
    }

    public BigDecimal getJumlah(){
        return jumlah;
    }

    public void setJumlah(BigDecimal jumlah){
        this.jumlah = jumlah;
    }

    public String getNamaPengirim(){
        return namaPengirim;
    }

    public void setNamaPengirim(String namaPengirim){
        this.namaPengirim = namaPengirim;
    }

    public String getBankPengirim(){
        return bankPengirim;
    }

    public void setBankPengirim(String bankPengirim){
        this.bankPengirim = bankPengirim;
    }

    public String getRekeningPengirim(){
        return rekeningPengirim;
    }

    public void setRekeningPengirim(String rekeningPengirim){
        this.rekeningPengirim = rekeningPengirim;
    }

    public String getNoReferensi(){
        return noReferensi;
    }

    public void setNoReferensi(String noReferensi){
        this.noReferensi = noReferensi;
    }

    public String getBuktiTransfer(){
        return buktiTransfer;
    }

    public void setBuktiTransfer(String buktiTransfer){
        this.buktiTransfer = buktiTransfer;
    }

    public LocalDateTime getWaktuTransfer(){
        return waktuTransfer;
    }

    public void setWaktuTransfer(LocalDateTime waktuTransfer){
        this.waktuTransfer = waktuTransfer;
    }

    public StatusPembayaran getStatusVerifikasi(){
        return statusVerifikasi;
    }

    public void setStatusVerifikasi(StatusPembayaran statusVerifikasi){
        this.statusVerifikasi = statusVerifikasi;
    }

    public LocalDateTime getWaktuVerifikasi(){
        return waktuVerifikasi;
    }

    public void setWaktuVerifikasi(LocalDateTime waktuVerifikasi){
        this.waktuVerifikasi = waktuVerifikasi;
    }

    public String getCatatan(){
        return catatan;
    }

    public void setCatatan(String catatan){
        this.catatan = catatan;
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
