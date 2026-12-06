package com.umahhewika.dao.member;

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
import com.umahhewika.model.member.Promo;
import com.umahhewika.util.Koneksi;

public class PromoDao {
    private static final String SELECT_DASAR =
        "SELECT id_promo, kode_promo, nama_promo, persen_diskon, tanggal_mulai, tanggal_selesai, keterangan_periode, is_active, created_at, updated_at "
        + "FROM promo ";

    private static final String SQL_FIND_BY_ID = SELECT_DASAR + "WHERE id_promo = ?";
    private static final String SQL_FIND_ALL = SELECT_DASAR + "ORDER BY id_promo ASC";
    private static final String SQL_FIND_ACTIVE = SELECT_DASAR + "WHERE is_active = TRUE ORDER BY id_promo ASC";

    private static final String SQL_INSERT =
        "INSERT INTO promo (kode_promo, nama_promo, persen_diskon, tanggal_mulai, tanggal_selesai, keterangan_periode, is_active) "
        + "VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
        "UPDATE promo SET kode_promo = ?, nama_promo = ?, persen_diskon = ?, tanggal_mulai = ?, tanggal_selesai = ?, keterangan_periode = ?, is_active = ? "
        + "WHERE id_promo = ?";

    private static java.time.LocalDateTime toLocalDateTime(java.sql.Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }

    private static java.time.LocalDate toLocalDate(java.sql.Date date) {
        return date == null ? null : date.toLocalDate();
    }

    private Promo mapRow(ResultSet rs) throws SQLException {
        Promo promo = new Promo();
        promo.setIdPromo(rs.getLong("id_promo"));
        promo.setKodePromo(rs.getString("kode_promo"));
        promo.setNamaPromo(rs.getString("nama_promo"));
        promo.setPersenDiskon(rs.getInt("persen_diskon"));
        promo.setTanggalMulai(toLocalDate(rs.getDate("tanggal_mulai")));
        promo.setTanggalSelesai(toLocalDate(rs.getDate("tanggal_selesai")));
        promo.setKeteranganPeriode(rs.getString("keterangan_periode"));
        promo.setActive(rs.getBoolean("is_active"));
        promo.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        promo.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        return promo;
    }

    public Promo findById(long idPromo) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID)) {
            ps.setLong(1, idPromo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                } else {
                    throw new DataTidakDitemukanException("Promo dengan Id Promo : " + idPromo + " tidak ditemukan");
                }
            }
        }
    }

    public List<Promo> findAll() throws SQLException {
        List<Promo> daftar = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mapRow(rs));
            }
            return daftar;
        }
    }

    public List<Promo> findActive() throws SQLException {
        List<Promo> daftar = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ACTIVE);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mapRow(rs));
            }
            return daftar;
        }
    }

    public long insert(Promo promo) throws SQLException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, promo.getKodePromo());
            ps.setString(2, promo.getNamaPromo());
            ps.setInt(3, promo.getPersenDiskon());

            if (promo.getTanggalMulai() == null) {
                ps.setNull(4, Types.DATE);
            } else {
                ps.setDate(4, Date.valueOf(promo.getTanggalMulai()));
            }

            if (promo.getTanggalSelesai() == null) {
                ps.setNull(5, Types.DATE);
            } else {
                ps.setDate(5, Date.valueOf(promo.getTanggalSelesai()));
            }

            ps.setString(6, promo.getKeteranganPeriode());
            ps.setBoolean(7, promo.isActive());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long idPromo = keys.getLong(1);
                    promo.setIdPromo(idPromo);
                    return idPromo;
                } else {
                    throw new SQLException("Insert promo berhasil, tapi id_promo tidak didapat");
                }
            }
        }
    }

    public boolean update(Promo promo) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, promo.getKodePromo());
            ps.setString(2, promo.getNamaPromo());
            ps.setInt(3, promo.getPersenDiskon());

            if (promo.getTanggalMulai() == null) {
                ps.setNull(4, Types.DATE);
            } else {
                ps.setDate(4, Date.valueOf(promo.getTanggalMulai()));
            }

            if (promo.getTanggalSelesai() == null) {
                ps.setNull(5, Types.DATE);
            } else {
                ps.setDate(5, Date.valueOf(promo.getTanggalSelesai()));
            }

            ps.setString(6, promo.getKeteranganPeriode());
            ps.setBoolean(7, promo.isActive());
            ps.setLong(8, promo.getIdPromo());

            int baris = ps.executeUpdate();
            if (baris == 0) {
                throw new DataTidakDitemukanException("Data promo tidak ditemukan");
            }
            return true;
        }
    }
}