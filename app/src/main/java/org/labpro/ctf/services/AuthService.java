package org.labpro.ctf.services;

import org.labpro.ctf.model.user.Admin;
import org.labpro.ctf.model.user.User;

public class AuthService {

    private UserService userService;

    public AuthService(UserService userService) {
        this.userService = userService;
    }

    /** For backward compatibility (no repo/service injected) */
    public AuthService() {}

    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    /**
     * @return the authenticated User, or null if credentials fail
     */
    public User authenticate(String username, String password) {
        if (userService == null) {
            // fallback to dummy admin
            return "admin".equals(username) && "password".equals(password)
                    ? createDummyAdminUser()
                    : null;
        }

        User u = userService.findByUsername(username);
        if (u != null && u.comparePassword(password)) {
            return u;
        }
        return null;
    }

    public User createDummyAdminUser() {
        return new Admin("admin-id", "Admin User");
    }
}
