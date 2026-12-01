package com.umahhewika.service.kontrak;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public interface BuatLaporan {
    BigDecimal laporanKeuangan(LocalDate dari, LocalDate sampai);
    Map<String, Integer> laporanReservasi(LocalDate dari, LocalDate sampai);
    Map<String, Integer> bestSeller(LocalDate dari, LocalDate sampai);
    double hitungOkupansi(LocalDate tanggal);
}
