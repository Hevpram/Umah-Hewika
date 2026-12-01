package com.umahhewika.service.kontrak;

import java.math.BigDecimal;

import com.umahhewika.exception.FormatBuktiTransferException;
import com.umahhewika.exception.PembayaranMelebihiTagihanException;
import com.umahhewika.model.reservasi.Pembayaran;

public interface ProsesPembayaran {
    Pembayaran bayarTunai(long idReservasi, BigDecimal jumlah) throws PembayaranMelebihiTagihanException;
    Pembayaran bayarTransfer(long idReservasi, BigDecimal jumlah, String buktiTransfer) throws PembayaranMelebihiTagihanException, FormatBuktiTransferException;
    Pembayaran bayarQris(long idReservasi, BigDecimal jumlah, String buktiTransfer) throws PembayaranMelebihiTagihanException, FormatBuktiTransferException;
}
