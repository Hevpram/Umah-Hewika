package com.umahhewika.dao.pengguna;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.pengguna.Resepsionis;
import com.umahhewika.model.pengguna.enums.Role;
import com.umahhewika.model.pengguna.enums.Shift;
import com.umahhewika.util.Koneksi;

public class ResepsionisDao {
    private static final String SELECT_DASAR =
        "SELECT u.id_user, u.username, u.email, u.password, u.nama_lengkap, u.no_hp, u.role, u.foto_profil, u.is_active, u.created_at, u.updated_at, "
        + "r.id_resepsionis, r.kode_pegawai, r.tanggal_bergabung, r.shift "
        + "FROM resepsionis r JOIN users u ON u.id_user = r.id_user ";
    
    private static final String SQL_FIND_BY_ID_RESEPSIONIS = SELECT_DASAR + "WHERE r.id_resepsionis = ?";
    private static final String SQL_FIND_BY_ID_USER = SELECT_DASAR + "WHERE r.id_user = ?";
    private static final String SQL_FIND_BY_KODE_PEGAWAI = SELECT_DASAR + "WHERE r.kode_pegawai = ?";
    private static final String SQL_FIND_ALL = SELECT_DASAR + "ORDER BY r.id_resepsionis ASC";

    private static final String SQL_INSERT_USER = 
        "INSERT INTO users (username, email, password, nama_lengkap, no_hp, role, foto_profil, is_active) " 
        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_INSERT_RESEPSIONIS =
        "INSERT INTO resepsionis (id_user, kode_pegawai, tanggal_bergabung, shift) "
        + "VALUES (?, ?, ?, ?)";

    private static final String SQL_UPDATE_USER = 
        "UPDATE users SET username = ?, email = ?, password = ?, nama_lengkap = ?, no_hp = ?, foto_profil = ?, is_active = ? WHERE id_user = ?";
    private static final String SQL_UPDATE_RESEPSIONIS =
        "UPDATE resepsionis set kode_pegawai = ?, tanggal_bergabung = ?, shift = ? WHERE id_resepsionis = ?";

    private static java.time.LocalDateTime toLocalDateTime(java.sql.Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }

    private static java.time.LocalDate toLocalDate(java.sql.Date date) {
        return date == null ? null : date.toLocalDate();
    }

    private Resepsionis mapRow(ResultSet rs) throws SQLException {
        Resepsionis resepsionis = new Resepsionis();
        resepsionis.setIdResepsionis(rs.getLong("id_resepsionis"));
        resepsionis.setKodePegawai(rs.getString("kode_pegawai"));
        resepsionis.setTanggalBergabung(toLocalDate(rs.getDate("tanggal_bergabung")));
        resepsionis.setShift(Shift.fromDb(rs.getString("shift")));

        resepsionis.setIdUser(rs.getLong("id_user"));
        resepsionis.setUsername(rs.getString("username"));
        resepsionis.setEmail(rs.getString("email"));
        resepsionis.setPassword(rs.getString("password"));
        resepsionis.setNamaLengkap(rs.getString("nama_lengkap"));
        resepsionis.setNoHp(rs.getString("no_hp"));
        resepsionis.setFotoProfil(rs.getString("foto_profil"));
        resepsionis.setRole(Role.fromDb(rs.getString("role")));
        resepsionis.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        resepsionis.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        resepsionis.setActive(rs.getBoolean("is_active"));        
        return resepsionis;
    }

    public Resepsionis findByIdResepsionis (long id_resepsionis) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID_RESEPSIONIS)) {
            ps.setLong(1, id_resepsionis);
            try(ResultSet rs = ps.executeQuery()) {
                if(rs.next()) {
                    return mapRow(rs);
                } else {
                    throw new DataTidakDitemukanException("Resepsionis dengan Id Resepsionis : " + id_resepsionis + " tidak ditemukan");
                }
            }
        }
    }

    public Resepsionis findByIdUser (long id_user) throws SQLException, DataTidakDitemukanException {
        try(Connection conn = Koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID_USER)) {
            ps.setLong(1, id_user);
            try(ResultSet rs = ps.executeQuery()) {
                if(rs.next()) {
                    return mapRow(rs);
                } else {
                    throw new DataTidakDitemukanException("Resepsionis dengan Id User : " + id_user + " tidak ditemukan");
                }
            }
        }
    }

    public Resepsionis findByKodePegawai (String kode_pegawai) throws SQLException, DataTidakDitemukanException {
        try(Connection conn = Koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_KODE_PEGAWAI)) {
            ps.setString(1, kode_pegawai);
            try (ResultSet rs = ps.executeQuery()) {
                if(rs.next()) {
                    return mapRow(rs);
                } else {
                    throw new DataTidakDitemukanException("Resepsionis dengan Kode Pegawai : " + kode_pegawai + " tidak ditemukan");
                }
            }
        }
    }

    public List<Resepsionis> findAll() throws SQLException {
        List<Resepsionis> daftar = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL)) {
            try(ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(mapRow(rs));
                }
                return daftar;
            }
        }
    }

    public long insert(Resepsionis resepsionis) throws SQLException {
        try(Connection conn = Koneksi.getConnection()) {
            boolean autoCommitAwal = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                long idUser;
                try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_USER, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, resepsionis.getUsername());
                    ps.setString(2, resepsionis.getEmail());
                    ps.setString(3, resepsionis.getPassword());
                    ps.setString(4, resepsionis.getNamaLengkap());
                    ps.setString(5, resepsionis.getNoHp());
                    ps.setString(6, Role.RESEPSIONIS.getDbValue());
                    ps.setString(7, resepsionis.getFotoProfil());
                    ps.setBoolean(8, resepsionis.isActive());

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            idUser = keys.getLong(1);
                            resepsionis.setIdUser(idUser);
                        } else {
                            throw new SQLException("Insert users berhasil, tapi id_user tidak didapat");
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_RESEPSIONIS, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setLong(1, resepsionis.getIdUser());
                    ps.setString(2, resepsionis.getKodePegawai());
                    if (resepsionis.getTanggalBergabung() == null) {
                        ps.setNull(3, Types.DATE);
                    } else {
                        ps.setDate(3, Date.valueOf(resepsionis.getTanggalBergabung()));
                    }
                    if (resepsionis.getShift() ==  null) {
                        ps.setNull(4, Types.VARCHAR);
                    } else {
                        ps.setString(4, resepsionis.getShift().getDbValue());
                    }

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if(keys.next()) {
                            resepsionis.setIdResepsionis(keys.getLong(1));
                        } else {
                            throw new SQLException("Insert resepsionis berhasil, tapi id_resepsionis tidak didapat");
                        }
                    }
                }

                conn.commit();
                return resepsionis.getIdResepsionis();
            }
            catch (SQLException e) {
                conn.rollback();
                throw e;
            }
            finally {
                conn.setAutoCommit(autoCommitAwal);
            }
        }
    }

    public boolean update(Resepsionis resepsionis) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection()) {
            boolean autoCommitAwal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try {
                int ubahUser;
                try(PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_USER)) {
                    ps.setString(1, resepsionis.getUsername());
                    ps.setString(2, resepsionis.getEmail());
                    ps.setString(3, resepsionis.getPassword());
                    ps.setString(4, resepsionis.getNamaLengkap());
                    ps.setString(5, resepsionis.getNoHp());
                    ps.setString(6, resepsionis.getFotoProfil());
                    ps.setBoolean(7, resepsionis.isActive());
                    ps.setLong(8, resepsionis.getIdUser());
                    
                    ubahUser = ps.executeUpdate();
                }

                int ubahResepsionis;
                try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_RESEPSIONIS)) {
                    ps.setString(1, resepsionis.getKodePegawai());
                    if (resepsionis.getTanggalBergabung() == null) {
                        ps.setNull(2, Types.DATE);
                    } else {
                        ps.setDate(2, Date.valueOf(resepsionis.getTanggalBergabung()));
                    }
                    if (resepsionis.getShift() == null) {
                        ps.setNull(3, Types.VARCHAR);
                    } else {
                        ps.setString(3, resepsionis.getShift().getDbValue());
                    }
                    ps.setLong(4, resepsionis.getIdResepsionis());

                    ubahResepsionis = ps.executeUpdate();
                }

                if(ubahResepsionis == 0 || ubahUser == 0) {
                    throw new DataTidakDitemukanException("Data tidak berhasil disimpan");
                }

                conn.commit();
                return true;
            }
            catch (SQLException | DataTidakDitemukanException e) {
                conn.rollback();
                throw e;
            }
            finally {
                conn.setAutoCommit(autoCommitAwal);
            }
        }
    }
} 
