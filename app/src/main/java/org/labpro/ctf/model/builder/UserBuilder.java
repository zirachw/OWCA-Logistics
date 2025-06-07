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

    public User build(
            String userType,
            String name,
            String username,
            String password,
            Gender gender,
            LocalDate birthDate,
            Path profilePicturePath) {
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
            throw new IllegalArgumentException("Invalid user type: " + userType);
        }
    }

    public String createId() {
        List<User> allUsers = userService.getAllUsersAsList();
        int maxId = 0;

        for (User user : allUsers) {
            try {
                int currentId = Integer.parseInt(user.getId());
                if (currentId > maxId) {
                    maxId = currentId;
                }
            } catch (NumberFormatException e) {
                continue;
            }
        }

        return String.valueOf(maxId + 1);
    }
}
