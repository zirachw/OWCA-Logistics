package org.labpro.ctf.datastore;

import org.labpro.ctf.model.Identifiable;

public final class DataStorageFactory { //

    /** Biar ga bisa diinstansiasi. Jadi ini cuma static factory class. */
    private DataStorageFactory() {
        // This class is not meant to be instantiated.
    }

    /**
     * Creates and returns a {@link DataStoreAdapter} that uses JSON for data storage. This adapter
     * will read from and write to a JSON file at the specified path.
     *
     * @param <T> the type of entity to be stored, must implement {@link Identifiable}.
     * @param filePath the path to the JSON file that will be used for storage. If the file does not
     *     exist, it will be created upon the first save operation. If the file does not exist upon
     *     load, an empty map will be returned.
     * @param clazz the class of the entity type {@code T}. This is needed for Jackson's
     *     deserialization process to correctly map JSON data to objects.
     * @return a {@code DataStoreAdapter<T>} configured to use JSON storage.
     * @throws IllegalArgumentException if {@code filePath} or {@code clazz} is null.
     * @see JsonAdapter
     */
    public static <T extends Identifiable> DataStoreAdapter<T> createJsonAdapter(
            String filePath, Class<T> clazz) {
        if (filePath == null) {
            throw new IllegalArgumentException("File path cannot be null for JsonAdapter.");
        }
        if (clazz == null) {
            throw new IllegalArgumentException("Class type cannot be null for JsonAdapter.");
        }
        return new JsonAdapter<>(filePath, clazz);
    }

    /**
     * Creates and returns a {@link DataStoreAdapter} that uses XML for data storage. This adapter
     * will read from and write to an XML file at the specified path. The XML output will be
     * pretty-printed for better readability.
     *
     * @param <T> the type of entity to be stored, must implement {@link Identifiable}.
     * @param filePath the path to the XML file that will be used for storage. If the file does not
     *     exist, it will be created upon the first save operation. If the file does not exist upon
     *     load, an empty map will be returned.
     * @param clazz the class of the entity type {@code T}. This is needed for Jackson's XML
     *     deserialization process to correctly map XML data to objects.
     * @return a {@code DataStoreAdapter<T>} configured to use XML storage.
     * @throws IllegalArgumentException if {@code filePath} or {@code clazz} is null.
     * @see XmlAdapter
     */
    public static <T extends Identifiable> DataStoreAdapter<T> createXmlAdapter(
            String filePath, Class<T> clazz) {
        if (filePath == null) {
            throw new IllegalArgumentException("File path cannot be null for XmlAdapter.");
        }
        if (clazz == null) {
            throw new IllegalArgumentException("Class type cannot be null for XmlAdapter.");
        }
        return new XmlAdapter<>(filePath, clazz);
    }
}
