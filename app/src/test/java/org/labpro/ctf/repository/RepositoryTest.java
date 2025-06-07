package org.labpro.ctf.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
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
import org.labpro.ctf.model.user.Gender;
import org.labpro.ctf.model.user.User;

class RepositoryTest {

    @TempDir Path tempDir;

    private DataStoreAdapter<User> userAdapter;
    private DataStoreAdapter<Shipment> shipmentAdapter;
    private DataStoreAdapter<Parcel> parcelAdapter;
    private UserRepository userRepository;
    private ShipmentRepository shipmentRepository;
    private ParcelRepository parcelRepository;

    private String userFilePath;
    private String shipmentFilePath;
    private String parcelFilePath;

    @BeforeEach
    void setUp() {
        // Create temporary file paths for testing
        userFilePath = tempDir.resolve("users_test.json").toString();
        shipmentFilePath = tempDir.resolve("shipments_test.json").toString();
        parcelFilePath = tempDir.resolve("parcels_test.json").toString();

        // Create adapters
        userAdapter =
                DataStorageFactory.createAdapter(userFilePath, User.class, StorageFormat.JSON);
        parcelAdapter =
                DataStorageFactory.createAdapter(parcelFilePath, Parcel.class, StorageFormat.JSON);
        shipmentAdapter =
                DataStorageFactory.createAdapter(
                        shipmentFilePath, Shipment.class, StorageFormat.JSON);

        // Create repositories
        userRepository = new UserRepository(userAdapter);
        parcelRepository = new ParcelRepository(parcelAdapter);
        shipmentRepository = new ShipmentRepository(shipmentAdapter, parcelRepository);

        // Set the parcel repository for shipment repository
        shipmentRepository.setParcelRepository(parcelRepository);

        // Initialize repositories by loading data
        userRepository.loadAllAsMap();
        shipmentRepository.loadAllAsMap();
        parcelRepository.loadAllAsMap();
    }

    @AfterEach
    void tearDown() {
        // Delete test files
        new File(userFilePath).delete();
        new File(shipmentFilePath).delete();
        new File(parcelFilePath).delete();
    }

    @Test
    void testUserRepositorySaveAndGetById() {
        // Create a test user
        Admin admin = new Admin(generateId(), "Test Admin");
        admin.setUsername("admin1");
        admin.setPassword("password123");
        admin.setGender(Gender.MALE);
        admin.setBirthDate(LocalDate.of(1990, 1, 1));

        // Save the user
        userRepository.save(admin);

        // Verify it was saved
        User retrieved = userRepository.getById(admin.getId());
        assertNotNull(retrieved);
        assertEquals("Test Admin", retrieved.getName());
        assertEquals("admin1", retrieved.getUsername());
        assertTrue(retrieved.comparePassword("password123"));
        assertEquals(Gender.MALE, retrieved.getGender());
    }

    @Test
    void testUserRepositoryFindByUsername() {
        // Create and save test users
        Admin admin = new Admin(generateId(), "Admin User");
        admin.setUsername("admin123");
        admin.setPassword("adminpass");
        userRepository.save(admin);

        Courier courier = new Courier(generateId(), "Courier User");
        courier.setUsername("courier123");
        courier.setPassword("courierpass");
        userRepository.save(courier);

        // Test finding by username
        User foundAdmin = userRepository.findByUsername("admin123");
        assertNotNull(foundAdmin);
        assertEquals("Admin User", foundAdmin.getName());
        assertTrue(foundAdmin instanceof Admin);

        User foundCourier = userRepository.findByUsername("courier123");
        assertNotNull(foundCourier);
        assertEquals("Courier User", foundCourier.getName());
        assertTrue(foundCourier instanceof Courier);

        User notFound = userRepository.findByUsername("nonexistent");
        assertNull(notFound);
    }

    @Test
    void testGetAllAdminsAndCouriers() {
        // Create and save test users
        Admin admin1 = new Admin(generateId(), "Admin 1");
        admin1.setUsername("admin1");
        userRepository.save(admin1);

        Admin admin2 = new Admin(generateId(), "Admin 2");
        admin2.setUsername("admin2");
        userRepository.save(admin2);

        Courier courier1 = new Courier(generateId(), "Courier 1");
        courier1.setUsername("courier1");
        userRepository.save(courier1);

        Courier courier2 = new Courier(generateId(), "Courier 2");
        courier2.setUsername("courier2");
        userRepository.save(courier2);

        // Test getAllAdmins
        Map<String, Admin> admins = userRepository.getAllAdmins();
        assertEquals(2, admins.size());
        assertTrue(admins.containsKey(admin1.getId()));
        assertTrue(admins.containsKey(admin2.getId()));

        // Test getAllCouriers
        Map<String, Courier> couriers = userRepository.getAllCouriers();
        assertEquals(2, couriers.size());
        assertTrue(couriers.containsKey(courier1.getId()));
        assertTrue(couriers.containsKey(courier2.getId()));
    }

    @Test
    void testShipmentRepositorySaveAndGetById() {
        // Create a test shipment
        Address sourceAddress = createTestAddress("Source Street", "Source City");
        Address destAddress = createTestAddress("Dest Street", "Dest City");

        // Create empty map for parcels
        Map<String, Parcel> parcels = new HashMap<>();

        DomesticShipment shipment =
                new DomesticShipment(
                        generateId(),
                        "TRACK123",
                        sourceAddress,
                        destAddress,
                        parcels,
                        ShipmentStatus.PROCESSING,
                        new Date(),
                        new Date(),
                        "John Sender",
                        "123456789",
                        "Jane Recipient",
                        "987654321");

        // Save the shipment
        shipmentRepository.save(shipment);

        // Retrieve and verify
        Shipment retrieved = shipmentRepository.getById(shipment.getId());
        assertNotNull(retrieved);
        assertEquals("TRACK123", retrieved.getTrackingNumber());
        assertEquals("John Sender", retrieved.getSenderName());
        assertEquals("Jane Recipient", retrieved.getRecipientName());
        assertEquals(ShipmentStatus.PROCESSING, retrieved.getStatus());
        assertTrue(retrieved.getParcels().isEmpty());
    }

    @Test
    void testShipmentRepositoryFindByTrackingNumber() {
        // Create and save test shipments
        Address address1 = createTestAddress("Address 1", "City 1");
        Address address2 = createTestAddress("Address 2", "City 2");

        Map<String, Parcel> parcels = new HashMap<>();

        DomesticShipment shipment1 =
                new DomesticShipment(
                        generateId(),
                        "ABC123",
                        address1,
                        address2,
                        parcels,
                        ShipmentStatus.PROCESSING,
                        new Date(),
                        new Date(),
                        "Sender 1",
                        "111111",
                        "Recipient 1",
                        "222222");

        DomesticShipment shipment2 =
                new DomesticShipment(
                        generateId(),
                        "XYZ789",
                        address1,
                        address2,
                        parcels,
                        ShipmentStatus.SHIPPED,
                        new Date(),
                        new Date(),
                        "Sender 2",
                        "333333",
                        "Recipient 2",
                        "444444");

        shipmentRepository.save(shipment1);
        shipmentRepository.save(shipment2);

        // Test finding by tracking number
        Shipment found1 = shipmentRepository.findByTrackingNumber("ABC123");
        assertNotNull(found1);
        assertEquals("Sender 1", found1.getSenderName());

        Shipment found2 = shipmentRepository.findByTrackingNumber("XYZ789");
        assertNotNull(found2);
        assertEquals("Sender 2", found2.getSenderName());

        Shipment notFound = shipmentRepository.findByTrackingNumber("NONEXISTENT");
        assertNull(notFound);
    }

    @Test
    void testAddParcelToShipment() {
        // Create a test parcel
        Parcel parcel = new Parcel(generateId(), true, 10.0, 20.0, 30.0, 500, "Box");
        parcelRepository.save(parcel);

        // Create a test shipment
        Address sourceAddress = createTestAddress("Source Street", "Source City");
        Address destAddress = createTestAddress("Dest Street", "Dest City");

        Map<String, Parcel> parcels = new HashMap<>();

        DomesticShipment shipment =
                new DomesticShipment(
                        generateId(),
                        "TRACK456",
                        sourceAddress,
                        destAddress,
                        parcels,
                        ShipmentStatus.PROCESSING,
                        new Date(),
                        new Date(),
                        "Test Sender",
                        "123456789",
                        "Test Recipient",
                        "987654321");

        shipmentRepository.save(shipment);

        // Add the parcel to the shipment
        Shipment shipment1 = shipmentRepository.getById(shipment.getId());
        shipment1.addParcel(parcel);
        shipmentRepository.update(shipment1);

        // Verify the parcel was added
        Shipment updatedShipment = shipmentRepository.getById(shipment.getId());
        assertNotNull(updatedShipment);
        assertEquals(1, updatedShipment.getParcels().size());
        assertTrue(updatedShipment.getParcels().containsKey(parcel.getId()));
        assertEquals(parcel, updatedShipment.getParcel(parcel.getId()));

        // Verify we can retrieve the parcels for the shipment
        List<Parcel> shipmentParcels = shipmentRepository.getParcelsForShipment(shipment.getId());
        assertEquals(1, shipmentParcels.size());
        assertEquals(parcel.getId(), shipmentParcels.get(0).getId());
    }

    @Test
    void testRepositoryUpdateEntity() {
        // Create and save a user
        Admin admin = new Admin(generateId(), "Original Name");
        admin.setUsername("admin");
        admin.setPassword("password");
        userRepository.save(admin);

        // Update the user
        admin.setName("Updated Name");
        userRepository.update(admin);

        // Verify the update
        User updated = userRepository.getById(admin.getId());
        assertEquals("Updated Name", updated.getName());
    }

    @Test
    void testRepositoryDeleteEntity() {
        // Create and save a user
        String userId = generateId();
        Admin admin = new Admin(userId, "Admin to Delete");
        admin.setUsername("admin");
        userRepository.save(admin);

        // Verify it exists
        assertNotNull(userRepository.getById(userId));

        // Delete the user
        userRepository.deleteById(userId);

        // Verify it was deleted
        assertNull(userRepository.getById(userId));
    }

    @Test
    void testRepositoryPersistenceWithDataStore() {
        // Create and save a user
        String userId = generateId();
        Admin admin = new Admin(userId, "Persistence Test");
        admin.setUsername("adminpersist");
        admin.setPassword("testpass");
        userRepository.save(admin);

        // Save to storage
        userRepository.saveAllFromMap();

        // Create a new repository instance to load from storage
        UserRepository newRepository = new UserRepository(userAdapter);
        newRepository.loadAllAsMap();

        // Verify data was persisted and loaded
        User loaded = newRepository.getById(userId);
        assertNotNull(loaded);
        assertEquals("Persistence Test", loaded.getName());
        assertEquals("adminpersist", loaded.getUsername());
        assertTrue(loaded.comparePassword("testpass"));
    }

    // Helper methods
    private String generateId() {
        return UUID.randomUUID().toString();
    }

    private Address createTestAddress(String street, String city) {
        // Make sure city only contains allowed characters
        String validCity = city.replaceAll("[^a-zA-Z\\s.,'-]", "");
        return new Address(street, validCity, "State", "12345", "Country");
    }
}
