package com.umahhewika.dao.member;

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

import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.member.PenggunaanVoucher;
import com.umahhewika.util.Koneksi;

public class PenggunaanVoucherDao {
    private static final String SELECT_DASAR =
        "SELECT id_penggunaan_voucher, id_voucher_member, id_reservasi, nilai_potongan, tanggal_digunakan, created_at, updated_at "
        + "FROM penggunaan_voucher ";

    private static final String SQL_FIND_BY_ID = SELECT_DASAR + "WHERE id_penggunaan_voucher = ?";
    private static final String SQL_FIND_ALL = SELECT_DASAR + "ORDER BY id_penggunaan_voucher ASC";
    private static final String SQL_FIND_BY_ID_RESERVASI =
        SELECT_DASAR + "WHERE id_reservasi = ? ORDER BY tanggal_digunakan DESC";
    private static final String SQL_FIND_BY_ID_VOUCHER =
        SELECT_DASAR + "WHERE id_voucher_member = ?";

    private static final String SQL_INSERT =
        "INSERT INTO penggunaan_voucher (id_voucher_member, id_reservasi, nilai_potongan, tanggal_digunakan) "
        + "VALUES (?, ?, ?, ?)";

    private static LocalDateTime toLocalDateTime(Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }

    private PenggunaanVoucher mapRow(ResultSet rs) throws SQLException {
        PenggunaanVoucher penggunaan = new PenggunaanVoucher();
        penggunaan.setIdPenggunaanVoucher(rs.getLong("id_penggunaan_voucher"));
        penggunaan.setIdVoucherMember(rs.getLong("id_voucher_member"));
        penggunaan.setIdReservasi(rs.getLong("id_reservasi"));
        penggunaan.setNilaiPotongan(rs.getBigDecimal("nilai_potongan"));
        penggunaan.setTanggalDigunakan(toLocalDateTime(rs.getTimestamp("tanggal_digunakan")));
        penggunaan.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        penggunaan.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        return penggunaan;
    }

    public PenggunaanVoucher findById(long idPenggunaanVoucher) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID)) {
            ps.setLong(1, idPenggunaanVoucher);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                } else {
                    throw new DataTidakDitemukanException("Penggunaan voucher dengan Id : " + idPenggunaanVoucher + " tidak ditemukan");
                }
            }
        }
    }

    public List<PenggunaanVoucher> findAll() throws SQLException {
        List<PenggunaanVoucher> daftar = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mapRow(rs));
            }
            return daftar;
        }
    }

    public List<PenggunaanVoucher> findByIdReservasi(long idReservasi) throws SQLException {
        List<PenggunaanVoucher> daftar = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID_RESERVASI)) {
            ps.setLong(1, idReservasi);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(mapRow(rs));
                }
                return daftar;
            }
        }
    }

    public PenggunaanVoucher findByIdVoucherMember(long idVoucherMember) throws SQLException, DataTidakDitemukanException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID_VOUCHER)) {
            ps.setLong(1, idVoucherMember);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                } else {
                    throw new DataTidakDitemukanException("Riwayat penggunaan untuk Id Voucher Member : " + idVoucherMember + " tidak ditemukan");
                }
            }
        }
    }

    public long insert(PenggunaanVoucher penggunaan) throws SQLException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, penggunaan.getIdVoucherMember());
            ps.setLong(2, penggunaan.getIdReservasi());
            ps.setBigDecimal(3, penggunaan.getNilaiPotongan());
            if (penggunaan.getTanggalDigunakan() == null) {
                ps.setNull(4, Types.TIMESTAMP);
            } else {
                ps.setTimestamp(4, Timestamp.valueOf(penggunaan.getTanggalDigunakan()));
            }

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    penggunaan.setIdPenggunaanVoucher(id);
                    return id;
                } else {
                    throw new SQLException("Insert penggunaan_voucher berhasil, tapi id_penggunaan_voucher tidak didapat");
                }
            }
        }
    }
}