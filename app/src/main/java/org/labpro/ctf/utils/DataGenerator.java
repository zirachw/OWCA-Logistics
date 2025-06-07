package org.labpro.ctf.utils;

import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import org.labpro.ctf.model.Address;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.model.shipment.CustomsInformation;
import org.labpro.ctf.model.shipment.DomesticShipment;
import org.labpro.ctf.model.shipment.InternationalShipment;
import org.labpro.ctf.model.shipment.ShipmentStatus;
import org.labpro.ctf.model.user.Admin;
import org.labpro.ctf.model.user.Courier;
import org.labpro.ctf.model.user.Gender;
import org.labpro.ctf.repository.ParcelRepository;
import org.labpro.ctf.repository.ShipmentRepository;
import org.labpro.ctf.repository.UserRepository;

public class DataGenerator {
    private static final Random random = new Random();

    public static void generateDummyData(
            UserRepository userRepository,
            ShipmentRepository shipmentRepository,
            ParcelRepository parcelRepository) {

        // Generate users if repository is empty
        if (userRepository.getAll().isEmpty()) {
            generateUsers(userRepository);
        }

        // Generate parcels if repository is empty
        if (parcelRepository.getAll().isEmpty()) {
            generateParcels(parcelRepository);
        }

        // Generate shipments if repository is empty
        if (shipmentRepository.getAll().isEmpty()) {
            generateShipments(shipmentRepository, parcelRepository);
        }

        // Save all data to storage
        userRepository.saveAllFromMap();
        shipmentRepository.saveAllFromMap();
        parcelRepository.saveAllFromMap();
    }

    private static void generateUsers(UserRepository repository) {
        // Create admin users
        Admin admin1 = new Admin(generateId(), "Perry Platypus");
        admin1.setUsername("perry");
        admin1.setPassword("agent123");
        admin1.setGender(Gender.MALE);
        admin1.setBirthDate(LocalDate.of(2000, 3, 15));
        admin1.setProfilePicturePath(Paths.get("profiles/perry.png"));
        repository.save(admin1);

        Admin admin2 = new Admin(generateId(), "Major Monogram");
        admin2.setUsername("monogram");
        admin2.setPassword("owca456");
        admin2.setGender(Gender.MALE);
        admin2.setBirthDate(LocalDate.of(1970, 8, 22));
        admin2.setProfilePicturePath(Paths.get("profiles/monogram.png"));
        repository.save(admin2);

        // Create courier users
        Courier courier1 = new Courier(generateId(), "Heinz Doofenshmirtz");
        courier1.setUsername("doof");
        courier1.setPassword("evil123");
        courier1.setGender(Gender.MALE);
        courier1.setBirthDate(LocalDate.of(1975, 6, 10));
        courier1.setProfilePicturePath(Paths.get("profiles/doof.png"));
        repository.save(courier1);

        Courier courier2 = new Courier(generateId(), "Candace Flynn");
        courier2.setUsername("candace");
        courier2.setPassword("busted789");
        courier2.setGender(Gender.FEMALE);
        courier2.setBirthDate(LocalDate.of(1995, 7, 11));
        courier2.setProfilePicturePath(Paths.get("profiles/candace.png"));
        repository.save(courier2);
    }

    private static void generateShipments(
            ShipmentRepository repository, ParcelRepository parcelRepository) {
        Map<String, Parcel> allParcels = parcelRepository.getAll();

        // Create domestic shipments
        for (int i = 0; i < 5; i++) {
            Address source = createRandomAddress("Danville");
            Address destination = createRandomAddress("Tri-State Area");

            // Assign 1-3 parcels to each shipment
            Map<String, Parcel> shipmentParcels = new HashMap<>();
            int parcelCount = 1 + random.nextInt(3);
            int added = 0;

            for (Parcel parcel : allParcels.values()) {
                if (added >= parcelCount) break;
                if (random.nextBoolean()) { // Randomly select parcels
                    shipmentParcels.put(parcel.getId(), parcel);
                    added++;
                }
            }

            DomesticShipment shipment =
                    new DomesticShipment(
                            generateId(),
                            "DOM" + String.format("%05d", random.nextInt(100000)),
                            source,
                            destination,
                            shipmentParcels,
                            getRandomStatus(),
                            new Date(), // creation date
                            addDays(new Date(), random.nextInt(10)), // estimated delivery
                            "Sender " + (i + 1),
                            "123-456-" + (1000 + i),
                            "Recipient " + (i + 1),
                            "987-654-" + (2000 + i));

            repository.save(shipment);
        }

        // Create international shipments
        for (int i = 0; i < 3; i++) {
            Address source = createRandomAddress("Danville");
            Address destination = createRandomAddress(getRandomCountry());

            // Assign 1-3 parcels to each shipment
            Map<String, Parcel> shipmentParcels = new HashMap<>();
            int parcelCount = 1 + random.nextInt(3);
            int added = 0;

            for (Parcel parcel : allParcels.values()) {
                if (added >= parcelCount) break;
                if (random.nextBoolean()) { // Randomly select parcels
                    shipmentParcels.put(parcel.getId(), parcel);
                    added++;
                }
            }

            // Updated to match current CustomsInformation class structure
            CustomsInformation customs =
                    new CustomsInformation(
                            "CTF-TAX-" + String.format("%05d", random.nextInt(100000)), // taxCode
                            "docs/customs/doc_" + (i + 1) + ".pdf" // taxDocumentPath
                            );

            InternationalShipment shipment =
                    new InternationalShipment(
                            generateId(),
                            "INT" + String.format("%05d", random.nextInt(100000)),
                            source,
                            destination,
                            shipmentParcels,
                            getRandomStatus(),
                            new Date(), // creation date
                            addDays(new Date(), 5 + random.nextInt(20)), // estimated delivery
                            "Int Sender " + (i + 1),
                            "123-789-" + (3000 + i),
                            "Int Recipient " + (i + 1),
                            "789-123-" + (4000 + i),
                            customs);

            repository.save(shipment);
        }
    }

    private static void generateParcels(ParcelRepository repository) {
        String[] parcelTypes = {"Document", "Package", "Box", "Envelope", "Crate"};

        for (int i = 0; i < 10; i++) {
            Parcel parcel =
                    new Parcel(
                            generateId(),
                            random.nextBoolean(), // status
                            5 + random.nextDouble() * 25, // length
                            5 + random.nextDouble() * 15, // width
                            2 + random.nextDouble() * 10, // height
                            100 + random.nextDouble() * 5000, // weight in grams
                            parcelTypes[random.nextInt(parcelTypes.length)]);

            repository.save(parcel);
        }
    }

    // Helper methods
    private static String generateId() {
        return UUID.randomUUID().toString();
    }

    private static Address createRandomAddress(String city) {
        String[] streets = {
            "123 Main St", "456 Elm Ave", "789 Oak Rd", "321 Pine Blvd",
            "654 Maple Dr", "987 Cedar Ln", "246 Birch Way", "135 Spruce Ct"
        };

        String[] states = {"CA", "NY", "TX", "FL", "IL", "PA", "OH", "GA"};

        return new Address(
                streets[random.nextInt(streets.length)],
                city,
                states[random.nextInt(states.length)],
                String.format("%05d", random.nextInt(100000)),
                "United States");
    }

    private static ShipmentStatus getRandomStatus() {
        ShipmentStatus[] statuses = ShipmentStatus.values();
        return statuses[random.nextInt(statuses.length)];
    }

    private static Date addDays(Date date, int days) {
        return new Date(date.getTime() + days * 24 * 60 * 60 * 1000L);
    }

    private static String getRandomCountry() {
        String[] countries = {
            "Canada",
            "Mexico",
            "United Kingdom",
            "Germany",
            "Japan",
            "Australia",
            "Brazil",
            "France"
        };
        return countries[random.nextInt(countries.length)];
    }

    private static String getRandomHsCode() {
        // Format: Chapter (2 digits) + Heading (2 digits) + Subheading (2 digits)
        return String.format(
                "%02d%02d%02d",
                1 + random.nextInt(99), 1 + random.nextInt(99), 1 + random.nextInt(99));
    }
}
