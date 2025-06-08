package org.labpro.ctf.services;

import org.labpro.ctf.model.user.Admin;
import org.labpro.ctf.model.user.Courier;
import org.labpro.ctf.model.user.User;

public class AuthService {

    private UserService userService;

    public AuthService(UserService userService) throws Exception {
        if (userService == null) {
            throw new Exception("[User Error] - Failed to Authenticate");
        }
        this.userService = userService;
    }

    public AuthService() {}

    public void setUserService(UserService userService) throws Exception {
        if (userService == null) {
            throw new Exception("[User Error] - Failed to Authenticate");
        }
        this.userService = userService;
    }

    /**
     * @return the authenticated User, or null if credentials fail
     */
    public User authenticate(String username, String password) throws Exception {
        if (username == null || password == null) {
            throw new Exception("[User Error] - Failed to Authenticate");
        }

        User u = userService.findByUsername(username);
        if (u != null && u.comparePassword(password)) {
            System.err.println("Authenticated user: " + u.getName() + " (" + u.getUserType() + ")");
            if (u.getUserType().equals("ADMIN")) {
                return new Admin(u.getId(), u.getName());
            } else {
                return new Courier(u.getId(), u.getName());
            }
        }
        return null;
    }

    public User createDummyAdminUser() {
        return new Admin("admin-id", "Admin User");
    }
}
