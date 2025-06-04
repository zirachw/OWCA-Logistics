package org.labpro.ctf.services;

public class AuthService {
    public boolean authenticate(String username, String password) {
        /*
         * nanti implementasinya, query user namanya sama -> user.comparePassword()
         */
        return "admin".equals(username) && "password".equals(password);
    }
}
