package com.umahhewika.model.kamar;

import com.umahhewika.model.kamar.enums.StatusKebersihan;
import java.time.LocalDateTime;

/**
 * Model tabel kebersihan (satu sesi checklist kamar).
 */
public class Kebersihan {

    private long idKebersihan;
    private long idKamar;
    private long idHousekeeping;
    private boolean gantiSprei;
    private boolean bersihKamarMandi;
    private boolean isiPerlengkapan;
    private boolean vakumPel;
    private boolean lapPerabot;
    private boolean cekElektronik;
    private boolean buangSampah;
    private StatusKebersihan status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Kebersihan() {
    }

    public Kebersihan(long idKamar, long idHousekeeping, boolean gantiSprei, boolean bersihKamarMandi,
            boolean isiPerlengkapan, boolean vakumPel, boolean lapPerabot, boolean cekElektronik,
            boolean buangSampah, StatusKebersihan status) {
        this.idKamar = idKamar;
        this.idHousekeeping = idHousekeeping;
        this.gantiSprei = gantiSprei;
        this.bersihKamarMandi = bersihKamarMandi;
        this.isiPerlengkapan = isiPerlengkapan;
        this.vakumPel = vakumPel;
        this.lapPerabot = lapPerabot;
        this.cekElektronik = cekElektronik;
        this.buangSampah = buangSampah;
        this.status = status;
    }

    public long getIdKebersihan() {
        return idKebersihan;
    }

    public void setIdKebersihan(long idKebersihan) {
        this.idKebersihan = idKebersihan;
    }

    public long getIdKamar() {
        return idKamar;
    }

    public void setIdKamar(long idKamar) {
        this.idKamar = idKamar;
    }

    public long getIdHousekeeping() {
        return idHousekeeping;
    }

    public void setIdHousekeeping(long idHousekeeping) {
        this.idHousekeeping = idHousekeeping;
    }

    public boolean isGantiSprei() {
        return gantiSprei;
    }

    public void setGantiSprei(boolean gantiSprei) {
        this.gantiSprei = gantiSprei;
    }

    public boolean isBersihKamarMandi() {
        return bersihKamarMandi;
    }

    public void setBersihKamarMandi(boolean bersihKamarMandi) {
        this.bersihKamarMandi = bersihKamarMandi;
    }

    public boolean isIsiPerlengkapan() {
        return isiPerlengkapan;
    }

    public void setIsiPerlengkapan(boolean isiPerlengkapan) {
        this.isiPerlengkapan = isiPerlengkapan;
    }

    public boolean isVakumPel() {
        return vakumPel;
    }

    public void setVakumPel(boolean vakumPel) {
        this.vakumPel = vakumPel;
    }

    public boolean isLapPerabot() {
        return lapPerabot;
    }

    public void setLapPerabot(boolean lapPerabot) {
        this.lapPerabot = lapPerabot;
    }

    public boolean isCekElektronik() {
        return cekElektronik;
    }

    public void setCekElektronik(boolean cekElektronik) {
        this.cekElektronik = cekElektronik;
    }

    public boolean isBuangSampah() {
        return buangSampah;
    }

    public void setBuangSampah(boolean buangSampah) {
        this.buangSampah = buangSampah;
    }

    public StatusKebersihan getStatus() {
        return status;
    }

    public void setStatus(StatusKebersihan status) {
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
