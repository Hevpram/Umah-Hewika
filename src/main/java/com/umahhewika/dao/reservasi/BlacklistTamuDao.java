package com.umahhewika.dao.reservasi;

import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.reservasi.BlacklistTamu;
import com.umahhewika.model.reservasi.enums.StatusBlacklist;
import com.umahhewika.util.Koneksi;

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


public class BlacklistTamuDao {

    private static final String SELECT_SEMUA = "SELECT * FROM blacklist_tamu";

    // reaf

    // findbyId
    public BlacklistTamu findById(long idBlacklist) throws SQLException, DataTidakDitemukanException {
        String sql = SELECT_SEMUA + " WHERE id_blacklist = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, idBlacklist);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        throw new DataTidakDitemukanException("Blacklist dengan id " + idBlacklist + " tidak ditemukan");
    }

    // urutan
    public List<BlacklistTamu> findAll() throws SQLException {
        String sql = SELECT_SEMUA + " ORDER BY tanggal_pengajuan DESC";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            return bacaDaftar(ps);
        }
    }

    public List<BlacklistTamu> findByPengaju(long idPengaju) throws SQLException {
        String sql = SELECT_SEMUA + " WHERE id_pengaju = ? ORDER BY tanggal_pengajuan DESC";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, idPengaju);
            return bacaDaftar(ps);
        }
    }

    // Pengajuan yang masih menunggu keputusan (layar review Owner)
    public List<BlacklistTamu> findMenunggu() throws SQLException {
        String sql = SELECT_SEMUA + " WHERE status = ? ORDER BY tanggal_pengajuan ASC";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, StatusBlacklist.MENUNGGU.getDbValue());
            return bacaDaftar(ps);
        }
    }

    // =create

    // Simpan satu baris blacklist, lalu isi id dari database ke objeknya
    public void insert(BlacklistTamu b) throws SQLException {
        String sql = "INSERT INTO blacklist_tamu (id_tamu, id_pengaju, id_pemutus, alasan, status, "
                + "tanggal_pengajuan, tanggal_keputusan, catatan_keputusan) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, b.getIdTamu());
            ps.setLong(2, b.getIdPengaju());
            isiKolomNullable(ps, 3, b.getIdPemutus());
            ps.setString(4, b.getAlasan());
            StatusBlacklist status = b.getStatus() != null ? b.getStatus() : StatusBlacklist.MENUNGGU;
            LocalDateTime tglPengajuan = b.getTanggalPengajuan() != null ? b.getTanggalPengajuan() : LocalDateTime.now();
            ps.setString(5, status.getDbValue());
            ps.setTimestamp(6, Timestamp.valueOf(tglPengajuan));
            isiKolomNullable(ps, 7, b.getTanggalKeputusan());
            ps.setString(8, b.getCatatanKeputusan());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    b.setIdBlacklist(keys.getLong(1));
                }
            }
        }
    }

    // Ubah data satu baris blacklist yang sudah ada
    public void update(BlacklistTamu b) throws SQLException, DataTidakDitemukanException {
        String sql = "UPDATE blacklist_tamu SET id_tamu = ?, id_pengaju = ?, id_pemutus = ?, alasan = ?, "
                + "status = ?, tanggal_pengajuan = ?, tanggal_keputusan = ?, catatan_keputusan = ? "
                + "WHERE id_blacklist = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, b.getIdTamu());
            ps.setLong(2, b.getIdPengaju());
            isiKolomNullable(ps, 3, b.getIdPemutus());
            ps.setString(4, b.getAlasan());
            StatusBlacklist status = b.getStatus() != null ? b.getStatus() : StatusBlacklist.MENUNGGU;
            LocalDateTime tglPengajuan = b.getTanggalPengajuan() != null ? b.getTanggalPengajuan() : LocalDateTime.now();
            ps.setString(5, status.getDbValue());
            ps.setTimestamp(6, Timestamp.valueOf(tglPengajuan));
            isiKolomNullable(ps, 7, b.getTanggalKeputusan());
            ps.setString(8, b.getCatatanKeputusan());
            ps.setLong(9, b.getIdBlacklist());

            if (ps.executeUpdate() == 0) {
                throw new DataTidakDitemukanException(
                        "Blacklist dengan id " + b.getIdBlacklist() + " tidak ditemukan");
            }
        }
    }

    // ===================== ALUR BLACKLIST =====================

    // Pengajuan resepsionis: status menunggu, id_pemutus masih kosong.
    // idPengaju = id_resepsionis (bukan id_user).
    public BlacklistTamu ajukan(long idTamu, long idPengaju, String alasan) throws SQLException {
        BlacklistTamu b = new BlacklistTamu(idTamu, idPengaju, alasan,
                StatusBlacklist.MENUNGGU, LocalDateTime.now());
        insert(b);
        return b;
    }

    // Keputusan Owner: disetujui, ditolak, atau dicabut.
    public void putuskan(long idBlacklist, StatusBlacklist keputusan, long idPemutus, String catatan)
            throws SQLException, DataTidakDitemukanException {
        if (keputusan == StatusBlacklist.MENUNGGU) {
            throw new IllegalArgumentException("Keputusan harus disetujui, ditolak, atau dicabut");
        }

        // Disetujui/ditolak hanya untuk pengajuan menunggu; dicabut hanya untuk yang disetujui
        StatusBlacklist statusSyarat = (keputusan == StatusBlacklist.DICABUT)
                ? StatusBlacklist.DISETUJUI : StatusBlacklist.MENUNGGU;

        String sqlKeputusan = "UPDATE blacklist_tamu SET status = ?, id_pemutus = ?, "
                + "tanggal_keputusan = ?, catatan_keputusan = ? "
                + "WHERE id_blacklist = ? AND status = ?";
        String sqlTamu = "UPDATE tamu SET is_blacklisted = ? "
                + "WHERE id_tamu = (SELECT id_tamu FROM blacklist_tamu WHERE id_blacklist = ?)";

        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(sqlKeputusan)) {
                    ps.setString(1, keputusan.getDbValue());
                    ps.setLong(2, idPemutus);
                    ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
                    ps.setString(4, catatan);
                    ps.setLong(5, idBlacklist);
                    ps.setString(6, statusSyarat.getDbValue());
                    if (ps.executeUpdate() == 0) {
                        throw new DataTidakDitemukanException("Blacklist dengan id " + idBlacklist
                                + " tidak ditemukan atau statusnya tidak sesuai");
                    }
                }

                if (keputusan != StatusBlacklist.DITOLAK) {
                    try (PreparedStatement ps = c.prepareStatement(sqlTamu)) {
                        ps.setBoolean(1, keputusan == StatusBlacklist.DISETUJUI);
                        ps.setLong(2, idBlacklist);
                        ps.executeUpdate();
                    }
                }
                c.commit();
            } catch (SQLException | DataTidakDitemukanException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // ===================== METHOD BANTU (PRIVAT) =====================

    // Tulis nilai yang boleh NULL: kalau null, simpan NULL di database (bukan 0)
    private void isiKolomNullable(PreparedStatement ps, int indeks, Long nilai) throws SQLException {
        if (nilai == null) {
            ps.setNull(indeks, Types.BIGINT);
        } else {
            ps.setLong(indeks, nilai);
        }
    }

    private void isiKolomNullable(PreparedStatement ps, int indeks, LocalDateTime nilai) throws SQLException {
        if (nilai == null) {
            ps.setNull(indeks, Types.TIMESTAMP);
        } else {
            ps.setTimestamp(indeks, Timestamp.valueOf(nilai));
        }
    }

    // Jalankan query berbaris banyak, ubah tiap baris jadi objek BlacklistTamu
    private List<BlacklistTamu> bacaDaftar(PreparedStatement ps) throws SQLException {
        List<BlacklistTamu> daftar = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mapRow(rs));
            }
        }
        return daftar;
    }

    // Ubah satu baris ResultSet menjadi satu objek BlacklistTamu
    private BlacklistTamu mapRow(ResultSet rs) throws SQLException {
        BlacklistTamu b = new BlacklistTamu();
        b.setIdBlacklist(rs.getLong("id_blacklist"));
        b.setIdTamu(rs.getLong("id_tamu"));
        b.setIdPengaju(rs.getLong("id_pengaju"));

        long idPemutus = rs.getLong("id_pemutus");
        b.setIdPemutus(rs.wasNull() ? null : idPemutus);   // wasNull: kolom tadi NULL atau bukan

        b.setAlasan(rs.getString("alasan"));
        b.setStatus(StatusBlacklist.fromDb(rs.getString("status")));
        b.setTanggalPengajuan(rs.getTimestamp("tanggal_pengajuan").toLocalDateTime());

        Timestamp keputusan = rs.getTimestamp("tanggal_keputusan");
        b.setTanggalKeputusan(keputusan == null ? null : keputusan.toLocalDateTime());

        b.setCatatanKeputusan(rs.getString("catatan_keputusan"));

        Timestamp dibuat = rs.getTimestamp("created_at");
        Timestamp diubah = rs.getTimestamp("updated_at");
        b.setCreatedAt(dibuat == null ? null : dibuat.toLocalDateTime());
        b.setUpdatedAt(diubah == null ? null : diubah.toLocalDateTime());
        return b;
    }
}