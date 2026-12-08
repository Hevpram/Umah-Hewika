package com.umahhewika.dao.kamar;

import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.kamar.BarangTertinggal;
import com.umahhewika.model.kamar.enums.StatusBarangTertinggal;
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

/**
 * DAO untuk tabel barang_tertinggal.
 */
public class BarangTertinggalDao {

    public BarangTertinggal findById(long idBarang) throws SQLException, DataTidakDitemukanException {
        String sql = "SELECT * FROM barang_tertinggal WHERE id_barang = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idBarang);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        throw new DataTidakDitemukanException("Barang tertinggal dengan id " + idBarang + " tidak ditemukan.");
    }

    public List<BarangTertinggal> findAll() throws SQLException {
        String sql = "SELECT * FROM barang_tertinggal ORDER BY created_at DESC, id_barang DESC";
        List<BarangTertinggal> list = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<BarangTertinggal> findByStatus(StatusBarangTertinggal status) throws SQLException {
        String sql = "SELECT * FROM barang_tertinggal WHERE status = ? ORDER BY created_at DESC, id_barang DESC";
        List<BarangTertinggal> list = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.getDbValue());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public void insert(BarangTertinggal barang) throws SQLException {
        String sql = "INSERT INTO barang_tertinggal "
                + "(id_resepsionis, id_kamar, id_reservasi, nama_barang, foto, lokasi_ditemukan, "
                + "no_wa_pemilik, status, catatan) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindFields(ps, barang);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    barang.setIdBarang(keys.getLong(1));
                }
            }
        }
    }

    public void update(BarangTertinggal barang) throws SQLException, DataTidakDitemukanException {
        String sql = "UPDATE barang_tertinggal SET id_resepsionis = ?, id_kamar = ?, id_reservasi = ?, "
                + "nama_barang = ?, foto = ?, lokasi_ditemukan = ?, no_wa_pemilik = ?, status = ?, catatan = ? "
                + "WHERE id_barang = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindFields(ps, barang);
            ps.setLong(10, barang.getIdBarang());
            if (ps.executeUpdate() == 0) {
                throw new DataTidakDitemukanException("Barang tertinggal dengan id " + barang.getIdBarang() + " tidak ditemukan.");
            }
        }
    }

    public void updateStatus(long idBarang, StatusBarangTertinggal status) throws SQLException {
        String sql = "UPDATE barang_tertinggal SET status = ? WHERE id_barang = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.getDbValue());
            ps.setLong(2, idBarang);
            ps.executeUpdate();
        }
    }

    private void bindFields(PreparedStatement ps, BarangTertinggal barang) throws SQLException {
        ps.setLong(1, barang.getIdResepsionis());
        setNullableLong(ps, 2, barang.getIdKamar());
        setNullableLong(ps, 3, barang.getIdReservasi());
        ps.setString(4, barang.getNamaBarang());
        ps.setString(5, barang.getFoto());
        ps.setString(6, barang.getLokasiDitemukan());
        ps.setString(7, barang.getNoWaPemilik());
        StatusBarangTertinggal status = barang.getStatus() != null
                ? barang.getStatus()
                : StatusBarangTertinggal.BELUM_DIAMBIL;
        ps.setString(8, status.getDbValue());
        ps.setString(9, barang.getCatatan());
    }

    private void setNullableLong(PreparedStatement ps, int index, Long value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.BIGINT);
        } else {
            ps.setLong(index, value);
        }
    }

    private Long getNullableLong(ResultSet rs, String column) throws SQLException {
        long value = rs.getLong(column);
        return rs.wasNull() ? null : value;
    }

    private BarangTertinggal mapRow(ResultSet rs) throws SQLException {
        BarangTertinggal barang = new BarangTertinggal();
        barang.setIdBarang(rs.getLong("id_barang"));
        barang.setIdResepsionis(rs.getLong("id_resepsionis"));
        barang.setIdKamar(getNullableLong(rs, "id_kamar"));
        barang.setIdReservasi(getNullableLong(rs, "id_reservasi"));
        barang.setNamaBarang(rs.getString("nama_barang"));
        barang.setFoto(rs.getString("foto"));
        barang.setLokasiDitemukan(rs.getString("lokasi_ditemukan"));
        barang.setNoWaPemilik(rs.getString("no_wa_pemilik"));
        barang.setStatus(StatusBarangTertinggal.fromDb(rs.getString("status")));
        barang.setCatatan(rs.getString("catatan"));
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            barang.setCreatedAt(created.toLocalDateTime());
        }
        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) {
            barang.setUpdatedAt(updated.toLocalDateTime());
        }
        return barang;
    }
}
