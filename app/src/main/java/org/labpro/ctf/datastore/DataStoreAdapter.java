package org.labpro.ctf.datastore;

/**
 * Interface for adapters that provide data storage capabilities. This adapter abstracts the
 * underlying storage mechanism (database, file, memory, etc.) and provides a common interface for
 * repositories to use.
 *
 * @param <T> the type of entity stored by this adapter
 */
public interface DataStoreAdapter<T, S> {

    /**
     * Loads all entities from the data store.
     *
     * @return a map of entities, keyed by their ID
     */
    S loadAll() throws Exception;

    /**
     * Saves all entities to the data store.
     *
     * @param entities the map of entities to save, keyed by their ID
     */
    void saveAll(S entities) throws Exception;
}
