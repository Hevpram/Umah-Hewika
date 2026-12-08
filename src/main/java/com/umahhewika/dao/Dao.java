package com.umahhewika.dao;

import com.umahhewika.exception.DataTidakDitemukanException;
import java.sql.SQLException;
import java.util.List;

public interface Dao<T, ID> {
    T findById(ID id) throws SQLException, DataTidakDitemukanException;
    List<T> findAll() throws SQLException;
    void insert(T entity) throws SQLException;
    void update(T entity) throws SQLException, DataTidakDitemukanException;
}