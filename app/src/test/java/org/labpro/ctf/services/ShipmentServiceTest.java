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
        var s1 = makeShipment("T1");
        var s2 = makeShipment("T2");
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
        var s = makeShipment("ABC");
        shipmentService.createShipment(s);
        Shipment fetched = shipmentService.getShipmentById(s.getId());
        assertNotNull(fetched);
        assertEquals("ABC", fetched.getTrackingNumber());
    }

    // --- createShipment ---

    @Test
    void testCreateShipmentValidation() {
        assertThrows(IllegalArgumentException.class, () -> shipmentService.createShipment(null));
        var s = makeShipment("X");
        s.setId(null);
        assertThrows(IllegalArgumentException.class, () -> shipmentService.createShipment(s));
    }

    @Test
    void testCreateDuplicateShipmentThrows() {
        var s = makeShipment("DUP");
        shipmentService.createShipment(s);
        assertThrows(IllegalStateException.class, () -> shipmentService.createShipment(s));
    }

    // --- updateShipment ---

    @Test
    void testUpdateShipmentValidation() {
        assertThrows(IllegalArgumentException.class, () -> shipmentService.updateShipment(null));
        var s = makeShipment("U1");
        s.setId(null);
        assertThrows(IllegalArgumentException.class, () -> shipmentService.updateShipment(s));
    }

    @Test
    void testUpdateNonexistentShipmentThrows() {
        var s = makeShipment("U2");
        assertThrows(IllegalStateException.class, () -> shipmentService.updateShipment(s));
    }

    @Test
    void testUpdateShipmentSuccess() {
        var s = makeShipment("UPD");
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
        var p = new Parcel(UUID.randomUUID().toString(), false, 1, 1, 1, 50, "T");
        parcelService.createParcel(p);
        var s = makeShipment("DEL");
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
        var s = makeShipment("A");
        shipmentService.createShipment(s);
        assertThrows(
                IllegalArgumentException.class,
                () -> shipmentService.addParcelToShipment(s.getId(), "no"));
        var p = new Parcel(UUID.randomUUID().toString(), false, 1, 1, 1, 50, "T");
        parcelService.createParcel(p);
        assertThrows(
                IllegalArgumentException.class,
                () -> shipmentService.addParcelToShipment("no", p.getId()));
    }

    @Test
    void testAddParcelSuccess() {
        var p = new Parcel(UUID.randomUUID().toString(), false, 1, 1, 1, 50, "T");
        parcelService.createParcel(p);
        var s = makeShipment("ADD");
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
        var s = makeShipment("R");
        shipmentService.createShipment(s);
        var p = new Parcel(UUID.randomUUID().toString(), false, 1, 1, 1, 50, "T");
        parcelService.createParcel(p);
        assertFalse(shipmentService.removeParcelFromShipment(s.getId(), p.getId()));
    }

    @Test
    void testRemoveParcelSuccess() {
        var p = new Parcel(UUID.randomUUID().toString(), false, 1, 1, 1, 50, "T");
        parcelService.createParcel(p);
        var s = makeShipment("R2");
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
        var s = makeShipment("FIND");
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
        var p1 = new Parcel(UUID.randomUUID().toString(), false, 1, 1, 1, 30, "T");
        parcelService.createParcel(p1);
        var p2 = new Parcel(UUID.randomUUID().toString(), false, 1, 1, 1, 70, "T");
        parcelService.createParcel(p2);
        var s = makeShipment("WT");
        shipmentService.createShipment(s);
        shipmentService.addParcelToShipment(s.getId(), p1.getId());
        shipmentService.addParcelToShipment(s.getId(), p2.getId());
        double total = shipmentService.calculateTotalWeight(s.getId());
        assertEquals(100, total);
        // unknown shipment
        assertEquals(0.0, shipmentService.calculateTotalWeight("no"));
    }
}
