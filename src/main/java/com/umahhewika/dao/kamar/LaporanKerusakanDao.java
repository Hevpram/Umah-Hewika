package com.umahhewika.dao.kamar;

import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.kamar.LaporanKerusakan;
import com.umahhewika.model.kamar.enums.StatusLaporanKerusakan;
import com.umahhewika.model.kamar.enums.TingkatKerusakan;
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
 * DAO untuk tabel laporan_kerusakan.
 */
public class LaporanKerusakanDao {

    public LaporanKerusakan findById(long idLaporan) throws SQLException, DataTidakDitemukanException {
        String sql = "SELECT * FROM laporan_kerusakan WHERE id_laporan = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idLaporan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        throw new DataTidakDitemukanException("Laporan kerusakan dengan id " + idLaporan + " tidak ditemukan.");
    }

    public List<LaporanKerusakan> findAll() throws SQLException {
        String sql = "SELECT * FROM laporan_kerusakan ORDER BY created_at DESC, id_laporan DESC";
        List<LaporanKerusakan> list = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<LaporanKerusakan> findByIdKamar(long idKamar) throws SQLException {
        String sql = "SELECT * FROM laporan_kerusakan WHERE id_kamar = ? ORDER BY created_at DESC, id_laporan DESC";
        List<LaporanKerusakan> list = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idKamar);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public void insert(LaporanKerusakan laporan) throws SQLException {
        String sql = "INSERT INTO laporan_kerusakan "
                + "(id_kamar, id_housekeeping, kategori, deskripsi, foto, tingkat, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, laporan.getIdKamar());
            ps.setLong(2, laporan.getIdHousekeeping());
            ps.setString(3, laporan.getKategori());
            ps.setString(4, laporan.getDeskripsi());
            ps.setString(5, laporan.getFoto());
            ps.setString(6, laporan.getTingkat().getDbValue());
            ps.setString(7, laporan.getStatus().getDbValue());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    laporan.setIdLaporan(keys.getLong(1));
                }
            }
        }
    }

    public void update(LaporanKerusakan laporan) throws SQLException {
        String sql = "UPDATE laporan_kerusakan SET id_kamar = ?, id_housekeeping = ?, kategori = ?, "
                + "deskripsi = ?, foto = ?, tingkat = ?, status = ? WHERE id_laporan = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, laporan.getIdKamar());
            ps.setLong(2, laporan.getIdHousekeeping());
            ps.setString(3, laporan.getKategori());
            ps.setString(4, laporan.getDeskripsi());
            ps.setString(5, laporan.getFoto());
            ps.setString(6, laporan.getTingkat().getDbValue());
            ps.setString(7, laporan.getStatus().getDbValue());
            ps.setLong(8, laporan.getIdLaporan());
            ps.executeUpdate();
        }
    }

    public void updateStatus(long idLaporan, StatusLaporanKerusakan status) throws SQLException {
        String sql = "UPDATE laporan_kerusakan SET status = ? WHERE id_laporan = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.getDbValue());
            ps.setLong(2, idLaporan);
            ps.executeUpdate();
        }
    }

    public void updateTingkat(long idLaporan, TingkatKerusakan tingkat) throws SQLException {
        String sql = "UPDATE laporan_kerusakan SET tingkat = ? WHERE id_laporan = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tingkat.getDbValue());
            ps.setLong(2, idLaporan);
            ps.executeUpdate();
        }
    }

    private LaporanKerusakan mapRow(ResultSet rs) throws SQLException {
        LaporanKerusakan laporan = new LaporanKerusakan();
        laporan.setIdLaporan(rs.getLong("id_laporan"));
        laporan.setIdKamar(rs.getLong("id_kamar"));
        laporan.setIdHousekeeping(rs.getLong("id_housekeeping"));
        laporan.setKategori(rs.getString("kategori"));
        laporan.setDeskripsi(rs.getString("deskripsi"));
        laporan.setFoto(rs.getString("foto"));
        laporan.setTingkat(TingkatKerusakan.fromDb(rs.getString("tingkat")));
        laporan.setStatus(StatusLaporanKerusakan.fromDb(rs.getString("status")));
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            laporan.setCreatedAt(created.toLocalDateTime());
        }
        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) {
            laporan.setUpdatedAt(updated.toLocalDateTime());
        }
        return laporan;
    }
}
