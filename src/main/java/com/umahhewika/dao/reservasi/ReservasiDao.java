package com.umahhewika.dao.reservasi;

import com.umahhewika.dao.Dao;
import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.model.reservasi.Reservasi;
import com.umahhewika.model.reservasi.enums.JenisReservasi;
import com.umahhewika.model.reservasi.enums.StatusReservasi;
import com.umahhewika.util.Koneksi;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public class ReservasiDao implements Dao<Reservasi, Long>{

    // Awal query SELECT yang dipakai berulang
    private static final String SELECT_SEMUA = "SELECT * FROM reservasi";

    // ===================== BACA DATA =====================

    // Cari satu reservasi berdasarkan id; wajib ada
    public Reservasi findById(long idReservasi) throws SQLException, DataTidakDitemukanException {
        String sql = SELECT_SEMUA + " WHERE id_reservasi = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, idReservasi);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        throw new DataTidakDitemukanException("Reservasi dengan id " + idReservasi + " tidak ditemukan");
    }

    @Override
    public Reservasi findById(Long id) throws SQLException, DataTidakDitemukanException {
        return findById(id.longValue());
    }

    // Cari satu reservasi berdasarkan kode (dipakai check-in dan pencarian resepsionis)
    public Reservasi findByKode(String kodeReservasi) throws SQLException, DataTidakDitemukanException {
        String sql = SELECT_SEMUA + " WHERE kode_reservasi = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kodeReservasi);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        throw new DataTidakDitemukanException("Reservasi dengan kode " + kodeReservasi + " tidak ditemukan");
    }

    // Semua reservasi, yang terbaru di atas
    public List<Reservasi> findAll() throws SQLException {
        String sql = SELECT_SEMUA + " ORDER BY created_at DESC";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            return bacaDaftar(ps);
        }
    }

    // Semua reservasi milik satu tamu (layar Reservasi Saya dan Riwayat)
    public List<Reservasi> findByIdTamu(long idTamu) throws SQLException {
        String sql = SELECT_SEMUA + " WHERE id_tamu = ? ORDER BY created_at DESC";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, idTamu);
            return bacaDaftar(ps);
        }
    }

    // Semua reservasi dengan status tertentu (layar Konfirmasi resepsionis)
    public List<Reservasi> findByStatus(StatusReservasi status) throws SQLException {
        String sql = SELECT_SEMUA + " WHERE status = ? ORDER BY created_at DESC";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.getDbValue());
            return bacaDaftar(ps);
        }
    }

    // ===================== TULIS DATA =====================

    // Simpan reservasi baru (online atau walk-in), lalu isi id dari database ke objeknya
    public void insert(Reservasi r) throws SQLException {
        String sql = "INSERT INTO reservasi (id_tamu, kode_reservasi, tanggal_checkin, tanggal_checkout, "
                + "jumlah_tamu, jenis, subtotal, total_diskon, total_harga, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, r.getIdTamu());
            ps.setString(2, r.getKodeReservasi());
            ps.setDate(3, Date.valueOf(r.getTanggalCheckin()));
            ps.setDate(4, Date.valueOf(r.getTanggalCheckout()));
            ps.setInt(5, r.getJumlahTamu());
            ps.setString(6, r.getJenis().getDbValue());
            ps.setBigDecimal(7, r.getSubtotal());
            ps.setBigDecimal(8, r.getTotalDiskon());
            ps.setBigDecimal(9, r.getTotalHarga());
            ps.setString(10, r.getStatus().getDbValue());
            ps.executeUpdate();

            // Ambil id yang dibuat AUTO_INCREMENT dan taruh ke objek
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    r.setIdReservasi(keys.getLong(1));
                }
            }
        }
    }

    // Ubah data reservasi yang sudah ada (tanggal, jumlah tamu, harga, status)
    public void update(Reservasi r) throws SQLException, DataTidakDitemukanException {
        String sql = "UPDATE reservasi SET id_tamu = ?, kode_reservasi = ?, tanggal_checkin = ?, "
                + "tanggal_checkout = ?, jumlah_tamu = ?, jenis = ?, subtotal = ?, total_diskon = ?, "
                + "total_harga = ?, status = ? WHERE id_reservasi = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, r.getIdTamu());
            ps.setString(2, r.getKodeReservasi());
            ps.setDate(3, Date.valueOf(r.getTanggalCheckin()));
            ps.setDate(4, Date.valueOf(r.getTanggalCheckout()));
            ps.setInt(5, r.getJumlahTamu());
            ps.setString(6, r.getJenis().getDbValue());
            ps.setBigDecimal(7, r.getSubtotal());
            ps.setBigDecimal(8, r.getTotalDiskon());
            ps.setBigDecimal(9, r.getTotalHarga());
            ps.setString(10, r.getStatus().getDbValue());
            ps.setLong(11, r.getIdReservasi());

            // 0 baris berubah berarti id tidak ada di database
            if (ps.executeUpdate() == 0) {
                throw new DataTidakDitemukanException(
                        "Reservasi dengan id " + r.getIdReservasi() + " tidak ditemukan");
            }
        }
    }

    // Ubah status saja: dikonfirmasi, check_in, check_out, dibatalkan, atau ditolak
    public void updateStatus(long idReservasi, StatusReservasi statusBaru)
            throws SQLException, DataTidakDitemukanException {
        String sql = "UPDATE reservasi SET status = ? WHERE id_reservasi = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, statusBaru.getDbValue());
            ps.setLong(2, idReservasi);
            if (ps.executeUpdate() == 0) {
                throw new DataTidakDitemukanException("Reservasi dengan id " + idReservasi + " tidak ditemukan");
            }
        }
    }

    // ===================== LAPORAN OWNER =====================

    // Jumlah reservasi (selain yang dibatalkan) yang check-in-nya jatuh di rentang tanggal
    public int hitungJumlahReservasi(LocalDate dari, LocalDate sampai) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservasi "
                + "WHERE tanggal_checkin BETWEEN ? AND ? AND status NOT IN (?, ?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(dari));
            ps.setDate(2, Date.valueOf(sampai));
            ps.setString(3, StatusReservasi.DIBATALKAN.getDbValue());
            ps.setString(4, StatusReservasi.DITOLAK.getDbValue());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    // Tingkat okupansi (persen) pada satu tanggal, dihitung dari reservasi dan kamar
    public double hitungOkupansi(LocalDate tanggal) throws SQLException {
        String sqlTerisi = "SELECT COUNT(DISTINCT d.id_kamar) FROM detail_reservasi d "
                + "JOIN reservasi r ON r.id_reservasi = d.id_reservasi "
                + "WHERE d.id_kamar IS NOT NULL "
                + "AND r.status IN ('dikonfirmasi', 'check_in') "
                + "AND r.tanggal_checkin <= ? AND r.tanggal_checkout > ?";
        String sqlTotal = "SELECT COUNT(*) FROM kamar";
        try (Connection c = Koneksi.getConnection()) {
            int terisi = 0;
            int total = 0;
            try (PreparedStatement ps = c.prepareStatement(sqlTerisi)) {
                ps.setDate(1, Date.valueOf(tanggal));
                ps.setDate(2, Date.valueOf(tanggal));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        terisi = rs.getInt(1);
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement(sqlTotal);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    total = rs.getInt(1);
                }
            }
            return total == 0 ? 0 : (terisi * 100.0) / total;
        }
    }

    // Peringkat tipe kamar terlaris: nama tipe -> jumlah reservasi (urut dari terbanyak)
    public Map<String, Integer> findTipeTerlaris() throws SQLException {
        String sql = "SELECT t.nama_tipe, COUNT(DISTINCT r.id_reservasi) AS jumlah "
                + "FROM reservasi r "
                + "JOIN detail_reservasi d ON d.id_reservasi = r.id_reservasi "
                + "JOIN kamar k ON k.id_kamar = d.id_kamar "
                + "JOIN tipe_kamar t ON t.id_tipe_kamar = k.id_tipe_kamar "
                + "WHERE r.status NOT IN (?, ?) "
                + "GROUP BY t.id_tipe_kamar, t.nama_tipe "
                + "ORDER BY jumlah DESC";
        Map<String, Integer> hasil = new LinkedHashMap<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, StatusReservasi.DIBATALKAN.getDbValue());
            ps.setString(2, StatusReservasi.DITOLAK.getDbValue());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.put(rs.getString("nama_tipe"), rs.getInt("jumlah"));
                }
            }
        }
        return hasil;
    }

    // Total pendapatan dari pembayaran yang sudah diterima (lunas/valid)
    // pada rentang tanggal, berdasarkan waktu_transfer.
    // Reservasi yang dibatalkan atau ditolak tidak dihitung.
    public BigDecimal hitungTotalPendapatan(LocalDate dari, LocalDate sampai) throws SQLException {
        String sql = "SELECT COALESCE(SUM(p.jumlah), 0) FROM pembayaran p "
                + "JOIN reservasi r ON r.id_reservasi = p.id_reservasi "
                + "WHERE p.status_verifikasi = 'diterima' "
                + "AND r.status NOT IN (?, ?) "
                + "AND DATE(p.waktu_transfer) BETWEEN ? AND ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, StatusReservasi.DIBATALKAN.getDbValue());
            ps.setString(2, StatusReservasi.DITOLAK.getDbValue());
            ps.setDate(3, Date.valueOf(dari));
            ps.setDate(4, Date.valueOf(sampai));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal total = rs.getBigDecimal(1);
                    return total == null ? BigDecimal.ZERO : total;
                }
                return BigDecimal.ZERO;
            }
        }
    }

    // ===================== METHOD BANTU (PRIVAT) =====================

    // Jalankan query yang hasilnya banyak baris, ubah tiap baris jadi objek Reservasi
    private List<Reservasi> bacaDaftar(PreparedStatement ps) throws SQLException {
        List<Reservasi> daftar = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mapRow(rs));
            }
        }
        return daftar;
    }

    // Ubah satu baris ResultSet menjadi satu objek Reservasi
    private Reservasi mapRow(ResultSet rs) throws SQLException {
        Reservasi r = new Reservasi();
        r.setIdReservasi(rs.getLong("id_reservasi"));
        r.setIdTamu(rs.getLong("id_tamu"));
        r.setKodeReservasi(rs.getString("kode_reservasi"));
        r.setTanggalCheckin(rs.getDate("tanggal_checkin").toLocalDate());
        r.setTanggalCheckout(rs.getDate("tanggal_checkout").toLocalDate());
        r.setJumlahTamu(rs.getInt("jumlah_tamu"));
        r.setJenis(JenisReservasi.fromDb(rs.getString("jenis")));
        r.setSubtotal(rs.getBigDecimal("subtotal"));
        r.setTotalDiskon(rs.getBigDecimal("total_diskon"));
        r.setTotalHarga(rs.getBigDecimal("total_harga"));
        r.setStatus(StatusReservasi.fromDb(rs.getString("status")));

        Timestamp dibuat = rs.getTimestamp("created_at");
        Timestamp diubah = rs.getTimestamp("updated_at");
        r.setCreatedAt(dibuat == null ? null : dibuat.toLocalDateTime());
        r.setUpdatedAt(diubah == null ? null : diubah.toLocalDateTime());
        return r;
    }
}
