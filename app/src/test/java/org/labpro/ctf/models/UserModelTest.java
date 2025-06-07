package org.labpro.ctf.models;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.labpro.ctf.model.user.Admin;
import org.labpro.ctf.model.user.Courier;
import org.labpro.ctf.model.user.Gender;
import org.labpro.ctf.model.user.User;
import org.labpro.ctf.utils.Hash;

class UserModelTest {

    @Test
    void testDefaultConstructorAndSettersGetters() {
        User u = new User();
        assertNull(u.getId());
        assertNull(u.getName());
        assertNull(u.getUsername());
        assertNull(u.getPasswordHash());
        assertNull(u.getGender());
        assertNull(u.getProfilePicturePath());
        assertNull(u.getBirthDate());

        // set and get
        u.setId("id1");
        u.setName("Alice");
        u.setUsername("alice");
        u.setGender(Gender.FEMALE);
        Path pic = Paths.get("/tmp/pic.png");
        u.setProfilePicturePath(pic);
        LocalDate bd = LocalDate.of(1990, 1, 2);
        u.setBirthDate(bd);

        assertEquals("id1", u.getId());
        assertEquals("Alice", u.getName());
        assertEquals("alice", u.getUsername());
        assertEquals(Gender.FEMALE, u.getGender());
        assertEquals(pic, u.getProfilePicturePath());
        assertEquals(bd, u.getBirthDate());
    }

    @Test
    void testPasswordHashingAndComparison() {
        User u = new User("id2", "Bob");
        // no password yet
        assertFalse(u.comparePassword("anything"));

        u.setPassword("secret");
        String expectedHash = Hash.encrypt("secret");
        assertEquals(expectedHash, u.getPasswordHash());
        assertTrue(u.comparePassword("secret"));
        assertFalse(u.comparePassword("wrong"));
        assertFalse(u.comparePassword(null));
    }

    @Test
    void testSetPasswordHashDirectly() {
        User u = new User("x", "X");
        u.setPasswordHash("rawhash");
        assertEquals("rawhash", u.getPasswordHash());
        // comparePassword should only match if encrypt("test") == "rawhash"
        assertFalse(u.comparePassword("test"));
    }

    @Test
    void testUserTypeBaseAndSubclasses() {
        User base = new User("b", "Base");
        assertEquals("", base.getUserType());

        Admin admin = new Admin("a1", "AdminName");
        assertEquals("ADMIN", admin.getUserType());

        Courier courier = new Courier("c1", "CourierName");
        assertEquals("COURIER", courier.getUserType());
    }

    @Test
    void testAdminAndCourierConstructors() {
        Admin a = new Admin();
        a.setId("aid");
        a.setName("A");
        assertEquals("aid", a.getId());
        assertEquals("A", a.getName());

        Courier c = new Courier();
        c.setId("cid");
        c.setName("C");
        assertEquals("cid", c.getId());
        assertEquals("C", c.getName());
    }
}
