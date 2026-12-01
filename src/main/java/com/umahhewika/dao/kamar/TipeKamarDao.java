package com.umahhewika.dao.kamar;

import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.kamar.TipeKamar;
import com.umahhewika.util.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk tabel tipe_kamar.
 */
public class TipeKamarDao {

    public TipeKamar findById(long idTipeKamar) throws SQLException, DataTidakDitemukanException {
        String sql = "SELECT * FROM tipe_kamar WHERE id_tipe_kamar = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idTipeKamar);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        throw new DataTidakDitemukanException("Tipe kamar dengan id " + idTipeKamar + " tidak ditemukan.");
    }

    public List<TipeKamar> findAll() throws SQLException {
        String sql = "SELECT * FROM tipe_kamar ORDER BY id_tipe_kamar";
        List<TipeKamar> list = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<TipeKamar> findActive() throws SQLException {
        String sql = "SELECT * FROM tipe_kamar WHERE is_active = TRUE ORDER BY id_tipe_kamar";
        List<TipeKamar> list = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public void insert(TipeKamar tipeKamar) throws SQLException {
        String sql = "INSERT INTO tipe_kamar (nama_tipe, deskripsi, kapasitas, harga_dasar, foto, is_active) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, tipeKamar.getNamaTipe());
            ps.setString(2, tipeKamar.getDeskripsi());
            ps.setInt(3, tipeKamar.getKapasitas());
            ps.setBigDecimal(4, tipeKamar.getHargaDasar());
            ps.setString(5, tipeKamar.getFoto());
            ps.setBoolean(6, tipeKamar.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    tipeKamar.setIdTipeKamar(keys.getLong(1));
                }
            }
        }
    }

    public void update(TipeKamar tipeKamar) throws SQLException {
        String sql = "UPDATE tipe_kamar SET nama_tipe = ?, deskripsi = ?, kapasitas = ?, "
                + "harga_dasar = ?, foto = ?, is_active = ? WHERE id_tipe_kamar = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tipeKamar.getNamaTipe());
            ps.setString(2, tipeKamar.getDeskripsi());
            ps.setInt(3, tipeKamar.getKapasitas());
            ps.setBigDecimal(4, tipeKamar.getHargaDasar());
            ps.setString(5, tipeKamar.getFoto());
            ps.setBoolean(6, tipeKamar.isActive());
            ps.setLong(7, tipeKamar.getIdTipeKamar());
            ps.executeUpdate();
        }
    }

    public void setActive(long idTipeKamar, boolean active) throws SQLException {
        String sql = "UPDATE tipe_kamar SET is_active = ? WHERE id_tipe_kamar = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setLong(2, idTipeKamar);
            ps.executeUpdate();
        }
    }

    private TipeKamar mapRow(ResultSet rs) throws SQLException {
        TipeKamar tipe = new TipeKamar();
        tipe.setIdTipeKamar(rs.getLong("id_tipe_kamar"));
        tipe.setNamaTipe(rs.getString("nama_tipe"));
        tipe.setDeskripsi(rs.getString("deskripsi"));
        tipe.setKapasitas(rs.getInt("kapasitas"));
        tipe.setHargaDasar(rs.getBigDecimal("harga_dasar"));
        tipe.setFoto(rs.getString("foto"));
        tipe.setActive(rs.getBoolean("is_active"));
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            tipe.setCreatedAt(created.toLocalDateTime());
        }
        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) {
            tipe.setUpdatedAt(updated.toLocalDateTime());
        }
        return tipe;
    }
}
