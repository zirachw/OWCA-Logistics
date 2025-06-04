package org.labpro.ctf.repository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.HashMap;
import org.labpro.ctf.model.Identifiable;

/**
 * A generic base class for repositories of Identifiable<ID> entities,
 * backed by a DataStoreAdapter that reads/writes a Collection<T>.
 *
 * Internally, we convert the on‐disk Collection<T> into a Map<ID, T>
 * on each operation, then persist the Map's values back to disk as a List<T>.
 *
 * @param <T>  entity type that implements Identifiable
 */
public abstract class AbstractRepository<T extends Identifiable>
        implements Repository<T> {

    private final DataStoreAdapter<T> adapter;
    private Map<String, T> entityMap;

    protected AbstractRepository(DataStoreAdapter<T> adapter) {
        assert adapter != null : "DataStoreAdapter must not be null";
        this.adapter = adapter;
        entityMap = new HashMap<String, T>();
    }

    protected Map<String, T> loadAllAsMap() {
        entityMap = adapter.loadAll();
    }

    protected void saveAllFromMap() {
        assert entityMap != null : "map must not be null";
        adapter.saveAll(entityMap);
    }

    @Override
    public T findById(String id) {
        assert id != null : "ID must not be null";
        return entityMap.get(id);
    }

    @Override
    public Map<String, T> getAll() {
        return entityMap;
    }

    @Override
    public void save(T entity) {
        assert entity != null : "Entity to save must not be null";
        String id = entity.getId();
        assert id != null : "Entity ID must not be null";
        assert !entityMap.containsKey(id)
                : "Entity with ID " + id + " already exists";
        entityMap.put(id, entity);
    }

    @Override
    public void update(T entity) {
        assert entity != null : "Entity to update must not be null";
        String id = entity.getId();
        assert id != null : "Entity ID must not be null";

        assert entityMap.containsKey(id)
                : "Cannot update: no entity with ID " + id + " found";

        entityMap.put(id, entity);
    }

    @Override
    public void deleteById(String id) {
        assert id != null : "ID must not be null";

        T removed = entityMap.remove(id);
        assert removed != null : "Cannot delete: no entity with ID " + id + " found";
    }
}