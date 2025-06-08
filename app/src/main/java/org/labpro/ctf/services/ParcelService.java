package org.labpro.ctf.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import org.labpro.ctf.events.ModifiedEvent;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.model.shipment.Shipment;
import org.labpro.ctf.repository.ParcelRepository;
import org.labpro.ctf.repository.ShipmentRepository;

/**
 * Business logic around Parcels.
 *
 * <p>Enforces: - Once a parcel is assigned to a shipment with a courier, it may not be updated. -
 * Standard CRUD for parcels. - Lookup which shipment (if any) contains a given parcel.
 */
public class ParcelService {

    private final ParcelRepository parcelRepo;
    private final ShipmentRepository shipmentRepo;

    public ParcelService(ParcelRepository parcelRepo, ShipmentRepository shipmentRepository) {
        this.parcelRepo = parcelRepo;
        this.shipmentRepo = shipmentRepository;
    }

    /**
     * Register a listener that will be invoked after any add/update/delete on the underlying parcel
     * repository.
     */
    public void addOnParcelModified(Consumer<ModifiedEvent<Parcel>> listener) {
        parcelRepo.addOnModified(listener);
    }

    /** Remove a listener */
    public void removeOnParcelModified(Consumer<ModifiedEvent<Parcel>> listener) {
        parcelRepo.removeOnModified(listener);
    }

    /**
     * @return all parcels in the system
     */
    public List<Parcel> getAllParcelsAsList() throws Exception {
        parcelRepo.loadAllAsMap();
        return new ArrayList<>(parcelRepo.getAll().values());
    }

    public Map<String, Parcel> getAllParcelsAsMap() throws Exception {
        parcelRepo.loadAllAsMap();
        return parcelRepo.getAll();
    }

    public List<Parcel> getAllForRefresh() throws Exception {
        return new ArrayList<>(parcelRepo.getAll().values());
    }

    /**
     * @param parcelId the ID to look up
     * @return the Parcel, or null if none found
     */
    public Parcel getParcelById(String parcelId) throws Exception {
        if (parcelId == null) {
            throw new Exception("[Parcel Error] - Parcel ID must not be null");
        }
        parcelRepo.loadAllAsMap();
        return parcelRepo.getById(parcelId);
    }

    /**
     * Create a brand‐new parcel.
     *
     * @param parcel must have non‐null ID and not already exist
     */
    public void createParcel(Parcel parcel) throws Exception {
        if (parcel == null || parcel.getId() == null) {
            throw new Exception("[Parcel Error] - Parcel and its ID must not be null");
        }
        parcelRepo.loadAllAsMap();
        if (parcelRepo.getAll().containsKey(parcel.getId())) {
            throw new Exception(
                    "[Parcel Error] - Parcel with ID " + parcel.getId() + " already exists");
        }
        parcelRepo.save(parcel);
        parcelRepo.saveAllFromMap();
    }

    /**
     * Update an existing parcel’s details. Not allowed if that parcel is already part of any
     * shipment that has a courier assigned.
     */
    public void updateParcel(Parcel updatedParcel) throws Exception {
        if (updatedParcel == null || updatedParcel.getId() == null) {
            throw new Exception("[Parcel Error] - Parcel and its ID must not be null");
        }

        parcelRepo.loadAllAsMap();
        shipmentRepo.loadAllAsMap();

        String parcelId = updatedParcel.getId();

        // Lock if parcel is already assigned to a shipment with a courier
        for (Shipment s : shipmentRepo.getAll().values()) {
            if (s.getParcels().containsKey(parcelId) && s.getId() != null) {
                throw new Exception(
                        "[Parcel Error] - Cannot update: parcel "
                                + parcelId
                                + " is already assigned to shipment "
                                + s.getId()
                                + " with a courier assigned.");
            }
        }

        parcelRepo.update(updatedParcel);
        parcelRepo.saveAllFromMap();
    }

    /**
     * Delete a parcel outright. If it’s part of a shipment, it will simply be gone from both ends.
     */
    public void deleteParcel(String parcelId) throws Exception {
        if (parcelId == null) {
            throw new Exception("[Parcel Error] - Parcel ID must not be null");
        }

        parcelRepo.loadAllAsMap();
        shipmentRepo.loadAllAsMap();

        Optional<Shipment> containingShipment = findShipmentForParcel(parcelId);
        if (containingShipment.isPresent()) {
            Shipment shipment = containingShipment.get();
            shipment.removeParcel(parcelId);
        }

        parcelRepo.deleteById(parcelId);
        shipmentRepo.saveAllFromMap();
        parcelRepo.saveAllFromMap();
    }

    /**
     * Find which shipment currently contains this parcel (if any).
     *
     * @param parcelId the parcel ID to search for
     * @return an Optional containing the Shipment, or empty if unassigned
     */
    public Optional<Shipment> findShipmentForParcel(String parcelId) throws Exception {
        if (parcelId == null) {
            throw new Exception("[Parcel Error] - Parcel ID must not be null");
        }

        shipmentRepo.loadAllAsMap();
        for (Shipment s : shipmentRepo.getAll().values()) {
            if (s.getParcels().containsKey(parcelId)) {
                return Optional.of(s);
            }
        }
        return Optional.empty();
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
}
