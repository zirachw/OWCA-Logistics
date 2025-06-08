package org.labpro.ctf.events;

import org.labpro.ctf.model.Identifiable;

// @ref org.labpro.ctf.repository.Repository

public class ModifiedEvent<T extends Identifiable> {

    public enum OperationType {
        ADD,
        UPDATE,
        DELETE
    }

    private final OperationType type;
    private final String id;
    private final T entity;

    public ModifiedEvent(OperationType type, String id, T entity) {
        this.type = type;
        this.id = id;
        this.entity = entity;
    }

    public OperationType getType() {
        return type;
    }

    public String getId() {
        return id;
    }

    /**
     * For SAVE and UPDATE, returns the new entity. For DELETE, may be null or the removed entity.
     */
    public T getEntity() {
        return entity;
    }
}
