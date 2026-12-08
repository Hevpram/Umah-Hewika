package com.umahhewika.dao.reservasi;

import com.umahhewika.dao.Dao;
import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.reservasi.DetailReservasi;
import com.umahhewika.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class DetailReservasiDao implements Dao<DetailReservasi, Long>{

    private static final String SELECT_ALL =
            "SELECT id_detail_reservasi, id_reservasi, id_kamar, harga_per_malam, "
            + "jumlah_malam, subtotal, created_at, updated_at FROM detail_reservasi";

    // ---------- helper baca satu baris ----------
    private DetailReservasi mapRow(ResultSet rs) throws SQLException {
        DetailReservasi d = new DetailReservasi();
        d.setIdDetailReservasi(rs.getLong("id_detail_reservasi"));
        d.setIdReservasi(rs.getLong("id_reservasi"));

        long idKamar = rs.getLong("id_kamar");
        d.setIdKamar(rs.wasNull() ? null : idKamar);

        d.setHargaPerMalam(rs.getBigDecimal("harga_per_malam"));
        d.setJumlahMalam(rs.getInt("jumlah_malam"));
        d.setSubtotal(rs.getBigDecimal("subtotal"));

        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            d.setCreatedAt(created.toLocalDateTime());
        }
        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) {
            d.setUpdatedAt(updated.toLocalDateTime());
        }
        return d;
    }

    // ---------- read ----------
    public DetailReservasi findById(long idDetailReservasi)
            throws SQLException, DataTidakDitemukanException {
        String sql = SELECT_ALL + " WHERE id_detail_reservasi = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idDetailReservasi);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        throw new DataTidakDitemukanException(
                "Detail reservasi dengan id " + idDetailReservasi + " tidak ditemukan");
    }

    @Override
    public DetailReservasi findById(Long id) throws SQLException, DataTidakDitemukanException {
        return findById(id.longValue());
    }

    public List<DetailReservasi> findAll() throws SQLException {
        List<DetailReservasi> hasil = new ArrayList<>();
        String sql = SELECT_ALL + " ORDER BY id_detail_reservasi";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(mapRow(rs));
            }
        }
        return hasil;
    }

    public List<DetailReservasi> findByIdReservasi(long idReservasi) throws SQLException {
        List<DetailReservasi> hasil = new ArrayList<>();
        String sql = SELECT_ALL + " WHERE id_reservasi = ? ORDER BY id_detail_reservasi";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idReservasi);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRow(rs));
                }
            }
        }
        return hasil;
    }

    // ---------- create ----------
    public void insert(DetailReservasi d) throws SQLException {
        String sql = "INSERT INTO detail_reservasi "
                + "(id_reservasi, id_kamar, harga_per_malam, jumlah_malam, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, d.getIdReservasi());
            if (d.getIdKamar() == null) {
                ps.setNull(2, Types.BIGINT);
            } else {
                ps.setLong(2, d.getIdKamar());
            }
            ps.setBigDecimal(3, d.getHargaPerMalam());
            ps.setInt(4, d.getJumlahMalam());
            ps.setBigDecimal(5, d.getSubtotal());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    d.setIdDetailReservasi(keys.getLong(1));
                }
            }
        }
    }

    // ---------- update ----------
    public void update(DetailReservasi d) throws SQLException {
        String sql = "UPDATE detail_reservasi SET id_reservasi = ?, id_kamar = ?, "
                + "harga_per_malam = ?, jumlah_malam = ?, subtotal = ? "
                + "WHERE id_detail_reservasi = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, d.getIdReservasi());
            if (d.getIdKamar() == null) {
                ps.setNull(2, Types.BIGINT);
            } else {
                ps.setLong(2, d.getIdKamar());
            }
            ps.setBigDecimal(3, d.getHargaPerMalam());
            ps.setInt(4, d.getJumlahMalam());
            ps.setBigDecimal(5, d.getSubtotal());
            ps.setLong(6, d.getIdDetailReservasi());
            ps.executeUpdate();
        }
    }

    // ---------- assign / pindah kamar ----------
    // idKamarBaru boleh null (kamar belum di-assign)
    public void assignKamar(long idDetailReservasi, Long idKamarBaru) throws SQLException {
        String sql = "UPDATE detail_reservasi SET id_kamar = ? WHERE id_detail_reservasi = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (idKamarBaru == null) {
                ps.setNull(1, Types.BIGINT);
            } else {
                ps.setLong(1, idKamarBaru);
            }
            ps.setLong(2, idDetailReservasi);
            ps.executeUpdate();
        }
    }
}