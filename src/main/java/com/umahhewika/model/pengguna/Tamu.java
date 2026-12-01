package com.umahhewika.model.pengguna;
import com.umahhewika.model.pengguna.enums.Role;
import com.umahhewika.model.pengguna.enums.JenisKelamin;

import java.time.LocalDate;

public class Tamu extends Pengguna {
    private long idTamu;
    private String nik;
    private String alamat;
    private LocalDate tanggalLahir;
    private JenisKelamin jenisKelamin;
    private boolean isBlacklisted;

    public Tamu () {
        setRole(Role.TAMU);
    }

    public Tamu (String username, String email, String password, String namaLengkap, String noHp, String nik, String alamat, LocalDate tanggalLahir, JenisKelamin jenisKelamin) {
        super(username, email, password, namaLengkap, noHp, Role.TAMU);
        this.nik = nik;
        this.alamat = alamat;
        this.tanggalLahir = tanggalLahir;
        this.jenisKelamin = jenisKelamin;
    }

    @Override
    public String getDashboardFxml() {
        return "tamu/dashboard";
    }

    @Override
    public String getRoleLabel() {
        return "Tamu";
    }

    public long getIdTamu () {
        return idTamu;
    }

    public void setIdTamu (long idTamu) {
        this.idTamu = idTamu;
    }

    public String getNik () {
        return nik;
    }

    public void setNik (String nik) {
        this.nik = nik;
    }

    public String getAlamat () {
        return alamat;
    }

    public void setAlamat (String alamat) {
        this.alamat = alamat;
    }

    public LocalDate getTanggalLahir () {
        return tanggalLahir;
    }

    public void setTanggalLahir (LocalDate tanggalLahir) {
        this.tanggalLahir = tanggalLahir;
    }

    public JenisKelamin getJenisKelamin () {
        return jenisKelamin;
    }

    public void setJenisKelamin (JenisKelamin jenisKelamin) {
        this.jenisKelamin = jenisKelamin;
    }

    public boolean isBlacklisted () {
        return isBlacklisted;
    }

    public void setBlacklisted (boolean isBlacklisted) {
        this.isBlacklisted = isBlacklisted;
    }
}
