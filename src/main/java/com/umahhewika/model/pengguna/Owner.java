package com.umahhewika.model.pengguna;

import com.umahhewika.model.pengguna.enums.Role;
import com.umahhewika.model.pengguna.kontrak.SuperAdmin;

public class Owner extends Pengguna implements SuperAdmin{
    private long idOwner;
    private String namaUsaha;

    public Owner () {
        setRole(Role.OWNER);
    }

    public Owner (String username, String email, String password, String namaLengkap, String noHp, String namaUsaha) {
        super(username, email, password, namaLengkap, noHp, Role.OWNER);
        this.namaUsaha = namaUsaha;
    }

    @Override
    public String getDashboardFxml() {
        return "owner/dashboard";
    }

    @Override
    public String getRoleLabel() {
        return "Owner";
    }

    @Override
    public void kelolaPegawai() {
        // diisi di langkah controller       
    }
    
    @Override
    public void kelolaTipeKamar() {
        // diisi di langkah controller      
    }
    
    @Override
    public void kelolaPromo() {
        // diisi di langkah controller  
    }
    
    @Override
    public void kelolaJenisMember() {
        // diisi di langkah controller 
    }
    
    @Override
    public void putuskanBlacklist() {
        // diisi di langkah controller 
    }
    
    public long getIdOwner () {
        return idOwner;
    }

    public void setIdOwner (long idOwner) {
        this.idOwner = idOwner;
    }

    public String getNamaUsaha () {
        return namaUsaha;
    }

    public void setNamaUsaha (String namaUsaha) {
        this.namaUsaha = namaUsaha;
    }
}
