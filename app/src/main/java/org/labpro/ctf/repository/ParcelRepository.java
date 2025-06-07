package org.labpro.ctf.repository;

import org.labpro.ctf.datastore.DataStoreAdapter;
import org.labpro.ctf.model.parcel.Parcel;

/** Repository for managing Parcel entities. Note: Parcel model is not yet implemented. */
public class ParcelRepository extends AbstractRepository<Parcel> {

    /**
     * Creates a new ParcelRepository with the given data store adapter.
     *
     * @param adapter the data store adapter for persisting Parcels
     */
    public ParcelRepository(DataStoreAdapter<Parcel> adapter) {
        super(adapter);
    }
}
