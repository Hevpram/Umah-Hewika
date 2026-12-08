package com.umahhewika.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.umahhewika.dao.member.JenisMemberDao;
import com.umahhewika.dao.member.KartuMemberDao;
import com.umahhewika.dao.member.LanggananMemberDao;
import com.umahhewika.dao.member.PenggunaanVoucherDao;
import com.umahhewika.dao.member.PromoDao;
import com.umahhewika.dao.member.VoucherMemberDao;
import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.exception.PoinTidakCukupException;
import com.umahhewika.exception.VoucherHangusException;
import com.umahhewika.exception.VoucherTelahDigunakanException;
import com.umahhewika.model.member.JenisMember;
import com.umahhewika.model.member.KartuMember;
import com.umahhewika.model.member.LanggananMember;
import com.umahhewika.model.member.PenggunaanVoucher;
import com.umahhewika.model.member.Promo;
import com.umahhewika.model.member.VoucherMember;
import com.umahhewika.model.member.enums.StatusLangganan;
import com.umahhewika.model.member.enums.StatusVoucher;

public class MemberService implements com.umahhewika.service.kontrak.Member {

    private final JenisMemberDao jenisMemberDao;
    private final KartuMemberDao kartuMemberDao;
    private final LanggananMemberDao langgananMemberDao;
    private final VoucherMemberDao voucherMemberDao;
    private final PenggunaanVoucherDao penggunaanVoucherDao;
    private final PromoDao promoDao;

    public MemberService() {
        this.jenisMemberDao = new JenisMemberDao();
        this.kartuMemberDao = new KartuMemberDao();
        this.langgananMemberDao = new LanggananMemberDao();
        this.voucherMemberDao = new VoucherMemberDao();
        this.penggunaanVoucherDao = new PenggunaanVoucherDao();
        this.promoDao = new PromoDao();
    }

    public MemberService(
            JenisMemberDao jenisMemberDao,
            KartuMemberDao kartuMemberDao,
            LanggananMemberDao langgananMemberDao,
            VoucherMemberDao voucherMemberDao,
            PenggunaanVoucherDao penggunaanVoucherDao,
            PromoDao promoDao) {
        this.jenisMemberDao = jenisMemberDao;
        this.kartuMemberDao = kartuMemberDao;
        this.langgananMemberDao = langgananMemberDao;
        this.voucherMemberDao = voucherMemberDao;
        this.penggunaanVoucherDao = penggunaanVoucherDao;
        this.promoDao = promoDao;
    }

    @Override
    public LanggananMember daftarLangganan(long idTamu, long idJenisMember)
            throws DataTidakDitemukanException {
        try {
            JenisMember jenis = jenisMemberDao.findById(idJenisMember);
            if (!jenis.isActive()) {
                throw new IllegalArgumentException(
                        "Paket membership " + jenis.getNamaJenis() + " sedang tidak aktif.");
            }

            LocalDate hariIni = LocalDate.now();
            LocalDate tanggalBerakhir = hariIni.plusMonths(1);

            KartuMember kartuSudahAda = null;
            try {
                kartuSudahAda = kartuMemberDao.findByIdTamu(idTamu);
                LanggananMember aktif = getLanggananAktifByKartu(kartuSudahAda.getIdKartuMember());
                if (aktif != null && kartuSudahAda.getIdJenisMember() == idJenisMember) {
                    throw new IllegalArgumentException(
                            "Membership " + jenis.getNamaJenis()
                                    + " masih aktif. Gunakan Perpanjang Langganan untuk menambah masa aktif.");
                }
            } catch (DataTidakDitemukanException ignored) {
            }

            Promo promoDasar = jenis.getKuotaVoucher() > 0 ? cariPromoUntukJenis(jenis) : null;

            KartuMember kartu = cariAtauTerbitkanKartu(idTamu, idJenisMember, hariIni);
            tandaiLanggananLamaSelesai(kartu.getIdKartuMember());
            hanguskanVoucherTanpaException(kartu.getIdKartuMember(), true);

            LanggananMember langgananBaru = new LanggananMember(
                    kartu.getIdKartuMember(),
                    hariIni,
                    tanggalBerakhir,
                    jenis.getBiaya(),
                    StatusLangganan.AKTIF
            );
            langgananMemberDao.insert(langgananBaru);

            if (promoDasar != null) {
                alokasiVoucherInternal(kartu.getIdKartuMember(), jenis, promoDasar, langgananBaru);
            }
            return langgananBaru;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mendaftarkan langganan member ke database.", e);
        }
    }

    @Override
    public LanggananMember perpanjangLangganan(long idKartuMember) throws DataTidakDitemukanException {
        try {
            KartuMember kartu = kartuMemberDao.findById(idKartuMember);
            JenisMember jenis = jenisMemberDao.findById(kartu.getIdJenisMember());
            if (!jenis.isActive()) {
                throw new IllegalArgumentException(
                        "Paket membership " + jenis.getNamaJenis() + " sedang tidak aktif.");
            }

            Promo promoDasar = jenis.getKuotaVoucher() > 0 ? cariPromoUntukJenis(jenis) : null;

            LocalDate hariIni = LocalDate.now();
            LocalDate tanggalMulai = hariIni;

            LanggananMember langgananAktif = getLanggananAktifByKartu(idKartuMember);
            if (langgananAktif != null) {
                if (langgananAktif.getTanggalBerakhir() != null
                        && !hariIni.isAfter(langgananAktif.getTanggalBerakhir())) {
                    tanggalMulai = langgananAktif.getTanggalBerakhir();
                } else {
                    langgananAktif.setStatus(StatusLangganan.KEDALUWARSA);
                    langgananMemberDao.update(langgananAktif);
                }
            }

            hanguskanVoucherTanpaException(idKartuMember, false);

            LocalDate tanggalBerakhir = tanggalMulai.plusMonths(1);
            LanggananMember perpanjangan = new LanggananMember(
                    idKartuMember,
                    tanggalMulai,
                    tanggalBerakhir,
                    jenis.getBiaya(),
                    StatusLangganan.AKTIF
            );
            langgananMemberDao.insert(perpanjangan);

            if (promoDasar != null) {
                alokasiVoucherInternal(idKartuMember, jenis, promoDasar, perpanjangan);
            }
            return perpanjangan;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperpanjang langganan member di database.", e);
        }
    }

    @Override
    public void alokasiVoucher(long idKartuMember) throws DataTidakDitemukanException {
        try {
            KartuMember kartu = kartuMemberDao.findById(idKartuMember);
            JenisMember jenis = jenisMemberDao.findById(kartu.getIdJenisMember());

            int kuota = jenis.getKuotaVoucher();
            if (kuota <= 0) {
                return;
            }

            Promo promoDasar = cariPromoUntukJenis(jenis);
            LanggananMember langgananAktif = getLanggananAktifByKartu(idKartuMember);
            alokasiVoucherInternal(idKartuMember, jenis, promoDasar, langgananAktif);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengalokasikan voucher member ke database.", e);
        }
    }

    private void alokasiVoucherInternal(
            long idKartuMember,
            JenisMember jenis,
            Promo promoDasar,
            LanggananMember referensiLangganan) throws SQLException {
        int kuota = jenis.getKuotaVoucher();
        if (kuota <= 0 || promoDasar == null) {
            return;
        }
        LocalDate tanggalBerlaku = (referensiLangganan != null && referensiLangganan.getTanggalMulai() != null)
                ? referensiLangganan.getTanggalMulai()
                : LocalDate.now();
        LocalDate tanggalKedaluwarsa = (referensiLangganan != null && referensiLangganan.getTanggalBerakhir() != null)
                ? referensiLangganan.getTanggalBerakhir()
                : tanggalBerlaku.plusMonths(1);

        for (int i = 0; i < kuota; i++) {
            String kodeUnik = buatKodeVoucher(idKartuMember, i + 1);
            VoucherMember voucher = new VoucherMember(
                    idKartuMember,
                    promoDasar.getIdPromo(),
                    kodeUnik,
                    tanggalBerlaku,
                    tanggalKedaluwarsa,
                    StatusVoucher.TERSEDIA
            );
            voucherMemberDao.insert(voucher);
        }
    }

    @Override
    public int getSaldoPoin(long idKartuMember) throws DataTidakDitemukanException {
        try {
            KartuMember kartu = kartuMemberDao.findById(idKartuMember);
            return kartu.getSaldoPoin();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal membaca saldo poin member dari database.", e);
        }
    }

    @Override
    public void tambahPoin(long idKartuMember, int jumlah) throws DataTidakDitemukanException {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah poin yang ditambahkan harus lebih dari 0.");
        }
        try {
            KartuMember kartu = kartuMemberDao.findById(idKartuMember);
            kartu.setSaldoPoin(kartu.getSaldoPoin() + jumlah);
            kartuMemberDao.update(kartu);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambah saldo poin member di database.", e);
        }
    }

    @Override
    public void pakaiPoin(long idKartuMember, int jumlah)
            throws DataTidakDitemukanException, PoinTidakCukupException {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah poin yang dipakai harus lebih dari 0.");
        }
        try {
            KartuMember kartu = kartuMemberDao.findById(idKartuMember);
            if (jumlah > kartu.getSaldoPoin()) {
                throw new PoinTidakCukupException(
                        "Saldo poin tidak mencukupi. Saldo saat ini: " + kartu.getSaldoPoin()
                        + ", dibutuhkan: " + jumlah + ".");
            }
            kartu.setSaldoPoin(kartu.getSaldoPoin() - jumlah);
            kartuMemberDao.update(kartu);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memproses penggunaan poin member di database.", e);
        }
    }

    @Override
    public void hanguskanVoucherSisa(long idKartuMember)
            throws DataTidakDitemukanException, VoucherHangusException {
        try {
            kartuMemberDao.findById(idKartuMember);

            LocalDate hariIni = LocalDate.now();
            boolean adaLanggananKedaluwarsa = false;

            for (LanggananMember langganan : langgananMemberDao.findAll()) {
                if (langganan.getIdKartuMember() == idKartuMember
                        && langganan.getStatus() == StatusLangganan.AKTIF
                        && langganan.getTanggalBerakhir() != null
                        && hariIni.isAfter(langganan.getTanggalBerakhir())) {
                    langganan.setStatus(StatusLangganan.KEDALUWARSA);
                    langgananMemberDao.update(langganan);
                    adaLanggananKedaluwarsa = true;
                }
            }

            int jumlahHangus = hanguskanVoucherTanpaException(idKartuMember, adaLanggananKedaluwarsa);
            if (jumlahHangus > 0) {
                throw new VoucherHangusException(
                        jumlahHangus + " voucher sisa periode bulanan telah hangus karena kedaluwarsa.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memeriksa akhir periode member di database.", e);
        }
    }

    public void gunakanVoucher(long idVoucherMember, long idReservasi, BigDecimal nilaiPotongan)
            throws DataTidakDitemukanException, VoucherTelahDigunakanException, VoucherHangusException {
        try {
            VoucherMember voucher = voucherMemberDao.findById(idVoucherMember);
            if (voucher.getStatus() == StatusVoucher.TERPAKAI) {
                throw new VoucherTelahDigunakanException(
                        "Voucher " + voucher.getKodeVoucher() + " telah digunakan.");
            }
            if (voucher.getStatus() == StatusVoucher.KEDALUWARSA
                    || (voucher.getTanggalKedaluwarsa() != null && LocalDate.now().isAfter(voucher.getTanggalKedaluwarsa()))) {
                voucher.setStatus(StatusVoucher.KEDALUWARSA);
                voucherMemberDao.update(voucher);
                throw new VoucherHangusException("Voucher " + voucher.getKodeVoucher() + " sudah hangus.");
            }

            voucher.setStatus(StatusVoucher.TERPAKAI);
            voucherMemberDao.update(voucher);

            PenggunaanVoucher catatan = new PenggunaanVoucher(
                    idVoucherMember,
                    idReservasi,
                    nilaiPotongan != null ? nilaiPotongan : BigDecimal.ZERO,
                    LocalDateTime.now()
            );
            penggunaanVoucherDao.insert(catatan);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencatat penggunaan voucher ke database.", e);
        }
    }

    public KartuMember getKartuByIdTamu(long idTamu) throws DataTidakDitemukanException {
        try {
            return kartuMemberDao.findByIdTamu(idTamu);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil kartu member tamu dari database.", e);
        }
    }

    public List<JenisMember> getPaketMemberAktif() {
        try {
            List<JenisMember> aktif = new ArrayList<>();
            for (JenisMember jm : jenisMemberDao.findAll()) {
                if (jm.isActive()) {
                    aktif.add(jm);
                }
            }
            return aktif;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil daftar paket membership aktif.", e);
        }
    }

    public LanggananMember getLanggananAktifByKartu(long idKartuMember) {
        try {
            LanggananMember terbaru = null;
            for (LanggananMember lm : langgananMemberDao.findAll()) {
                if (lm.getIdKartuMember() == idKartuMember && lm.getStatus() == StatusLangganan.AKTIF) {
                    terbaru = lm;
                }
            }
            return terbaru;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil data langganan aktif member.", e);
        }
    }

    public List<VoucherMember> getVoucherByKartu(long idKartuMember) {
        try {
            return voucherMemberDao.findByIdKartuMember(idKartuMember);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil daftar voucher member.", e);
        }
    }

    public List<VoucherMember> getVoucherTersediaByKartu(long idKartuMember) {
        List<VoucherMember> tersedia = new ArrayList<>();
        LocalDate hariIni = LocalDate.now();
        for (VoucherMember v : getVoucherByKartu(idKartuMember)) {
            if (v.getStatus() == StatusVoucher.TERSEDIA
                    && (v.getTanggalKedaluwarsa() == null || !hariIni.isAfter(v.getTanggalKedaluwarsa()))) {
                tersedia.add(v);
            }
        }
        return tersedia;
    }

    private KartuMember cariAtauTerbitkanKartu(long idTamu, long idJenisMember, LocalDate tanggalTerbit)
            throws SQLException {
        try {
            KartuMember kartu = kartuMemberDao.findByIdTamu(idTamu);
            if (kartu.getIdJenisMember() != idJenisMember) {
                kartu.setIdJenisMember(idJenisMember);
                kartuMemberDao.update(kartu);
            }
            return kartu;
        } catch (DataTidakDitemukanException e) {
            String nomorKartu = "UH-" + tanggalTerbit.format(DateTimeFormatter.BASIC_ISO_DATE)
                    + "-" + String.format("%04d", idTamu);
            KartuMember kartuBaru = new KartuMember(idTamu, idJenisMember, nomorKartu, tanggalTerbit);
            kartuMemberDao.insert(kartuBaru);
            return kartuBaru;
        }
    }

    private void tandaiLanggananLamaSelesai(long idKartuMember) throws SQLException {
        for (LanggananMember lm : langgananMemberDao.findAll()) {
            if (lm.getIdKartuMember() == idKartuMember && lm.getStatus() == StatusLangganan.AKTIF) {
                lm.setStatus(StatusLangganan.KEDALUWARSA);
                try {
                    langgananMemberDao.update(lm);
                } catch (DataTidakDitemukanException ignored) {
                }
            }
        }
    }

    private int hanguskanVoucherTanpaException(long idKartuMember, boolean paksaSemuaTersedia)
            throws SQLException {
        LocalDate hariIni = LocalDate.now();
        int jumlahHangus = 0;

        for (VoucherMember voucher : voucherMemberDao.findByIdKartuMember(idKartuMember)) {
            boolean lewatTanggal = voucher.getTanggalKedaluwarsa() != null
                    && hariIni.isAfter(voucher.getTanggalKedaluwarsa());
            if (voucher.getStatus() == StatusVoucher.TERSEDIA && (paksaSemuaTersedia || lewatTanggal)) {
                voucher.setStatus(StatusVoucher.KEDALUWARSA);
                try {
                    voucherMemberDao.update(voucher);
                    jumlahHangus++;
                } catch (DataTidakDitemukanException ignored) {
                }
            }
        }
        return jumlahHangus;
    }

    private Promo cariPromoUntukJenis(JenisMember jenis) throws DataTidakDitemukanException, SQLException {
        Promo fallbackAktif = null;
        String namaJenis = jenis != null && jenis.getNamaJenis() != null
                ? jenis.getNamaJenis().toLowerCase()
                : "";
        int persenJenis = jenis != null ? jenis.getPersenDiskon() : 0;

        for (Promo promo : promoDao.findAll()) {
            if (!promo.isActive()) {
                continue;
            }
            if (fallbackAktif == null) {
                fallbackAktif = promo;
            }
            boolean cocokPersen = persenJenis > 0 && promo.getPersenDiskon() == persenJenis;
            boolean cocokNama = !namaJenis.isEmpty()
                    && promo.getNamaPromo() != null
                    && promo.getNamaPromo().toLowerCase().contains(namaJenis);
            if (cocokPersen || cocokNama) {
                return promo;
            }
        }
        if (fallbackAktif != null) {
            return fallbackAktif;
        }
        throw new DataTidakDitemukanException(
                "Tidak ada promo aktif di database untuk dasar pembuatan voucher member.");
    }

    private String buatKodeVoucher(long idKartuMember, int nomorUrut) {
        String acak = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "VCH-" + idKartuMember + "-" + nomorUrut + "-" + acak;
    }
}