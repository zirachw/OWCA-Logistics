package org.labpro.ctf.services;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.labpro.ctf.datastore.DataStorageFactory;
import org.labpro.ctf.datastore.StorageFormat;
import org.labpro.ctf.model.Address;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.model.shipment.DomesticShipment;
import org.labpro.ctf.model.shipment.Shipment;
import org.labpro.ctf.model.shipment.ShipmentStatus;
import org.labpro.ctf.model.user.Courier;
import org.labpro.ctf.repository.ParcelRepository;
import org.labpro.ctf.repository.ShipmentRepository;

class ShipmentServiceTest {

    private ShipmentService shipmentService;
    private ParcelService parcelService;

    @BeforeEach
    void setUp(@TempDir Path tempDir) {
        // Use factory to create JSON file adapters
        String shipmentFile = tempDir.resolve("shipments_test.json").toString();
        String parcelFile = tempDir.resolve("parcels_test.json").toString();

        var shipmentAdapter =
                DataStorageFactory.createAdapter(shipmentFile, Shipment.class, StorageFormat.JSON);
        var parcelAdapter =
                DataStorageFactory.createAdapter(parcelFile, Parcel.class, StorageFormat.JSON);

        var parcelRepo = new ParcelRepository(parcelAdapter);
        var shipmentRepo = new ShipmentRepository(shipmentAdapter, parcelRepo);
        shipmentRepo.setParcelRepository(parcelRepo);

        shipmentService = new ShipmentService(shipmentRepo, parcelRepo);
        parcelService = new ParcelService(parcelRepo, shipmentService);
    }

    // Helper to create a shipment
    private DomesticShipment makeShipment(String trackingNumber) {
        Address src = new Address("Street1", "City", "State", "ZIP", "Country");
        Address dst = new Address("Street2", "City", "State", "ZIP", "Country");
        return new DomesticShipment(
                UUID.randomUUID().toString(),
                trackingNumber,
                src,
                dst,
                new HashMap<>(),
                ShipmentStatus.PROCESSING,
                new Date(),
                new Date(),
                "Sender",
                "000",
                "Recipient",
                "111");
    }

    // --- getAllShipmentsAsList and asMap ---

    @Test
    void testGetAllShipmentsEmpty() {
        List<Shipment> list = shipmentService.getAllShipmentsAsList();
        assertTrue(list.isEmpty());
        Map<String, Shipment> map = shipmentService.getAllShipmentsAsMap();
        assertTrue(map.isEmpty());
    }

    @Test
    void testGetAllShipmentsAfterCreate() {
        Courier c = new Courier(UUID.randomUUID().toString(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");

        Shipment s1 = makeShipment("T1");
        Shipment s2 = makeShipment("T2");
        s1.setAssignedCourier(c);
        s2.setAssignedCourier(c);
        shipmentService.createShipment(s1);
        shipmentService.createShipment(s2);

        List<Shipment> list = shipmentService.getAllShipmentsAsList();
        assertEquals(2, list.size());
        Set<String> ids = new HashSet<>();
        for (var s : list) ids.add(s.getId());
        assertTrue(ids.contains(s1.getId()));
        assertTrue(ids.contains(s2.getId()));

        Map<String, Shipment> map = shipmentService.getAllShipmentsAsMap();
        assertEquals(2, map.size());
    }

    // --- getShipmentById ---

    @Test
    void testGetShipmentByIdNotFound() {
        assertThrows(IllegalArgumentException.class, () -> shipmentService.getShipmentById(null));
        Shipment s = shipmentService.getShipmentById("no-id");
        assertNull(s);
    }

    @Test
    void testGetShipmentByIdSuccess() {
        Courier c = new Courier(UUID.randomUUID().toString(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");

        Shipment s = makeShipment("ABC");
        s.setAssignedCourier(c);
        shipmentService.createShipment(s);

        Shipment fetched = shipmentService.getShipmentById(s.getId());
        assertNotNull(fetched);
        assertEquals("ABC", fetched.getTrackingNumber());
    }

    // --- createShipment ---

    @Test
    void testCreateShipmentValidation() {
        assertThrows(IllegalArgumentException.class, () -> shipmentService.createShipment(null));
        Shipment s = makeShipment("X");
        s.setId(null);
        assertThrows(IllegalArgumentException.class, () -> shipmentService.createShipment(s));
    }

    @Test
    void testCreateDuplicateShipmentThrows() {
        Courier c = new Courier(UUID.randomUUID().toString(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");

        Shipment s = makeShipment("DUP");
        s.setAssignedCourier(c);

        shipmentService.createShipment(s);
        assertThrows(IllegalStateException.class, () -> shipmentService.createShipment(s));
    }

    // --- updateShipment ---

    @Test
    void testUpdateShipmentValidation() {
        assertThrows(IllegalArgumentException.class, () -> shipmentService.updateShipment(null));
        Shipment s = makeShipment("U1");
        s.setId(null);
        assertThrows(IllegalArgumentException.class, () -> shipmentService.updateShipment(s));
    }

    @Test
    void testUpdateNonexistentShipmentThrows() {
        Shipment s = makeShipment("U2");
        assertThrows(IllegalStateException.class, () -> shipmentService.updateShipment(s));
    }

    @Test
    void testUpdateShipmentSuccess() {
        Courier c = new Courier(UUID.randomUUID().toString(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");

        Shipment s = makeShipment("UPD");
        s.setAssignedCourier(c);

        shipmentService.createShipment(s);
        s.setTrackingNumber("UPDATED");
        shipmentService.updateShipment(s);

        Shipment f = shipmentService.getShipmentById(s.getId());
        assertEquals("UPDATED", f.getTrackingNumber());
    }

    // --- deleteShipment ---

    @Test
    void testDeleteShipmentNullThrows() {
        assertThrows(IllegalArgumentException.class, () -> shipmentService.deleteShipment(null));
    }

    @Test
    void testDeleteShipmentUnregistersParcels() {
        Parcel p = new Parcel(UUID.randomUUID().toString(), false, 1, 1, 1, 50, "T");
        parcelService.createParcel(p);

        Courier c = new Courier(UUID.randomUUID().toString(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");

        Shipment s = makeShipment("DEL");
        s.setAssignedCourier(c);

        shipmentService.createShipment(s);
        shipmentService.addParcelToShipment(s.getId(), p.getId());

        shipmentService.deleteShipment(s.getId());
        assertNull(shipmentService.getShipmentById(s.getId()));

        Parcel p2 = parcelService.getParcelById(p.getId());
        assertFalse(p2.getStatus());
    }

    @Test
    void testDeleteNonexistentShipmentNoop() {
        shipmentService.deleteShipment("none"); // no exception
    }

    // --- addParcelToShipment ---

    @Test
    void testAddParcelValidatesInputs() {
        assertThrows(
                IllegalArgumentException.class,
                () -> shipmentService.addParcelToShipment(null, "x"));
        assertThrows(
                IllegalArgumentException.class,
                () -> shipmentService.addParcelToShipment("x", null));
    }

    @Test
    void testAddParcelNotFoundThrows() {
        Courier c = new Courier(UUID.randomUUID().toString(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");

        Shipment s = makeShipment("A");
        s.setAssignedCourier(c);
        shipmentService.createShipment(s);
        assertThrows(
                IllegalArgumentException.class,
                () -> shipmentService.addParcelToShipment(s.getId(), "no"));
        Parcel p = new Parcel(UUID.randomUUID().toString(), false, 1, 1, 1, 50, "T");
        parcelService.createParcel(p);
        assertThrows(
                IllegalArgumentException.class,
                () -> shipmentService.addParcelToShipment("no", p.getId()));
    }

    @Test
    void testAddParcelSuccess() {
        Parcel p = new Parcel(UUID.randomUUID().toString(), false, 1, 1, 1, 50, "T");
        parcelService.createParcel(p);

        Courier c = new Courier(UUID.randomUUID().toString(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");

        Shipment s = makeShipment("ADD");
        s.setAssignedCourier(c);

        shipmentService.createShipment(s);
        shipmentService.addParcelToShipment(s.getId(), p.getId());

        Parcel p2 = parcelService.getParcelById(p.getId());
        assertTrue(p2.getStatus());
        List<Parcel> list = shipmentService.getParcelsForShipment(s.getId());
        assertEquals(1, list.size());
        assertEquals(p.getId(), list.get(0).getId());
    }

    // --- removeParcelFromShipment ---

    @Test
    void testRemoveParcelValidatesInputs() {
        assertThrows(
                IllegalArgumentException.class,
                () -> shipmentService.removeParcelFromShipment(null, "x"));
        assertThrows(
                IllegalArgumentException.class,
                () -> shipmentService.removeParcelFromShipment("x", null));
    }

    @Test
    void testRemoveParcelReturnsFalseIfNotPresent() {
        Courier c = new Courier(UUID.randomUUID().toString(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");

        Shipment s = makeShipment("R");
        s.setAssignedCourier(c);
        shipmentService.createShipment(s);

        Parcel p = new Parcel(UUID.randomUUID().toString(), false, 1, 1, 1, 50, "T");
        parcelService.createParcel(p);
        assertFalse(shipmentService.removeParcelFromShipment(s.getId(), p.getId()));
    }

    @Test
    void testRemoveParcelSuccess() {
        Courier c = new Courier(UUID.randomUUID().toString(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");

        Parcel p = new Parcel(UUID.randomUUID().toString(), false, 1, 1, 1, 50, "T");
        parcelService.createParcel(p);

        Shipment s = makeShipment("R2");
        s.setAssignedCourier(c);

        shipmentService.createShipment(s);
        shipmentService.addParcelToShipment(s.getId(), p.getId());

        boolean removed = shipmentService.removeParcelFromShipment(s.getId(), p.getId());
        assertTrue(removed);
        assertFalse(parcelService.getParcelById(p.getId()).getStatus());
    }

    // --- getParcelsForShipment ---

    @Test
    void testGetParcelsForShipmentValidatesInput() {
        assertThrows(
                IllegalArgumentException.class, () -> shipmentService.getParcelsForShipment(null));
    }

    @Test
    void testGetParcelsForShipmentEmptyOrNotFound() {
        List<Parcel> empty = shipmentService.getParcelsForShipment("no");
        assertTrue(empty.isEmpty());
    }

    // --- findByTrackingNumber ---

    @Test
    void testFindByTrackingNumberValidatesInput() {
        assertThrows(
                IllegalArgumentException.class, () -> shipmentService.findByTrackingNumber(null));
    }

    @Test
    void testFindByTrackingNumber() {
        Courier c = new Courier(UUID.randomUUID().toString(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");

        Shipment s = makeShipment("FIND");
        s.setAssignedCourier(c);
        shipmentService.createShipment(s);

        Shipment f1 = shipmentService.findByTrackingNumber("FIND");
        assertEquals(s.getId(), f1.getId());
        Shipment f2 = shipmentService.findByTrackingNumber("NONE");
        assertNull(f2);
    }

    // --- calculateTotalWeight ---

    @Test
    void testCalculateTotalWeightValidatesInput() {
        assertThrows(
                IllegalArgumentException.class, () -> shipmentService.calculateTotalWeight(null));
    }

    @Test
    void testCalculateTotalWeight() {
        Parcel p1 = new Parcel(UUID.randomUUID().toString(), false, 1, 1, 1, 30, "T");
        parcelService.createParcel(p1);
        Parcel p2 = new Parcel(UUID.randomUUID().toString(), false, 1, 1, 1, 70, "T");
        parcelService.createParcel(p2);

        Courier c = new Courier(UUID.randomUUID().toString(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");

        Shipment s = makeShipment("WT");
        s.setAssignedCourier(c);

        shipmentService.createShipment(s);
        shipmentService.addParcelToShipment(s.getId(), p1.getId());
        shipmentService.addParcelToShipment(s.getId(), p2.getId());

        double total = shipmentService.calculateTotalWeight(s.getId());
        assertEquals(100, total);

        // unknown shipment
        assertEquals(0.0, shipmentService.calculateTotalWeight("no"));
    }
}
