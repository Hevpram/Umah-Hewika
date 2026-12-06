package com.umahhewika.service;

import com.umahhewika.exception.DataTidakDitemukanException;
import java.util.List;

public interface CariData<T> {
    List<T> cariSemua();
    List<T> cariByKeyword(String keyword);
    T cariById(long id) throws DataTidakDitemukanException;
}