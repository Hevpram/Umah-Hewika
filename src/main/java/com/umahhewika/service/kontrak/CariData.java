package com.umahhewika.service.kontrak;

import java.util.List;

import com.umahhewika.exception.DataTidakDitemukanException;

public interface CariData<T> {
    List<T> cariSemua();
    T cariById(long id) throws DataTidakDitemukanException;
}
