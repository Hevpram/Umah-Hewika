package com.umahhewika.dao.member;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.member.KartuMember;
import com.umahhewika.util.Koneksi;

public class KartuMemberDao {
    private static final String SELECT_DASAR =
        "SELECT id_kartu_member, id_tamu, id_jenis_member, nomor_kartu, tanggal_terbit, saldo_poin, created_at, updated_at "
        + "FROM kartu_member ";

    private static final String SQL_FIND_BY_ID = SELECT_DASAR + "WHERE id_kartu_member = ?";
    private static final String SQL_FIND_BY_ID_TAMU = SELECT_DASAR + "WHERE id_tamu = ?";
    private static final String SQL_FIND_ALL = SELECT_DASAR + "ORDER BY id_kartu_member ASC";

    private static final String SQL_INSERT =
        "INSERT INTO kartu_member (id_tamu, id_jenis_member, nomor_kartu, tanggal_terbit, saldo_poin) "
        + "VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
        "UPDATE kartu_member SET id_tamu = ?, id_jenis_member = ?, nomor_kartu = ?, tanggal_terbit = ?, saldo_poin = ? "
        + "WHERE id_kartu_member = ?";

    private static final String SQL_TAMBAH_POIN =
        "UPDATE kartu_member SET saldo_poin = saldo_poin + ? WHERE id_kartu_member = ?";

    private static final String SQL_KURANGI_POIN =
        "UPDATE kartu_member SET saldo_poin = saldo_poin - ? WHERE id_kartu_member = ? AND saldo_poin >= ?";

    private static LocalDateTime toLocalDateTime(Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }

    private static LocalDate toLocalDate(Date date) {
        return date == null ? null : date.toLocalDate();
    }

    private KartuMember mapRow(ResultSet rs) throws SQLException {
        KartuMember kartu = new KartuMember();
        kartu.setIdKartuMember(rs.getLong("id_kartu_member"));
        kartu.setIdTamu(rs.getLong("id_tamu"));
        kartu.setIdJenisMember(rs.getLong("id_jenis_member"));
        kartu.setNomorKartu(rs.getString("nomor_kartu"));
        kartu.setTanggalTerbit(toLocalDate(rs.getDate("tanggal_terbit")));
        kartu.setSaldoPoin(rs.getInt("saldo_poin"));
        kartu.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        kartu.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        return kartu;
    }

    public KartuMember findById(long idKartuMember) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID)) {
            ps.setLong(1, idKartuMember);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                } else {
                    throw new DataTidakDitemukanException("Kartu member dengan Id : " + idKartuMember + " tidak ditemukan");
                }
            }
        }
    }

    public KartuMember findByIdTamu(long idTamu) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID_TAMU)) {
            ps.setLong(1, idTamu);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                } else {
                    throw new DataTidakDitemukanException("Kartu member untuk Id Tamu : " + idTamu + " tidak ditemukan");
                }
            }
        }
    }

    public List<KartuMember> findAll() throws SQLException {
        List<KartuMember> daftar = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mapRow(rs));
            }
            return daftar;
        }
    }

    public long insert(KartuMember kartuMember) throws SQLException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, kartuMember.getIdTamu());
            ps.setLong(2, kartuMember.getIdJenisMember());
            ps.setString(3, kartuMember.getNomorKartu());
            if (kartuMember.getTanggalTerbit() == null) {
                ps.setNull(4, Types.DATE);
            } else {
                ps.setDate(4, Date.valueOf(kartuMember.getTanggalTerbit()));
            }
            ps.setInt(5, Math.max(0, kartuMember.getSaldoPoin()));

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    kartuMember.setIdKartuMember(id);
                    return id;
                } else {
                    throw new SQLException("Insert kartu_member berhasil, tapi id_kartu_member tidak didapat");
                }
            }
        }
    }

    public boolean update(KartuMember kartuMember) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setLong(1, kartuMember.getIdTamu());
            ps.setLong(2, kartuMember.getIdJenisMember());
            ps.setString(3, kartuMember.getNomorKartu());
            if (kartuMember.getTanggalTerbit() == null) {
                ps.setNull(4, Types.DATE);
            } else {
                ps.setDate(4, Date.valueOf(kartuMember.getTanggalTerbit()));
            }
            ps.setInt(5, Math.max(0, kartuMember.getSaldoPoin()));
            ps.setLong(6, kartuMember.getIdKartuMember());

            int baris = ps.executeUpdate();
            if (baris == 0) {
                throw new DataTidakDitemukanException("Data kartu member tidak ditemukan");
            }
            return true;
        }
    }

    public boolean tambahPoin(long idKartuMember, int jumlahPoin) throws SQLException, DataTidakDitemukanException {
        if (jumlahPoin < 0) {
            throw new IllegalArgumentException("Jumlah poin yang ditambahkan tidak boleh negatif");
        }
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_TAMBAH_POIN)) {
            ps.setInt(1, jumlahPoin);
            ps.setLong(2, idKartuMember);

            int baris = ps.executeUpdate();
            if (baris == 0) {
                throw new DataTidakDitemukanException("Kartu member dengan Id : " + idKartuMember + " tidak ditemukan");
            }
            return true;
        }
    }

    public boolean kurangiPoin(long idKartuMember, int jumlahPoin) throws SQLException {
        if (jumlahPoin < 0) {
            throw new IllegalArgumentException("Jumlah poin yang dikurangi tidak boleh negatif");
        }
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_KURANGI_POIN)) {
            ps.setInt(1, jumlahPoin);
            ps.setLong(2, idKartuMember);
            ps.setInt(3, jumlahPoin);

            return ps.executeUpdate() > 0;
        }
    }
}