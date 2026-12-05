package com.umahhewika.dao.member;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.member.JenisMember;
import com.umahhewika.util.Koneksi;

public class JenisMemberDao {
    private static final String SELECT_DASAR =
        "SELECT id_jenis_member, nama_jenis, persen_diskon, benefit, biaya, kuota_voucher, is_active, created_at, updated_at "
        + "FROM jenis_member ";

    private static final String SQL_FIND_BY_ID = SELECT_DASAR + "WHERE id_jenis_member = ?";
    private static final String SQL_FIND_ALL = SELECT_DASAR + "ORDER BY id_jenis_member ASC";
    private static final String SQL_FIND_ACTIVE = SELECT_DASAR + "WHERE is_active = TRUE ORDER BY id_jenis_member ASC";

    private static final String SQL_INSERT =
        "INSERT INTO jenis_member (nama_jenis, persen_diskon, benefit, biaya, kuota_voucher, is_active) "
        + "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
        "UPDATE jenis_member SET nama_jenis = ?, persen_diskon = ?, benefit = ?, biaya = ?, kuota_voucher = ?, is_active = ? "
        + "WHERE id_jenis_member = ?";

    private static LocalDateTime toLocalDateTime(Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }

    private JenisMember mapRow(ResultSet rs) throws SQLException {
        JenisMember jenis = new JenisMember();
        jenis.setIdJenisMember(rs.getLong("id_jenis_member"));
        jenis.setNamaJenis(rs.getString("nama_jenis"));
        jenis.setPersenDiskon(rs.getInt("persen_diskon"));
        jenis.setBenefit(rs.getString("benefit"));
        jenis.setBiaya(rs.getBigDecimal("biaya"));
        jenis.setKuotaVoucher(rs.getInt("kuota_voucher"));
        jenis.setActive(rs.getBoolean("is_active"));
        jenis.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        jenis.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        return jenis;
    }

    public JenisMember findById(long idJenisMember) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID)) {
            ps.setLong(1, idJenisMember);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                } else {
                    throw new DataTidakDitemukanException("Jenis member dengan Id : " + idJenisMember + " tidak ditemukan");
                }
            }
        }
    }

    public List<JenisMember> findAll() throws SQLException {
        List<JenisMember> daftar = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mapRow(rs));
            }
            return daftar;
        }
    }

    public List<JenisMember> findActive() throws SQLException {
        List<JenisMember> daftar = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ACTIVE);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mapRow(rs));
            }
            return daftar;
        }
    }

    public long insert(JenisMember jenisMember) throws SQLException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, jenisMember.getNamaJenis());
            ps.setInt(2, jenisMember.getPersenDiskon());
            ps.setString(3, jenisMember.getBenefit());
            ps.setBigDecimal(4, jenisMember.getBiaya());
            ps.setInt(5, jenisMember.getKuotaVoucher());
            ps.setBoolean(6, jenisMember.isActive());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    jenisMember.setIdJenisMember(id);
                    return id;
                } else {
                    throw new SQLException("Insert jenis_member berhasil, tapi id_jenis_member tidak didapat");
                }
            }
        }
    }

    public boolean update(JenisMember jenisMember) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, jenisMember.getNamaJenis());
            ps.setInt(2, jenisMember.getPersenDiskon());
            ps.setString(3, jenisMember.getBenefit());
            ps.setBigDecimal(4, jenisMember.getBiaya());
            ps.setInt(5, jenisMember.getKuotaVoucher());
            ps.setBoolean(6, jenisMember.isActive());
            ps.setLong(7, jenisMember.getIdJenisMember());

            int baris = ps.executeUpdate();
            if (baris == 0) {
                throw new DataTidakDitemukanException("Data jenis member tidak ditemukan");
            }
            return true;
        }
    }
}