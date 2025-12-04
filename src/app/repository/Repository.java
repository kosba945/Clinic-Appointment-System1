package app.repository;

import java.util.List;

/**
 * Repository Pattern - Generic data access interface
 */
public interface Repository<T> {
    void save(T entity);
    T findById(int id);
    List<T> findAll();
    void delete(int id);
    void update(T entity);
}

