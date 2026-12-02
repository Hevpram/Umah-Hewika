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
    private static final String SELECT_ALL = "SELECT id_pembayaran, id_reservasi, id_verifikator, metode, jumlah, nama_pengirim, bank_pengirim, rekening_pengirim, no_referensi, bukti_transfer, waktu_transfer, status_verifikasi, waktu_verifikasi, catatan, created_at, updated_at FROM pembayaran";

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

    public List<Pembayaran> findMenunggu() throws SQLException {
        List<Pembayaran> hasil = new
    }

    // Create
    public void insert(Pembayaran p) throws SQLException{
        String sql = "INSERT INTO pembayaran (id_reservasi, "
    }
}
