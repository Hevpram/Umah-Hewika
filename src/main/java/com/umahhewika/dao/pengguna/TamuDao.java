package com.umahhewika.dao.pengguna;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;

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

    // INSERT ke tabel users dulu (role tamu), baru ke tabel tamu.
    private static final String SQL_INSERT_USER =
        "INSERT INTO users (username, email, password, nama_lengkap, no_hp, role, foto_profil, is_active) "
      + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_INSERT_TAMU =
        "INSERT INTO tamu (id_user, nik, alamat, tanggal_lahir, jenis_kelamin, is_blacklisted) "
      + "VALUES (?, ?, ?, ?, ?, ?)";

    // UPDATE profil: field umum di users (termasuk foto) plus data khusus tamu.
    private static final String SQL_UPDATE_USER =
        "UPDATE users SET username = ?, email = ?, password = ?, nama_lengkap = ?, no_hp = ?, foto_profil = ?, is_active = ? WHERE id_user = ?";
    private static final String SQL_UPDATE_TAMU =
        "UPDATE tamu SET nik = ?, alamat = ?, tanggal_lahir = ?, jenis_kelamin = ? WHERE id_tamu = ?";

    private static final String SQL_UBAH_STATUS_BLACKLIST =
        "UPDATE tamu SET is_blacklisted = ? WHERE id_tamu = ?";

    private static java.time.LocalDateTime toLocalDateTime (java.sql.Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }

    private static java.time.LocalDate toLocalDate(java.sql.Date date) {
        return date == null ? null : date.toLocalDate();
    }

    // Isi objek Tamu dari satu baris hasil JOIN users + tamu.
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

    // Cari tamu berdasarkan email. Kalau tidak ketemu, lempar exception (bukan return null).
    public Tamu findByEmail (String email) throws SQLException, DataTidakDitemukanException {
        try(Connection conn = Koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_EMAIL)) {
            ps.setString(1, email);
            try(ResultSet rs = ps.executeQuery()) {
                if(rs.next()) {
                    return mapRow(rs);
                }
                throw new DataTidakDitemukanException("Tamu dengan email " + email + " tidak ditemukan");
            }
        }
    }

    // Cari tamu berdasarkan id_tamu.
    public Tamu findById (long idTamu) throws SQLException, DataTidakDitemukanException {
        try(Connection conn = Koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID)) {
            ps.setLong(1, idTamu);
            try(ResultSet rs = ps.executeQuery()) {
                if(rs.next()) {
                    return mapRow(rs);
                }
                throw new DataTidakDitemukanException("Tamu dengan id " + idTamu + " tidak ditemukan");
            }
        }
    }

    // Cari tamu berdasarkan id_user (foreign key ke tabel users).
    public Tamu findByIdUser (long idUser) throws SQLException, DataTidakDitemukanException {
        try(Connection conn = Koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID_USER)) {
            ps.setLong(1, idUser);
            try(ResultSet rs = ps.executeQuery()) {
                if(rs.next()) {
                    return mapRow(rs);
                }
                throw new DataTidakDitemukanException("Tamu dengan id user " + idUser + " tidak ditemukan");
            }
        }
    }

    // Daftar akun baru: simpan baris users (role tamu), lalu baris tamu, dalam satu transaksi.
    // Kalau salah satu gagal, keduanya dibatalkan (rollback).
    public long insert (Tamu tamu) throws SQLException {
        try (Connection conn = Koneksi.getConnection()) {
            boolean autoCommitAwal = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                long idUser;
                try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_USER, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, tamu.getUsername());
                    ps.setString(2, tamu.getEmail());
                    ps.setString(3, tamu.getPassword());
                    ps.setString(4, tamu.getNamaLengkap());
                    ps.setString(5, tamu.getNoHp());
                    ps.setString(6, Role.TAMU.getDbValue());
                    ps.setString(7, tamu.getFotoProfil());
                    ps.setBoolean(8, tamu.isActive());
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            idUser = keys.getLong(1);
                            tamu.setIdUser(idUser);
                            tamu.setRole(Role.TAMU);
                        } else {
                            throw new SQLException("Insert users berhasil, tapi id_user tidak ditemukan");
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_TAMU, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setLong(1, idUser);
                    ps.setString(2, tamu.getNik());
                    ps.setString(3, tamu.getAlamat());
                    if (tamu.getTanggalLahir() == null) {
                        ps.setNull(4, Types.DATE);
                    } else {
                        ps.setDate(4, Date.valueOf(tamu.getTanggalLahir()));
                    }
                    if (tamu.getJenisKelamin() == null) {
                        ps.setNull(5, Types.VARCHAR);
                    } else {
                        ps.setString(5, tamu.getJenisKelamin().getDbValue());
                    }
                    ps.setBoolean(6, tamu.isBlacklisted());
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            long idTamu = keys.getLong(1);
                            tamu.setIdTamu(idTamu);
                        } else {
                            throw new SQLException("Insert tamu berhasil, tapi id_tamu tidak ditemukan");
                        }
                    }
                }

                conn.commit();
                return tamu.getIdTamu();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(autoCommitAwal);
            }
        }
    }

    // Ubah profil tamu: data users (termasuk foto_profil) dan data tamu (nik, alamat, tanggal lahir, jenis kelamin).
    public boolean update (Tamu tamu) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection()) {
            boolean autoCommitAwal = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                int ubahUser;
                try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_USER)) {
                    ps.setString(1, tamu.getUsername());
                    ps.setString(2, tamu.getEmail());
                    ps.setString(3, tamu.getPassword());
                    ps.setString(4, tamu.getNamaLengkap());
                    ps.setString(5, tamu.getNoHp());
                    ps.setString(6, tamu.getFotoProfil());
                    ps.setBoolean(7, tamu.isActive());
                    ps.setLong(8, tamu.getIdUser());
                    ubahUser = ps.executeUpdate();
                }

                int ubahTamu;
                try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_TAMU)) {
                    ps.setString(1, tamu.getNik());
                    ps.setString(2, tamu.getAlamat());
                    if (tamu.getTanggalLahir() == null) {
                        ps.setNull(3, Types.DATE);
                    } else {
                        ps.setDate(3, Date.valueOf(tamu.getTanggalLahir()));
                    }
                    if (tamu.getJenisKelamin() == null) {
                        ps.setNull(4, Types.VARCHAR);
                    } else {
                        ps.setString(4, tamu.getJenisKelamin().getDbValue());
                    }
                    ps.setLong(5, tamu.getIdTamu());
                    ubahTamu = ps.executeUpdate();
                }

                if (ubahUser == 0 || ubahTamu == 0) {
                    throw new DataTidakDitemukanException("Tamu dengan id " + tamu.getIdTamu() + " tidak ditemukan");
                }

                conn.commit();
                return true;
            } catch (SQLException | DataTidakDitemukanException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(autoCommitAwal);
            }
        }
    }

    // Ubah status blacklist tamu. Dipakai saat Owner menyetujui atau mencabut pengajuan blacklist.
    public boolean ubahStatusBlacklist (long idTamu, boolean blacklisted) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_UBAH_STATUS_BLACKLIST)) {
            ps.setBoolean(1, blacklisted);
            ps.setLong(2, idTamu);
            if (ps.executeUpdate() == 0) {
                throw new DataTidakDitemukanException("Tamu dengan id " + idTamu + " tidak ditemukan");
            }
            return true;
        }
    }
}
