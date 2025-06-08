package org.labpro.ctf.services;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import org.labpro.ctf.events.ModifiedEvent;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.model.shipment.Shipment;
import org.labpro.ctf.model.shipment.ShipmentStatus;
import org.labpro.ctf.model.user.Courier;
import org.labpro.ctf.repository.ParcelRepository;
import org.labpro.ctf.repository.ShipmentRepository;

/** Business logic around Shipments and their Parcels. */
public class ShipmentService {

    private final ShipmentRepository shipmentRepo;
    private final ParcelRepository parcelRepo;

    public ShipmentService(ShipmentRepository shipmentRepo, ParcelRepository parcelRepo) {
        this.shipmentRepo = shipmentRepo;
        this.parcelRepo = parcelRepo;
    }

    /**
     * Register a listener that will be invoked after any add/update/delete on the underlying
     * shipment repository.
     */
    public void addOnUserModified(Consumer<ModifiedEvent<Shipment>> listener) {
        shipmentRepo.addOnModified(listener);
    }

    /** Remove a listener */
    public void removeOnUserModified(Consumer<ModifiedEvent<Shipment>> listener) {
        shipmentRepo.removeOnModified(listener);
    }

    /**
     * @return all shipments in the system
     */
    public List<Shipment> getAllShipmentsAsList() throws Exception {
        shipmentRepo.loadAllAsMap();
        return new ArrayList<>(shipmentRepo.getAll().values());
    }

    public Map<String, Shipment> getAllShipmentsAsMap() throws Exception {
        shipmentRepo.loadAllAsMap();
        return shipmentRepo.getAll();
    }

    public List<Shipment> getAllForRefresh() throws Exception {
        return new ArrayList<>(shipmentRepo.getAll().values());
    }

    /**
     * @param shipmentId the ID to look up
     * @return the Shipment, or null if none found
     */
    public Shipment getShipmentById(String shipmentId) throws Exception {
        if (shipmentId == null) {
            throw new IllegalArgumentException("Shipment ID must not be null");
        }
        shipmentRepo.loadAllAsMap();
        return shipmentRepo.getById(shipmentId);
    }

    /**
     * Create a brand-new shipment.
     *
     * @param shipment must have non-null ID and not already exist
     */
    public void createShipment(Shipment shipment) throws Exception {
        if (shipment == null || shipment.getId() == null) {
            throw new Exception("[Shipment Error] - Shipment and its ID must not be null");
        }
        shipmentRepo.loadAllAsMap();
        if (shipmentRepo.getAll().containsKey(shipment.getId())) {
            throw new IllegalStateException(
                    "Shipment with ID " + shipment.getId() + " already exists");
        }

        if (shipment.getAssignedCourier() == null) {
            throw new Exception(
                    "[Shipment Error] - Courier must not be null\n\nPlease choose a courier!");
        }
        shipment.getAssignedCourier().enableNotification();
        shipmentRepo.save(shipment);
        shipmentRepo.saveAllFromMap();
    }

    /** Update an existing shipment’s details. */
    public void updateShipment(Shipment shipment) throws Exception {
        if (shipment == null || shipment.getId() == null) {
            throw new Exception("[Shipment Error] - Shipment and its ID must not be null");
        }
        shipmentRepo.loadAllAsMap();
        if (!shipmentRepo.getAll().containsKey(shipment.getId())) {
            throw new Exception(
                    "[Shipment Error] - Cannot update: no shipment with ID "
                            + shipment.getId()
                            + " found");
        }
        shipmentRepo.update(shipment);
        shipmentRepo.saveAllFromMap();
    }

    /** Delete a shipment – also “unregister” every parcel in it. */
    public void deleteShipment(String shipmentId) throws Exception {
        if (shipmentId == null) {
            throw new IllegalArgumentException("Shipment ID must not be null");
        }
        shipmentRepo.loadAllAsMap();
        parcelRepo.loadAllAsMap();

        Shipment s = shipmentRepo.getById(shipmentId);
        if (s == null) {
            return;
        }

        // Save the parcel IDs from the shipment before removing it
        Map<String, Parcel> parcelsToUnregister = new HashMap<>(s.getParcels());

        // Delete the shipment first
        shipmentRepo.deleteById(shipmentId);
        shipmentRepo.saveAllFromMap();

        // Then unregister each parcel if it's not in any other shipment
        for (Parcel p : parcelsToUnregister.values()) {
            p.setStatus(false);
            parcelRepo.update(p);
        }

        // Save parcel changes
        parcelRepo.saveAllFromMap();
    }

    public void failShipment(String shipmentId) throws Exception {
        if (shipmentId == null) {
            return;
        }

        shipmentRepo.loadAllAsMap();
        Shipment s = shipmentRepo.getById(shipmentId);
        if (s == null) {
            return;
        }

        if (s.getStatus() == ShipmentStatus.FAILED) {
            return;
        }

        s.setStatus(ShipmentStatus.FAILED);
        shipmentRepo.update(s);
        shipmentRepo.saveAllFromMap();
    }

    /**
     * Add an existing parcel into an existing shipment. This also marks the parcel as “registered”
     * (status=true).
     */
    public void addParcelToShipment(String shipmentId, String parcelId) throws Exception {
        if (shipmentId == null || parcelId == null) {
            throw new IllegalArgumentException("IDs must not be null");
        }
        shipmentRepo.loadAllAsMap();
        parcelRepo.loadAllAsMap();

        Shipment s = shipmentRepo.getById(shipmentId);
        Parcel p = parcelRepo.getById(parcelId);
        if (s == null) {
            throw new IllegalArgumentException("Shipment not found: " + shipmentId);
        }
        if (p == null) {
            throw new IllegalArgumentException("Parcel not found: " + parcelId);
        }

        for (Shipment existingShipment : shipmentRepo.getAll().values()) {
            if (existingShipment.getParcels().containsKey(parcelId)) {
                throw new IllegalStateException(
                        "Parcel "
                                + parcelId
                                + " is already assigned to shipment "
                                + existingShipment.getId());
            }
        }

        s.addParcel(p);
        p.setStatus(true);

        shipmentRepo.update(s);
        parcelRepo.update(p);

        shipmentRepo.saveAllFromMap();
        parcelRepo.saveAllFromMap();
    }

    /**
     * Remove a parcel from a shipment. This also marks the parcel as “unregistered” (status=false).
     *
     * @return true if removal succeeded, false otherwise
     */
    public boolean removeParcelFromShipment(String shipmentId, String parcelId) throws Exception {
        if (shipmentId == null || parcelId == null) {
            throw new IllegalArgumentException("IDs must not be null");
        }
        shipmentRepo.loadAllAsMap();
        parcelRepo.loadAllAsMap();

        Shipment s = shipmentRepo.getById(shipmentId);
        Parcel p = parcelRepo.getById(parcelId);
        if (s == null || p == null) {
            return false;
        }

        boolean contained = s.getParcels().containsKey(parcelId);
        if (contained) {
            s.removeParcel(parcelId);
            p.setStatus(false);

            shipmentRepo.update(s);
            parcelRepo.update(p);

            shipmentRepo.saveAllFromMap();
            parcelRepo.saveAllFromMap();
        }
        return contained;
    }

    public void assignCourierToShipment(String shipmentId, Courier courier) throws Exception {
        if (shipmentId == null || courier == null) {
            throw new IllegalArgumentException("shipmentId and courier must not be null");
        }
        shipmentRepo.loadAllAsMap();
        Shipment s = shipmentRepo.getById(shipmentId);
        if (s == null) {
            throw new IllegalArgumentException("Shipment not found: " + shipmentId);
        }

        s.setAssignedCourier(courier);
        courier.enableNotification();
        shipmentRepo.update(s);
        shipmentRepo.saveAllFromMap();
    }

    /** Retrieve all parcels associated with a shipment. */
    public List<Parcel> getParcelsForShipment(String shipmentId) throws Exception {
        if (shipmentId == null) {
            throw new IllegalArgumentException("Shipment ID must not be null");
        }
        shipmentRepo.loadAllAsMap();
        Shipment s = shipmentRepo.getById(shipmentId);
        if (s == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(s.getParcels().values());
    }

    /** Find a shipment by its tracking number. */
    public Shipment findByTrackingNumber(String trackingNumber) throws Exception {
        if (trackingNumber == null) {
            throw new IllegalArgumentException("Tracking number must not be null");
        }
        shipmentRepo.loadAllAsMap();
        for (Shipment s : shipmentRepo.getAll().values()) {
            if (trackingNumber.equals(s.getTrackingNumber())) {
                return s;
            }
        }
        return null;
    }

    /** Calculate the total weight of all parcels in a shipment. */
    public double calculateTotalWeight(String shipmentId) throws Exception {
        if (shipmentId == null) {
            throw new IllegalArgumentException("Shipment ID must not be null");
        }
        shipmentRepo.loadAllAsMap();
        Shipment s = shipmentRepo.getById(shipmentId);
        if (s == null) {
            return 0.0;
        }
        double total = 0.0;
        Collection<Parcel> parcels = s.getParcels().values();
        for (Parcel p : parcels) {
            total += p.getWeight();
        }
        return total;
    }

    /** Retrive all unregistered parcels in the repository */
    public List<Parcel> getUnregisteredParcels() throws Exception {
        parcelRepo.loadAllAsMap();
        List<Parcel> unregistered = new ArrayList<>();
        for (Parcel p : parcelRepo.getAll().values()) {
            if (p.getStatus() == false) {
                unregistered.add(p);
            }
        }
        return unregistered;
    }

    public List<ShipmentStatus> getAllowedNextStatus(
            ShipmentStatus currentStatus, boolean authenticated) throws Exception {
        List<ShipmentStatus> allowedStatuses = new ArrayList<>();

        if (authenticated && currentStatus == ShipmentStatus.WAITING_CONFIRMATION) {
            allowedStatuses.add(ShipmentStatus.FAILED);
            return allowedStatuses;
        }

        switch (currentStatus) {
            case WAITING_CONFIRMATION:
                allowedStatuses.add(ShipmentStatus.PROCESSING);
                allowedStatuses.add(ShipmentStatus.FAILED);
                break;
            case PROCESSING:
                allowedStatuses.add(ShipmentStatus.WAITING_COURIER);
                allowedStatuses.add(ShipmentStatus.FAILED);
                break;
            case WAITING_COURIER:
                allowedStatuses.add(ShipmentStatus.SHIPPED);
                allowedStatuses.add(ShipmentStatus.FAILED);
                break;
            case SHIPPED:
                allowedStatuses.add(ShipmentStatus.ARRIVED_AT_DESTINATION);
                allowedStatuses.add(ShipmentStatus.FAILED);
                break;
            case ARRIVED_AT_DESTINATION:
                // No allowed transitions - terminal state
                break;
            case FAILED:
                // No allowed transitions - terminal state
                break;
            default:
                // Handle unexpected status values
                throw new IllegalArgumentException("Unknown shipment status: " + currentStatus);
        }

        return allowedStatuses;
    }
}
