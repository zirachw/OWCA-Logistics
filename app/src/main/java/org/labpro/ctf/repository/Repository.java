package org.labpro.ctf.repository;

import java.util.Map;
import java.util.function.Consumer;
import org.labpro.ctf.events.ModifiedEvent;
import org.labpro.ctf.model.Identifiable;

/**
 * Generic Repository interface, using the Repository Pattern. All implementations must validate
 * inputs via assertions.
 *
 * @param <T> the entity type to manage that implements Identifiable
 */
public interface Repository<T extends Identifiable> {
    /**
     * Find a single entity by its ID.
     *
     * @param id must be non-null
     * @return the entity with that ID, or null if not found
     */
    T getById(String id);

    /**
     * Return all entities of type T.
     *
     * @return a Collection of all stored entities (never null, but possibly empty)
     */
    Map<String, T> getAll();

    /**
     * Persist a new entity. Entity’s ID must be unique and non-null.
     *
     * @param entity must be non-null; entity.getId() must be non-null and not already existing
     */
    void save(T entity);

    /**
     * Update an existing entity. The entity’s ID must already exist in storage.
     *
     * @param entity must be non-null; entity.getId() must be non-null and must exist
     */
    void update(T entity);

    /**
     * Delete an existing entity by ID. If no such ID exists, no-op or throw as desired.
     *
     * @param id must be non-null
     */
    void deleteById(String id);

    /**
     * Register a listener to be notified after each modification (add/update/delete). If set to
     * null, no listener is invoked.
     *
     * @param listener a Consumer of ModifiedEvent<T>
     */
    public void addOnModified(Consumer<ModifiedEvent<T>> listener);

    /**
     * Remove a listener
     *
     * @param listener a Consumer of ModifiedEvent<T>
     */
    public void removeOnModified(Consumer<ModifiedEvent<T>> listener);
}
