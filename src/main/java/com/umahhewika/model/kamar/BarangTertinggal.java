package com.umahhewika.model.kamar;

import com.umahhewika.model.kamar.enums.StatusBarangTertinggal;
import java.time.LocalDateTime;

/**
 * Model tabel barang_tertinggal.
 */
public class BarangTertinggal {

    private long idBarang;
    private long idResepsionis;
    private Long idKamar;
    private Long idReservasi;
    private String namaBarang;
    private String foto;
    private String lokasiDitemukan;
    private String noWaPemilik;
    private StatusBarangTertinggal status;
    private String catatan;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public BarangTertinggal() {
        this.status = StatusBarangTertinggal.BELUM_DIAMBIL;
    }

    public BarangTertinggal(long idResepsionis, Long idKamar, Long idReservasi, String namaBarang, String foto,
            String lokasiDitemukan, String noWaPemilik, StatusBarangTertinggal status, String catatan) {
        this.idResepsionis = idResepsionis;
        this.idKamar = idKamar;
        this.idReservasi = idReservasi;
        this.namaBarang = namaBarang;
        this.foto = foto;
        this.lokasiDitemukan = lokasiDitemukan;
        this.noWaPemilik = noWaPemilik;
        this.status = status;
        this.catatan = catatan;
    }

    public long getIdBarang() {
        return idBarang;
    }

    public void setIdBarang(long idBarang) {
        this.idBarang = idBarang;
    }

    public long getIdResepsionis() {
        return idResepsionis;
    }

    public void setIdResepsionis(long idResepsionis) {
        this.idResepsionis = idResepsionis;
    }

    public Long getIdKamar() {
        return idKamar;
    }

    public void setIdKamar(Long idKamar) {
        this.idKamar = idKamar;
    }

    public Long getIdReservasi() {
        return idReservasi;
    }

    public void setIdReservasi(Long idReservasi) {
        this.idReservasi = idReservasi;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
    }

    public String getFoto() {
        return foto;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }

    public String getLokasiDitemukan() {
        return lokasiDitemukan;
    }

    public void setLokasiDitemukan(String lokasiDitemukan) {
        this.lokasiDitemukan = lokasiDitemukan;
    }

    public String getNoWaPemilik() {
        return noWaPemilik;
    }

    public void setNoWaPemilik(String noWaPemilik) {
        this.noWaPemilik = noWaPemilik;
    }

    public StatusBarangTertinggal getStatus() {
        return status;
    }

    public void setStatus(StatusBarangTertinggal status) {
        this.status = status;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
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
