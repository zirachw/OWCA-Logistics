package org.labpro.ctf.repository;

import org.labpro.ctf.datastore.DataStoreAdapter;
import org.labpro.ctf.model.shipment.Shipment;

/** Repository for managing Shipment entities. */
public class ShipmentRepository extends AbstractRepository<Shipment> {

    /**
     * Creates a new ShipmentRepository with the given data store adapter.
     *
     * @param adapter the data store adapter for persisting shipments
     */
    public ShipmentRepository(DataStoreAdapter<Shipment> adapter) {
        super(adapter);
    }

    /**
     * Finds shipments by their tracking number.
     *
     * @param trackingNumber the tracking number to search for
     * @return the shipment with the given tracking number, or null if not found
     */
    public Shipment findByTrackingNumber(String trackingNumber) {
        assert trackingNumber != null : "Tracking number must not be null";

        for (Shipment shipment : getAll().values()) {
            if (trackingNumber.equals(shipment.getTrackingNumber())) {
                return shipment;
            }
        }
        return null;
    }
}
