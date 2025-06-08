package org.labpro.ctf.services;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.labpro.ctf.datastore.DataStorageFactory;
import org.labpro.ctf.datastore.DataStoreAdapter;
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
    void setUp(@TempDir Path tempDir) throws Exception {
        // Use factory to create JSON file adapters
        String shipmentFile = tempDir.resolve("shipments_test.json").toString();
        String parcelFile = tempDir.resolve("parcels_test.json").toString();

        DataStoreAdapter<Shipment> shipmentAdapter =
                DataStorageFactory.createAdapter(shipmentFile, Shipment.class, StorageFormat.JSON);
        DataStoreAdapter<Parcel> parcelAdapter =
                DataStorageFactory.createAdapter(parcelFile, Parcel.class, StorageFormat.JSON);

        ParcelRepository parcelRepo = new ParcelRepository(parcelAdapter);
        ShipmentRepository shipmentRepo = new ShipmentRepository(shipmentAdapter, parcelRepo);
        shipmentRepo.setParcelRepository(parcelRepo);

        shipmentService = new ShipmentService(shipmentRepo, parcelRepo);
        parcelService = new ParcelService(parcelRepo, shipmentRepo);
    }

    // Helper to create a shipment
    private DomesticShipment makeShipment(String trackingNumber) throws Exception {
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
                "000000000000",
                "Recipient",
                "111111111111");
    }

    // --- getAllShipmentsAsList and asMap ---

    @Test
    void testGetAllShipmentsEmpty() throws Exception {
        List<Shipment> list = shipmentService.getAllShipmentsAsList();
        assertTrue(list.isEmpty());
        Map<String, Shipment> map = shipmentService.getAllShipmentsAsMap();
        assertTrue(map.isEmpty());
    }

    @Test
    void testGetAllShipmentsAfterCreate() throws Exception {
        Courier c = new Courier(UUID.randomUUID().toString(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");
        c.setBirthDate(LocalDate.of(1990, 1, 15));

        Shipment s1 = makeShipment("T1");
        Shipment s2 = makeShipment("T2");
        s1.setAssignedCourier(c);
        s2.setAssignedCourier(c);
        shipmentService.createShipment(s1);
        shipmentService.createShipment(s2);

        List<Shipment> list = shipmentService.getAllShipmentsAsList();
        assertEquals(2, list.size());
        Set<String> ids = new HashSet<>();
        for (Shipment s : list) ids.add(s.getId());
        assertTrue(ids.contains(s1.getId()));
        assertTrue(ids.contains(s2.getId()));

        Map<String, Shipment> map = shipmentService.getAllShipmentsAsMap();
        assertEquals(2, map.size());
    }

    // --- getShipmentById ---

    @Test
    void testGetShipmentByIdNotFound() throws Exception {
        assertThrows(Exception.class, () -> shipmentService.getShipmentById(null));
        Shipment s = shipmentService.getShipmentById("no-id");
        assertNull(s);
    }

    @Test
    void testGetShipmentByIdSuccess() throws Exception {
        Courier c = new Courier(UUID.randomUUID().toString(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");
        c.setBirthDate(LocalDate.of(1989, 2, 20));

        Shipment s = makeShipment("ABC");
        s.setAssignedCourier(c);
        shipmentService.createShipment(s);

        Shipment fetched = shipmentService.getShipmentById(s.getId());
        assertNotNull(fetched);
        assertEquals("ABC", fetched.getTrackingNumber());
    }

    // --- createShipment ---

    @Test
    void testCreateShipmentValidation() throws Exception {
        assertThrows(Exception.class, () -> shipmentService.createShipment(null));
        Shipment s = makeShipment("X");
        s.setId(null);
        assertThrows(Exception.class, () -> shipmentService.createShipment(s));
    }

    @Test
    void testCreateDuplicateShipmentThrows() throws Exception {
        Courier c = new Courier(UUID.randomUUID().toString(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");
        c.setBirthDate(LocalDate.of(1988, 3, 25));

        Shipment s = makeShipment("DUP");
        s.setAssignedCourier(c);

        shipmentService.createShipment(s);
        assertThrows(Exception.class, () -> shipmentService.createShipment(s));
    }

    // --- updateShipment ---

    @Test
    void testUpdateShipmentValidation() throws Exception {
        assertThrows(Exception.class, () -> shipmentService.updateShipment(null));
        Shipment s = makeShipment("U1");
        s.setId(null);
        assertThrows(Exception.class, () -> shipmentService.updateShipment(s));
    }

    @Test
    void testUpdateNonexistentShipmentThrows() throws Exception {
        Shipment s = makeShipment("U2");
        assertThrows(Exception.class, () -> shipmentService.updateShipment(s));
    }

    @Test
    void testUpdateShipmentSuccess() throws Exception {
        Courier c = new Courier(UUID.randomUUID().toString(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");
        c.setBirthDate(LocalDate.of(1987, 4, 30));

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
    void testDeleteShipmentNullThrows() throws Exception {
        assertThrows(Exception.class, () -> shipmentService.deleteShipment(null));
    }

    @Test
    void testDeleteShipmentUnregistersParcels() throws Exception {
        Parcel p = new Parcel(UUID.randomUUID().toString(), false, 1, 1, 1, 50, "T");
        parcelService.createParcel(p);

        Courier c = new Courier(UUID.randomUUID().toString(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");
        c.setBirthDate(LocalDate.of(1986, 5, 5));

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
    void testDeleteNonexistentShipmentNoop() throws Exception {
        shipmentService.deleteShipment("none"); // no exception
    }

    // --- addParcelToShipment ---

    @Test
    void testAddParcelValidatesInputs() {
        assertThrows(Exception.class, () -> shipmentService.addParcelToShipment(null, "x"));
        assertThrows(Exception.class, () -> shipmentService.addParcelToShipment("x", null));
    }

    @Test
    void testAddParcelNotFoundThrows() throws Exception {
        Courier c = new Courier(UUID.randomUUID().toString(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");
        c.setBirthDate(LocalDate.of(1985, 6, 10));

        Shipment s = makeShipment("A");
        s.setAssignedCourier(c);
        shipmentService.createShipment(s);
        assertThrows(Exception.class, () -> shipmentService.addParcelToShipment(s.getId(), "no"));
        Parcel p = new Parcel(UUID.randomUUID().toString(), false, 1, 1, 1, 50, "T");
        parcelService.createParcel(p);
        assertThrows(Exception.class, () -> shipmentService.addParcelToShipment("no", p.getId()));
    }

    @Test
    void testAddParcelSuccess() throws Exception {
        Parcel p = new Parcel(UUID.randomUUID().toString(), false, 1, 1, 1, 50, "T");
        parcelService.createParcel(p);

        Courier c = new Courier(UUID.randomUUID().toString(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");
        c.setBirthDate(LocalDate.of(1984, 7, 15));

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
        assertThrows(Exception.class, () -> shipmentService.removeParcelFromShipment(null, "x"));
        assertThrows(Exception.class, () -> shipmentService.removeParcelFromShipment("x", null));
    }

    @Test
    void testRemoveParcelReturnsFalseIfNotPresent() throws Exception {
        Courier c = new Courier(UUID.randomUUID().toString(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");
        c.setBirthDate(LocalDate.of(1983, 8, 20));

        Shipment s = makeShipment("R");
        s.setAssignedCourier(c);
        shipmentService.createShipment(s);

        Parcel p = new Parcel(UUID.randomUUID().toString(), false, 1, 1, 1, 50, "T");
        parcelService.createParcel(p);
        assertFalse(shipmentService.removeParcelFromShipment(s.getId(), p.getId()));
    }

    @Test
    void testRemoveParcelSuccess() throws Exception {
        Courier c = new Courier(UUID.randomUUID().toString(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");
        c.setBirthDate(LocalDate.of(1982, 9, 25));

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
        assertThrows(Exception.class, () -> shipmentService.getParcelsForShipment(null));
    }

    @Test
    void testGetParcelsForShipmentEmptyOrNotFound() throws Exception {
        List<Parcel> empty = shipmentService.getParcelsForShipment("no");
        assertTrue(empty.isEmpty());
    }

    // --- findByTrackingNumber ---

    @Test
    void testFindByTrackingNumberValidatesInput() {
        assertThrows(Exception.class, () -> shipmentService.findByTrackingNumber(null));
    }

    @Test
    void testFindByTrackingNumber() throws Exception {
        Courier c = new Courier(UUID.randomUUID().toString(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");
        c.setBirthDate(LocalDate.of(1981, 10, 30));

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
        assertThrows(Exception.class, () -> shipmentService.calculateTotalWeight(null));
    }

    @Test
    void testCalculateTotalWeight() throws Exception {
        Parcel p1 = new Parcel(UUID.randomUUID().toString(), false, 1, 1, 1, 30, "T");
        parcelService.createParcel(p1);
        Parcel p2 = new Parcel(UUID.randomUUID().toString(), false, 1, 1, 1, 70, "T");
        parcelService.createParcel(p2);

        Courier c = new Courier(UUID.randomUUID().toString(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");
        c.setBirthDate(LocalDate.of(1980, 11, 5));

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
