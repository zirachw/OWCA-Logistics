package org.labpro.ctf.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import org.labpro.ctf.events.ModifiedEvent;
import org.labpro.ctf.model.user.User;
import org.labpro.ctf.repository.UserRepository;

/** Business logic around Users (including Couriers, Admins, etc.). */
public class UserService {

    private final UserRepository userRepo;

    public UserService(UserRepository userRepo) {
        this.userRepo = userRepo;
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

    /** Load and return all users as list. */
    public List<User> getAllUsersAsList() throws Exception {
        userRepo.loadAllAsMap();
        return new ArrayList<>(userRepo.getAll().values());
    }

    /** Load and return all users as map. */
    public Map<String, User> getAllUsersAsMap() throws Exception {
        userRepo.loadAllAsMap();
        return userRepo.getAll();
    }

    public List<User> getAllForRefresh() throws Exception {
        return new ArrayList<>(userRepo.getAll().values());
    }

    /** Find by user‐ID. */
    public User getUserById(String userId) throws Exception {
        userRepo.loadAllAsMap();
        return userRepo.getById(userId);
    }

    /** Find by username. */
    public User findByUsername(String username) throws Exception {
        userRepo.loadAllAsMap();
        return userRepo.getAll().values().stream()
                .filter(u -> username.equals(u.getUsername()))
                .findFirst()
                .orElse(null);
    }

    /** Create a new user. */
    public void createUser(User user) throws Exception {
        if (user == null || user.getId() == null)
            throw new Exception("[User Error] - User and its ID must not be null");
        userRepo.loadAllAsMap();
        if (userRepo.getAll().containsKey(user.getId()))
            throw new Exception("[User Error] - User already exists: " + user.getId());
        userRepo.save(user);
        userRepo.saveAllFromMap();
    }

    /** Update an existing user. */
    public void updateUser(User user) throws Exception {
        if (user == null || user.getId() == null)
            throw new Exception("[User Error] - User and its ID must not be null");
        userRepo.loadAllAsMap();
        if (!userRepo.getAll().containsKey(user.getId()))
            throw new Exception("[User Error] - User does not exist: " + user.getId());
        userRepo.update(user);
        userRepo.saveAllFromMap();
    }

    /** Delete a user. */
    public void deleteUser(String userId) throws Exception {
        if (userId == null) throw new Exception("[User Error] - User ID must not be null");
        userRepo.loadAllAsMap();
        userRepo.deleteById(userId);
        userRepo.saveAllFromMap();
    }
}
