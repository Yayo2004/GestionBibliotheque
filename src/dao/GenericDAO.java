package dao;

import exception.BibliothequeException;
import java.util.List;

public interface GenericDAO<T, ID> {
    void create(T entity) throws BibliothequeException;
    T findById(ID id) throws BibliothequeException;
    List<T> findAll() throws BibliothequeException;
    void update(T entity) throws BibliothequeException;
    void delete(ID id) throws BibliothequeException;
}
