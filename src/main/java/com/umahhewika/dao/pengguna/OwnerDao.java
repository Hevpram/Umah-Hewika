package com.umahhewika.dao.pengguna;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.pengguna.Owner;
import com.umahhewika.model.pengguna.enums.Role;
import com.umahhewika.util.Koneksi;

public class OwnerDao {
    private static final String SELECT_DASAR =
        "SELECT u.id_user, u.username, u.email, u.password, u.nama_lengkap, u.no_hp, u.role, u.foto_profil, u.is_active, u.created_at, u.updated_at, "
        + "o.id_owner, o.nama_usaha "
        + "FROM owner o JOIN users u ON u.id_user = o.id_user ";

    private static final String SQL_FIND_BY_ID_OWNER = SELECT_DASAR + "WHERE o.id_owner = ?";
    private static final String SQL_FIND_BY_ID_USER = SELECT_DASAR + "WHERE o.id_user = ?";
    private static final String SQL_FIND_ALL = SELECT_DASAR + "ORDER BY o.id_owner ASC";

    private static final String SQL_INSERT_USER =
        "INSERT INTO users (username, email, password, nama_lengkap, no_hp, role, foto_profil, is_active) "
        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_INSERT_OWNER =
        "INSERT INTO owner (id_user, nama_usaha) VALUES (?, ?)";

    private static final String SQL_UPDATE_USER =
        "UPDATE users SET username = ?, email = ?, password = ?, nama_lengkap = ?, no_hp = ?, foto_profil = ?, is_active = ? WHERE id_user = ?";
    private static final String SQL_UPDATE_OWNER =
        "UPDATE owner SET nama_usaha = ? WHERE id_owner = ?";

    private static java.time.LocalDateTime toLocalDateTime(java.sql.Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }

    private Owner mapRow(ResultSet rs) throws SQLException {
        Owner owner = new Owner();
        owner.setIdOwner(rs.getLong("id_owner"));
        owner.setNamaUsaha(rs.getString("nama_usaha"));

        owner.setIdUser(rs.getLong("id_user"));
        owner.setUsername(rs.getString("username"));
        owner.setEmail(rs.getString("email"));
        owner.setPassword(rs.getString("password"));
        owner.setNamaLengkap(rs.getString("nama_lengkap"));
        owner.setNoHp(rs.getString("no_hp"));
        owner.setFotoProfil(rs.getString("foto_profil"));
        owner.setRole(Role.fromDb(rs.getString("role")));
        owner.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        owner.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        owner.setActive(rs.getBoolean("is_active"));
        return owner;
    }

    public Owner findByIdOwner(long idOwner) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID_OWNER)) {
            ps.setLong(1, idOwner);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                } else {
                    throw new DataTidakDitemukanException("Owner dengan Id Owner : " + idOwner + " tidak ditemukan");
                }
            }
        }
    }

    public Owner findByIdUser(long idUser) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID_USER)) {
            ps.setLong(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                } else {
                    throw new DataTidakDitemukanException("Owner dengan Id User : " + idUser + " tidak ditemukan");
                }
            }
        }
    }

    public List<Owner> findAll() throws SQLException {
        List<Owner> daftar = new ArrayList<>();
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

    public long insert(Owner owner) throws SQLException {
        try (Connection conn = Koneksi.getConnection()) {
            boolean autoCommitAwal = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                long idUser;
                try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_USER, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, owner.getUsername());
                    ps.setString(2, owner.getEmail());
                    ps.setString(3, owner.getPassword());
                    ps.setString(4, owner.getNamaLengkap());
                    ps.setString(5, owner.getNoHp());
                    ps.setString(6, Role.OWNER.getDbValue());
                    ps.setString(7, owner.getFotoProfil());
                    ps.setBoolean(8, owner.isActive());

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            idUser = keys.getLong(1);
                            owner.setIdUser(idUser);
                        } else {
                            throw new SQLException("Insert users berhasil, tapi id_user tidak didapat");
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_OWNER, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setLong(1, owner.getIdUser());
                    ps.setString(2, owner.getNamaUsaha());

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            owner.setIdOwner(keys.getLong(1));
                        } else {
                            throw new SQLException("Insert owner berhasil, tapi id_owner tidak didapat");
                        }
                    }
                }

                conn.commit();
                return owner.getIdOwner();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(autoCommitAwal);
            }
        }
    }

    public boolean update(Owner owner) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection()) {
            boolean autoCommitAwal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try {
                int ubahUser;
                try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_USER)) {
                    ps.setString(1, owner.getUsername());
                    ps.setString(2, owner.getEmail());
                    ps.setString(3, owner.getPassword());
                    ps.setString(4, owner.getNamaLengkap());
                    ps.setString(5, owner.getNoHp());
                    ps.setString(6, owner.getFotoProfil());
                    ps.setBoolean(7, owner.isActive());
                    ps.setLong(8, owner.getIdUser());

                    ubahUser = ps.executeUpdate();
                }

                int ubahOwner;
                try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_OWNER)) {
                    ps.setString(1, owner.getNamaUsaha());
                    ps.setLong(2, owner.getIdOwner());

                    ubahOwner = ps.executeUpdate();
                }

                if (ubahOwner == 0 || ubahUser == 0) {
                    throw new DataTidakDitemukanException("Data owner tidak ditemukan");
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