package org.labpro.ctf.repository;

import java.util.List;

public interface Repository<T> {
    void create(T entity);

    List<T> readAll();

    T readById(String id);

    void update(T entity);

    void delete(String id);

    List<T> search(String query);
}
