package com.umahhewika.dao.blacklist;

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

import com.umahhewika.model.blacklist.BlacklistTamu;
import com.umahhewika.model.blacklist.enums.StatusBlacklist;
import com.umahhewika.util.Koneksi;

public class BlacklistTamuDao {

    public List<BlacklistTamu> findAll() throws SQLException {
        String sql = "SELECT * FROM blacklist_tamu ORDER BY tanggal_pengajuan DESC";
        List<BlacklistTamu> hasil = new ArrayList<>();

        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(mapResultSet(rs));
            }
        }
        return hasil;
    }

    public List<BlacklistTamu> findByPengaju(long idPengaju) throws SQLException {
        String sql = "SELECT * FROM blacklist_tamu WHERE id_pengaju = ? ORDER BY tanggal_pengajuan DESC";
        List<BlacklistTamu> hasil = new ArrayList<>();

        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, idPengaju);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapResultSet(rs));
                }
            }
        }
        return hasil;
    }

    public void insert(BlacklistTamu blacklist) throws SQLException {
        String sql = "INSERT INTO blacklist_tamu "
                + "(id_tamu, id_pengaju, id_pemutus, alasan, status, tanggal_pengajuan, tanggal_keputusan, catatan_keputusan) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, blacklist.getIdTamu());
            ps.setLong(2, blacklist.getIdPengaju());

            if (blacklist.getIdPemutus() != null) {
                ps.setLong(3, blacklist.getIdPemutus());
            } else {
                ps.setNull(3, Types.BIGINT);
            }

            ps.setString(4, blacklist.getAlasan());

            StatusBlacklist status = blacklist.getStatus() != null
                    ? blacklist.getStatus()
                    : StatusBlacklist.MENUNGGU;
            ps.setString(5, status.getDbValue());

            LocalDateTime tglPengajuan = blacklist.getTanggalPengajuan() != null
                    ? blacklist.getTanggalPengajuan()
                    : LocalDateTime.now();
            ps.setTimestamp(6, Timestamp.valueOf(tglPengajuan));

            if (blacklist.getTanggalKeputusan() != null) {
                ps.setTimestamp(7, Timestamp.valueOf(blacklist.getTanggalKeputusan()));
            } else {
                ps.setNull(7, Types.TIMESTAMP);
            }

            ps.setString(8, blacklist.getCatatanKeputusan());

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    blacklist.setIdBlacklist(keys.getLong(1));
                }
            }
        }
    }

    private BlacklistTamu mapResultSet(ResultSet rs) throws SQLException {
        BlacklistTamu b = new BlacklistTamu();
        b.setIdBlacklist(rs.getLong("id_blacklist"));
        b.setIdTamu(rs.getLong("id_tamu"));
        b.setIdPengaju(rs.getLong("id_pengaju"));

        long idPemutus = rs.getLong("id_pemutus");
        b.setIdPemutus(rs.wasNull() ? null : idPemutus);

        b.setAlasan(rs.getString("alasan"));
        b.setStatus(StatusBlacklist.fromString(rs.getString("status")));

        Timestamp tsPengajuan = rs.getTimestamp("tanggal_pengajuan");
        if (tsPengajuan != null) {
            b.setTanggalPengajuan(tsPengajuan.toLocalDateTime());
        }

        Timestamp tsKeputusan = rs.getTimestamp("tanggal_keputusan");
        if (tsKeputusan != null) {
            b.setTanggalKeputusan(tsKeputusan.toLocalDateTime());
        }

        b.setCatatanKeputusan(rs.getString("catatan_keputusan"));
        return b;
    }
}