package com.umahhewika.service.kontrak;

import java.math.BigDecimal;

import com.umahhewika.exception.PromoTidakBerlakuException;
import com.umahhewika.exception.VoucherTelahDigunakanException;
import com.umahhewika.model.member.Promo;
import com.umahhewika.model.member.VoucherMember;

public interface DiskonPromo {
    BigDecimal hitungPotongan(BigDecimal subtotal, Promo promo) throws PromoTidakBerlakuException;
    BigDecimal hitungPotongan(BigDecimal subtotal, Promo promo, VoucherMember voucher) throws PromoTidakBerlakuException, VoucherTelahDigunakanException;
    BigDecimal hitungTotalSetelahDiskon(BigDecimal subtotal, Promo promo, VoucherMember voucher) throws PromoTidakBerlakuException, VoucherTelahDigunakanException;
}
