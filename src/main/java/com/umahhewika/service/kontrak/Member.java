package com.umahhewika.service.kontrak;

import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.exception.PoinTidakCukupException;
import com.umahhewika.exception.VoucherHangusException;
import com.umahhewika.model.member.LanggananMember;

public interface Member {
    LanggananMember daftarLangganan(long idTamu, long idJenisMember) throws DataTidakDitemukanException;
    LanggananMember perpanjangLangganan(long idKartuMember) throws DataTidakDitemukanException;
    void alokasiVoucher(long idKartuMember) throws DataTidakDitemukanException;
    int getSaldoPoin(long idKartuMember) throws DataTidakDitemukanException;
    void tambahPoin(long idKartuMember, int jumlah) throws DataTidakDitemukanException;
    void pakaiPoin(long idKartuMember, int jumlah) throws DataTidakDitemukanException, PoinTidakCukupException;
    void hanguskanVoucherSisa(long idKartuMember) throws DataTidakDitemukanException, VoucherHangusException;
}
