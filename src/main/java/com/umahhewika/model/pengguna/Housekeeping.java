package com.umahhewika.model.pengguna;

import java.time.LocalDate;

import com.umahhewika.model.pengguna.enums.Role;
import com.umahhewika.model.pengguna.enums.Shift;
import com.umahhewika.model.pengguna.kontrak.PetugasKebersihan;

public class Housekeeping extends Pengguna implements PetugasKebersihan {
    private long idHousekeeping;
    private String kodePegawai;
    private LocalDate tanggalBergabung;
    private Shift shift;

    public Housekeeping () {
        setRole(Role.HOUSEKEEPING);
    }

    public Housekeeping (String username, String email, String password, String namaLengkap, String noHp, long idHousekeeping, String kodePegawai, LocalDate tanggalBergabung, Shift shift) {
        super(username, email, password, namaLengkap, noHp, Role.HOUSEKEEPING);
        this.idHousekeeping = idHousekeeping;
        this.kodePegawai = kodePegawai;
        this.tanggalBergabung = tanggalBergabung;
        this.shift = shift;
    }

    @Override
    public String getDashboardFxml() {
        return "housekeeping/dashboard";
    }

    @Override
    public String getRoleLabel() {
        return "Housekeeping";
    }

    @Override
    public void updateStatusKebersihan() {
        // diisi di langkah controller 
    }

    @Override
    public void laporkanKerusakan() {
        // diisi di langkah controller 
    }

    public long getIdHousekeeping () {
        return idHousekeeping;
    }

    public void setIdHousekeeping (long idHousekeeping) {
        this.idHousekeeping = idHousekeeping;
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

    public void setshift (Shift shift) {
        this.shift = shift;
    }
}
