package org.labpro.ctf.models;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.labpro.ctf.model.Address;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.model.shipment.DomesticShipment;
import org.labpro.ctf.model.shipment.InternationalShipment;
import org.labpro.ctf.model.shipment.LogStatus;
import org.labpro.ctf.model.shipment.ShipmentStatus;
import org.labpro.ctf.model.user.Courier;

class ShipmentModelTest {

    private Address makeAddress() {
        return new Address("123 Main St", "Anytown", "State", "12345", "Country");
    }

    private Parcel makeParcel(String id) throws Exception {
        Parcel p = new Parcel(id, true, 10.0, 20.0, 30.0, 500.0, "Box");
        return p;
    }

    private Courier makeCourier(String id, String name) {
        Courier c = new Courier(id, name);
        return c;
    }

    @Test
    void testDefaultConstructorInitializesCollections() {
        DomesticShipment ds = new DomesticShipment();
        assertNotNull(ds.getParcels(), "Parcels map should be initialized");
        assertTrue(ds.getParcels().isEmpty(), "Parcels map should start empty");
        assertNotNull(ds.getLogStatusList(), "LogStatusList should be initialized");
        assertTrue(ds.getLogStatusList().isEmpty(), "LogStatusList should start empty");

        InternationalShipment is = new InternationalShipment();
        assertNotNull(is.getParcels());
        assertNotNull(is.getLogStatusList());
    }

    @Test
    void testAddAndRemoveParcel() throws Exception {
        DomesticShipment ds = new DomesticShipment();
        Parcel p1 = makeParcel("p1");
        ds.addParcel(p1);
        assertTrue(ds.getParcels().containsKey("p1"));
        assertSame(p1, ds.getParcel("p1"));

        ds.removeParcel("p1");
        assertFalse(ds.getParcels().containsKey("p1"));
        assertNull(ds.getParcel("p1"));
    }

    @Test
    void testSetParcels() throws Exception {
        DomesticShipment ds = new DomesticShipment();
        ds.setParcels(null);
        assertNotNull(ds.getParcels());
        assertTrue(ds.getParcels().isEmpty());

        Map<String, Parcel> map = new HashMap<>();
        Parcel p2 = makeParcel("x");
        map.put("x", p2);
        ds.setParcels(map);
        assertEquals(1, ds.getParcels().size());
        assertSame(p2, ds.getParcels().get("x"));
    }

    @Test
    void testAssignedCourierAndName() {
        DomesticShipment ds = new DomesticShipment();
        Courier c = makeCourier("c1", "Courier One");
        ds.setAssignedCourier(c);
        assertEquals(c, ds.getAssignedCourier());
        assertEquals("Courier One", ds.getAssignedCourierName());

        ds.setAssignedCourier(null);
        assertNull(ds.getAssignedCourier());
        assertEquals("Courier One", ds.getAssignedCourierName());
    }

    @Test
    void testShipmentType() {
        DomesticShipment ds = new DomesticShipment();
        assertEquals("DOMESTIC", ds.getShipmentType());

        InternationalShipment is = new InternationalShipment();
        assertEquals("INTERNATIONAL", is.getShipmentType());
    }

    @Test
    void testGettersAndSetters() throws Exception {
        String id = UUID.randomUUID().toString();
        String tn = "TRACK123";
        Address src = makeAddress();
        Address dst = makeAddress();
        Map<String, Parcel> parcels = new HashMap<>();
        Date cd = new Date(1000);
        Date ud = new Date(2000);
        String sender = "Alice";
        String senderPhone = "111111111111";
        String recipient = "Bob";
        String recipientPhone = "222222222222";

        DomesticShipment ds =
                new DomesticShipment(
                        id,
                        tn,
                        src,
                        dst,
                        parcels,
                        ShipmentStatus.SHIPPED,
                        cd,
                        ud,
                        sender,
                        senderPhone,
                        recipient,
                        recipientPhone);

        assertEquals(id, ds.getId());
        assertEquals(tn, ds.getTrackingNumber());
        assertEquals(src, ds.getSourceAddress());
        assertEquals(dst, ds.getDestinationAddress());
        assertEquals(ShipmentStatus.SHIPPED, ds.getStatus());
        assertEquals(cd, ds.getCreatedDate());
        assertEquals(ud, ds.getUpdatedDate());
        assertEquals(sender, ds.getSenderName());
        assertEquals(senderPhone, ds.getSenderPhoneNumber());
        assertEquals(recipient, ds.getRecipientName());
        assertEquals(recipientPhone, ds.getRecipientPhoneNumber());
    }

    @Test
    void testLogStatusListMutability() {
        InternationalShipment is = new InternationalShipment();
        assertNotNull(is.getLogStatusList());
        assertTrue(is.getLogStatusList().isEmpty());

        LogStatus log = new LogStatus();
        is.getLogStatusList().add(log);
        assertEquals(1, is.getLogStatusList().size());
    }
}
