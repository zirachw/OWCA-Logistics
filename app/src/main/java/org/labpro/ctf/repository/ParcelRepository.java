package org.labpro.ctf.repository;

import java.util.Map;
import org.labpro.ctf.datastore.DataStoreAdapter;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.model.shipment.Shipment;

/** Repository for managing Parcel entities. */
public class ParcelRepository extends AbstractRepository<Parcel> {

    private ShipmentRepository shipmentRepository;

    /**
     * Creates a new ParcelRepository with the given data store adapter.
     *
     * @param adapter the data store adapter for persisting Parcels
     */
    public ParcelRepository(DataStoreAdapter<Parcel> adapter) {
        super(adapter);
    }

    /**
     * Sets the shipment repository for handling referential integrity.
     *
     * @param shipmentRepository the repository to use for shipment operations
     */
    public void setShipmentRepository(ShipmentRepository shipmentRepository) {
        this.shipmentRepository = shipmentRepository;
    }

    /**
     * Finds shipments containing a specific parcel.
     *
     * @param parcelId the ID of the parcel to search for
     * @return the shipment containing the parcel, or null if not found
     */
    public Shipment findShipmentContainingParcel(String parcelId) {
        if (shipmentRepository == null) {
            return null;
        }

        Map<String, Shipment> shipments = shipmentRepository.getAll();
        for (Shipment shipment : shipments.values()) {
            if (shipment.getParcels().containsKey(parcelId)) {
                return shipment;
            }
        }

        return null;
    }

    /**
     * Override update method to handle constraints on parcel updates. - If parcel is in a shipment
     * with an assigned courier, prevent updates (Constraint #5)
     */
    @Override
    public void update(Parcel parcel) {
        String parcelId = parcel.getId();

        // Check if this parcel is in a shipment with assigned courier
        Shipment containingShipment = findShipmentContainingParcel(parcelId);
        if (containingShipment != null && containingShipment.getAssignedCourier() != null) {
            throw new IllegalStateException(
                    "Cannot update parcel: it's part of a shipment that's already assigned to a courier");
        }

        // Proceed with normal update
        super.update(parcel);
    }
}
