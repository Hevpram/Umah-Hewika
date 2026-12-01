package com.umahhewika.dao.kamar;

import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.kamar.Kebersihan;
import com.umahhewika.model.kamar.enums.StatusKebersihan;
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
 * DAO untuk tabel kebersihan (checklist kamar).
 */
public class KebersihanDao {

    public Kebersihan findById(long idKebersihan) throws SQLException, DataTidakDitemukanException {
        String sql = "SELECT * FROM kebersihan WHERE id_kebersihan = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idKebersihan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        throw new DataTidakDitemukanException("Data kebersihan dengan id " + idKebersihan + " tidak ditemukan.");
    }

    public List<Kebersihan> findAll() throws SQLException {
        String sql = "SELECT * FROM kebersihan ORDER BY created_at DESC, id_kebersihan DESC";
        List<Kebersihan> list = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Kebersihan> findByIdKamar(long idKamar) throws SQLException {
        String sql = "SELECT * FROM kebersihan WHERE id_kamar = ? ORDER BY created_at DESC, id_kebersihan DESC";
        List<Kebersihan> list = new ArrayList<>();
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

    public Kebersihan findLatestByIdKamar(long idKamar) throws SQLException, DataTidakDitemukanException {
        String sql = "SELECT * FROM kebersihan WHERE id_kamar = ? ORDER BY id_kebersihan DESC LIMIT 1";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idKamar);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        throw new DataTidakDitemukanException("Data kebersihan terbaru untuk kamar " + idKamar + " tidak ditemukan.");
    }

    public void insert(Kebersihan kebersihan) throws SQLException {
        String sql = "INSERT INTO kebersihan "
                + "(id_kamar, id_housekeeping, ganti_sprei, bersih_kamar_mandi, isi_perlengkapan, "
                + "vakum_pel, lap_perabot, cek_elektronik, buang_sampah, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindFields(ps, kebersihan);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    kebersihan.setIdKebersihan(keys.getLong(1));
                }
            }
        }
    }

    public void update(Kebersihan kebersihan) throws SQLException {
        String sql = "UPDATE kebersihan SET id_kamar = ?, id_housekeeping = ?, ganti_sprei = ?, "
                + "bersih_kamar_mandi = ?, isi_perlengkapan = ?, vakum_pel = ?, lap_perabot = ?, "
                + "cek_elektronik = ?, buang_sampah = ?, status = ? WHERE id_kebersihan = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindFields(ps, kebersihan);
            ps.setLong(11, kebersihan.getIdKebersihan());
            ps.executeUpdate();
        }
    }

    public void updateStatus(long idKebersihan, StatusKebersihan status) throws SQLException {
        String sql = "UPDATE kebersihan SET status = ? WHERE id_kebersihan = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.getDbValue());
            ps.setLong(2, idKebersihan);
            ps.executeUpdate();
        }
    }

    private void bindFields(PreparedStatement ps, Kebersihan kebersihan) throws SQLException {
        ps.setLong(1, kebersihan.getIdKamar());
        ps.setLong(2, kebersihan.getIdHousekeeping());
        ps.setBoolean(3, kebersihan.isGantiSprei());
        ps.setBoolean(4, kebersihan.isBersihKamarMandi());
        ps.setBoolean(5, kebersihan.isIsiPerlengkapan());
        ps.setBoolean(6, kebersihan.isVakumPel());
        ps.setBoolean(7, kebersihan.isLapPerabot());
        ps.setBoolean(8, kebersihan.isCekElektronik());
        ps.setBoolean(9, kebersihan.isBuangSampah());
        ps.setString(10, kebersihan.getStatus().getDbValue());
    }

    private Kebersihan mapRow(ResultSet rs) throws SQLException {
        Kebersihan kebersihan = new Kebersihan();
        kebersihan.setIdKebersihan(rs.getLong("id_kebersihan"));
        kebersihan.setIdKamar(rs.getLong("id_kamar"));
        kebersihan.setIdHousekeeping(rs.getLong("id_housekeeping"));
        kebersihan.setGantiSprei(rs.getBoolean("ganti_sprei"));
        kebersihan.setBersihKamarMandi(rs.getBoolean("bersih_kamar_mandi"));
        kebersihan.setIsiPerlengkapan(rs.getBoolean("isi_perlengkapan"));
        kebersihan.setVakumPel(rs.getBoolean("vakum_pel"));
        kebersihan.setLapPerabot(rs.getBoolean("lap_perabot"));
        kebersihan.setCekElektronik(rs.getBoolean("cek_elektronik"));
        kebersihan.setBuangSampah(rs.getBoolean("buang_sampah"));
        kebersihan.setStatus(StatusKebersihan.fromDb(rs.getString("status")));
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            kebersihan.setCreatedAt(created.toLocalDateTime());
        }
        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) {
            kebersihan.setUpdatedAt(updated.toLocalDateTime());
        }
        return kebersihan;
    }
}
