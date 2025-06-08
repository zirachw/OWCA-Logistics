package org.labpro.ctf.services;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.labpro.ctf.datastore.DataStorageFactory;
import org.labpro.ctf.datastore.DataStoreAdapter;
import org.labpro.ctf.datastore.StorageFormat;
import org.labpro.ctf.model.user.Admin;
import org.labpro.ctf.model.user.Courier;
import org.labpro.ctf.model.user.Gender;
import org.labpro.ctf.model.user.User;
import org.labpro.ctf.repository.UserRepository;

class AuthServiceTest {

    private AuthService authService;
    private UserService userService;

    @BeforeEach
    void setUp(@TempDir Path tempDir) throws Exception {
        // Prepare a real UserService backed by in-memory adapter
        String userFile = tempDir.resolve("users_test.json").toString();
        DataStoreAdapter<User> userAdapter =
                DataStorageFactory.createAdapter(userFile, User.class, StorageFormat.JSON);
        UserRepository userRepo = new UserRepository(userAdapter);
        userService = new UserService(userRepo);
        authService = new AuthService(userService);
        userRepo.loadAllAsMap();
    }

    @Test
    void testAuthenticateWithNullInputs() {
        assertThrows(Exception.class, () -> authService.authenticate(null, null));
        assertThrows(Exception.class, () -> authService.authenticate("user", null));
        assertThrows(Exception.class, () -> authService.authenticate(null, "pass"));
    }

    @Test
    void testAuthenticateFallbackWithoutUserService() throws Exception {
        User dummy = authService.authenticate("admin", "password");
        assertNull(dummy);

        // Test with other non-existent credentials
        assertNull(authService.authenticate("admin", "wrong"));
        assertNull(authService.authenticate("foo", "password"));
    }

    @Test
    void testAuthenticateWithRealUserService() throws Exception {
        // 1.) Create an admin and a courier
        Admin admin = new Admin("idA", "Alice");
        admin.setUsername("alice");
        admin.setPassword("alicepw");
        admin.setGender(Gender.FEMALE);
        admin.setBirthDate(LocalDate.of(1990, 1, 1));
        userService.createUser(admin);

        Courier courier = new Courier("idC", "Courier Bob");
        courier.setUsername("bob");
        courier.setPassword("bobpw");
        courier.setGender(Gender.MALE);
        courier.setBirthDate(LocalDate.of(1985, 5, 15));
        userService.createUser(courier);

        // 2.) Successful auth
        User a = authService.authenticate("alice", "alicepw");
        assertNotNull(a);
        assertEquals("Alice", a.getName());
        assertTrue(a instanceof Admin);

        User b = authService.authenticate("bob", "bobpw");
        assertNotNull(b);
        assertEquals("Courier Bob", b.getName());
        assertTrue(b instanceof Courier);

        // 3.) Failed auth
        assertNull(authService.authenticate("alice", "wrongpw"));
        assertNull(authService.authenticate("unknown", "any"));
    }

    @Test
    void testSetUserServiceDynamically() throws Exception {
        assertNull(authService.authenticate("alice", "alicepw"));
        Admin admin = new Admin("dynId", "Dynamic");
        admin.setUsername("dyn");
        admin.setPassword("dynpw");
        admin.setBirthDate(LocalDate.of(1992, 3, 10));
        userService.createUser(admin);

        User u = authService.authenticate("dyn", "dynpw");
        assertNotNull(u);
        assertEquals("Dynamic", u.getName());
    }

    @Test
    void testCreateDummyAdminUserIndependent() {
        AuthService svc = new AuthService();
        User dummy = svc.createDummyAdminUser();
        assertNotNull(dummy);
        assertTrue(dummy instanceof Admin);
        assertEquals("admin-id", dummy.getId());
        assertEquals("Admin User", dummy.getName());
    }
}
