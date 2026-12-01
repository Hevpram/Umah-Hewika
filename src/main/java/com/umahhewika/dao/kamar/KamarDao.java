package com.umahhewika.dao.kamar;

import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.kamar.Fasilitas;
import com.umahhewika.model.kamar.Kamar;
import com.umahhewika.model.kamar.enums.StatusKamar;
import com.umahhewika.model.reservasi.enums.StatusReservasi;
import com.umahhewika.util.Koneksi;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk tabel kamar beserta relasi many-to-many kamar_fasilitas.
 */
public class KamarDao {

    public Kamar findById(long idKamar) throws SQLException, DataTidakDitemukanException {
        String sql = "SELECT * FROM kamar WHERE id_kamar = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idKamar);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        throw new DataTidakDitemukanException("Kamar dengan id " + idKamar + " tidak ditemukan.");
    }

    public List<Kamar> findAll() throws SQLException {
        String sql = "SELECT * FROM kamar ORDER BY nomor_kamar";
        List<Kamar> list = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Kamar> findByIdTipeKamar(long idTipeKamar) throws SQLException {
        String sql = "SELECT * FROM kamar WHERE id_tipe_kamar = ? ORDER BY nomor_kamar";
        List<Kamar> list = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idTipeKamar);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Kamar> findByStatus(StatusKamar status) throws SQLException {
        String sql = "SELECT * FROM kamar WHERE status = ? ORDER BY nomor_kamar";
        List<Kamar> list = new ArrayList<>();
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

    public void insert(Kamar kamar) throws SQLException {
        String sql = "INSERT INTO kamar (id_tipe_kamar, nomor_kamar, status, keterangan) VALUES (?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, kamar.getIdTipeKamar());
            ps.setString(2, kamar.getNomorKamar());
            ps.setString(3, kamar.getStatus().getDbValue());
            ps.setString(4, kamar.getKeterangan());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    kamar.setIdKamar(keys.getLong(1));
                }
            }
        }
    }

    public void update(Kamar kamar) throws SQLException {
        String sql = "UPDATE kamar SET id_tipe_kamar = ?, nomor_kamar = ?, status = ?, keterangan = ? "
                + "WHERE id_kamar = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, kamar.getIdTipeKamar());
            ps.setString(2, kamar.getNomorKamar());
            ps.setString(3, kamar.getStatus().getDbValue());
            ps.setString(4, kamar.getKeterangan());
            ps.setLong(5, kamar.getIdKamar());
            ps.executeUpdate();
        }
    }

    public void updateStatus(long idKamar, StatusKamar status) throws SQLException {
        String sql = "UPDATE kamar SET status = ? WHERE id_kamar = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.getDbValue());
            ps.setLong(2, idKamar);
            ps.executeUpdate();
        }
    }

    public void delete(long idKamar) throws SQLException {
        String sql = "DELETE FROM kamar WHERE id_kamar = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idKamar);
            ps.executeUpdate();
        }
    }

    public List<Kamar> findTersedia(LocalDate tanggalCheckin, LocalDate tanggalCheckout) throws SQLException {
        return findTersediaInternal(null, tanggalCheckin, tanggalCheckout);
    }

    public List<Kamar> findTersediaByTipe(long idTipeKamar, LocalDate tanggalCheckin, LocalDate tanggalCheckout)
            throws SQLException {
        return findTersediaInternal(idTipeKamar, tanggalCheckin, tanggalCheckout);
    }

    private List<Kamar> findTersediaInternal(Long idTipeKamar, LocalDate tanggalCheckin, LocalDate tanggalCheckout)
            throws SQLException {
        String filterTipe = idTipeKamar != null ? "k.id_tipe_kamar = ? AND " : "";
        String sql = "SELECT k.* FROM kamar k "
                + "WHERE " + filterTipe + "k.status = ? "
                + "AND k.id_kamar NOT IN ("
                + "  SELECT dr.id_kamar FROM detail_reservasi dr "
                + "  INNER JOIN reservasi r ON dr.id_reservasi = r.id_reservasi "
                + "  WHERE dr.id_kamar IS NOT NULL "
                + "  AND r.status NOT IN (?, ?, ?) "
                + "  AND r.tanggal_checkin < ? AND r.tanggal_checkout > ?"
                + ") ORDER BY k.nomor_kamar";
        List<Kamar> list = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            if (idTipeKamar != null) {
                ps.setLong(idx++, idTipeKamar);
            }
            ps.setString(idx++, StatusKamar.TERSEDIA.getDbValue());
            ps.setString(idx++, StatusReservasi.CHECK_OUT.getDbValue());
            ps.setString(idx++, StatusReservasi.DIBATALKAN.getDbValue());
            ps.setString(idx++, StatusReservasi.DITOLAK.getDbValue());
            ps.setDate(idx++, Date.valueOf(tanggalCheckout));
            ps.setDate(idx, Date.valueOf(tanggalCheckin));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public void tambahFasilitas(long idKamar, long idFasilitas) throws SQLException {
        String sql = "INSERT IGNORE INTO kamar_fasilitas (id_kamar, id_fasilitas) VALUES (?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idKamar);
            ps.setLong(2, idFasilitas);
            ps.executeUpdate();
        }
    }

    public void hapusFasilitas(long idKamar, long idFasilitas) throws SQLException {
        String sql = "DELETE FROM kamar_fasilitas WHERE id_kamar = ? AND id_fasilitas = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idKamar);
            ps.setLong(2, idFasilitas);
            ps.executeUpdate();
        }
    }

    public List<Fasilitas> findFasilitasByIdKamar(long idKamar) throws SQLException {
        String sql = "SELECT f.* FROM fasilitas f "
                + "INNER JOIN kamar_fasilitas kf ON f.id_fasilitas = kf.id_fasilitas "
                + "WHERE kf.id_kamar = ? ORDER BY f.id_fasilitas";
        List<Fasilitas> list = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idKamar);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(FasilitasDao.mapRow(rs));
                }
            }
        }
        return list;
    }

    private Kamar mapRow(ResultSet rs) throws SQLException {
        Kamar kamar = new Kamar();
        kamar.setIdKamar(rs.getLong("id_kamar"));
        kamar.setIdTipeKamar(rs.getLong("id_tipe_kamar"));
        kamar.setNomorKamar(rs.getString("nomor_kamar"));
        kamar.setStatus(StatusKamar.fromDb(rs.getString("status")));
        kamar.setKeterangan(rs.getString("keterangan"));
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            kamar.setCreatedAt(created.toLocalDateTime());
        }
        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) {
            kamar.setUpdatedAt(updated.toLocalDateTime());
        }
        return kamar;
    }
}
