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
import org.labpro.ctf.model.user.Admin;
import org.labpro.ctf.model.user.Courier;
import org.labpro.ctf.model.user.User;
import org.labpro.ctf.repository.ParcelRepository;
import org.labpro.ctf.repository.ShipmentRepository;
import org.labpro.ctf.repository.UserRepository;

class CourierServiceTest {

    private CourierService courierService;
    private ShipmentService shipmentService;
    private UserService userService;

    @BeforeEach
    void setUp(@TempDir Path tempDir) throws Exception {
        String userFile = tempDir.resolve("users_test.json").toString();
        String parcelFile = tempDir.resolve("parcels_test.json").toString();
        String shipmentFile = tempDir.resolve("shipments_test.json").toString();

        DataStoreAdapter<User> userAdapter =
                DataStorageFactory.createAdapter(
                        userFile, org.labpro.ctf.model.user.User.class, StorageFormat.JSON);
        DataStoreAdapter<Parcel> parcelAdapter =
                DataStorageFactory.createAdapter(
                        parcelFile, org.labpro.ctf.model.parcel.Parcel.class, StorageFormat.JSON);
        DataStoreAdapter<Shipment> shipmentAdapter =
                DataStorageFactory.createAdapter(shipmentFile, Shipment.class, StorageFormat.JSON);

        UserRepository userRepo = new UserRepository(userAdapter);
        ParcelRepository parcelRepo = new ParcelRepository(parcelAdapter);
        ShipmentRepository shipmentRepo = new ShipmentRepository(shipmentAdapter, parcelRepo);
        shipmentRepo.setParcelRepository(parcelRepo);

        userService = new UserService(userRepo);
        shipmentService = new ShipmentService(shipmentRepo, parcelRepo);
        courierService = new CourierService(userRepo, shipmentRepo);

        userRepo.loadAllAsMap();
        parcelRepo.loadAllAsMap();
        shipmentRepo.loadAllAsMap();
    }

    private String generateId() {
        return UUID.randomUUID().toString();
    }

    private DomesticShipment makeShipment(String tn) throws Exception {
        return new DomesticShipment(
                generateId(),
                tn,
                new Address(
                        "Sender Street", "Sender City", "Sender State", "12345", "Sender Country"),
                new Address(
                        "Receiver Street",
                        "Receiver City",
                        "Receiver State",
                        "67890",
                        "Receiver Country"),
                new HashMap<>(),
                ShipmentStatus.PROCESSING,
                new Date(),
                new Date(),
                "Sndr",
                "000000000000",
                "Rcpt",
                "111111111111");
    }

    @Test
    void testGetAllCouriersEmptyAndAfterCreate() throws Exception {
        assertTrue(courierService.getAllCouriersAsList().isEmpty());
        assertTrue(courierService.getAllCouriersAsMap().isEmpty());

        Courier c1 = new Courier(generateId(), "C1");
        c1.setUsername("u1");
        c1.setPassword("p");
        c1.setBirthDate(LocalDate.of(1980, 1, 1));

        Admin a1 = new Admin(generateId(), "A1");
        a1.setUsername("u2");
        a1.setPassword("p");
        a1.setBirthDate(LocalDate.of(1975, 1, 1));

        courierService.createCourier(c1);
        userService.createUser(a1);

        List<Courier> list = courierService.getAllCouriersAsList();
        assertEquals(1, list.size());
        assertEquals(c1.getId(), list.get(0).getId());

        Map<String, Courier> map = courierService.getAllCouriersAsMap();
        assertEquals(1, map.size());
        assertTrue(map.containsKey(c1.getId()));
    }

    @Test
    void testGetCourierByIdValidationAndLookup() throws Exception {
        assertThrows(Exception.class, () -> courierService.getCourierById(null));
        assertNull(courierService.getCourierById("no"));

        Courier c = new Courier(generateId(), "C2");
        c.setUsername("u2");
        c.setPassword("p");
        c.setBirthDate(LocalDate.of(1982, 6, 15));
        courierService.createCourier(c);
        Courier fetched = courierService.getCourierById(c.getId());
        assertNotNull(fetched);
        assertEquals("C2", fetched.getName());
    }

    @Test
    void testCreateCourierValidationAndDuplicate() throws Exception {
        assertThrows(Exception.class, () -> courierService.createCourier(null));
        Courier bad = new Courier(null, "X");
        assertThrows(Exception.class, () -> courierService.createCourier(bad));

        Courier c = new Courier(generateId(), "C3");
        c.setUsername("u3");
        c.setPassword("p");
        c.setBirthDate(LocalDate.of(1983, 7, 20));
        courierService.createCourier(c);
        assertThrows(Exception.class, () -> courierService.createCourier(c));
    }

    @Test
    void testUpdateCourierValidationAndNonexistent() throws Exception {
        assertThrows(Exception.class, () -> courierService.updateCourier(null));
        Courier bad = new Courier(null, "X");
        assertThrows(Exception.class, () -> courierService.updateCourier(bad));

        Courier c = new Courier(generateId(), "C4");
        c.setUsername("u4");
        c.setPassword("p");
        c.setBirthDate(LocalDate.of(1984, 8, 25));
        assertThrows(Exception.class, () -> courierService.updateCourier(c));

        courierService.createCourier(c);
        c.setName("NewName");
        courierService.updateCourier(c);
        Courier u = courierService.getCourierById(c.getId());
        assertEquals("NewName", u.getName());
    }

    @Test
    void testDeleteCourierValidationAndCascade() throws Exception {
        assertThrows(Exception.class, () -> courierService.deleteCourier(null));

        Courier c = new Courier(generateId(), "C5");
        c.setUsername("u5");
        c.setPassword("p");
        c.setBirthDate(LocalDate.of(1985, 9, 30));
        courierService.createCourier(c);

        DomesticShipment s1 = makeShipment("S1");
        s1.setAssignedCourier(c);
        shipmentService.createShipment(s1);

        DomesticShipment s2 = makeShipment("S2");
        s2.setAssignedCourier(c);
        s2.setStatus(ShipmentStatus.ARRIVED_AT_DESTINATION);
        shipmentService.createShipment(s2);

        courierService.deleteCourier(c.getId());

        Shipment after1 = shipmentService.getShipmentById(s1.getId());
        assertEquals(ShipmentStatus.FAILED, after1.getStatus());

        assertNotNull(after1.getAssignedCourier());
        assertEquals(c.getId(), after1.getAssignedCourier().getId());
        assertEquals("C5", after1.getAssignedCourierName());

        Shipment after2 = shipmentService.getShipmentById(s2.getId());
        assertEquals(ShipmentStatus.ARRIVED_AT_DESTINATION, after2.getStatus());
        assertNotNull(after2.getAssignedCourier());
        assertEquals(c.getId(), after2.getAssignedCourier().getId());
        assertEquals("C5", after2.getAssignedCourierName());
    }

    @Test
    void testGetShipmentsByCourierValidationAndFilter() throws Exception {
        assertThrows(Exception.class, () -> courierService.getShipmentsByCourier(null));

        Courier c1 = new Courier(generateId(), "C6");
        c1.setUsername("u6");
        c1.setPassword("p");
        c1.setBirthDate(LocalDate.of(1986, 10, 5));

        Courier c2 = new Courier(generateId(), "C7");
        c2.setUsername("u7");
        c2.setPassword("p");
        c2.setBirthDate(LocalDate.of(1987, 11, 10));

        courierService.createCourier(c1);
        courierService.createCourier(c2);

        DomesticShipment s1 = makeShipment("T1");
        s1.setAssignedCourier(c1);
        DomesticShipment s2 = makeShipment("T2");
        s2.setAssignedCourier(c2);
        shipmentService.createShipment(s1);
        shipmentService.createShipment(s2);

        List<Shipment> list1 = courierService.getShipmentsByCourier(c1.getId());
        assertEquals(1, list1.size());
        assertEquals(s1.getId(), list1.get(0).getId());

        List<Shipment> list2 = courierService.getShipmentsByCourier(c2.getId());
        assertEquals(1, list2.size());
        assertEquals(s2.getId(), list2.get(0).getId());
    }
}
