package org.labpro.ctf.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import org.labpro.ctf.datastore.DataStoreAdapter;
import org.labpro.ctf.events.ModifiedEvent;
import org.labpro.ctf.events.ModifiedEvent.OperationType;
import org.labpro.ctf.model.Identifiable;

/**
 * A generic base class for repositories of Identifiable<ID> entities, backed by a DataStoreAdapter
 * that reads/writes a Collection<T>.
 *
 * <p>Internally, we convert the on‐disk Collection<T> into a Map<ID, T> on each operation, then
 * persist the Map's values back to disk as a List<T>.
 *
 * @param <T> entity type that implements Identifiable
 */
public abstract class AbstractRepository<T extends Identifiable> implements Repository<T> {

    private final DataStoreAdapter<T, Map<String, T>> adapter;
    private Map<String, T> entityMap;
    private final List<Consumer<ModifiedEvent<T>>> listeners = new ArrayList<>();

    public AbstractRepository(DataStoreAdapter<T, Map<String, T>> adapter) {
        assert adapter != null : "DataStoreAdapter must not be null";
        this.adapter = adapter;
        this.entityMap = new HashMap<>();
    }

    @Override
    public void addOnModified(Consumer<ModifiedEvent<T>> listener) {
        listeners.add(listener);
    }

    @Override
    public void removeOnModified(Consumer<ModifiedEvent<T>> listener) {
        listeners.remove(listener);
    }

    private void fireEvent(OperationType type, String id, T entity) {
        ModifiedEvent<T> evt = new ModifiedEvent<>(type, id, entity);
        for (Consumer<ModifiedEvent<T>> l : listeners) {
            l.accept(evt);
        }
    }

    public void loadAllAsMap() throws Exception {
        entityMap = adapter.loadAll();
    }

    public void saveAllFromMap() throws Exception {
        assert entityMap != null : "map must not be null";
        adapter.saveAll(entityMap);
    }

    @Override
    public T getById(String id) {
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
        assert !entityMap.containsKey(id) : "Entity with ID " + id + " already exists";

        entityMap.put(id, entity);

        fireEvent(OperationType.ADD, id, entity);
    }

    @Override
    public void update(T entity) {
        assert entity != null : "Entity to update must not be null";
        String id = entity.getId();
        assert id != null : "Entity ID must not be null";
        assert entityMap.containsKey(id) : "Cannot update: no entity with ID " + id + " found";

        entityMap.put(id, entity);

        fireEvent(OperationType.UPDATE, id, entity);
    }

    @Override
    public void deleteById(String id) {
        assert id != null : "ID must not be null";
        T old = entityMap.remove(id);

        fireEvent(OperationType.DELETE, id, old);
    }
}
