package org.labpro.ctf.repository;

import org.labpro.ctf.datastore.DataStoreAdapter;
import org.labpro.ctf.model.user.User;

/**
 * Repository for managing all User entities including Admins and Couriers. Uses polymorphism to
 * store and retrieve different user types.
 */
public class UserRepository extends AbstractRepository<User> {

    /**
     * Creates a new UserRepository with the given data store adapter.
     *
     * @param adapter the data store adapter for persisting users
     */
    public UserRepository(DataStoreAdapter<User> adapter) throws Exception {
        super(adapter);
        loadAllAsMap();
    }
}
