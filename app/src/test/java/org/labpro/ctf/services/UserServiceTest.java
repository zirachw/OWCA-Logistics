package org.labpro.ctf.services;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.labpro.ctf.datastore.DataStorageFactory;
import org.labpro.ctf.datastore.DataStoreAdapter;
import org.labpro.ctf.datastore.StorageFormat;
import org.labpro.ctf.model.user.Admin;
import org.labpro.ctf.model.user.Courier;
import org.labpro.ctf.model.user.User;
import org.labpro.ctf.repository.UserRepository;

class UserServiceTest {

    private UserService userService;

    @BeforeEach
    void setUp(@TempDir Path tempDir) throws Exception {
        String userFile = tempDir.resolve("users_test.json").toString();
        DataStoreAdapter<User> userAdapter =
                DataStorageFactory.createAdapter(userFile, User.class, StorageFormat.JSON);
        UserRepository userRepo = new UserRepository(userAdapter);
        userService = new UserService(userRepo);
        userRepo.loadAllAsMap();
    }

    @Test
    void testGetAllUsersEmptyAndAfterCreate() throws Exception {
        // 1.) Initially empty
        List<User> list = userService.getAllUsersAsList();
        assertTrue(list.isEmpty());
        Map<String, User> map = userService.getAllUsersAsMap();
        assertTrue(map.isEmpty());

        // 2.) Create users
        Admin a = new Admin("idA", "Alice");
        a.setUsername("alice");
        a.setPassword("pwA");
        a.setBirthDate(LocalDate.of(1990, 1, 1));
        userService.createUser(a);

        Courier c = new Courier("idC", "Courier Bob");
        c.setUsername("bob");
        c.setPassword("pwB");
        c.setBirthDate(LocalDate.of(1985, 1, 1));
        userService.createUser(c);

        list = userService.getAllUsersAsList();
        assertEquals(2, list.size());
        map = userService.getAllUsersAsMap();
        assertEquals(2, map.size());
    }

    @Test
    void testGetUserByIdAndFindByUsername() throws Exception {
        Admin a = new Admin("idA", "Alice");
        a.setUsername("alice");
        a.setPassword("pwA");
        a.setBirthDate(LocalDate.of(1992, 3, 15));
        userService.createUser(a);

        // 1.) Get by ID
        User u1 = userService.getUserById("idA");
        assertNotNull(u1);
        assertEquals("Alice", u1.getName());

        // 2.) Find by username
        User u2 = userService.findByUsername("alice");
        assertNotNull(u2);
        assertEquals("idA", u2.getId());

        // 3.) Find non-existing user
        assertNull(userService.getUserById("no"));
        assertNull(userService.findByUsername("no_user"));
    }

    @Test
    void testCreateUserValidationAndDuplicate() throws Exception {
        // 1.) Null checks
        assertThrows(Exception.class, () -> userService.createUser(null));
        User bad = new Admin();
        bad.setId(null);
        assertThrows(Exception.class, () -> userService.createUser(bad));

        // 2.) Duplicate
        Admin a = new Admin("dup", "Dup");
        a.setUsername("dup");
        a.setPassword("pw");
        a.setBirthDate(LocalDate.of(1988, 7, 20));
        userService.createUser(a);
        assertThrows(Exception.class, () -> userService.createUser(a));
    }

    @Test
    void testUpdateUserValidationAndNotFound() throws Exception {
        // 1.) Null checks
        assertThrows(Exception.class, () -> userService.updateUser(null));
        User bad = new Admin();
        bad.setId(null);
        assertThrows(Exception.class, () -> userService.updateUser(bad));

        // 2.) Not found
        Admin a = new Admin("no", "No");
        a.setBirthDate(LocalDate.of(1985, 4, 10));
        assertThrows(Exception.class, () -> userService.updateUser(a));

        // 3.) Successful update
        Admin b = new Admin("idB", "Bob");
        b.setUsername("bob");
        b.setPassword("pwB");
        b.setBirthDate(LocalDate.of(1987, 6, 25));
        userService.createUser(b);
        b.setName("Bobby");
        userService.updateUser(b);
        User ub = userService.getUserById("idB");
        assertEquals("Bobby", ub.getName());
    }

    @Test
    void testDeleteUserValidationAndRemoval() throws Exception {
        assertThrows(Exception.class, () -> userService.deleteUser(null));
        Admin a = new Admin("idD", "Del");
        a.setUsername("del");
        a.setPassword("pwD");
        a.setBirthDate(LocalDate.of(1986, 8, 30));
        userService.createUser(a);
        assertNotNull(userService.getUserById("idD"));
        userService.deleteUser("idD");
        assertNull(userService.getUserById("idD"));
        assertDoesNotThrow(() -> userService.deleteUser("no_id"));
    }
}
