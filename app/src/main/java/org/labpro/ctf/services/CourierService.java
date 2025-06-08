package org.labpro.ctf.services;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import org.labpro.ctf.events.ModifiedEvent;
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

    /**
     * Register a listener that will be invoked after any add/update/delete on the underlying user
     * repository.
     */
    public void addOnUserModified(Consumer<ModifiedEvent<User>> listener) {
        userRepo.addOnModified(listener);
    }

    /** Remove a listener */
    public void removeOnUserModified(Consumer<ModifiedEvent<User>> listener) {
        userRepo.removeOnModified(listener);
    }

    /** Fetch all users of type Courier */
    public List<Courier> getAllCouriersAsList() throws Exception {
        userRepo.loadAllAsMap();
        return userRepo.getAll().values().stream()
                .filter(u -> u instanceof Courier)
                .map(u -> (Courier) u)
                .collect(Collectors.toList());
    }

    public Map<String, Courier> getAllCouriersAsMap() throws Exception {
        userRepo.loadAllAsMap();
        return userRepo.getAll().values().stream()
                .filter(u -> u instanceof Courier)
                .map(u -> (Courier) u)
                .collect(Collectors.toMap(Courier::getId, c -> c));
    }

    public List<Courier> getAllForRefresh() throws Exception {
        return userRepo.getAll().values().stream()
                .filter(u -> u instanceof Courier)
                .map(u -> (Courier) u)
                .collect(Collectors.toList());
    }

    /** Lookup a single Courier by ID (or null if not found / not a Courier) */
    public Courier getCourierById(String courierId) throws Exception {
        if (courierId == null) {
            throw new Exception("[Courier Error] - Courier ID must not be null");
        }
        userRepo.loadAllAsMap();
        User u = userRepo.getById(courierId);
        return (u instanceof Courier) ? (Courier) u : null;
    }

    /** Create a new courier */
    public void createCourier(Courier courier) throws Exception {
        if (courier == null || courier.getId() == null) {
            throw new Exception("[Courier Error] - Courier and its ID must not be null");
        }
        userRepo.loadAllAsMap();

        if (userRepo.getAll().containsKey(courier.getId())) {
            throw new Exception(
                    "[Courier Error] - Cannot create: user with ID "
                            + courier.getId()
                            + " already exists");
        }
        userRepo.save(courier);

        userRepo.saveAllFromMap();
    }

    /** Update an existing courier’s details */
    public void updateCourier(Courier courier) throws Exception {
        if (courier == null || courier.getId() == null) {
            throw new Exception("[Courier Error] - Courier and its ID must not be null");
        }

        userRepo.loadAllAsMap();
        shipmentRepo.loadAllAsMap();

        if (!userRepo.getAll().containsKey(courier.getId())) {
            throw new Exception(
                    "[Courier Error] - Cannot update: no user with ID "
                            + courier.getId()
                            + " found");
        }

        String courierId = courier.getId();

        Map<String, Shipment> all = shipmentRepo.getAll();
        for (Shipment s : all.values()) {
            if (courierId.equals(s.getAssignedCourier().getId())) {
                s.setAssignedCourier(courier);
                shipmentRepo.update(s);
            }
        }

        userRepo.update(courier);

        userRepo.saveAllFromMap();
        shipmentRepo.saveAllFromMap();
    }

    /**
     * Delete a courier. All shipments assigned to them that are not yet ARRIVED_AT_DESTINATION will
     * be marked FAILED and their courier reference cleared.
     */
    public void deleteCourier(String courierId) throws Exception {
        if (courierId == null) {
            throw new Exception("[Courier Error] - Courier ID must not be null");
        }

        userRepo.loadAllAsMap();
        shipmentRepo.loadAllAsMap();
        userRepo.deleteById(courierId);

        Map<String, Shipment> all = shipmentRepo.getAll();
        for (Shipment s : all.values()) {
            if (courierId.equals(s.getAssignedCourier().getId())
                    && s.getStatus() != ShipmentStatus.ARRIVED_AT_DESTINATION) {
                s.setStatus(ShipmentStatus.FAILED);
                shipmentRepo.update(s);
            }
        }

        userRepo.saveAllFromMap();
        shipmentRepo.saveAllFromMap();
    }

    public List<Shipment> getShipmentsByCourier(String courierId) throws Exception {
        if (courierId == null) {
            throw new Exception("[Courier Error] - Courier ID must not be null");
        }

        return shipmentRepo.getAll().values().stream()
                .filter(
                        s ->
                                s.getAssignedCourier() != null
                                        && courierId.equals(s.getAssignedCourier().getId()))
                .collect(Collectors.toList());
    }
}
