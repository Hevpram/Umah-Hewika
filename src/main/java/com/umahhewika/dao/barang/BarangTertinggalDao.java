package com.umahhewika.dao.barang;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.barang.BarangTertinggal;
import com.umahhewika.model.barang.enums.StatusBarangTertinggal;
import com.umahhewika.util.Koneksi;

public class BarangTertinggalDao {

    public List<BarangTertinggal> findAll() throws SQLException {
        String sql = "SELECT * FROM barang_tertinggal ORDER BY created_at DESC";
        List<BarangTertinggal> hasil = new ArrayList<>();

        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(mapResultSet(rs));
            }
        }
        return hasil;
    }

    public BarangTertinggal findById(long idBarang) throws SQLException, DataTidakDitemukanException {
        String sql = "SELECT * FROM barang_tertinggal WHERE id_barang = ?";

        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, idBarang);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }
        throw new DataTidakDitemukanException("Data barang tertinggal dengan ID " + idBarang + " tidak ditemukan.");
    }

    public void insert(BarangTertinggal barang) throws SQLException {
        String sql = "INSERT INTO barang_tertinggal "
                + "(id_resepsionis, id_kamar, id_reservasi, nama_barang, foto, "
                + "lokasi_ditemukan, no_wa_pemilik, status, catatan) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, barang.getIdResepsionis());

            if (barang.getIdKamar() != null) {
                ps.setLong(2, barang.getIdKamar());
            } else {
                ps.setNull(2, Types.BIGINT);
            }

            if (barang.getIdReservasi() != null) {
                ps.setLong(3, barang.getIdReservasi());
            } else {
                ps.setNull(3, Types.BIGINT);
            }

            ps.setString(4, barang.getNamaBarang());
            ps.setString(5, barang.getFoto());
            ps.setString(6, barang.getLokasiDitemukan());
            ps.setString(7, barang.getNoWaPemilik());

            StatusBarangTertinggal status = barang.getStatus() != null
                    ? barang.getStatus()
                    : StatusBarangTertinggal.BELUM_DIAMBIL;
            ps.setString(8, status.getDbValue());
            ps.setString(9, barang.getCatatan());

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    barang.setIdBarang(keys.getLong(1));
                }
            }
        }
    }

    public void update(BarangTertinggal barang) throws SQLException, DataTidakDitemukanException {
        String sql = "UPDATE barang_tertinggal SET "
                + "id_kamar = ?, id_reservasi = ?, nama_barang = ?, foto = ?, "
                + "lokasi_ditemukan = ?, no_wa_pemilik = ?, status = ?, catatan = ? "
                + "WHERE id_barang = ?";

        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (barang.getIdKamar() != null) {
                ps.setLong(1, barang.getIdKamar());
            } else {
                ps.setNull(1, Types.BIGINT);
            }

            if (barang.getIdReservasi() != null) {
                ps.setLong(2, barang.getIdReservasi());
            } else {
                ps.setNull(2, Types.BIGINT);
            }

            ps.setString(3, barang.getNamaBarang());
            ps.setString(4, barang.getFoto());
            ps.setString(5, barang.getLokasiDitemukan());
            ps.setString(6, barang.getNoWaPemilik());

            StatusBarangTertinggal status = barang.getStatus() != null
                    ? barang.getStatus()
                    : StatusBarangTertinggal.BELUM_DIAMBIL;
            ps.setString(7, status.getDbValue());
            ps.setString(8, barang.getCatatan());
            ps.setLong(9, barang.getIdBarang());

            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new DataTidakDitemukanException(
                        "Data barang tertinggal dengan ID " + barang.getIdBarang() + " tidak ditemukan.");
            }
        }
    }

    public void updateStatus(long idBarang, StatusBarangTertinggal status)
            throws SQLException, DataTidakDitemukanException {
        String sql = "UPDATE barang_tertinggal SET status = ? WHERE id_barang = ?";

        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.getDbValue());
            ps.setLong(2, idBarang);

            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new DataTidakDitemukanException(
                        "Data barang tertinggal dengan ID " + idBarang + " tidak ditemukan.");
            }
        }
    }

    private BarangTertinggal mapResultSet(ResultSet rs) throws SQLException {
        BarangTertinggal b = new BarangTertinggal();
        b.setIdBarang(rs.getLong("id_barang"));
        b.setIdResepsionis(rs.getLong("id_resepsionis"));

        long idKamar = rs.getLong("id_kamar");
        b.setIdKamar(rs.wasNull() ? null : idKamar);

        long idReservasi = rs.getLong("id_reservasi");
        b.setIdReservasi(rs.wasNull() ? null : idReservasi);

        b.setNamaBarang(rs.getString("nama_barang"));
        b.setFoto(rs.getString("foto"));
        b.setLokasiDitemukan(rs.getString("lokasi_ditemukan"));
        b.setNoWaPemilik(rs.getString("no_wa_pemilik"));
        b.setStatus(StatusBarangTertinggal.fromString(rs.getString("status")));
        b.setCatatan(rs.getString("catatan"));

        Timestamp tsCreated = rs.getTimestamp("created_at");
        if (tsCreated != null) {
            b.setCreatedAt(tsCreated.toLocalDateTime());
        }

        Timestamp tsUpdated = rs.getTimestamp("updated_at");
        if (tsUpdated != null) {
            b.setUpdatedAt(tsUpdated.toLocalDateTime());
        }

        return b;
    }
}