package org.labpro.ctf.repository;

import org.labpro.ctf.datastore.DataStoreAdapter;
import org.labpro.ctf.model.courier.Courier;

/** Repository for managing Courier entities. Note: Courier model is not yet implemented. */
public class CourierRepository extends AbstractRepository<Courier> {

    /**
     * Creates a new CourierRepository with the given data store adapter.
     *
     * @param adapter the data store adapter for persisting couriers
     */
    public CourierRepository(DataStoreAdapter<Courier> adapter) {
        super(adapter);
    }

    // Additional methods specific to Courier can be added here
}
