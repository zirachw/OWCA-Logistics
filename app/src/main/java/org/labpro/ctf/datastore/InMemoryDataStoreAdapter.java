package org.labpro.ctf.datastore;

import java.util.HashMap;
import java.util.Map;
import org.labpro.ctf.model.Identifiable;

/**
 * A DataStoreAdapter<T> that lives entirely in memory. Always returns a non-null, id-safe map, even
 * if nothing has been saved.
 */
public class InMemoryDataStoreAdapter<T extends Identifiable> implements DataStoreAdapter<T> {
    // Internal store keyed by entity ID
    private final Map<String, T> store = new HashMap<>();

    /**
     * Loads all entities. Always returns a fresh, non-null map containing only entries whose key
     * and entity ID both non-null.
     */
    @Override
    public Map<String, T> loadAll() {
        Map<String, T> copy = new HashMap<>();
        for (Map.Entry<String, T> entry : store.entrySet()) {
            String key = entry.getKey();
            T value = entry.getValue();
            // Only include well-formed entries
            if (key != null && value != null && value.getId() != null) {
                copy.put(key, value);
            }
        }
        return copy;
    }

    /**
     * Saves all entities. Clears existing store and re-populates it from the provided map; ignores
     * any null key or null-ID entries.
     */
    @Override
    public void saveAll(Map<String, T> allEntities) {
        store.clear();
        if (allEntities == null) {
            return;
        }
        for (Map.Entry<String, T> entry : allEntities.entrySet()) {
            String key = entry.getKey();
            T value = entry.getValue();
            if (key != null && value != null && value.getId() != null) {
                store.put(key, value);
            }
        }
    }
}
