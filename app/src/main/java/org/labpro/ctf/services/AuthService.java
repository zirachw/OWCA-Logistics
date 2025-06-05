package org.labpro.ctf.services;

import org.labpro.ctf.model.user.*;
import org.labpro.ctf.repository.UserRepository;

public class AuthService {
    private UserRepository userRepository;

    public AuthService() {
        // Default constructor for backward compatibility
    }

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void setUserRepository(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User authenticate(String username, String password) {
        if (userRepository == null) {
            return "admin".equals(username) && "password".equals(password)
                    ? createDummyAdminUser()
                    : null;
        }

        User user = userRepository.findByUsername(username);
        if (user != null && user.comparePassword(password)) {
            return user;
        }
        return null;
    }

    private User createDummyAdminUser() {
        // Create a dummy admin user for development
        // This should be replaced with proper user creation
        return new Admin("admin-id", "Admin User");
    }
}
