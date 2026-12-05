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
import com.umahhewika.model.member.LanggananMember;
import com.umahhewika.model.member.enums.StatusLangganan;
import com.umahhewika.util.Koneksi;

public class LanggananMemberDao {
    private static final String SELECT_DASAR =
        "SELECT id_langganan, id_kartu_member, tanggal_mulai, tanggal_berakhir, biaya, status, created_at, updated_at "
        + "FROM langganan_member ";

    private static final String SQL_FIND_BY_ID = SELECT_DASAR + "WHERE id_langganan = ?";
    private static final String SQL_FIND_ALL = SELECT_DASAR + "ORDER BY id_langganan ASC";
    private static final String SQL_FIND_BY_ID_KARTU =
        SELECT_DASAR + "WHERE id_kartu_member = ? ORDER BY tanggal_berakhir DESC";
    private static final String SQL_FIND_AKTIF_BY_ID_KARTU =
        SELECT_DASAR + "WHERE id_kartu_member = ? AND status = 'aktif' ORDER BY tanggal_berakhir DESC LIMIT 1";

    private static final String SQL_INSERT =
        "INSERT INTO langganan_member (id_kartu_member, tanggal_mulai, tanggal_berakhir, biaya, status) "
        + "VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
        "UPDATE langganan_member SET id_kartu_member = ?, tanggal_mulai = ?, tanggal_berakhir = ?, biaya = ?, status = ? "
        + "WHERE id_langganan = ?";

    private static final String SQL_UPDATE_STATUS =
        "UPDATE langganan_member SET status = ? WHERE id_langganan = ?";

    private static LocalDateTime toLocalDateTime(Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }

    private static LocalDate toLocalDate(Date date) {
        return date == null ? null : date.toLocalDate();
    }

    private LanggananMember mapRow(ResultSet rs) throws SQLException {
        LanggananMember langganan = new LanggananMember();
        langganan.setIdLangganan(rs.getLong("id_langganan"));
        langganan.setIdKartuMember(rs.getLong("id_kartu_member"));
        langganan.setTanggalMulai(toLocalDate(rs.getDate("tanggal_mulai")));
        langganan.setTanggalBerakhir(toLocalDate(rs.getDate("tanggal_berakhir")));
        langganan.setBiaya(rs.getBigDecimal("biaya"));
        langganan.setStatus(StatusLangganan.fromDb(rs.getString("status")));
        langganan.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        langganan.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        return langganan;
    }

    public LanggananMember findById(long idLangganan) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID)) {
            ps.setLong(1, idLangganan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                } else {
                    throw new DataTidakDitemukanException("Langganan member dengan Id : " + idLangganan + " tidak ditemukan");
                }
            }
        }
    }

    public List<LanggananMember> findAll() throws SQLException {
        List<LanggananMember> daftar = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mapRow(rs));
            }
            return daftar;
        }
    }

    public List<LanggananMember> findByIdKartuMember(long idKartuMember) throws SQLException {
        List<LanggananMember> daftar = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID_KARTU)) {
            ps.setLong(1, idKartuMember);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(mapRow(rs));
                }
                return daftar;
            }
        }
    }

    public LanggananMember findAktifByIdKartuMember(long idKartuMember) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_AKTIF_BY_ID_KARTU)) {
            ps.setLong(1, idKartuMember);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                } else {
                    throw new DataTidakDitemukanException("Langganan aktif untuk kartu member Id : " + idKartuMember + " tidak ditemukan");
                }
            }
        }
    }

    public long insert(LanggananMember langganan) throws SQLException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, langganan.getIdKartuMember());
            if (langganan.getTanggalMulai() == null) {
                ps.setNull(2, Types.DATE);
            } else {
                ps.setDate(2, Date.valueOf(langganan.getTanggalMulai()));
            }
            if (langganan.getTanggalBerakhir() == null) {
                ps.setNull(3, Types.DATE);
            } else {
                ps.setDate(3, Date.valueOf(langganan.getTanggalBerakhir()));
            }
            ps.setBigDecimal(4, langganan.getBiaya());
            if (langganan.getStatus() == null) {
                ps.setNull(5, Types.VARCHAR);
            } else {
                ps.setString(5, langganan.getStatus().getDbValue());
            }

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    langganan.setIdLangganan(id);
                    return id;
                } else {
                    throw new SQLException("Insert langganan_member berhasil, tapi id_langganan tidak didapat");
                }
            }
        }
    }

    public long perpanjang(LanggananMember langgananBaru) throws SQLException {
        langgananBaru.setStatus(StatusLangganan.AKTIF);
        return insert(langgananBaru);
    }

    public boolean update(LanggananMember langganan) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setLong(1, langganan.getIdKartuMember());
            if (langganan.getTanggalMulai() == null) {
                ps.setNull(2, Types.DATE);
            } else {
                ps.setDate(2, Date.valueOf(langganan.getTanggalMulai()));
            }
            if (langganan.getTanggalBerakhir() == null) {
                ps.setNull(3, Types.DATE);
            } else {
                ps.setDate(3, Date.valueOf(langganan.getTanggalBerakhir()));
            }
            ps.setBigDecimal(4, langganan.getBiaya());
            if (langganan.getStatus() == null) {
                ps.setNull(5, Types.VARCHAR);
            } else {
                ps.setString(5, langganan.getStatus().getDbValue());
            }
            ps.setLong(6, langganan.getIdLangganan());

            int baris = ps.executeUpdate();
            if (baris == 0) {
                throw new DataTidakDitemukanException("Data langganan member tidak ditemukan");
            }
            return true;
        }
    }

    public boolean updateStatus(long idLangganan, StatusLangganan status) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_STATUS)) {
            ps.setString(1, status.getDbValue());
            ps.setLong(2, idLangganan);

            int baris = ps.executeUpdate();
            if (baris == 0) {
                throw new DataTidakDitemukanException("Data langganan member tidak ditemukan");
            }
            return true;
        }
    }
}