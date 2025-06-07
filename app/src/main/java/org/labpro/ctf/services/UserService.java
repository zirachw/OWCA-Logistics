package org.labpro.ctf.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.labpro.ctf.model.user.User;
import org.labpro.ctf.repository.UserRepository;

/** Business logic around Users (including Couriers, Admins, etc.). */
public class UserService {

    private final UserRepository userRepo;

    public UserService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    /** Load and return all Users. */
    public List<User> getAllUsersAsList() {
        userRepo.loadAllAsMap();
        return new ArrayList<>(userRepo.getAll().values());
    }

    public Map<String, User> getAllUsersAsMap() {
        userRepo.loadAllAsMap();
        return userRepo.getAll();
    }

    /** Find by user‐ID. */
    public User getUserById(String userId) {
        userRepo.loadAllAsMap();
        return userRepo.getById(userId);
    }

    /** Find by username. */
    public User findByUsername(String username) {
        if (username == null) throw new IllegalArgumentException("username is null");
        userRepo.loadAllAsMap();
        return userRepo.getAll().values().stream()
                .filter(u -> username.equals(u.getUsername()))
                .findFirst()
                .orElse(null);
    }

    /** Create a new user. */
    public void createUser(User user) {
        if (user == null || user.getId() == null)
            throw new IllegalArgumentException("user or user.id is null");
        userRepo.loadAllAsMap();
        if (userRepo.getAll().containsKey(user.getId()))
            throw new IllegalStateException("User already exists: " + user.getId());
        userRepo.save(user);
        userRepo.saveAllFromMap();
    }

    /** Update an existing user. */
    public void updateUser(User user) {
        if (user == null || user.getId() == null)
            throw new IllegalArgumentException("user or user.id is null");
        userRepo.loadAllAsMap();
        if (!userRepo.getAll().containsKey(user.getId()))
            throw new IllegalStateException("No such user: " + user.getId());
        userRepo.update(user);
        userRepo.saveAllFromMap();
    }

    /** Delete a user. */
    public void deleteUser(String userId) {
        if (userId == null) throw new IllegalArgumentException("userId is null");
        userRepo.loadAllAsMap();
        userRepo.deleteById(userId);
        userRepo.saveAllFromMap();
    }
}
