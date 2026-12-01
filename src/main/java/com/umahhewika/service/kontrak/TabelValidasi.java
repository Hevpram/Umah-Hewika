package com.umahhewika.service.kontrak;

import com.umahhewika.exception.HargaPromoTidakValidException;
import com.umahhewika.exception.KamarTidakTersediaException;
import com.umahhewika.exception.TamuDiblokirException;
import com.umahhewika.exception.TanggalPromoTidakValidException;
import com.umahhewika.exception.TanggalReservasiTidakValidException;
import com.umahhewika.model.member.Promo;

public interface TabelValidasi {
    void validasiReservasi(com.umahhewika.model.reservasi.Reservasi reservasi) throws TanggalReservasiTidakValidException, KamarTidakTersediaException, TamuDiblokirException;
    void validasiPromo(Promo promo) throws TanggalPromoTidakValidException, HargaPromoTidakValidException;
}
