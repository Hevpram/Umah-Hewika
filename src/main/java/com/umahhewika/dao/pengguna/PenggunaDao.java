package com.umahhewika.dao.pengguna;

import java.sql.Statement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.umahhewika.exception.AkunDiblokirException;
import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.exception.LoginGagalException;
import com.umahhewika.model.pengguna.Housekeeping;
import com.umahhewika.model.pengguna.Owner;
import com.umahhewika.model.pengguna.Pengguna;
import com.umahhewika.model.pengguna.Resepsionis;
import com.umahhewika.model.pengguna.Tamu;
import com.umahhewika.model.pengguna.enums.JenisKelamin;
import com.umahhewika.model.pengguna.enums.Role;
import com.umahhewika.model.pengguna.enums.Shift;
import com.umahhewika.util.Koneksi;

public class PenggunaDao {
    private static final String SELECT_DASAR = 
    "SELECT u.id_user, u.username, u.email, u.password, u.nama_lengkap, u.no_hp, "
    + "u.role, u.foto_profil, u.is_active, u.created_at, u.updated_at, "
    + "t.id_tamu, t.nik, t.alamat, t.tanggal_lahir, t.jenis_kelamin, t.is_blacklisted, "
    + "r.id_resepsionis, r.kode_pegawai AS r_kode, r.tanggal_bergabung AS r_tgl, r.shift AS r_shift, "
    + "h.id_housekeeping, h.kode_pegawai AS h_kode, h.tanggal_bergabung AS h_tgl, h.shift AS h_shift, "
    + "o.id_owner, o.nama_usaha "
    + "FROM users u "
    + "LEFT JOIN tamu t ON t.id_user = u.id_user "
    + "LEFT JOIN resepsionis r ON r.id_user = u.id_user "
    + "LEFT JOIN housekeeping h ON h.id_user = u.id_user "
    + "LEFT JOIN owner o ON o.id_user = u.id_user ";
    
    private static final String SQL_FIND_BY_ID = SELECT_DASAR + "WHERE u.id_user = ?";
    private static final String SQL_FIND_BY_EMAIL = SELECT_DASAR + "WHERE LOWER(u.email) = LOWER(?)";
    private static final String SQL_FIND_BY_EMAIL_OR_USERNAME =
            SELECT_DASAR + "WHERE LOWER(u.email) = LOWER(?) OR LOWER(u.username) = LOWER(?)";
    private static final String SQL_EXISTS_USERNAME = "SELECT 1 FROM users WHERE LOWER(username) = LOWER(?) LIMIT 1";
    private static final String SQL_EXISTS_USERNAME_SELAIN =
            "SELECT 1 FROM users WHERE LOWER(username) = LOWER(?) AND id_user <> ? LIMIT 1";
    private static final String SQL_EXISTS_NO_HP_SELAIN =
            "SELECT 1 FROM users WHERE REPLACE(REPLACE(no_hp, ' ', ''), '-', '') = ? AND id_user <> ? LIMIT 1";
    
    //INSERT DATA
    private static final String SQL_INSERT =
        "INSERT INTO users (username, email, password, nama_lengkap, no_hp, role, foto_profil, is_active) "
      + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    
    public long insert (Pengguna pengguna) throws SQLException {
        try (Connection conn = Koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, pengguna.getUsername());
            ps.setString(2, pengguna.getEmail());
            ps.setString(3, pengguna.getPassword());
            ps.setString(4, pengguna.getNamaLengkap());
            ps.setString(5, pengguna.getNoHp());
            ps.setString(6, pengguna.getRole().getDbValue());
            ps.setString(7, pengguna.getFotoProfil());
            ps.setBoolean(8, pengguna.isActive());
    
            ps.executeUpdate();
    
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if(keys.next()) {
                    long idBaru = keys.getLong(1);
                    pengguna.setIdUser(idBaru);
                    return idBaru;
                }
                throw new SQLException("Insert berhasil, tapi Id_User tidak ditemukan");
            }
        }
    }
    
    //UPDATE DATA
    private static final String SQL_UPDATE = 
        "UPDATE users SET username = ?, email = ?, password = ?, nama_lengkap = ?, no_hp = ?, foto_profil = ?, is_active = ? WHERE id_user = ?";
    
    public boolean update (Pengguna pengguna) throws SQLException {
        try (Connection conn = Koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, pengguna.getUsername());
            ps.setString(2, pengguna.getEmail());
            ps.setString(3, pengguna.getPassword());
            ps.setString(4, pengguna.getNamaLengkap());
            ps.setString(5, pengguna.getNoHp());
            ps.setString(6, pengguna.getFotoProfil());
            ps.setBoolean(7, pengguna.isActive());
            ps.setLong(8, pengguna.getIdUser());
            
            return ps.executeUpdate() > 0;
        }
    }

    //UBAH STATUS AKUN AKTIF
    private static final String SQL_UBAH_STATUS_AKTIF = "UPDATE users SET is_active = ? WHERE id_user = ?";

    public boolean ubahStatusAktif (long idUser, boolean aktif) throws SQLException {
        try(Connection conn = Koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_UBAH_STATUS_AKTIF)) {
            ps.setBoolean(1, aktif);
            ps.setLong(2, idUser);

            return ps.executeUpdate() > 0;
        }
    }
    
    public Pengguna findByEmail (String email) throws SQLException, DataTidakDitemukanException {
        try(Connection conn = Koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_EMAIL)) {
            ps.setString(1, email);
            try(ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                throw new DataTidakDitemukanException("Pengguna dengan email " + email + " tidak ditemukan");
            }
        }
    }

    private static java.time.LocalDate toLocalDate(java.sql.Date date) {
        return date == null ? null : date.toLocalDate();
    }

    private static java.time.LocalDateTime toLocalDateTime(java.sql.Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }

    private Pengguna mapRow (ResultSet rs) throws SQLException {
        Role role = Role.fromDb(rs.getString("role"));
        Pengguna pengguna;
        switch (role) {
            case TAMU -> {
                Tamu tamu = new Tamu();
                tamu.setIdTamu(rs.getLong("id_tamu"));
                tamu.setNik(rs.getString("nik"));
                tamu.setAlamat(rs.getString("alamat"));
                tamu.setTanggalLahir(toLocalDate(rs.getDate("tanggal_lahir")));
                tamu.setJenisKelamin(JenisKelamin.fromDb(rs.getString("jenis_kelamin")));
                tamu.setBlacklisted(rs.getBoolean("is_blacklisted"));
                pengguna = tamu;
            }

            case RESEPSIONIS -> {
                Resepsionis resepsionis = new Resepsionis();
                resepsionis.setIdResepsionis(rs.getLong("id_resepsionis"));
                resepsionis.setKodePegawai(rs.getString("r_kode"));
                resepsionis.setTanggalBergabung(toLocalDate(rs.getDate("r_tgl")));
                resepsionis.setShift(Shift.fromDb(rs.getString("r_shift")));
                pengguna = resepsionis;
            }

            case HOUSEKEEPING -> {
                Housekeeping housekeeping = new Housekeeping();
                housekeeping.setIdHousekeeping(rs.getLong("id_housekeeping"));
                housekeeping.setKodePegawai(rs.getString("h_kode"));
                housekeeping.setTanggalBergabung(toLocalDate(rs.getDate("h_tgl")));
                housekeeping.setShift(Shift.fromDb(rs.getString("h_shift")));
                pengguna = housekeeping;
            }

            case OWNER -> {
                Owner owner = new Owner();
                owner.setIdOwner(rs.getLong("id_owner"));
                owner.setNamaUsaha(rs.getString("nama_usaha"));
                pengguna = owner;
            }

            default -> throw new SQLException("Role tidak dikenali :" + role);
        }

        pengguna.setIdUser(rs.getLong("id_user"));
        pengguna.setUsername(rs.getString("username"));
        pengguna.setEmail(rs.getString("email"));
        pengguna.setPassword(rs.getString("password"));
        pengguna.setNamaLengkap(rs.getString("nama_lengkap"));
        pengguna.setNoHp(rs.getString("no_hp"));
        pengguna.setFotoProfil(rs.getString("foto_profil"));
        pengguna.setRole(Role.fromDb(rs.getString("role")));
        pengguna.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        pengguna.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        pengguna.setActive(rs.getBoolean("is_active"));

        return pengguna;
    }

    public Pengguna findById (long idUser) throws SQLException, DataTidakDitemukanException {
        try(Connection conn = Koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID)) {
            ps.setLong(1, idUser);
            try(ResultSet rs = ps.executeQuery()) {
                if(rs.next()) {
                    return mapRow(rs);
                }
                throw new DataTidakDitemukanException("Pengguna dengan id " + idUser + " tidak ditemukan");
            }
        }
    }

    public boolean isUsernameTerpakai(String username) throws SQLException {
        if (username == null || username.isBlank()) {
            return false;
        }
        try (Connection conn = Koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_EXISTS_USERNAME)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean isUsernameTerpakaiSelain(String username, long excludeIdUser) throws SQLException {
        if (username == null || username.isBlank()) {
            return false;
        }
        try (Connection conn = Koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_EXISTS_USERNAME_SELAIN)) {
            ps.setString(1, username.trim());
            ps.setLong(2, excludeIdUser);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean isNoHpTerpakaiSelain(String noHp, long excludeIdUser) throws SQLException {
        if (noHp == null || noHp.isBlank()) {
            return false;
        }
        String bersih = noHp.replaceAll("[\\s-]", "").trim();
        try (Connection conn = Koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_EXISTS_NO_HP_SELAIN)) {
            ps.setString(1, bersih);
            ps.setLong(2, excludeIdUser);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public Pengguna findByEmailOrUsername(String emailAtauUsername) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_EMAIL_OR_USERNAME)) {
            String kunci = emailAtauUsername != null ? emailAtauUsername.trim() : "";
            ps.setString(1, kunci);
            ps.setString(2, kunci);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                throw new DataTidakDitemukanException("Pengguna dengan email/username " + emailAtauUsername + " tidak ditemukan");
            }
        }
    }

    public Pengguna login (String emailAtauUsername, String password) throws LoginGagalException, AkunDiblokirException, SQLException {
        Pengguna pengguna;
        try {
            pengguna = findByEmailOrUsername(emailAtauUsername);
        } catch (DataTidakDitemukanException e) {
            // Email tidak ada disamakan dengan password salah, supaya tidak membocorkan data akun.
            throw new LoginGagalException("Email/username atau password salah");
        }
        if (password == null || !password.equals(pengguna.getPassword())) {
            throw new LoginGagalException("Email/username atau password salah");
        }

        if (!pengguna.isActive()) {
            throw new AkunDiblokirException("Akun sedang dinonaktifkan");
        }
        
        if (pengguna instanceof Tamu tamu && tamu.isBlacklisted()) {
            throw new AkunDiblokirException("Akun anda sedang diblokir");
        }

        return pengguna;
    }

}
