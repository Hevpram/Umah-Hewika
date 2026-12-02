package com.umahhewika.dao.reservasi;

import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.reservasi.Pembayaran;
import com.umahhewika.model.reservasi.enums.MetodePembayaran;
import com.umahhewika.model.reservasi.enums.StatusPembayaran;
import com.umahhewika.util.Koneksi;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PembayaranDao {
    private static final String SELECT_ALL = "SELECT id_pembayaran, id_reservasi, id_verifikator, metode, jumlah, nama_pengirim, bank_pengirim, rekening_pengirim, no_referensi, bukti_transfer, waktu_transfer, status_verifikasi, waktu_verifikasi, catatan, created_at, updated_at FROM pembayaran ";

    // Nampilin Data cihuy
    public Pembayaran findById(long idPembayaran) throws SQLException, DataTidakDitemukanException {
        String sql = SELECT_ALL + "WHERE id_pembayaran = ?";
        try (Connection conn = Koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setLong(1, idPembayaran);
            try (ResultSet rs = ps.executeQuery()){
                if(rs.next()){
                    return mapRow(rs);
                }
            }
        }
        throw new DataTidakDitemukanException(
            "Pembayaran dengan id " + idPembayaran + " tidak ditemukan"
        );
    }

    public List<Pembayaran> findAll() throws SQLException {
        List<Pembayaran> hasil = new ArrayList<>();
        String sql = SELECT_ALL + "ORDER BY id_pembayaran";
        try (Connection conn = Koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()){
                while (rs.next()){
                    hasil.add(mapRow(rs));
                }
        }
        return hasil;
    }

    public List<Pembayaran> findByIdReservasi(long idReservasi) throws SQLException {
        List<Pembayaran> hasil = new ArrayList<>();
        String sql = SELECT_ALL + " WHERE id_reservasi = ? ORDER BY created_at DESC";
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

    public List<Pembayaran> findMenunggu() throws SQLException {
        List<Pembayaran> hasil = new ArrayList<>();
        String sql = SELECT_ALL + "WHERE status_verifikasi = ? ORDER BY waktu_transfer ASC";
        try (Connection conn = Koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, StatusPembayaran.MENUNGGU.getDbValue());
            try (ResultSet rs = ps.executeQuery()){
                while(rs.next()){
                    hasil.add(mapRow(rs));
                }
            }
        }
        return hasil;

    }

    // Create
    public void insert(Pembayaran p) throws SQLException{
        String sql = "INSERT INTO pembayaran (id_reservasi, metode, jumlah, nama_pengirim, bank_pengirim, rekening_pengirim, no_referensi, bukti_transfer, waktu_transfer, status_verifikasi, catatan)"
        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try(Connection conn = Koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
                StatusPembayaran statusAwal = p.getStatusVerifikasi() != null ? p.getStatusVerifikasi() : StatusPembayaran.MENUNGGU;

                ps.setLong(1, p.getIdReservasi());
                ps.setString(2, p.getMetode().getDbValue());
                ps.setBigDecimal(3, p.getJumlah());
                ps.setString(4, p.getNamaPengirim());
                ps.setString(5, p.getBankPengirim());
                ps.setString(6, p.getRekeningPengirim());
                ps.setString(7, p.getNoReferensi());
                ps.setString(8, p.getBuktiTransfer());

                if(p.getWaktuTransfer() != null){
                    ps.setTimestamp(9, Timestamp.valueOf(p.getWaktuTransfer()));
                } else {
                    ps.setNull(9, Types.TIMESTAMP);
                }

                ps.setString(10, statusAwal.getDbValue());
                ps.setString(11, p.getCatatan());

                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                    p.setIdPembayaran(keys.getLong(1));
                }
            }
        }
    }

    public void update(Pembayaran p) throws SQLException {
        String sql = "UPDATE pembayaran SET id_reservasi = ?, id_verifikator = ?, metode = ?, jumlah = ?, "
                + "nama_pengirim = ?, bank_pengirim = ?, rekening_pengirim = ?, no_referensi = ?, "
                + "bukti_transfer = ?, waktu_transfer = ?, status_verifikasi = ?, waktu_verifikasi = ?, "
                + "catatan = ? WHERE id_pembayaran = ?";

        try (Connection conn = Koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, p.getIdReservasi());

            if (p.getIdVerifikator() != null) {
                ps.setLong(2, p.getIdVerifikator());
            } else {
                ps.setNull(2, Types.BIGINT);
            }

            ps.setString(3, p.getMetode().getDbValue());
            ps.setBigDecimal(4, p.getJumlah());
            ps.setString(5, p.getNamaPengirim());
            ps.setString(6, p.getBankPengirim());
            ps.setString(7, p.getRekeningPengirim());
            ps.setString(8, p.getNoReferensi());
            ps.setString(9, p.getBuktiTransfer());

            if (p.getWaktuTransfer() != null) {
                ps.setTimestamp(10, Timestamp.valueOf(p.getWaktuTransfer()));
            } else {
                ps.setNull(10, Types.TIMESTAMP);
            }

            ps.setString(11, p.getStatusVerifikasi().getDbValue());

            if (p.getWaktuVerifikasi() != null) {
                ps.setTimestamp(12, Timestamp.valueOf(p.getWaktuVerifikasi()));
            } else {
                ps.setNull(12, Types.TIMESTAMP);
            }

            ps.setString(13, p.getCatatan());
            ps.setLong(14, p.getIdPembayaran());

            ps.executeUpdate();
        }
    }

    public void verifikasi(long idPembayaran, StatusPembayaran status, long idVerifikator, String catatan) throws SQLException {
        if (status != StatusPembayaran.DITERIMA && status != StatusPembayaran.DITOLAK) {
            throw new IllegalArgumentException("Status verifikasi harus DITERIMA atau DITOLAK.");
        }

        String sql = "UPDATE pembayaran SET status_verifikasi = ?, id_verifikator = ?, "
                + "waktu_verifikasi = ?, catatan = ? WHERE id_pembayaran = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status.getDbValue());
            ps.setLong(2, idVerifikator);
            ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            ps.setString(4, catatan);
            ps.setLong(5, idPembayaran);

            ps.executeUpdate();
        }
    }

    public BigDecimal getTotalPendapatan() throws SQLException {
        String sql = "SELECT COALESCE(SUM(jumlah), 0) AS total FROM pembayaran WHERE status_verifikasi = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, StatusPembayaran.DITERIMA.getDbValue());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("total");
                }
            }
        }
        return BigDecimal.ZERO;
    }

    private Pembayaran mapRow(ResultSet rs) throws SQLException {
        Pembayaran p = new Pembayaran();
        p.setIdPembayaran(rs.getLong("id_pembayaran"));
        p.setIdReservasi(rs.getLong("id_reservasi"));

        long idVerif = rs.getLong("id_verifikator");
        p.setIdVerifikator(rs.wasNull() ? null : idVerif);

        p.setMetode(MetodePembayaran.fromDb(rs.getString("metode")));
        p.setJumlah(rs.getBigDecimal("jumlah"));
        p.setNamaPengirim(rs.getString("nama_pengirim"));
        p.setBankPengirim(rs.getString("bank_pengirim"));
        p.setRekeningPengirim(rs.getString("rekening_pengirim"));
        p.setNoReferensi(rs.getString("no_referensi"));
        p.setBuktiTransfer(rs.getString("bukti_transfer"));

        Timestamp waktuTransfer = rs.getTimestamp("waktu_transfer");
        p.setWaktuTransfer(waktuTransfer != null ? waktuTransfer.toLocalDateTime() : null);

        p.setStatusVerifikasi(StatusPembayaran.fromDb(rs.getString("status_verifikasi")));

        Timestamp waktuVerif = rs.getTimestamp("waktu_verifikasi");
        p.setWaktuVerifikasi(waktuVerif != null ? waktuVerif.toLocalDateTime() : null);

        p.setCatatan(rs.getString("catatan"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        p.setCreatedAt(createdAt != null ? createdAt.toLocalDateTime() : null);

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        p.setUpdatedAt(updatedAt != null ? updatedAt.toLocalDateTime() : null);

        return p;
    }
}
