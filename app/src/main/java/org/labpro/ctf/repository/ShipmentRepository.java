package org.labpro.ctf.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.labpro.ctf.datastore.DataStoreAdapter;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.model.shipment.Shipment;
import org.labpro.ctf.model.shipment.ShipmentStatus;
import org.labpro.ctf.model.user.Courier;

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
     * Sets the parcel repository for resolving parcel references.
     *
     * @param parcelRepository the repository to use for parcel operations
     */
    public void setParcelRepository(ParcelRepository parcelRepository) {
        assert parcelRepository != null : "ParcelRepository must not be null";
        this.parcelRepository = parcelRepository;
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
     * Finds all shipments assigned to a specific courier.
     *
     * @param courierId the ID of the courier
     * @return list of shipments assigned to the courier
     */
    public List<Shipment> findByCourierId(String courierId) {
        List<Shipment> result = new ArrayList<>();

        for (Shipment shipment : getAll().values()) {
            Courier assignedCourier = shipment.getAssignedCourier();
            if (assignedCourier != null && courierId.equals(assignedCourier.getId())) {
                result.add(shipment);
            }
        }

        return result;
    }

    /**
     * Override delete method to handle constraints when a shipment is deleted. - Set all contained
     * parcels to unregistered (Constraint #3)
     */
    @Override
    public void deleteById(String id) {
        Shipment shipment = getById(id);

        if (shipment != null && parcelRepository != null) {
            // Set all parcels to unregistered status
            for (Parcel parcel : shipment.getParcels().values()) {
                parcel.setStatus(false);
                parcelRepository.update(parcel);
            }
        }

        // Proceed with normal deletion
        super.deleteById(id);
    }

    /**
     * Updates an existing shipment in the repository.
     *
     * @param shipment the shipment entity with updated values
     */
    @Override
    public void update(Shipment shipment) {
        assert shipment != null : "Entity to update must not be null";
        String id = shipment.getId();
        assert id != null : "Entity ID must not be null";

        // Get the existing shipment for comparison
        Shipment existingShipment = getById(id);
        assert existingShipment != null : "Cannot update: no entity with ID " + id + " found";

        // If assigned to courier, validate no parcel changes allowed (Constraint #5)
        if (existingShipment.getAssignedCourier() != null) {
            // Check if parcels have changed
            if (!existingShipment.getParcels().equals(shipment.getParcels())) {
                throw new IllegalStateException(
                        "Cannot modify parcels in a shipment that's already assigned to a courier");
            }
        }

        // Find parcels that were added and removed
        Map<String, Parcel> oldParcels = existingShipment.getParcels();
        Map<String, Parcel> newParcels = shipment.getParcels();

        if (parcelRepository != null) {
            // Handle parcels that were removed (Constraint #3)
            for (String parcelId : oldParcels.keySet()) {
                if (!newParcels.containsKey(parcelId)) {
                    Parcel parcel = oldParcels.get(parcelId);
                    // Set parcel status to unregistered
                    parcel.setStatus(false);
                    parcelRepository.update(parcel);
                }
            }

            // Handle parcels that were added (Constraint #3)
            for (String parcelId : newParcels.keySet()) {
                if (!oldParcels.containsKey(parcelId)) {
                    Parcel parcel = newParcels.get(parcelId);
                    // Set parcel status to registered
                    parcel.setStatus(true);
                    parcelRepository.update(parcel);
                }
            }
        }

        // Proceed with normal update
        super.update(shipment);
    }

    /**
     * Handles constraints when a courier is deleted. - If shipment is not ARRIVED_AT_DESTINATION,
     * mark as FAILED (Constraint #2) - Remove reference to the deleted courier
     *
     * @param courierId the ID of the deleted courier
     */
    public void handleCourierDeletion(String courierId) {
        List<Shipment> affectedShipments = findByCourierId(courierId);

        for (Shipment shipment : affectedShipments) {
            if (shipment.getStatus() != ShipmentStatus.ARRIVED_AT_DESTINATION) {
                shipment.setStatus(ShipmentStatus.FAILED);
            }

            // Remove the courier reference but keep the name
            shipment.setAssignedCourier(null);

            // Update the shipment
            update(shipment);
        }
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
