package org.labpro.ctf.datastore;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.labpro.ctf.model.packet.Packet;

class DataStoreAdapterTest {

    private Map<String, Packet> testPacketsMap;
    private Packet packet1;
    private Packet packet2;

    // @TempDir is a JUnit 5 feature to create a temporary directory for test files
    // This is cleaner than creating files in the project root.
    @TempDir File tempTestFolder;

    private String jsonTestFilePath;
    private String xmlTestFilePath;

    @BeforeEach
    void setUp() {
        // Initialize test data
        testPacketsMap = new HashMap<>();
        packet1 = new Packet();
        packet1.setId("PTEST001");
        // If Packet had more fields, you would set them here, e.g.:
        // packet1.setContent("Test Content 1");

        packet2 = new Packet();
        packet2.setId("PTEST002");
        // packet2.setContent("Test Content 2");

        testPacketsMap.put(packet1.getId(), packet1);
        testPacketsMap.put(packet2.getId(), packet2);

        // Define paths for test files within the temporary directory
        jsonTestFilePath =
                Paths.get(tempTestFolder.getAbsolutePath(), "test_packets.json").toString();
        xmlTestFilePath =
                Paths.get(tempTestFolder.getAbsolutePath(), "test_packets.xml").toString();
    }

    // No @AfterEach is strictly needed for file cleanup if using @TempDir,
    // as JUnit will manage the temporary directory.
    // However, if not using @TempDir or for explicit control:
    /*
    @AfterEach
    void tearDown() {
        try {
            Files.deleteIfExists(Paths.get(jsonTestFilePath));
            Files.deleteIfExists(Paths.get(xmlTestFilePath));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    */

    // --- JsonAdapter Tests ---

    @Test
    void jsonAdapter_saveAll_shouldCreateFileAndWriteData() {
        JsonAdapter<Packet> jsonAdapter = new JsonAdapter<>(jsonTestFilePath, Packet.class); //
        jsonAdapter.saveAll(testPacketsMap); //

        File testFile = new File(jsonTestFilePath);
        assertTrue(testFile.exists(), "JSON file should be created after saveAll.");
        assertTrue(testFile.length() > 0, "JSON file should not be empty after saveAll.");

        // Verify content by loading back (more detailed content check in another test)
        Map<String, Packet> loadedPackets = jsonAdapter.loadAll(); //
        assertNotNull(loadedPackets);
        assertEquals(testPacketsMap.size(), loadedPackets.size());
    }

    @Test
    void jsonAdapter_loadAll_shouldReturnCorrectData() {
        JsonAdapter<Packet> jsonAdapter = new JsonAdapter<>(jsonTestFilePath, Packet.class); //
        jsonAdapter.saveAll(testPacketsMap); //

        Map<String, Packet> loadedPackets = jsonAdapter.loadAll(); //

        assertNotNull(loadedPackets, "Loaded map should not be null.");
        assertEquals(
                testPacketsMap.size(),
                loadedPackets.size(),
                "Loaded map size should match original.");

        assertTrue(
                loadedPackets.containsKey(packet1.getId()),
                "Loaded map should contain packet1's ID.");
        assertEquals(
                packet1.getId(),
                loadedPackets.get(packet1.getId()).getId(),
                "Packet1 ID should match.");
        // If Packet had more fields, assert them here:
        // assertEquals(packet1.getContent(), loadedPackets.get(packet1.getId()).getContent(),
        // "Packet1 content should match.");

        assertTrue(
                loadedPackets.containsKey(packet2.getId()),
                "Loaded map should contain packet2's ID.");
        assertEquals(
                packet2.getId(),
                loadedPackets.get(packet2.getId()).getId(),
                "Packet2 ID should match.");
    }

    @Test
    void jsonAdapter_loadAll_fromNonExistentFile_shouldReturnEmptyMap() {
        // Ensure file does not exist before test (tempDir helps here)
        JsonAdapter<Packet> jsonAdapter = new JsonAdapter<>(jsonTestFilePath, Packet.class); //
        Map<String, Packet> loadedPackets = jsonAdapter.loadAll(); //

        assertNotNull(loadedPackets, "Loaded map should not be null even if file doesn't exist.");
        assertTrue(
                loadedPackets.isEmpty(), "Loaded map should be empty if JSON file does not exist.");
    }

    @Test
    void jsonAdapter_saveAll_withEmptyMap_shouldCreateEmptyJsonStructure() {
        JsonAdapter<Packet> jsonAdapter = new JsonAdapter<>(jsonTestFilePath, Packet.class); //
        Map<String, Packet> emptyMap = new HashMap<>();
        jsonAdapter.saveAll(emptyMap); //

        File testFile = new File(jsonTestFilePath);
        assertTrue(testFile.exists(), "JSON file should be created even for an empty map.");

        Map<String, Packet> loadedPackets = jsonAdapter.loadAll(); //
        assertNotNull(loadedPackets);
        assertTrue(
                loadedPackets.isEmpty(),
                "Loading from a saved empty map should result in an empty map.");
    }

    // --- XmlAdapter Tests ---

    @Test
    void xmlAdapter_saveAll_shouldCreateFileAndWriteData() {
        XmlAdapter<Packet> xmlAdapter = new XmlAdapter<>(xmlTestFilePath, Packet.class); //
        xmlAdapter.saveAll(testPacketsMap); //

        File testFile = new File(xmlTestFilePath);
        assertTrue(testFile.exists(), "XML file should be created after saveAll.");
        assertTrue(testFile.length() > 0, "XML file should not be empty after saveAll.");

        Map<String, Packet> loadedPackets = xmlAdapter.loadAll(); //
        assertNotNull(loadedPackets);
        assertEquals(testPacketsMap.size(), loadedPackets.size());
    }

    @Test
    void xmlAdapter_loadAll_shouldReturnCorrectData() {
        XmlAdapter<Packet> xmlAdapter = new XmlAdapter<>(xmlTestFilePath, Packet.class); //
        xmlAdapter.saveAll(testPacketsMap); //

        Map<String, Packet> loadedPackets = xmlAdapter.loadAll(); //

        assertNotNull(loadedPackets, "Loaded map should not be null.");
        assertEquals(
                testPacketsMap.size(),
                loadedPackets.size(),
                "Loaded map size should match original.");

        assertTrue(
                loadedPackets.containsKey(packet1.getId()),
                "Loaded map should contain packet1's ID.");
        assertEquals(
                packet1.getId(),
                loadedPackets.get(packet1.getId()).getId(),
                "Packet1 ID should match.");

        assertTrue(
                loadedPackets.containsKey(packet2.getId()),
                "Loaded map should contain packet2's ID.");
        assertEquals(
                packet2.getId(),
                loadedPackets.get(packet2.getId()).getId(),
                "Packet2 ID should match.");
    }

    @Test
    void xmlAdapter_loadAll_fromNonExistentFile_shouldReturnEmptyMap() {
        XmlAdapter<Packet> xmlAdapter = new XmlAdapter<>(xmlTestFilePath, Packet.class); //
        Map<String, Packet> loadedPackets = xmlAdapter.loadAll(); //

        assertNotNull(loadedPackets, "Loaded map should not be null even if file doesn't exist.");
        assertTrue(
                loadedPackets.isEmpty(), "Loaded map should be empty if XML file does not exist.");
    }

    @Test
    void xmlAdapter_saveAll_withEmptyMap_shouldCreateEmptyXmlStructure() {
        XmlAdapter<Packet> xmlAdapter = new XmlAdapter<>(xmlTestFilePath, Packet.class); //
        Map<String, Packet> emptyMap = new HashMap<>();
        xmlAdapter.saveAll(emptyMap); //

        File testFile = new File(xmlTestFilePath);
        assertTrue(testFile.exists(), "XML file should be created even for an empty map.");

        Map<String, Packet> loadedPackets = xmlAdapter.loadAll(); //
        assertNotNull(loadedPackets);
        assertTrue(
                loadedPackets.isEmpty(),
                "Loading from a saved empty map should result in an empty map.");
    }

    // Optional: Test for RuntimeException on IO errors.
    // This is harder to test reliably without mocking frameworks (like Mockito)
    // or by actually causing file system permission issues, which can make tests flaky.
    // For example, for JsonAdapter:
    /*
    @Test
    void jsonAdapter_loadAll_whenIOExceptionOccurs_shouldThrowRuntimeException() {
        // Create a directory with the same name as the file to cause an IOException on read
        String problematicFilePath = Paths.get(tempTestFolder.getAbsolutePath(), "problematic.json").toString();
        File problematicFile = new File(problematicFilePath);
        try {
            problematicFile.mkdir(); // Create a directory
            JsonAdapter<Packet> adapter = new JsonAdapter<>(problematicFilePath, Packet.class);
            assertThrows(RuntimeException.class, adapter::loadAll, "Should throw RuntimeException for IO issues.");
        } finally {
            if (problematicFile.exists() && problematicFile.isDirectory()) {
                problematicFile.delete(); // Clean up
            }
        }
    }
    */
}
