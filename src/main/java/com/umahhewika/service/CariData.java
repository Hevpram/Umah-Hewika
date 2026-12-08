package com.umahhewika.service;

import java.util.List;

public interface CariData<T> extends com.umahhewika.service.kontrak.CariData<T> {
    List<T> cariByKeyword(String keyword);
}