package org.labpro.ctf.repository;

import java.util.HashMap;
import java.util.Map;
import org.labpro.ctf.datastore.DataStoreAdapter;
import org.labpro.ctf.model.user.Admin;
import org.labpro.ctf.model.user.Courier;
import org.labpro.ctf.model.user.User;

/**
 * Repository for managing all User entities including Admins and Couriers. Uses polymorphism to
 * store and retrieve different user types.
 */
public class UserRepository extends AbstractRepository<User> {

    private ShipmentRepository shipmentRepository;

    /**
     * Creates a new UserRepository with the given data store adapter.
     *
     * @param adapter the data store adapter for persisting users
     */
    public UserRepository(DataStoreAdapter<User> adapter) {
        super(adapter);
        loadAllAsMap();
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
     * Finds a user by username.
     *
     * @param username the username to search for
     * @return the user with the given username, or null if not found
     */
    public User findByUsername(String username) {
        assert username != null : "Username must not be null";

        for (User user : getAll().values()) {
            if (username.equals(user.getUsername())) {
                return user;
            }
        }
        return null;
    }

    /**
     * Gets all admin users.
     *
     * @return map of admin users by ID
     */
    public Map<String, Admin> getAllAdmins() {
        Map<String, Admin> admins = new HashMap<>();

        for (User user : getAll().values()) {
            if (user instanceof Admin) {
                admins.put(user.getId(), (Admin) user);
            }
        }

        return admins;
    }

    /**
     * Gets all courier users.
     *
     * @return map of courier users by ID
     */
    public Map<String, Courier> getAllCouriers() {
        Map<String, Courier> couriers = new HashMap<>();

        for (User user : getAll().values()) {
            if (user instanceof Courier) {
                couriers.put(user.getId(), (Courier) user);
            }
        }

        return couriers;
    }

    /**
     * Override delete method to handle constraints when a courier is deleted. - For shipments with
     * this courier that aren't at destination, mark as FAILED (Constraint #2)
     */
    @Override
    public void deleteById(String id) {
        User user = getById(id);

        // If deleting a courier, handle shipment constraints
        if (user instanceof Courier && shipmentRepository != null) {
            shipmentRepository.handleCourierDeletion(id);
        }

        // Proceed with normal deletion
        super.deleteById(id);
    }
}
