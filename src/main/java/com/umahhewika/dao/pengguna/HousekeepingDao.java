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
import com.umahhewika.model.pengguna.Housekeeping;
import com.umahhewika.model.pengguna.enums.Role;
import com.umahhewika.model.pengguna.enums.Shift;
import com.umahhewika.util.Koneksi;

public class HousekeepingDao {
    private static final String SELECT_DASAR =
        "SELECT u.id_user, u.username, u.email, u.password, u.nama_lengkap, u.no_hp, u.role, u.foto_profil, u.is_active, u.created_at, u.updated_at, "
        + "h.id_housekeeping, h.kode_pegawai, h.tanggal_bergabung, h.shift "
        + "FROM housekeeping h JOIN users u ON u.id_user = h.id_user ";

    private static final String SQL_FIND_BY_ID_HOUSEKEEPING = SELECT_DASAR + "WHERE h.id_housekeeping = ?";
    private static final String SQL_FIND_BY_ID_USER = SELECT_DASAR + "WHERE h.id_user = ?";
    private static final String SQL_FIND_BY_KODE_PEGAWAI = SELECT_DASAR + "WHERE h.kode_pegawai = ?";
    private static final String SQL_FIND_ALL = SELECT_DASAR + "ORDER BY h.id_housekeeping ASC";

    private static final String SQL_INSERT_USER =
        "INSERT INTO users (username, email, password, nama_lengkap, no_hp, role, foto_profil, is_active) "
        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_INSERT_HOUSEKEEPING =
        "INSERT INTO housekeeping (id_user, kode_pegawai, tanggal_bergabung, shift) "
        + "VALUES (?, ?, ?, ?)";

    private static final String SQL_UPDATE_USER =
        "UPDATE users SET username = ?, email = ?, password = ?, nama_lengkap = ?, no_hp = ?, foto_profil = ?, is_active = ? WHERE id_user = ?";
    private static final String SQL_UPDATE_HOUSEKEEPING =
        "UPDATE housekeeping SET kode_pegawai = ?, tanggal_bergabung = ?, shift = ? WHERE id_housekeeping = ?";

    private static java.time.LocalDateTime toLocalDateTime(java.sql.Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }

    private static java.time.LocalDate toLocalDate(java.sql.Date date) {
        return date == null ? null : date.toLocalDate();
    }

    private Housekeeping mapRow(ResultSet rs) throws SQLException {
        Housekeeping housekeeping = new Housekeeping();
        housekeeping.setIdHousekeeping(rs.getLong("id_housekeeping"));
        housekeeping.setKodePegawai(rs.getString("kode_pegawai"));
        housekeeping.setTanggalBergabung(toLocalDate(rs.getDate("tanggal_bergabung")));
        housekeeping.setShift(Shift.fromDb(rs.getString("shift")));

        housekeeping.setIdUser(rs.getLong("id_user"));
        housekeeping.setUsername(rs.getString("username"));
        housekeeping.setEmail(rs.getString("email"));
        housekeeping.setPassword(rs.getString("password"));
        housekeeping.setNamaLengkap(rs.getString("nama_lengkap"));
        housekeeping.setNoHp(rs.getString("no_hp"));
        housekeeping.setFotoProfil(rs.getString("foto_profil"));
        housekeeping.setRole(Role.fromDb(rs.getString("role")));
        housekeeping.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        housekeeping.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        housekeeping.setActive(rs.getBoolean("is_active"));
        return housekeeping;
    }

    public Housekeeping findByIdHousekeeping(long idHousekeeping) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID_HOUSEKEEPING)) {
            ps.setLong(1, idHousekeeping);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                } else {
                    throw new DataTidakDitemukanException("Housekeeping dengan Id Housekeeping : " + idHousekeeping + " tidak ditemukan");
                }
            }
        }
    }

    public Housekeeping findByIdUser(long idUser) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID_USER)) {
            ps.setLong(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                } else {
                    throw new DataTidakDitemukanException("Housekeeping dengan Id User : " + idUser + " tidak ditemukan");
                }
            }
        }
    }

    public Housekeeping findByKodePegawai(String kodePegawai) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_KODE_PEGAWAI)) {
            ps.setString(1, kodePegawai);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                } else {
                    throw new DataTidakDitemukanException("Housekeeping dengan Kode Pegawai : " + kodePegawai + " tidak ditemukan");
                }
            }
        }
    }

    public List<Housekeeping> findAll() throws SQLException {
        List<Housekeeping> daftar = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL)) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(mapRow(rs));
                }
                return daftar;
            }
        }
    }

    public long insert(Housekeeping housekeeping) throws SQLException {
        try (Connection conn = Koneksi.getConnection()) {
            boolean autoCommitAwal = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                long idUser;
                try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_USER, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, housekeeping.getUsername());
                    ps.setString(2, housekeeping.getEmail());
                    ps.setString(3, housekeeping.getPassword());
                    ps.setString(4, housekeeping.getNamaLengkap());
                    ps.setString(5, housekeeping.getNoHp());
                    ps.setString(6, Role.HOUSEKEEPING.getDbValue());
                    ps.setString(7, housekeeping.getFotoProfil());
                    ps.setBoolean(8, housekeeping.isActive());

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            idUser = keys.getLong(1);
                            housekeeping.setIdUser(idUser);
                        } else {
                            throw new SQLException("Insert users berhasil, tapi id_user tidak didapat");
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_HOUSEKEEPING, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setLong(1, housekeeping.getIdUser());
                    ps.setString(2, housekeeping.getKodePegawai());
                    if (housekeeping.getTanggalBergabung() == null) {
                        ps.setNull(3, Types.DATE);
                    } else {
                        ps.setDate(3, Date.valueOf(housekeeping.getTanggalBergabung()));
                    }
                    if (housekeeping.getShift() == null) {
                        ps.setNull(4, Types.VARCHAR);
                    } else {
                        ps.setString(4, housekeeping.getShift().getDbValue());
                    }

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            housekeeping.setIdHousekeeping(keys.getLong(1));
                        } else {
                            throw new SQLException("Insert housekeeping berhasil, tapi id_housekeeping tidak didapat");
                        }
                    }
                }

                conn.commit();
                return housekeeping.getIdHousekeeping();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(autoCommitAwal);
            }
        }
    }

    public boolean update(Housekeeping housekeeping) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection()) {
            boolean autoCommitAwal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try {
                int ubahUser;
                try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_USER)) {
                    ps.setString(1, housekeeping.getUsername());
                    ps.setString(2, housekeeping.getEmail());
                    ps.setString(3, housekeeping.getPassword());
                    ps.setString(4, housekeeping.getNamaLengkap());
                    ps.setString(5, housekeeping.getNoHp());
                    ps.setString(6, housekeeping.getFotoProfil());
                    ps.setBoolean(7, housekeeping.isActive());
                    ps.setLong(8, housekeeping.getIdUser());

                    ubahUser = ps.executeUpdate();
                }

                int ubahHousekeeping;
                try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_HOUSEKEEPING)) {
                    ps.setString(1, housekeeping.getKodePegawai());
                    if (housekeeping.getTanggalBergabung() == null) {
                        ps.setNull(2, Types.DATE);
                    } else {
                        ps.setDate(2, Date.valueOf(housekeeping.getTanggalBergabung()));
                    }
                    if (housekeeping.getShift() == null) {
                        ps.setNull(3, Types.VARCHAR);
                    } else {
                        ps.setString(3, housekeeping.getShift().getDbValue());
                    }
                    ps.setLong(4, housekeeping.getIdHousekeeping());

                    ubahHousekeeping = ps.executeUpdate();
                }

                if (ubahHousekeeping == 0 || ubahUser == 0) {
                    throw new DataTidakDitemukanException("Data housekeeping tidak ditemukan");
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
}