package com.umahhewika.dao.pengguna;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.pengguna.Tamu;
import com.umahhewika.model.pengguna.enums.JenisKelamin;
import com.umahhewika.model.pengguna.enums.Role;
import com.umahhewika.util.Koneksi;

public class TamuDao {
    private static final String SELECT_DASAR = 
        "SELECT u.id_user, u.username, u.email, u.password, u.nama_lengkap, u.no_hp, u.role, u.foto_profil, u.is_active, u.created_at, u.updated_at, "
        + "t.id_tamu, t.nik, t.alamat, t.tanggal_lahir, t.jenis_kelamin, t.is_blacklisted "
        + "FROM tamu t JOIN users u ON u.id_user = t.id_user ";

    private static final String SQL_FIND_BY_ID = SELECT_DASAR + "WHERE t.id_tamu = ?";
    private static final String SQL_FIND_BY_ID_USER = SELECT_DASAR + "WHERE t.id_user = ?";
    private static final String SQL_FIND_BY_EMAIL = SELECT_DASAR + "WHERE u.email = ?";
    
    private static java.time.LocalDateTime toLocalDateTime (java.sql.Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }

    private static java.time.LocalDate toLocalDate(java.sql.Date date) {
        return date == null ? null : date.toLocalDate();
    }

    private Tamu mapRow(ResultSet rs) throws SQLException {
        Tamu tamu = new Tamu();
        tamu.setIdTamu(rs.getLong("id_tamu"));
        tamu.setNik(rs.getString("nik"));
        tamu.setAlamat(rs.getString("alamat"));
        tamu.setTanggalLahir(toLocalDate(rs.getDate("tanggal_lahir")));
        tamu.setJenisKelamin(JenisKelamin.fromDb(rs.getString("jenis_kelamin")));
        tamu.setBlacklisted(rs.getBoolean("is_blacklisted"));

        tamu.setIdUser(rs.getLong("id_user"));
        tamu.setUsername(rs.getString("username"));
        tamu.setEmail(rs.getString("email"));
        tamu.setPassword(rs.getString("password"));
        tamu.setNamaLengkap(rs.getString("nama_lengkap"));
        tamu.setNoHp(rs.getString("no_hp"));
        tamu.setFotoProfil(rs.getString("foto_profil"));
        tamu.setRole(Role.fromDb(rs.getString("role")));
        tamu.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        tamu.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        tamu.setActive(rs.getBoolean("is_active"));

        return tamu;
    }

    public  Tamu findByEmail (String email) throws SQLException, DataTidakDitemukanException {
        try(Connection conn = Koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_EMAIL)) {
            ps.setString(1, email);
            try(ResultSet rs = ps.executeQuery()) {
                if(rs.next()) {
                    return mapRow(rs);
                }
                throw new DataTidakDitemukanException("Data tidak ditemukan" + email);
            }
        }
    }

    public Tamu findById (long idTamu) throws SQLException, DataTidakDitemukanException {
        try(Connection conn = Koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID)) {
            ps.setLong(1, idTamu);
            try(ResultSet rs = ps.executeQuery()) {
                if(rs.next()) {
                    return mapRow(rs);
                }
                throw new DataTidakDitemukanException("Id Anda Tidak Ditemukan : " + idTamu);
            }
        }
    }

    // public Tamu findByIdUser (long idUser) throws SQLException, DataTidakDitemukanException {
    //     try(Connection conn = Koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID_USER)) {
            
    //     }
    // }
}
