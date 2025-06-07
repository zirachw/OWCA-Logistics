package org.labpro.ctf.services;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.labpro.ctf.datastore.DataStorageFactory;
import org.labpro.ctf.datastore.StorageFormat;
import org.labpro.ctf.model.user.Admin;
import org.labpro.ctf.model.user.Courier;
import org.labpro.ctf.model.user.User;
import org.labpro.ctf.repository.UserRepository;

class UserServiceTest {

    private UserService userService;

    @BeforeEach
    void setUp(@TempDir Path tempDir) {
        String userFile = tempDir.resolve("users_test.json").toString();
        var userAdapter =
                DataStorageFactory.createAdapter(userFile, User.class, StorageFormat.JSON);
        var userRepo = new UserRepository(userAdapter);
        userService = new UserService(userRepo);
        userRepo.loadAllAsMap();
    }

    @Test
    void testGetAllUsersEmptyAndAfterCreate() {
        // initially empty
        List<User> list = userService.getAllUsersAsList();
        assertTrue(list.isEmpty());
        Map<String, User> map = userService.getAllUsersAsMap();
        assertTrue(map.isEmpty());

        // create users
        Admin a = new Admin("idA", "Alice");
        a.setUsername("alice");
        a.setPassword("pwA");
        userService.createUser(a);

        Courier c = new Courier("idC", "Courier Bob");
        c.setUsername("bob");
        c.setPassword("pwB");
        userService.createUser(c);

        list = userService.getAllUsersAsList();
        assertEquals(2, list.size());
        map = userService.getAllUsersAsMap();
        assertEquals(2, map.size());
    }

    @Test
    void testGetUserByIdAndFindByUsername() {
        Admin a = new Admin("idA", "Alice");
        a.setUsername("alice");
        a.setPassword("pwA");
        userService.createUser(a);

        // get by id
        User u1 = userService.getUserById("idA");
        assertNotNull(u1);
        assertEquals("Alice", u1.getName());

        // find by username
        User u2 = userService.findByUsername("alice");
        assertNotNull(u2);
        assertEquals("idA", u2.getId());

        // nonexistent
        assertNull(userService.getUserById("no"));
        assertNull(userService.findByUsername("no_user"));
    }

    @Test
    void testCreateUserValidationAndDuplicate() {
        // null checks
        assertThrows(IllegalArgumentException.class, () -> userService.createUser(null));
        User bad = new Admin();
        bad.setId(null);
        assertThrows(IllegalArgumentException.class, () -> userService.createUser(bad));

        // duplicate
        Admin a = new Admin("dup", "Dup");
        a.setUsername("dup");
        a.setPassword("pw");
        userService.createUser(a);
        assertThrows(IllegalStateException.class, () -> userService.createUser(a));
    }

    @Test
    void testUpdateUserValidationAndNotFound() {
        // null checks
        assertThrows(IllegalArgumentException.class, () -> userService.updateUser(null));
        User bad = new Admin();
        bad.setId(null);
        assertThrows(IllegalArgumentException.class, () -> userService.updateUser(bad));

        // not found
        Admin a = new Admin("no", "No");
        assertThrows(IllegalStateException.class, () -> userService.updateUser(a));

        // successful update
        Admin b = new Admin("idB", "Bob");
        b.setUsername("bob");
        b.setPassword("pwB");
        userService.createUser(b);
        b.setName("Bobby");
        userService.updateUser(b);
        User ub = userService.getUserById("idB");
        assertEquals("Bobby", ub.getName());
    }

    @Test
    void testDeleteUserValidationAndRemoval() {
        assertThrows(IllegalArgumentException.class, () -> userService.deleteUser(null));

        // create and delete
        Admin a = new Admin("idD", "Del");
        a.setUsername("del");
        a.setPassword("pwD");
        userService.createUser(a);
        assertNotNull(userService.getUserById("idD"));
        userService.deleteUser("idD");
        assertNull(userService.getUserById("idD"));

        // deleting nonexistent is no-op or error? current impl no-op
        assertDoesNotThrow(() -> userService.deleteUser("no_id"));
    }
}
