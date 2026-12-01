package com.umahhewika.model.pengguna;
import java.time.LocalDateTime;

import com.umahhewika.model.pengguna.enums.Role;

public abstract class Pengguna {
    private long idUser;
    private String username;
    private String email;
    private String password;
    private String namaLengkap;
    private String noHp;
    private Role role;
    private String fotoProfil;
    private boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    protected Pengguna () {
        this.isActive = true;
    }

    protected Pengguna(String username, String email, String password, String namaLengkap, String noHp, Role role) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.namaLengkap = namaLengkap;
        this.noHp = noHp;
        this.role = role;
        this.isActive = true;
    }

    public abstract String getDashboardFxml ();
    public abstract String getRoleLabel ();

    public String getUsername () {
        return username;
    }
    
    public void setUsername (String username) {
        this.username = username;
    }

    public String getEmail () {
        return email;
    }
    
    public void setEmail (String email) {
        this.email = email;
    }

    public String getPassword () {
        return password;
    }
    
    public void setPassword (String password) {
        this.password = password;
    }

    public String getNamaLengkap () {
        return namaLengkap;
    }
    
    public void setNamaLengkap (String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public String getNoHp () {
        return noHp;
    }
    
    public void setNoHp (String noHp) {
        this.noHp = noHp;
    }

    public String getFotoProfil () {
        return fotoProfil;
    }
    
    public void setFotoProfil (String fotoProfil) {
        this.fotoProfil = fotoProfil;
    }

    public long getIdUser () {
        return idUser;
    }

    public void setIdUser (long idUser) {
        this.idUser = idUser;
    }

    public Role getRole () {
        return role;
    }
    
    public void setRole (Role role) {
        this.role = role;
    }

    public LocalDateTime getCreatedAt () {
        return createdAt;
    }
    
    public void setCreatedAt (LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt () {
        return updatedAt;
    }
    
    public void setUpdatedAt (LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public boolean isActive () {
        return isActive;
    }

    public void setActive (boolean isActive) {
        this.isActive = isActive;
    }

    @Override
    public String toString () {
        return getRoleLabel() + "{" + username + "}";
    }
}
