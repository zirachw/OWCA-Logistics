package org.labpro.ctf.services;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.labpro.ctf.datastore.DataStorageFactory;
import org.labpro.ctf.datastore.StorageFormat;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.model.shipment.DomesticShipment;
import org.labpro.ctf.model.shipment.Shipment;
import org.labpro.ctf.model.shipment.ShipmentStatus;
import org.labpro.ctf.model.user.Courier;
import org.labpro.ctf.repository.ParcelRepository;
import org.labpro.ctf.repository.ShipmentRepository;

class ParcelServiceTest {

    private ParcelService parcelService;
    private ShipmentService shipmentService;

    @BeforeEach
    void setUp(@TempDir Path tempDir) {
        String parcelFile = tempDir.resolve("parcels_test.json").toString();
        String shipmentFile = tempDir.resolve("shipments_test.json").toString();

        var parcelAdapter =
                DataStorageFactory.createAdapter(parcelFile, Parcel.class, StorageFormat.JSON);
        var shipmentAdapter =
                DataStorageFactory.createAdapter(shipmentFile, Shipment.class, StorageFormat.JSON);

        var parcelRepo = new ParcelRepository(parcelAdapter);
        var shipmentRepo = new ShipmentRepository(shipmentAdapter, parcelRepo);
        shipmentRepo.setParcelRepository(parcelRepo);

        shipmentService = new ShipmentService(shipmentRepo, parcelRepo);
        parcelService = new ParcelService(parcelRepo, shipmentRepo);
    }

    private DomesticShipment makeShipment() {
        return new DomesticShipment(
                UUID.randomUUID().toString(),
                "TN" + UUID.randomUUID().toString().substring(0, 5),
                null,
                null,
                new HashMap<>(),
                ShipmentStatus.PROCESSING,
                new Date(),
                new Date(),
                "Sndr",
                "000",
                "Rcpt",
                "111");
    }

    @Test
    void testGetAllParcelsEmptyAndAfterCreate() {
        assertTrue(parcelService.getAllParcelsAsList().isEmpty());
        assertTrue(parcelService.getAllParcelsAsMap().isEmpty());

        Parcel p = new Parcel(UUID.randomUUID().toString(), false, 1, 1, 1, 10, "T");
        parcelService.createParcel(p);

        List<Parcel> list = parcelService.getAllParcelsAsList();
        assertEquals(1, list.size());
        assertEquals(p.getId(), list.get(0).getId());
        Map<String, Parcel> map = parcelService.getAllParcelsAsMap();
        assertEquals(1, map.size());
    }

    @Test
    void testGetParcelByIdValidates() {
        assertThrows(IllegalArgumentException.class, () -> parcelService.getParcelById(null));
        assertNull(parcelService.getParcelById("no-id"));
    }

    @Test
    void testGetParcelByIdSuccess() {
        Parcel p = new Parcel(UUID.randomUUID().toString(), false, 1, 1, 1, 5, "P");
        parcelService.createParcel(p);
        Parcel fetched = parcelService.getParcelById(p.getId());
        assertNotNull(fetched);
        assertEquals(p.getId(), fetched.getId());
    }

    @Test
    void testCreateParcelValidationAndDuplicate() {
        assertThrows(IllegalArgumentException.class, () -> parcelService.createParcel(null));
        Parcel bad = new Parcel();
        bad.setId(null);
        assertThrows(IllegalArgumentException.class, () -> parcelService.createParcel(bad));

        // duplicate
        Parcel p = new Parcel(UUID.randomUUID().toString(), false, 1, 1, 1, 5, "P");
        parcelService.createParcel(p);
        assertThrows(IllegalStateException.class, () -> parcelService.createParcel(p));
    }

    @Test
    void testDeleteParcel() {
        assertThrows(IllegalArgumentException.class, () -> parcelService.deleteParcel(null));
        Parcel p = new Parcel(UUID.randomUUID().toString(), false, 1, 1, 1, 5, "P");
        parcelService.createParcel(p);
        assertNotNull(parcelService.getParcelById(p.getId()));
        parcelService.deleteParcel(p.getId());
        assertNull(parcelService.getParcelById(p.getId()));
    }

    @Test
    void testFindShipmentForParcelValidates() {
        assertThrows(
                IllegalArgumentException.class, () -> parcelService.findShipmentForParcel(null));
    }

    @Test
    void testFindShipmentForParcelEmptyAndPresent() {
        Parcel p = new Parcel(UUID.randomUUID().toString(), false, 1, 1, 1, 5, "P");
        parcelService.createParcel(p);
        Optional<Shipment> none = parcelService.findShipmentForParcel(p.getId());
        assertFalse(none.isPresent());

        // Create dummy Courier
        Courier c1 = new Courier(UUID.randomUUID().toString(), "C1");
        c1.setUsername("u1");
        c1.setPassword("p");

        DomesticShipment s = makeShipment();
        s.setAssignedCourier(c1);
        shipmentService.createShipment(s);
        shipmentService.addParcelToShipment(s.getId(), p.getId());
        Optional<Shipment> opt = parcelService.findShipmentForParcel(p.getId());
        assertTrue(opt.isPresent());
        assertEquals(s.getId(), opt.get().getId());
    }

    @Test
    void testShipmentAfterParcelDeletion() {
        Parcel p = new Parcel(UUID.randomUUID().toString(), false, 1, 1, 1, 5, "P");
        parcelService.createParcel(p);

        // Create dummy Courier
        Courier c1 = new Courier(UUID.randomUUID().toString(), "C1");
        c1.setUsername("u1");
        c1.setPassword("p");

        DomesticShipment s = makeShipment();
        s.setAssignedCourier(c1);
        shipmentService.createShipment(s);
        shipmentService.addParcelToShipment(s.getId(), p.getId());

        // Delete the parcel
        parcelService.deleteParcel(p.getId());

        // Check that the shipment still exists but without the parcel
        Optional<Shipment> opt = parcelService.findShipmentForParcel(p.getId());
        assertFalse(opt.isPresent());

        Shipment fetchedShipment = shipmentService.getShipmentById(s.getId());
        assertNotNull(fetchedShipment);
        assertFalse(fetchedShipment.getParcels().containsKey(p.getId()));
    }
}
