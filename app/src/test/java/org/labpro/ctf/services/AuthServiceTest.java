package org.labpro.ctf.services;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.labpro.ctf.datastore.DataStorageFactory;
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
    void setUp(@TempDir Path tempDir) {
        // Prepare a real UserService backed by in-memory adapter
        String userFile = tempDir.resolve("users_test.json").toString();
        var userAdapter =
                DataStorageFactory.createAdapter(
                        userFile, org.labpro.ctf.model.user.User.class, StorageFormat.JSON);
        var userRepo = new UserRepository(userAdapter);
        userService = new UserService(userRepo);
        authService = new AuthService(userService);
        userRepo.loadAllAsMap();
    }

    @Test
    void testAuthenticateWithNullInputs() {
        assertNull(authService.authenticate(null, null));
        assertNull(authService.authenticate("user", null));
        assertNull(authService.authenticate(null, "pass"));
    }

    @Test
    void testAuthenticateFallbackWithoutUserService() {
        AuthService fallback = new AuthService();
        // 1.) Correct dummy credentials
        User dummy = fallback.authenticate("admin", "password");
        assertNotNull(dummy);
        assertTrue(dummy instanceof Admin, "Dummy user should be Admin");
        assertEquals("admin-id", dummy.getId());
        assertEquals("Admin User", dummy.getName());
        // 2.) Incorrect credentials
        assertNull(fallback.authenticate("admin", "wrong"));
        assertNull(fallback.authenticate("foo", "password"));
    }

    @Test
    void testAuthenticateWithRealUserService() {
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
    void testSetUserServiceDynamically() {
        AuthService svc = new AuthService();
        assertNull(svc.authenticate("alice", "alicepw"));
        svc.setUserService(userService);
        Admin admin = new Admin("dynId", "Dynamic");
        admin.setUsername("dyn");
        admin.setPassword("dynpw");
        userService.createUser(admin);
        User u = svc.authenticate("dyn", "dynpw");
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
