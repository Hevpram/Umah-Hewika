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
import com.umahhewika.model.member.VoucherMember;
import com.umahhewika.model.member.enums.StatusVoucher;
import com.umahhewika.util.Koneksi;

public class VoucherMemberDao {
    private static final String SELECT_DASAR =
        "SELECT id_voucher_member, id_kartu_member, id_promo, kode_voucher, tanggal_berlaku, tanggal_kedaluwarsa, status, created_at, updated_at "
        + "FROM voucher_member ";

    private static final String SQL_FIND_BY_ID = SELECT_DASAR + "WHERE id_voucher_member = ?";
    private static final String SQL_FIND_ALL = SELECT_DASAR + "ORDER BY id_voucher_member ASC";
    private static final String SQL_FIND_BY_ID_KARTU =
        SELECT_DASAR + "WHERE id_kartu_member = ? ORDER BY id_voucher_member ASC";
    private static final String SQL_FIND_TERSEDIA_BY_ID_KARTU =
        SELECT_DASAR + "WHERE id_kartu_member = ? AND status = 'tersedia' ORDER BY tanggal_kedaluwarsa ASC";

    private static final String SQL_INSERT =
        "INSERT INTO voucher_member (id_kartu_member, id_promo, kode_voucher, tanggal_berlaku, tanggal_kedaluwarsa, status) "
        + "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
        "UPDATE voucher_member SET id_kartu_member = ?, id_promo = ?, kode_voucher = ?, tanggal_berlaku = ?, tanggal_kedaluwarsa = ?, status = ? "
        + "WHERE id_voucher_member = ?";

    private static final String SQL_UPDATE_STATUS =
        "UPDATE voucher_member SET status = ? WHERE id_voucher_member = ?";

    private static LocalDateTime toLocalDateTime(Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }

    private static LocalDate toLocalDate(Date date) {
        return date == null ? null : date.toLocalDate();
    }

    private VoucherMember mapRow(ResultSet rs) throws SQLException {
        VoucherMember voucher = new VoucherMember();
        voucher.setIdVoucherMember(rs.getLong("id_voucher_member"));
        voucher.setIdKartuMember(rs.getLong("id_kartu_member"));
        voucher.setIdPromo(rs.getLong("id_promo"));
        voucher.setKodeVoucher(rs.getString("kode_voucher"));
        voucher.setTanggalBerlaku(toLocalDate(rs.getDate("tanggal_berlaku")));
        voucher.setTanggalKedaluwarsa(toLocalDate(rs.getDate("tanggal_kedaluwarsa")));
        voucher.setStatus(StatusVoucher.fromDb(rs.getString("status")));
        voucher.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        voucher.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        return voucher;
    }

    public VoucherMember findById(long idVoucherMember) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID)) {
            ps.setLong(1, idVoucherMember);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                } else {
                    throw new DataTidakDitemukanException("Voucher member dengan Id : " + idVoucherMember + " tidak ditemukan");
                }
            }
        }
    }

    public List<VoucherMember> findAll() throws SQLException {
        List<VoucherMember> daftar = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mapRow(rs));
            }
            return daftar;
        }
    }

    public List<VoucherMember> findByIdKartuMember(long idKartuMember) throws SQLException {
        List<VoucherMember> daftar = new ArrayList<>();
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

    public List<VoucherMember> findTersediaByIdKartuMember(long idKartuMember) throws SQLException {
        List<VoucherMember> daftar = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_TERSEDIA_BY_ID_KARTU)) {
            ps.setLong(1, idKartuMember);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(mapRow(rs));
                }
                return daftar;
            }
        }
    }

    public long insert(VoucherMember voucherMember) throws SQLException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, voucherMember.getIdKartuMember());
            ps.setLong(2, voucherMember.getIdPromo());
            ps.setString(3, voucherMember.getKodeVoucher());
            if (voucherMember.getTanggalBerlaku() == null) {
                ps.setNull(4, Types.DATE);
            } else {
                ps.setDate(4, Date.valueOf(voucherMember.getTanggalBerlaku()));
            }
            if (voucherMember.getTanggalKedaluwarsa() == null) {
                ps.setNull(5, Types.DATE);
            } else {
                ps.setDate(5, Date.valueOf(voucherMember.getTanggalKedaluwarsa()));
            }
            if (voucherMember.getStatus() == null) {
                ps.setNull(6, Types.VARCHAR);
            } else {
                ps.setString(6, voucherMember.getStatus().getDbValue());
            }

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    voucherMember.setIdVoucherMember(id);
                    return id;
                } else {
                    throw new SQLException("Insert voucher_member berhasil, tapi id_voucher_member tidak didapat");
                }
            }
        }
    }

    public long alokasikanVoucher(VoucherMember voucherMember) throws SQLException {
        voucherMember.setStatus(StatusVoucher.TERSEDIA);
        return insert(voucherMember);
    }

    public boolean update(VoucherMember voucherMember) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setLong(1, voucherMember.getIdKartuMember());
            ps.setLong(2, voucherMember.getIdPromo());
            ps.setString(3, voucherMember.getKodeVoucher());
            if (voucherMember.getTanggalBerlaku() == null) {
                ps.setNull(4, Types.DATE);
            } else {
                ps.setDate(4, Date.valueOf(voucherMember.getTanggalBerlaku()));
            }
            if (voucherMember.getTanggalKedaluwarsa() == null) {
                ps.setNull(5, Types.DATE);
            } else {
                ps.setDate(5, Date.valueOf(voucherMember.getTanggalKedaluwarsa()));
            }
            if (voucherMember.getStatus() == null) {
                ps.setNull(6, Types.VARCHAR);
            } else {
                ps.setString(6, voucherMember.getStatus().getDbValue());
            }
            ps.setLong(7, voucherMember.getIdVoucherMember());

            int baris = ps.executeUpdate();
            if (baris == 0) {
                throw new DataTidakDitemukanException("Data voucher member tidak ditemukan");
            }
            return true;
        }
    }

    public boolean updateStatus(long idVoucherMember, StatusVoucher status) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_STATUS)) {
            ps.setString(1, status.getDbValue());
            ps.setLong(2, idVoucherMember);

            int baris = ps.executeUpdate();
            if (baris == 0) {
                throw new DataTidakDitemukanException("Data voucher member tidak ditemukan");
            }
            return true;
        }
    }
}