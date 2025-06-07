package org.labpro.ctf.services;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.labpro.ctf.model.shipment.Shipment;
import org.labpro.ctf.model.shipment.ShipmentStatus;
import org.labpro.ctf.model.user.Courier;
import org.labpro.ctf.model.user.User;
import org.labpro.ctf.repository.ShipmentRepository;
import org.labpro.ctf.repository.UserRepository;

/**
 * Business logic around Courier entities.
 *
 * <p>Enforces: - When deleting a courier, any in-flight shipments assigned to them become FAILED
 * and have their courierId cleared.
 */
public class CourierService {

    private final UserRepository userRepo;
    private final ShipmentRepository shipmentRepo;

    public CourierService(UserRepository userRepo, ShipmentRepository shipmentRepo) {
        this.userRepo = userRepo;
        this.shipmentRepo = shipmentRepo;
    }

    /** Fetch all users of type Courier */
    public List<Courier> getAllCouriersAsList() {
        userRepo.loadAllAsMap();
        return userRepo.getAll().values().stream()
                .filter(u -> u instanceof Courier)
                .map(u -> (Courier) u)
                .collect(Collectors.toList());
    }

    public Map<String, Courier> getAllCouriersAsMap() {
        userRepo.loadAllAsMap();
        return userRepo.getAll().values().stream()
                .filter(u -> u instanceof Courier)
                .map(u -> (Courier) u)
                .collect(Collectors.toMap(Courier::getId, c -> c));
    }

    /** Lookup a single Courier by ID (or null if not found / not a Courier) */
    public Courier getCourierById(String courierId) {
        if (courierId == null) {
            throw new IllegalArgumentException("courierId must not be null");
        }
        userRepo.loadAllAsMap();
        User u = userRepo.getById(courierId);
        return (u instanceof Courier) ? (Courier) u : null;
    }

    /** Create a new courier */
    public void createCourier(Courier courier) {
        if (courier == null || courier.getId() == null) {
            throw new IllegalArgumentException("Courier and its ID must not be null");
        }
        userRepo.loadAllAsMap();
        if (userRepo.getAll().containsKey(courier.getId())) {
            throw new IllegalStateException("User with ID=" + courier.getId() + " already exists");
        }
        userRepo.save(courier);
        userRepo.saveAllFromMap();
    }

    /** Update an existing courier’s details */
    public void updateCourier(Courier courier) {
        if (courier == null || courier.getId() == null) {
            throw new IllegalArgumentException("Courier and its ID must not be null");
        }
        userRepo.loadAllAsMap();
        if (!userRepo.getAll().containsKey(courier.getId())) {
            throw new IllegalStateException("Cannot update: no user with ID=" + courier.getId());
        }
        userRepo.update(courier);
        userRepo.saveAllFromMap();
    }

    /**
     * Delete a courier. All shipments assigned to them that are not yet ARRIVED_AT_DESTINATION will
     * be marked FAILED and their courier reference cleared.
     */
    public void deleteCourier(String courierId) {
        if (courierId == null) {
            throw new IllegalArgumentException("courierId must not be null");
        }

        // 1) Load users + shipments
        userRepo.loadAllAsMap();
        shipmentRepo.loadAllAsMap();

        // 2) Remove the courier/user record
        userRepo.deleteById(courierId);

        // 3) Find and update “in-flight” shipments
        Map<String, Shipment> all = shipmentRepo.getAll();
        for (Shipment s : all.values()) {
            if (courierId.equals(s.getAssignedCourier().getId())
                    && s.getStatus() != ShipmentStatus.ARRIVED_AT_DESTINATION) {
                s.setStatus(ShipmentStatus.FAILED);
                shipmentRepo.update(s);
                s.setAssignedCourier(null); // Clear the courier reference
            }
        }

        // 4) Persist changes
        userRepo.saveAllFromMap();
        shipmentRepo.saveAllFromMap();
    }

    /** List all shipments currently assigned to this courier. */
    public List<Shipment> getShipmentsByCourier(String courierId) {
        if (courierId == null) {
            throw new IllegalArgumentException("courierId must not be null");
        }
        shipmentRepo.loadAllAsMap();
        return shipmentRepo.getAll().values().stream()
                .filter(
                        s -> {
                            // only include if there's an assignedCourier and its ID matches
                            return s.getAssignedCourier() != null
                                    && courierId.equals(s.getAssignedCourier().getId());
                        })
                .collect(Collectors.toList());
    }
}
