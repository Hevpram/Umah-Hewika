package com.umahhewika.model.pengguna;

import java.time.LocalDate;

import com.umahhewika.model.pengguna.enums.Role;
import com.umahhewika.model.pengguna.enums.Shift;
import com.umahhewika.model.pengguna.kontrak.Verifikator;

public class Resepsionis extends Pengguna implements Verifikator{
    private long idResepsionis;
    private String kodePegawai;
    private LocalDate tanggalBergabung;
    private Shift shift;

    public Resepsionis () {
        setRole(Role.RESEPSIONIS);
    }

    public Resepsionis (String username, String email, String password, String namaLengkap, String noHp, String kodePegawai, LocalDate tanggalBergabung, Shift shift) {
        super(username, email, password, namaLengkap, noHp, Role.RESEPSIONIS);
        this.kodePegawai = kodePegawai;
        this.tanggalBergabung = tanggalBergabung;
        this.shift = shift;
    }

    @Override
    public String getDashboardFxml() {
        return "resepsionis/dashboard";
    }

    @Override
    public String getRoleLabel() {
        return "Resepsionis";
    }
    
    @Override
    public void verifikasiPembayaran() {
        // diisi di langkah controller 
    }

    public long getIdResepsionis () {
        return idResepsionis;
    }

    public void setIdResepsionis (long idResepsionis) {
        this.idResepsionis = idResepsionis;
    }

    public String getKodePegawai () {
        return kodePegawai;
    }

    public void setKodePegawai (String kodePegawai) {
        this.kodePegawai = kodePegawai;
    }

    public LocalDate getTanggalBergabung () {
        return tanggalBergabung;
    }

    public void setTanggalBergabung (LocalDate tanggalBergabung) {
        this.tanggalBergabung = tanggalBergabung;
    }

    public Shift getShift () {
        return shift;
    }

    public void setShift (Shift shift) {
        this.shift = shift;
    }
}
