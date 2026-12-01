package com.umahhewika.dao.kamar;

import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.kamar.Fasilitas;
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
 * DAO untuk tabel fasilitas.
 */
public class FasilitasDao {

    public Fasilitas findById(long idFasilitas) throws SQLException, DataTidakDitemukanException {
        String sql = "SELECT * FROM fasilitas WHERE id_fasilitas = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idFasilitas);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        throw new DataTidakDitemukanException("Fasilitas dengan id " + idFasilitas + " tidak ditemukan.");
    }

    public List<Fasilitas> findAll() throws SQLException {
        String sql = "SELECT * FROM fasilitas ORDER BY id_fasilitas";
        List<Fasilitas> list = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public void insert(Fasilitas fasilitas) throws SQLException {
        String sql = "INSERT INTO fasilitas (nama_fasilitas, ikon, keterangan) VALUES (?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, fasilitas.getNamaFasilitas());
            ps.setString(2, fasilitas.getIkon());
            ps.setString(3, fasilitas.getKeterangan());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    fasilitas.setIdFasilitas(keys.getLong(1));
                }
            }
        }
    }

    public void update(Fasilitas fasilitas) throws SQLException {
        String sql = "UPDATE fasilitas SET nama_fasilitas = ?, ikon = ?, keterangan = ? WHERE id_fasilitas = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fasilitas.getNamaFasilitas());
            ps.setString(2, fasilitas.getIkon());
            ps.setString(3, fasilitas.getKeterangan());
            ps.setLong(4, fasilitas.getIdFasilitas());
            ps.executeUpdate();
        }
    }

    public void delete(long idFasilitas) throws SQLException {
        String sql = "DELETE FROM fasilitas WHERE id_fasilitas = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idFasilitas);
            ps.executeUpdate();
        }
    }

    static Fasilitas mapRow(ResultSet rs) throws SQLException {
        Fasilitas fasilitas = new Fasilitas();
        fasilitas.setIdFasilitas(rs.getLong("id_fasilitas"));
        fasilitas.setNamaFasilitas(rs.getString("nama_fasilitas"));
        fasilitas.setIkon(rs.getString("ikon"));
        fasilitas.setKeterangan(rs.getString("keterangan"));
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            fasilitas.setCreatedAt(created.toLocalDateTime());
        }
        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) {
            fasilitas.setUpdatedAt(updated.toLocalDateTime());
        }
        return fasilitas;
    }
}
