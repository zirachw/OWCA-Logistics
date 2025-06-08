package org.labpro.ctf.models;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.labpro.ctf.model.Dimension;
import org.labpro.ctf.model.parcel.Parcel;

class ParcelModelTest {

    @Test
    void testDefaultConstructorInitializesFields() {
        Parcel p = new Parcel();
        assertEquals("", p.getId());
        assertFalse(p.getStatus(), "Default status should be UNREGISTERED");
        assertNotNull(p.getDimension(), "Dimension should be initialized");
        assertAll(
                "default dimension",
                () -> assertEquals(0.0, p.getDimension().getLength()),
                () -> assertEquals(0.0, p.getDimension().getWidth()),
                () -> assertEquals(0.0, p.getDimension().getHeight()));
        assertEquals(0.0, p.getWeight(), "Default weight should be 0.0");
        assertEquals("", p.getType(), "Default type should be empty string");
    }

    @Test
    void testParameterizedConstructorAndGetters() throws Exception {
        Parcel p = new Parcel("p1", true, 10.0, 20.0, 30.0, 500.0, "Box");
        assertEquals("p1", p.getId());
        assertTrue(p.getStatus(), "Status should be REGISTERED");
        Dimension d = p.getDimension();
        assertAll(
                "dimension",
                () -> assertEquals(10.0, d.getLength()),
                () -> assertEquals(20.0, d.getWidth()),
                () -> assertEquals(30.0, d.getHeight()));
        assertEquals(500.0, p.getWeight());
        assertEquals("Box", p.getType());
    }

    @Test
    void testSettersModifyState() throws Exception {
        Parcel p = new Parcel();
        p.setId("x1");
        p.setStatus(true);
        p.setDimension(new Dimension(5.0, 6.0, 7.0));
        p.setWeight(250.0);
        p.setType("Envelope");

        assertEquals("x1", p.getId());
        assertTrue(p.getStatus());
        assertAll(
                "new dimension",
                () -> assertEquals(5.0, p.getDimension().getLength()),
                () -> assertEquals(6.0, p.getDimension().getWidth()),
                () -> assertEquals(7.0, p.getDimension().getHeight()));
        assertEquals(250.0, p.getWeight());
        assertEquals("Envelope", p.getType());
    }

    @Test
    void testToStringContainsAllFields() throws Exception {
        Parcel p = new Parcel("pid", false, 1.1, 2.2, 3.3, 100.0, "TypeA");
        String s = p.toString();
        assertAll(
                () -> assertTrue(s.contains("pid")),
                () -> assertTrue(s.contains("false")),
                () -> assertTrue(s.contains("1.1")),
                () -> assertTrue(s.contains("2.2")),
                () -> assertTrue(s.contains("3.3")),
                () -> assertTrue(s.contains("100.0")),
                () -> assertTrue(s.contains("TypeA")));
    }

    @Test
    void testEqualsAndHashCode() throws Exception {
        Parcel p1 = new Parcel("id1", true, 2.0, 3.0, 4.0, 10.0, "T");
        Parcel p2 = new Parcel("id1", true, 2.0, 3.0, 4.0, 10.0, "T");
        Parcel p3 = new Parcel("id2", true, 2.0, 3.0, 4.0, 10.0, "T");

        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());

        assertNotEquals(p1, p3);
        assertNotEquals(p1.hashCode(), p3.hashCode());

        assertNotEquals(p1, null);
        assertNotEquals(p1, new Object());
    }

    @Test
    void testEqualsWithDifferentStatusDimensionWeightType() throws Exception {
        Parcel base = new Parcel("id", true, 2.0, 2.0, 2.0, 5.0, "A");
        assertNotEquals(base, new Parcel("id", false, 2.0, 2.0, 2.0, 5.0, "A"));
        assertNotEquals(base, new Parcel("id", true, 1.0, 2.0, 2.0, 5.0, "A"));
        assertNotEquals(base, new Parcel("id", true, 2.0, 3.0, 2.0, 5.0, "A"));
        assertNotEquals(base, new Parcel("id", true, 2.0, 2.0, 4.0, 5.0, "A"));
        assertNotEquals(base, new Parcel("id", true, 2.0, 2.0, 2.0, 6.0, "A"));
        assertNotEquals(base, new Parcel("id", true, 2.0, 2.0, 2.0, 5.0, "B"));
    }

    @Test
    void testHashCodeConsistency() throws Exception {
        Parcel p = new Parcel("h1", false, 1, 1, 1, 1, "X");
        int h1 = p.hashCode();
        int h2 = p.hashCode();
        assertEquals(h1, h2, "hashCode should be consistent across calls");
    }
}
