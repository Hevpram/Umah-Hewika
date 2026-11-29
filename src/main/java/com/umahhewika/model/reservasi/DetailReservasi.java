package com.umahhewika.model.reservasi;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class DetailReservasi {
    private long idDetailReservasi;
    private long idReservasi;
    private Long idKamar;
    private BigDecimal hargaPerMalam;
    private int jumlahMalam;
    private BigDecimal subtotal;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public DetailReservasi(){
    }

    public DetailReservasi(long idReservasi, Long idKamar, BigDecimal hargaPerMalam, int jumlahMalam, BigDecimal subtotal){
        this.idReservasi = idReservasi;
        this.idKamar = idKamar;
        this.hargaPerMalam = hargaPerMalam;
        this.jumlahMalam = jumlahMalam;
        this.subtotal = subtotal;
    }

    public long getIdDetailReservasi(){
        return idDetailReservasi;
    }

    public void setIdDetailReservasi(long idDetailReservasi){
        this.idDetailReservasi = idDetailReservasi;
    }

    public long getIdReservasi(){
        return idReservasi;
    }

    public void setIdReservasi(long idReservasi){
        this.idReservasi = idReservasi;
    }

    public Long getIdKamar(){
        return idKamar;
    }

    public void setIdKamar(Long idKamar){
        this.idKamar = idKamar;
    }

    public BigDecimal getHargaPerMalam(){
        return hargaPerMalam;
    }

    public void setHargaPerMalam(BigDecimal hargaPerMalam){
        this.hargaPerMalam = hargaPerMalam;
    }

    public int getJumlahMalam(){
        return jumlahMalam;
    }

    public void setJumlahMalam(int jumlahMalam){
        this.jumlahMalam = jumlahMalam;
    }

    public BigDecimal getSubtotal(){
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal){
        this.subtotal = subtotal;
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


