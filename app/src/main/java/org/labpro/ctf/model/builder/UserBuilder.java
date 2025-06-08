package org.labpro.ctf.model.builder;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.labpro.ctf.model.user.Admin;
import org.labpro.ctf.model.user.Courier;
import org.labpro.ctf.model.user.Gender;
import org.labpro.ctf.model.user.User;
import org.labpro.ctf.services.UserService;

public class UserBuilder implements Builder<User> {
    private UserService userService;

    public UserBuilder(UserService userService) {
        this.userService = userService;
    }

    /**
     * Build a new User (Admin or Courier) with the given parameters.
     *
     * @param userType the type of user ("ADMIN" or "COURIER")
     * @param name the name of the user
     * @param username the username of the user
     * @param password the password of the
     * @param gender the gender of the user
     * @param birthDate the birth date of the user
     * @param profilePicturePath the path to the user's profile picture
     * @return a new User instance with a unique ID
     */
    public User build(
            String userType,
            String name,
            String username,
            String password,
            Gender gender,
            LocalDate birthDate,
            Path profilePicturePath)
            throws Exception {
        if ("ADMIN".equals(userType)) {
            Admin admin = new Admin(createId(), name);
            admin.setUsername(username);
            admin.setPassword(password);
            admin.setGender(gender);
            admin.setBirthDate(birthDate);
            admin.setProfilePicturePath(profilePicturePath);
            return admin;
        } else if ("COURIER".equals(userType)) {
            Courier courier = new Courier(createId(), name);
            courier.setUsername(username);
            courier.setPassword(password);
            courier.setGender(gender);
            courier.setBirthDate(birthDate);
            courier.setProfilePicturePath(profilePicturePath);
            return courier;
        } else {
            throw new Exception("[User Error] - Invalid user type: " + userType);
        }
    }

    /**
     * Build a new User (Admin or Courier) with the given id and parameters.
     *
     * @param userType the type of user ("ADMIN" or "COURIER")
     * @param name the name of the user
     * @param username the username of the user
     * @param password the password of the
     * @param gender the gender of the user
     * @param birthDate the birth date of the user
     * @param profilePicturePath the path to the user's profile picture
     * @return a new User instance with a unique ID
     */
    public User build(
            String id,
            String userType,
            String name,
            String username,
            String hashedPassword,
            Gender gender,
            LocalDate birthDate,
            Path profilePicturePath)
            throws Exception {
        if ("ADMIN".equals(userType)) {
            Admin admin = new Admin(id, name);
            admin.setUsername(username);
            admin.setPasswordHash(hashedPassword);
            admin.setGender(gender);
            admin.setBirthDate(birthDate);
            admin.setProfilePicturePath(profilePicturePath);
            return admin;
        } else if ("COURIER".equals(userType)) {
            Courier courier = new Courier(id, name);
            courier.setUsername(username);
            courier.setPasswordHash(hashedPassword);
            courier.setGender(gender);
            courier.setBirthDate(birthDate);
            courier.setProfilePicturePath(profilePicturePath);
            return courier;
        } else {
            throw new Exception("[User Error] - Invalid user type: " + userType);
        }
    }

    public String createId() throws Exception {
        List<User> allUsers = userService.getAllUsersAsList();
        int maxId = 0;

        for (User user : allUsers) {
            try {
                int currentId = Integer.parseInt(user.getId());
                if (currentId > maxId) {
                    maxId = currentId;
                }
            } catch (NumberFormatException e) {
                throw new Exception("[User Error] - Invalid ID format for user: " + user.getId());
            }
        }

        return String.valueOf(maxId + 1);
    }
}
