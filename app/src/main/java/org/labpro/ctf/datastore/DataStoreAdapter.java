package org.labpro.ctf.datastore;

import java.util.Map;
import org.labpro.ctf.model.Identifiable;

/**
 * Interface for adapters that provide data storage capabilities. This adapter abstracts the
 * underlying storage mechanism (database, file, memory, etc.) and provides a common interface for
 * repositories to use.
 *
 * @param <T> the type of entity stored by this adapter, must implement Identifiable
 */
public interface DataStoreAdapter<T extends Identifiable> {

    /**
     * Loads all entities from the data store.
     *
     * @return a map of entities, keyed by their ID
     */
    Map<String, T> loadAll();

    /**
     * Saves all entities to the data store.
     *
     * @param entities the map of entities to save, keyed by their ID
     */
    void saveAll(Map<String, T> entities);

    /** Clears all data from the store. */
    void clear();

    /**
     * Gets the current size of the data store.
     *
     * @return the number of entities in the store
     */
    int size();
}
