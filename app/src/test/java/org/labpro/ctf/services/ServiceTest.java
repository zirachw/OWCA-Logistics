package org.labpro.ctf.services;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import org.junit.jupiter.api.*;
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
import org.labpro.ctf.model.user.Gender;
import org.labpro.ctf.model.user.User;
import org.labpro.ctf.repository.ParcelRepository;
import org.labpro.ctf.repository.ShipmentRepository;
import org.labpro.ctf.repository.UserRepository;

class ServiceTest {

    @TempDir Path tempDir;

    private DataStoreAdapter<User> userAdapter;
    private DataStoreAdapter<Shipment> shipmentAdapter;
    private DataStoreAdapter<Parcel> parcelAdapter;

    private UserRepository userRepo;
    private ParcelRepository parcelRepo;
    private ShipmentRepository shipmentRepo;

    private UserService userService;
    private AuthService authService;
    private ParcelService parcelService;
    private ShipmentService shipmentService;
    private CourierService courierService;

    private String userFile;
    private String shipmentFile;
    private String parcelFile;

    @BeforeEach
    void setUp() throws Exception {
        userFile = tempDir.resolve("users_test.json").toString();
        shipmentFile = tempDir.resolve("shipments_test.json").toString();
        parcelFile = tempDir.resolve("parcels_test.json").toString();

        userAdapter = DataStorageFactory.createAdapter(userFile, User.class, StorageFormat.JSON);
        parcelAdapter =
                DataStorageFactory.createAdapter(parcelFile, Parcel.class, StorageFormat.JSON);
        shipmentAdapter =
                DataStorageFactory.createAdapter(shipmentFile, Shipment.class, StorageFormat.JSON);

        userRepo = new UserRepository(userAdapter);
        parcelRepo = new ParcelRepository(parcelAdapter);
        shipmentRepo = new ShipmentRepository(shipmentAdapter, parcelRepo);
        shipmentRepo.setParcelRepository(parcelRepo);

        userService = new UserService(userRepo);
        authService = new AuthService(userService);
        shipmentService = new ShipmentService(shipmentRepo, parcelRepo);
        parcelService = new ParcelService(parcelRepo, shipmentRepo);
        courierService = new CourierService(userRepo, shipmentRepo);

        userRepo.loadAllAsMap();
        parcelRepo.loadAllAsMap();
        shipmentRepo.loadAllAsMap();
    }

    @AfterEach
    void tearDown() {
        new File(userFile).delete();
        new File(shipmentFile).delete();
        new File(parcelFile).delete();
    }

    // ----------- UserService & AuthService tests -----------

    @Test
    void testUserServiceCreateAndGet() throws Exception {
        Admin admin = new Admin(generateId(), "Test Admin");
        admin.setUsername("admin1");
        admin.setPassword("secure");
        admin.setGender(Gender.FEMALE);
        admin.setBirthDate(LocalDate.of(1985, 5, 20));

        userService.createUser(admin);
        User loaded = userService.getUserById(admin.getId());

        assertNotNull(loaded);
        assertEquals("Test Admin", loaded.getName());
        assertEquals("admin1", loaded.getUsername());
        assertTrue(loaded.comparePassword("secure"));
        assertEquals(Gender.FEMALE, ((Admin) loaded).getGender());
    }

    @Test
    void testUserServiceFindByUsername() throws Exception {
        Admin a = new Admin(generateId(), "A");
        a.setUsername("u1");
        a.setPassword("p1");
        a.setBirthDate(LocalDate.of(1990, 6, 15));

        Courier c = new Courier(generateId(), "C");
        c.setUsername("u2");
        c.setPassword("p2");
        c.setBirthDate(LocalDate.of(1985, 7, 20));

        userService.createUser(a);
        userService.createUser(c);

        User one = userService.findByUsername("u1");
        assertNotNull(one);
        assertTrue(one instanceof Admin);

        User two = userService.findByUsername("u2");
        assertNotNull(two);
        assertTrue(two instanceof Courier);

        assertNull(userService.findByUsername("nope"));
    }

    @Test
    void testUserServiceGetAllUsers() throws Exception {
        Admin admin = new Admin(generateId(), "X");
        admin.setUsername("adminX");
        admin.setBirthDate(LocalDate.of(1992, 1, 1));

        Courier courier = new Courier(generateId(), "Y");
        courier.setUsername("courierY");
        courier.setBirthDate(LocalDate.of(1988, 12, 31));

        userService.createUser(admin);
        userService.createUser(courier);
        List<User> all = userService.getAllUsersAsList();
        assertEquals(2, all.size());
    }

    @Test
    void testAuthServiceAuthenticate() throws Exception {
        Admin a = new Admin(generateId(), "Auth");
        a.setUsername("auth");
        a.setPassword("pw");
        a.setBirthDate(LocalDate.of(1987, 4, 10));
        userService.createUser(a);

        assertNull(authService.authenticate("wrong", "pw"));
        assertNull(authService.authenticate("auth", "bad"));
        User ok = authService.authenticate("auth", "pw");
        assertNotNull(ok);
        assertEquals("Auth", ok.getName());
    }

    // ----------- ShipmentService tests -----------

    @Test
    void testShipmentServiceCreateAndGet() throws Exception {
        Courier c = new Courier(generateId(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");
        c.setBirthDate(LocalDate.of(1986, 3, 25));

        DomesticShipment s = makeShipment("TKN1");
        s.setAssignedCourier(c);
        shipmentService.createShipment(s);

        Shipment got = shipmentService.getShipmentById(s.getId());
        assertNotNull(got);
        assertEquals("TKN1", got.getTrackingNumber());
        assertEquals(ShipmentStatus.PROCESSING, got.getStatus());
        assertTrue(got.getParcels().isEmpty());
    }

    @Test
    void testShipmentServiceFindByTrackingNumber() throws Exception {
        Courier c = new Courier(generateId(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");
        c.setBirthDate(LocalDate.of(1985, 8, 14));

        DomesticShipment s1 = makeShipment("AAA");
        DomesticShipment s2 = makeShipment("BBB");
        s1.setAssignedCourier(c);
        s2.setAssignedCourier(c);
        shipmentService.createShipment(s1);
        shipmentService.createShipment(s2);

        Shipment f1 = shipmentService.findByTrackingNumber("AAA");
        assertEquals(s1.getId(), f1.getId());

        Shipment f2 = shipmentService.findByTrackingNumber("XXX");
        assertNull(f2);
    }

    @Test
    void testShipmentServiceAddParcelAndWeight() throws Exception {
        Parcel p = new Parcel(generateId(), false, 1, 1, 1, 100, "Box");
        parcelService.createParcel(p);

        Courier c = new Courier(generateId(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");
        c.setBirthDate(LocalDate.of(1984, 9, 30));

        DomesticShipment s = makeShipment("ZZZ");
        s.setAssignedCourier(c);

        shipmentService.createShipment(s);
        shipmentService.addParcelToShipment(s.getId(), p.getId());

        Parcel p2 = parcelService.getParcelById(p.getId());
        assertTrue(p2.getStatus());

        List<Parcel> list = shipmentService.getParcelsForShipment(s.getId());
        assertEquals(1, list.size());

        double w = shipmentService.calculateTotalWeight(s.getId());
        assertEquals(100, w);
    }

    @Test
    void testShipmentServiceRemoveParcelAndUnregister() throws Exception {
        Parcel p = new Parcel(generateId(), false, 1, 1, 1, 50, "P");
        parcelService.createParcel(p);

        Courier c = new Courier(generateId(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");
        c.setBirthDate(LocalDate.of(1983, 10, 5));

        DomesticShipment s = makeShipment("RMV");
        s.setAssignedCourier(c);
        shipmentService.createShipment(s);
        shipmentService.addParcelToShipment(s.getId(), p.getId());

        boolean removed = shipmentService.removeParcelFromShipment(s.getId(), p.getId());
        assertTrue(removed);

        Parcel p2 = parcelService.getParcelById(p.getId());
        assertFalse(p2.getStatus());
    }

    @Test
    void testShipmentServiceDeleteShipmentUnregistersParcels() throws Exception {
        Parcel p = new Parcel(generateId(), false, 1, 1, 1, 200, "P");
        parcelService.createParcel(p);

        Courier c = new Courier(generateId(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");
        c.setBirthDate(LocalDate.of(1982, 11, 10));

        DomesticShipment s = makeShipment("DEL");
        s.setAssignedCourier(c);

        shipmentService.createShipment(s);
        shipmentService.addParcelToShipment(s.getId(), p.getId());

        shipmentService.deleteShipment(s.getId());
        assertNull(shipmentService.getShipmentById(s.getId()));

        Parcel p2 = parcelService.getParcelById(p.getId());
        assertFalse(p2.getStatus());
    }

    // ----------- ParcelService tests -----------

    @Test
    void testParcelServiceUpdateLock() throws Exception {
        Parcel p = new Parcel(generateId(), false, 1, 1, 1, 10, "X");
        parcelService.createParcel(p);

        Courier c = new Courier(generateId(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");
        c.setBirthDate(LocalDate.of(1981, 12, 15));

        DomesticShipment s = makeShipment("LCK");
        s.setAssignedCourier(c);

        shipmentService.createShipment(s);
        shipmentService.addParcelToShipment(s.getId(), p.getId());

        p.setWeight(99);
        assertThrows(Exception.class, () -> parcelService.updateParcel(p));
    }

    @Test
    void testParcelServiceFindShipmentForParcel() throws Exception {
        Parcel p = new Parcel(generateId(), false, 1, 1, 1, 5, "X");
        parcelService.createParcel(p);

        Courier c = new Courier(generateId(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");
        c.setBirthDate(LocalDate.of(1980, 1, 20));

        DomesticShipment s = makeShipment("FND");
        s.setAssignedCourier(c);

        shipmentService.createShipment(s);
        shipmentService.addParcelToShipment(s.getId(), p.getId());

        Optional<Shipment> opt = parcelService.findShipmentForParcel(p.getId());
        assertTrue(opt.isPresent());
        assertEquals(s.getId(), opt.get().getId());
    }

    // ----------- CourierService tests -----------

    @Test
    void testCourierServiceDeleteCourierCascadesToShipments() throws Exception {
        Courier c = new Courier(generateId(), "C1");
        c.setUsername("c1");
        c.setPassword("pw");
        c.setBirthDate(LocalDate.of(1979, 2, 25));

        DomesticShipment s = makeShipment("CG1");
        s.setAssignedCourier(c);

        shipmentService.createShipment(s);
        courierService.deleteCourier(c.getId());

        Shipment s2 = shipmentService.getShipmentById(s.getId());
        assertEquals(ShipmentStatus.FAILED, s2.getStatus());

        assertNotNull(s2.getAssignedCourier());
        assertEquals(c.getId(), s2.getAssignedCourier().getId());
        assertEquals("C1", s2.getAssignedCourierName());
    }

    @Test
    void testCourierServiceGetShipmentsByCourier() throws Exception {
        Courier c = new Courier(generateId(), "C2");
        c.setUsername("c2");
        c.setPassword("pw");
        c.setBirthDate(LocalDate.of(1978, 3, 30));
        userService.createUser(c);

        DomesticShipment s1 = makeShipment("T1");
        s1.setAssignedCourier(c);
        shipmentService.createShipment(s1);

        DomesticShipment s2 = makeShipment("T2");
        s2.setAssignedCourier(c);
        shipmentService.createShipment(s2);

        List<Shipment> list = courierService.getShipmentsByCourier(c.getId());
        assertEquals(2, list.size());

        // Verify both shipments are returned
        Set<String> shipmentIds = list.stream().map(Shipment::getId).collect(Collectors.toSet());
        assertTrue(shipmentIds.contains(s1.getId()));
        assertTrue(shipmentIds.contains(s2.getId()));
    }

    // ---- helpers ----

    private String generateId() {
        return UUID.randomUUID().toString();
    }

    private DomesticShipment makeShipment(String tn) throws Exception {
        Address src = new Address("S", "City", "State", "ZIP", "Country");
        Address dst = new Address("D", "City", "State", "ZIP", "Country");
        return new DomesticShipment(
                generateId(),
                tn,
                src,
                dst,
                new HashMap<>(),
                ShipmentStatus.PROCESSING,
                new Date(),
                new Date(),
                "Sndr",
                "000000000000",
                "Rcpt",
                "111111111111");
    }
}
