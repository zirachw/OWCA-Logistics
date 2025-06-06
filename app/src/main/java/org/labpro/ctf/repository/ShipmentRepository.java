package org.labpro.ctf.repository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.labpro.ctf.datastore.DataStoreAdapter;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.model.shipment.Shipment;

/** Repository for managing Shipment entities. */
public class ShipmentRepository extends AbstractRepository<Shipment> {

    private ParcelRepository parcelRepository;

    /**
     * Creates a new ShipmentRepository with the given data store adapter.
     *
     * @param adapter the data store adapter for persisting shipments
     */
    public ShipmentRepository(DataStoreAdapter<Shipment> adapter, ParcelRepository parcelRepo) {
        super(adapter);
        this.parcelRepository = parcelRepo;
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

    /**
     * Retrieves all parcels associated with a shipment.
     *
     * @param shipmentId the ID of the shipment
     * @return a list of Parcel objects, or empty list if none found
     */
    public List<Parcel> getParcelsForShipment(String shipmentId) {
        Shipment shipment = getById(shipmentId);
        if (shipment != null) {
            return new ArrayList<>(shipment.getParcels().values());
        }
        return new ArrayList<>();
    }

    /**
     * Adds a parcel to a shipment.
     *
     * @param shipmentId the ID of the shipment
     * @param parcel the parcel to add
     * @return true if the parcel was added successfully, false otherwise
     */
    public boolean addParcelToShipment(String shipmentId, Parcel parcel) {
        if (parcel == null) {
            return false;
        }

        Shipment shipment = getById(shipmentId);
        if (shipment == null) {
            return false;
        }

        // Add the parcel to the shipment
        shipment.addParcel(parcel);

        // Update the shipment
        update(shipment);

        return true;
    }

    /**
     * Removes a parcel from a shipment.
     *
     * @param shipmentId the ID of the shipment
     * @param parcelId the ID of the parcel to remove
     * @return true if the parcel was removed successfully, false otherwise
     */
    public boolean removeParcelFromShipment(String shipmentId, String parcelId) {
        Shipment shipment = getById(shipmentId);

        if (shipment == null) {
            return false;
        }

        // Check if the parcel exists in the shipment
        boolean contained = shipment.getParcels().containsKey(parcelId);
        if (contained) {
            shipment.removeParcel(parcelId);
            update(shipment);
        }

        return contained;
    }

    /**
     * Calculates the total weight of all parcels in a shipment.
     *
     * @param shipmentId the ID of the shipment
     * @return the total weight in grams, or 0 if no parcels found
     */
    public double calculateTotalWeight(String shipmentId) {
        double totalWeight = 0.0;
        Shipment shipment = getById(shipmentId);

        if (shipment != null) {
            Collection<Parcel> parcels = shipment.getParcels().values();
            for (Parcel parcel : parcels) {
                totalWeight += parcel.getWeight();
            }
        }

        return totalWeight;
    }

    void setParcelRepository(ParcelRepository parcelRepository) {
        assert parcelRepository != null : "ParcelRepository must not be null";
        this.parcelRepository = parcelRepository;
    }

    @Override
    public void loadAllAsMap() {
        super.loadAllAsMap();

        assert this.parcelRepository != null : "ParcelRepository must be set before loading!";

        Map<String, Parcel> allParcels = parcelRepository.getAll();
        for (Shipment shipment : this.getAll().values()) {
            System.out.println("Loading parcels for shipment: " + shipment);
            List<String> parcelIdsToLink =
                    shipment.getParcels().keySet().stream()
                            .filter(parcelId -> allParcels.containsKey(parcelId))
                            .toList();
            for (String parcelId : parcelIdsToLink) {
                Parcel parcelToLink = allParcels.get(parcelId);
                if (parcelToLink != null) {
                    shipment.addParcel(parcelToLink);
                }
            }
        }
    }
}
