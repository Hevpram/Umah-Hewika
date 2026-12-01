package com.umahhewika.service.kontrak;

import java.time.LocalDate;

import com.umahhewika.exception.DataTidakDitemukanException;
import com.umahhewika.exception.KamarTidakTersediaException;
import com.umahhewika.exception.PembatalanReservasiTidakValidException;
import com.umahhewika.exception.PerubahanReservasiTidakValidException;
import com.umahhewika.exception.TamuDiblokirException;
import com.umahhewika.exception.TanggalReservasiTidakValidException;

public interface Reservasi {
    boolean cekKetersediaan(long idKamar, LocalDate tanggalCheckin, LocalDate tanggalCheckout);
    com.umahhewika.model.reservasi.Reservasi buatReservasi(com.umahhewika.model.reservasi.Reservasi reservasi) throws TanggalReservasiTidakValidException, KamarTidakTersediaException, TamuDiblokirException;
    com.umahhewika.model.reservasi.Reservasi ubahReservasi(com.umahhewika.model.reservasi.Reservasi reservasi) throws DataTidakDitemukanException, PerubahanReservasiTidakValidException, KamarTidakTersediaException, TanggalReservasiTidakValidException;
    void batalkanReservasi(long idReservasi) throws DataTidakDitemukanException, PembatalanReservasiTidakValidException;
}
